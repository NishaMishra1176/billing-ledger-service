package com.incomeprotection.billing_ledger_service.service.impl;

import com.incomeprotection.billing_ledger_service.dto.request.CreateJournalRequest;
import com.incomeprotection.billing_ledger_service.dto.request.JournalLineRequest;
import com.incomeprotection.billing_ledger_service.dto.response.*;
import com.incomeprotection.billing_ledger_service.entity.*;
import com.incomeprotection.billing_ledger_service.exception.BadRequestException;
import com.incomeprotection.billing_ledger_service.exception.ResourceNotFoundException;
import com.incomeprotection.billing_ledger_service.exception.UnauthorizedAccessException;
import com.incomeprotection.billing_ledger_service.mapper.LedgerEntryMapper;
import com.incomeprotection.billing_ledger_service.repository.JournalEntryRepository;
import com.incomeprotection.billing_ledger_service.repository.LedgerAccountRepository;
import com.incomeprotection.billing_ledger_service.repository.LedgerEntryRepository;
import com.incomeprotection.billing_ledger_service.service.LedgerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class LedgerServiceImpl implements LedgerService {

    private static final Logger log = LoggerFactory.getLogger(LedgerServiceImpl.class);

    public static final String ACCOUNT_PAYMENT_GATEWAY_CLEARING = "1001";
    public static final String ACCOUNT_GST_TAX_PAYABLE = "2001";
    public static final String ACCOUNT_CLAIMS_PAYABLE = "2002";
    public static final String ACCOUNT_PREMIUM_REVENUE = "4001";
    public static final String ACCOUNT_CLAIMS_EXPENSE = "5001";
    public static final String ACCOUNT_REFUND_EXPENSE = "5002";

    private final LedgerEntryRepository ledgerEntryRepository;
    private final LedgerAccountRepository ledgerAccountRepository;
    private final JournalEntryRepository journalEntryRepository;
    private final LedgerEntryMapper ledgerEntryMapper;

    @Autowired
    public LedgerServiceImpl(LedgerEntryRepository ledgerEntryRepository,
                             LedgerAccountRepository ledgerAccountRepository,
                             JournalEntryRepository journalEntryRepository,
                             LedgerEntryMapper ledgerEntryMapper) {
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.ledgerAccountRepository = ledgerAccountRepository;
        this.journalEntryRepository = journalEntryRepository;
        this.ledgerEntryMapper = ledgerEntryMapper;
    }

    /**
     * Legacy constructor preserved for unit tests that only mock LedgerEntryRepository.
     */
    public LedgerServiceImpl(LedgerEntryRepository ledgerEntryRepository,
                             LedgerEntryMapper ledgerEntryMapper) {
        this(ledgerEntryRepository, null, null, ledgerEntryMapper);
    }

    @Override
    @Transactional
    public void ensureDefaultAccounts() {
        if (ledgerAccountRepository == null) {
            return;
        }
        createAccountIfMissing(ACCOUNT_PAYMENT_GATEWAY_CLEARING, "Payment Gateway & Cash Clearing",
                AccountType.ASSET, NormalBalance.DEBIT, null, "Cash and Razorpay clearing asset account");
        createAccountIfMissing(ACCOUNT_GST_TAX_PAYABLE, "GST Tax Payable (18%)",
                AccountType.LIABILITY, NormalBalance.CREDIT, null, "Statutory GST collected on premiums");
        createAccountIfMissing(ACCOUNT_CLAIMS_PAYABLE, "Claims Payable",
                AccountType.LIABILITY, NormalBalance.CREDIT, null, "Approved insurance claims payable to policyholders");
        createAccountIfMissing(ACCOUNT_PREMIUM_REVENUE, "Micro-Insurance Premium Revenue",
                AccountType.REVENUE, NormalBalance.CREDIT, null, "Earned net premium revenue");
        createAccountIfMissing(ACCOUNT_CLAIMS_EXPENSE, "Claims Benefit Expense",
                AccountType.EXPENSE, NormalBalance.DEBIT, null, "Income protection claim payouts");
        createAccountIfMissing(ACCOUNT_REFUND_EXPENSE, "Premium Refunds & Reversals",
                AccountType.EXPENSE, NormalBalance.DEBIT, null, "Refunded or reversed premiums");
    }

    private LedgerAccount createAccountIfMissing(String code, String name, AccountType type,
                                                 NormalBalance normalBalance, Long userId, String description) {
        return ledgerAccountRepository.findByAccountCode(code)
                .orElseGet(() -> ledgerAccountRepository.save(
                        new LedgerAccount(code, name, type, normalBalance, userId, "INR", description)));
    }

    private LedgerAccount getOrCreateUserAccount(Long userId, String currency) {
        String userAccountCode = userAccountCode(userId);
        return ledgerAccountRepository.findByAccountCode(userAccountCode)
                .orElseGet(() -> ledgerAccountRepository.save(new LedgerAccount(
                        userAccountCode,
                        "Policyholder Account #" + userId,
                        AccountType.LIABILITY,
                        NormalBalance.CREDIT,
                        userId,
                        currency != null ? currency : "INR",
                        "Policyholder premium & protection sub-ledger for user " + userId
                )));
    }

    public static String userAccountCode(Long userId) {
        return "USER_" + userId;
    }

    @Override
    @Transactional
    public LedgerEntry recordPaymentLedgerEntry(Payment payment) {
        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null when recording ledger entry");
        }
        if (payment.getAmount() == null || payment.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Payment amount must be positive for ledger recording");
        }

        // Legacy fallback when only LedgerEntryRepository is wired in isolated unit tests
        if (journalEntryRepository == null || ledgerAccountRepository == null) {
            return recordSingleLegacyEntry(payment);
        }

        Optional<JournalEntry> existingJournal = journalEntryRepository.findByTransactionId(payment.getTransactionId());
        if (existingJournal.isPresent()) {
            log.warn("Double-entry journal already exists for transactionId: {}", payment.getTransactionId());
            return ledgerEntryRepository
                    .findFirstByTransactionIdAndAccountCodeOrderByIdDesc(payment.getTransactionId(), userAccountCode(payment.getUserId()))
                    .orElseGet(() -> ledgerEntryRepository.findFirstByTransactionIdOrderByIdDesc(payment.getTransactionId())
                            .orElseThrow(() -> new ResourceNotFoundException("Ledger entries missing for journal: " + payment.getTransactionId())));
        }

        ensureDefaultAccounts();
        LedgerAccount clearingAccount = ledgerAccountRepository.findByAccountCode(ACCOUNT_PAYMENT_GATEWAY_CLEARING)
                .orElseThrow(() -> new ResourceNotFoundException("Clearing account not found: " + ACCOUNT_PAYMENT_GATEWAY_CLEARING));
        LedgerAccount userAccount = getOrCreateUserAccount(payment.getUserId(), payment.getCurrency());

        String description = (payment.getDescription() != null && !payment.getDescription().trim().isEmpty())
                ? payment.getDescription()
                : "Premium payment recorded via " + payment.getPaymentMethod();

        String currency = payment.getCurrency() != null ? payment.getCurrency() : "INR";
        BigDecimal amount = payment.getAmount();

        JournalEntry journal = new JournalEntry(
                generateJournalNumber(),
                payment.getTransactionId(),
                LedgerReferenceType.PAYMENT,
                payment.getId(),
                payment.getSubscriptionId(),
                payment.getUserId(),
                amount,
                amount,
                currency,
                LedgerStatus.POSTED,
                description
        );
        JournalEntry savedJournal = journalEntryRepository.save(journal);

        // Leg 1: DEBIT Platform Cash / Payment Gateway Clearing (Asset increases)
        BigDecimal clearingBalanceAfter = clearingAccount.applyEntry(LedgerEntryType.DEBIT, amount);
        ledgerAccountRepository.save(clearingAccount);

        LedgerEntry debitEntry = new LedgerEntry(
                generateEntryId(),
                savedJournal.getId(),
                savedJournal.getJournalNumber(),
                payment.getTransactionId(),
                clearingAccount.getAccountCode(),
                clearingAccount.getAccountName(),
                clearingAccount.getAccountType(),
                LedgerReferenceType.PAYMENT,
                payment.getId(),
                payment.getSubscriptionId(),
                payment.getUserId(),
                LedgerEntryType.DEBIT,
                amount,
                currency,
                clearingBalanceAfter,
                LedgerStatus.POSTED,
                "[DEBIT] " + description
        );
        ledgerEntryRepository.save(debitEntry);

        // Leg 2: CREDIT Policyholder Account (Liability/Policyholder balance increases)
        BigDecimal userBalanceAfter = userAccount.applyEntry(LedgerEntryType.CREDIT, amount);
        ledgerAccountRepository.save(userAccount);

        LedgerEntry creditEntry = new LedgerEntry(
                generateEntryId(),
                savedJournal.getId(),
                savedJournal.getJournalNumber(),
                payment.getTransactionId(),
                userAccount.getAccountCode(),
                userAccount.getAccountName(),
                userAccount.getAccountType(),
                LedgerReferenceType.PAYMENT,
                payment.getId(),
                payment.getSubscriptionId(),
                payment.getUserId(),
                LedgerEntryType.CREDIT,
                amount,
                currency,
                userBalanceAfter,
                LedgerStatus.POSTED,
                description
        );
        LedgerEntry savedCredit = ledgerEntryRepository.save(creditEntry);

        log.info("Posted balanced double-entry journal {} for txnId={}, userId={}, amount={}, DEBIT={}, CREDIT={}, userBalanceAfter={}",
                savedJournal.getJournalNumber(), payment.getTransactionId(), payment.getUserId(),
                amount, clearingAccount.getAccountCode(), userAccount.getAccountCode(), userBalanceAfter);

        return savedCredit;
    }

    private LedgerEntry recordSingleLegacyEntry(Payment payment) {
        Optional<LedgerEntry> existing = ledgerEntryRepository.findFirstByTransactionIdOrderByIdDesc(payment.getTransactionId());
        if (existing.isPresent()) {
            log.warn("Ledger entry already exists for transactionId: {}", payment.getTransactionId());
            return existing.get();
        }
        BigDecimal previousBalance = ledgerEntryRepository.calculateUserBalance(payment.getUserId());
        if (previousBalance == null) {
            previousBalance = BigDecimal.ZERO;
        }
        BigDecimal balanceAfter = previousBalance.add(payment.getAmount());
        String description = (payment.getDescription() != null && !payment.getDescription().trim().isEmpty())
                ? payment.getDescription()
                : "Premium payment recorded via " + payment.getPaymentMethod();

        LedgerEntry entry = new LedgerEntry(
                generateEntryId(),
                payment.getTransactionId(),
                payment.getId(),
                payment.getSubscriptionId(),
                payment.getUserId(),
                LedgerEntryType.CREDIT,
                payment.getAmount(),
                payment.getCurrency(),
                balanceAfter,
                LedgerStatus.POSTED,
                description
        );
        LedgerEntry saved = ledgerEntryRepository.save(entry);
        log.info("Recorded financial ledger entry: ID={}, entryId={}, userId={}, amount={}, balanceAfter={}",
                saved.getId(), saved.getEntryId(), saved.getUserId(), saved.getAmount(), saved.getBalanceAfter());
        return saved;
    }

    @Override
    @Transactional
    public JournalEntryResponse recordRefundLedgerEntry(Payment payment, String reason) {
        if (payment == null) {
            throw new BadRequestException("Payment cannot be null for refund");
        }
        String refundTxnId = payment.getTransactionId() + "-REFUND";
        Optional<JournalEntry> existing = journalEntryRepository.findByTransactionId(refundTxnId);
        if (existing.isPresent()) {
            return buildJournalResponse(existing.get());
        }

        ensureDefaultAccounts();
        LedgerAccount clearingAccount = ledgerAccountRepository.findByAccountCode(ACCOUNT_PAYMENT_GATEWAY_CLEARING)
                .orElseThrow(() -> new ResourceNotFoundException("Clearing account not found: " + ACCOUNT_PAYMENT_GATEWAY_CLEARING));
        LedgerAccount userAccount = getOrCreateUserAccount(payment.getUserId(), payment.getCurrency());

        String description = (reason != null && !reason.isBlank())
                ? "Refund for " + payment.getTransactionId() + ": " + reason
                : "Refund for payment " + payment.getTransactionId();

        String currency = payment.getCurrency() != null ? payment.getCurrency() : "INR";
        BigDecimal amount = payment.getAmount();

        JournalEntry journal = new JournalEntry(
                generateJournalNumber(),
                refundTxnId,
                LedgerReferenceType.REFUND,
                payment.getId(),
                payment.getSubscriptionId(),
                payment.getUserId(),
                amount,
                amount,
                currency,
                LedgerStatus.POSTED,
                description
        );
        JournalEntry savedJournal = journalEntryRepository.save(journal);

        // Leg 1: DEBIT Policyholder Account (Liability/User balance decreases)
        BigDecimal userBalanceAfter = userAccount.applyEntry(LedgerEntryType.DEBIT, amount);
        ledgerAccountRepository.save(userAccount);

        LedgerEntry debitEntry = ledgerEntryRepository.save(new LedgerEntry(
                generateEntryId(),
                savedJournal.getId(),
                savedJournal.getJournalNumber(),
                refundTxnId,
                userAccount.getAccountCode(),
                userAccount.getAccountName(),
                userAccount.getAccountType(),
                LedgerReferenceType.REFUND,
                payment.getId(),
                payment.getSubscriptionId(),
                payment.getUserId(),
                LedgerEntryType.DEBIT,
                amount,
                currency,
                userBalanceAfter,
                LedgerStatus.POSTED,
                description
        ));

        // Leg 2: CREDIT Payment Gateway Clearing (Asset decreases)
        BigDecimal clearingBalanceAfter = clearingAccount.applyEntry(LedgerEntryType.CREDIT, amount);
        ledgerAccountRepository.save(clearingAccount);

        LedgerEntry creditEntry = ledgerEntryRepository.save(new LedgerEntry(
                generateEntryId(),
                savedJournal.getId(),
                savedJournal.getJournalNumber(),
                refundTxnId,
                clearingAccount.getAccountCode(),
                clearingAccount.getAccountName(),
                clearingAccount.getAccountType(),
                LedgerReferenceType.REFUND,
                payment.getId(),
                payment.getSubscriptionId(),
                payment.getUserId(),
                LedgerEntryType.CREDIT,
                amount,
                currency,
                clearingBalanceAfter,
                LedgerStatus.POSTED,
                "[CREDIT] " + description
        ));

        log.info("Posted double-entry refund journal {} for paymentId={}, txnId={}, amount={}",
                savedJournal.getJournalNumber(), payment.getId(), refundTxnId, amount);

        return toJournalResponse(savedJournal, List.of(debitEntry, creditEntry));
    }

    @Override
    @Transactional
    public JournalEntryResponse postJournal(CreateJournalRequest request) {
        if (request == null || request.getLines() == null || request.getLines().size() < 2) {
            throw new BadRequestException("A double-entry journal requires at least 2 lines (one DEBIT and one CREDIT).");
        }

        ensureDefaultAccounts();

        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;

        for (JournalLineRequest line : request.getLines()) {
            if (line.getAmount() == null || line.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BadRequestException("Every journal line amount must be greater than zero.");
            }
            if (line.getEntryType() == LedgerEntryType.DEBIT) {
                totalDebit = totalDebit.add(line.getAmount());
            } else if (line.getEntryType() == LedgerEntryType.CREDIT) {
                totalCredit = totalCredit.add(line.getAmount());
            } else {
                throw new BadRequestException("Entry type must be DEBIT or CREDIT.");
            }
        }

        if (totalDebit.compareTo(totalCredit) != 0) {
            throw new BadRequestException("Unbalanced double-entry journal: total DEBIT (" + totalDebit
                    + ") does not equal total CREDIT (" + totalCredit + ").");
        }

        String txnId = (request.getTransactionId() != null && !request.getTransactionId().isBlank())
                ? request.getTransactionId().trim()
                : "TXN-JRN-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        Optional<JournalEntry> existing = journalEntryRepository.findByTransactionId(txnId);
        if (existing.isPresent()) {
            return buildJournalResponse(existing.get());
        }

        String currency = (request.getCurrency() != null && !request.getCurrency().isBlank()) ? request.getCurrency() : "INR";
        LedgerReferenceType refType = request.getReferenceType() != null ? request.getReferenceType() : LedgerReferenceType.ADJUSTMENT;

        JournalEntry journal = new JournalEntry(
                generateJournalNumber(),
                txnId,
                refType,
                null,
                request.getSubscriptionId(),
                request.getUserId(),
                totalDebit,
                totalCredit,
                currency,
                LedgerStatus.POSTED,
                request.getDescription()
        );
        JournalEntry savedJournal = journalEntryRepository.save(journal);

        List<LedgerEntry> savedEntries = new ArrayList<>();
        for (JournalLineRequest line : request.getLines()) {
            LedgerAccount account = ledgerAccountRepository.findByAccountCode(line.getAccountCode().trim())
                    .orElseThrow(() -> new ResourceNotFoundException("Ledger account not found: " + line.getAccountCode()));

            BigDecimal balanceAfter = account.applyEntry(line.getEntryType(), line.getAmount());
            ledgerAccountRepository.save(account);

            Long lineUserId = account.getUserId() != null ? account.getUserId() : request.getUserId();
            String lineDesc = (line.getDescription() != null && !line.getDescription().isBlank())
                    ? line.getDescription()
                    : request.getDescription();

            LedgerEntry entry = new LedgerEntry(
                    generateEntryId(),
                    savedJournal.getId(),
                    savedJournal.getJournalNumber(),
                    txnId,
                    account.getAccountCode(),
                    account.getAccountName(),
                    account.getAccountType(),
                    refType,
                    null,
                    request.getSubscriptionId(),
                    lineUserId,
                    line.getEntryType(),
                    line.getAmount(),
                    currency,
                    balanceAfter,
                    LedgerStatus.POSTED,
                    lineDesc
            );
            savedEntries.add(ledgerEntryRepository.save(entry));
        }

        log.info("Posted manual double-entry journal {} (txnId={}, totalDebit={}, totalCredit={}, lines={})",
                savedJournal.getJournalNumber(), txnId, totalDebit, totalCredit, savedEntries.size());

        return toJournalResponse(savedJournal, savedEntries);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LedgerEntryResponse> getLedgerEntriesByUserId(Long userId) {
        return getLedgerEntriesByUserId(userId, null, true);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LedgerEntryResponse> getLedgerEntriesByUserId(Long userId, Long authUserId, boolean isAdmin) {
        if (authUserId != null && !isAdmin && !authUserId.equals(userId)) {
            throw new UnauthorizedAccessException("Access denied: You can only view your own ledger entries.");
        }

        List<LedgerEntry> entries = ledgerEntryRepository.findUserAccountEntriesByUserId(userId);
        return entries.stream()
                .map(ledgerEntryMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public UserLedgerSummaryResponse getUserLedgerSummary(Long userId, Long authUserId, boolean isAdmin) {
        if (authUserId != null && !isAdmin && !authUserId.equals(userId)) {
            throw new UnauthorizedAccessException("Access denied: You can only view your own ledger summary.");
        }

        List<LedgerEntry> entries = ledgerEntryRepository.findUserAccountEntriesByUserId(userId);
        BigDecimal totalCredits = BigDecimal.ZERO;
        BigDecimal totalDebits = BigDecimal.ZERO;
        for (LedgerEntry entry : entries) {
            if (entry.getEntryType() == LedgerEntryType.CREDIT) {
                totalCredits = totalCredits.add(entry.getAmount());
            } else if (entry.getEntryType() == LedgerEntryType.DEBIT) {
                totalDebits = totalDebits.add(entry.getAmount());
            }
        }
        BigDecimal currentBalance = totalCredits.subtract(totalDebits);
        List<LedgerEntryResponse> entryResponses = entries.stream()
                .map(ledgerEntryMapper::toResponse)
                .collect(Collectors.toList());

        return new UserLedgerSummaryResponse(
                userId,
                userAccountCode(userId),
                "INR",
                currentBalance,
                totalCredits,
                totalDebits,
                entryResponses.size(),
                entryResponses
        );
    }

    @Override
    @Transactional(readOnly = true)
    public LedgerEntryResponse getLedgerEntryByTransactionId(String transactionId) {
        return getLedgerEntryByTransactionId(transactionId, null, true);
    }

    @Override
    @Transactional(readOnly = true)
    public LedgerEntryResponse getLedgerEntryByTransactionId(String transactionId, Long authUserId, boolean isAdmin) {
        List<LedgerEntry> entries = ledgerEntryRepository.findAllByTransactionIdOrderByIdAsc(transactionId);
        if (entries.isEmpty()) {
            throw new ResourceNotFoundException("Ledger entry not found for transaction: " + transactionId);
        }

        LedgerEntry primary = entries.stream()
                .filter(e -> e.getAccountCode() == null || e.getAccountCode().startsWith("USER_"))
                .findFirst()
                .orElse(entries.get(0));

        if (authUserId != null && !isAdmin && !authUserId.equals(primary.getUserId())) {
            throw new UnauthorizedAccessException("Access denied: You cannot view ledger entries for another user.");
        }

        return ledgerEntryMapper.toResponse(primary);
    }

    @Override
    @Transactional(readOnly = true)
    public LedgerEntryResponse getLedgerEntryByEntryId(String entryId, Long authUserId, boolean isAdmin) {
        LedgerEntry entry = ledgerEntryRepository.findByEntryId(entryId)
                .orElseThrow(() -> new ResourceNotFoundException("Ledger entry not found for entryId: " + entryId));

        if (authUserId != null && !isAdmin && !authUserId.equals(entry.getUserId())) {
            throw new UnauthorizedAccessException("Access denied: You cannot view ledger entries for another user.");
        }

        return ledgerEntryMapper.toResponse(entry);
    }

    @Override
    @Transactional(readOnly = true)
    public JournalEntryResponse getJournalByTransactionId(String transactionId, Long authUserId, boolean isAdmin) {
        JournalEntry journal = journalEntryRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Double-entry journal not found for transaction: " + transactionId));

        if (authUserId != null && !isAdmin && !authUserId.equals(journal.getUserId())) {
            throw new UnauthorizedAccessException("Access denied: You cannot view journals for another user.");
        }

        return buildJournalResponse(journal);
    }

    @Override
    @Transactional(readOnly = true)
    public JournalEntryResponse getJournalByNumber(String journalNumber, Long authUserId, boolean isAdmin) {
        JournalEntry journal = journalEntryRepository.findByJournalNumber(journalNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Double-entry journal not found: " + journalNumber));

        if (authUserId != null && !isAdmin && !authUserId.equals(journal.getUserId())) {
            throw new UnauthorizedAccessException("Access denied: You cannot view journals for another user.");
        }

        return buildJournalResponse(journal);
    }

    @Override
    @Transactional(readOnly = true)
    public List<JournalEntryResponse> getAllJournals() {
        return journalEntryRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::buildJournalResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<LedgerEntryResponse> getAllLedgerEntries() {
        return ledgerEntryRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(ledgerEntryMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<LedgerAccountResponse> getAllAccounts() {
        return ledgerAccountRepository.findAllByOrderByAccountCodeAsc().stream()
                .map(ledgerEntryMapper::toAccountResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<LedgerEntryResponse> getAccountStatement(String accountCode) {
        if (!ledgerAccountRepository.existsByAccountCode(accountCode)) {
            throw new ResourceNotFoundException("Ledger account not found: " + accountCode);
        }
        return ledgerEntryRepository.findByAccountCodeOrderByCreatedAtDesc(accountCode).stream()
                .map(ledgerEntryMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public TrialBalanceResponse getTrialBalance() {
        List<LedgerAccount> accounts = ledgerAccountRepository.findAllByOrderByAccountCodeAsc();
        List<TrialBalanceAccountItem> items = new ArrayList<>();
        BigDecimal grandTotalDebits = BigDecimal.ZERO;
        BigDecimal grandTotalCredits = BigDecimal.ZERO;

        for (LedgerAccount account : accounts) {
            BigDecimal debits = ledgerEntryRepository.sumByAccountCodeAndEntryType(account.getAccountCode(), LedgerEntryType.DEBIT);
            BigDecimal credits = ledgerEntryRepository.sumByAccountCodeAndEntryType(account.getAccountCode(), LedgerEntryType.CREDIT);
            if (debits == null) debits = BigDecimal.ZERO;
            if (credits == null) credits = BigDecimal.ZERO;

            grandTotalDebits = grandTotalDebits.add(debits);
            grandTotalCredits = grandTotalCredits.add(credits);

            BigDecimal netBalance = account.getNormalBalance() == NormalBalance.DEBIT
                    ? debits.subtract(credits)
                    : credits.subtract(debits);

            items.add(new TrialBalanceAccountItem(
                    account.getAccountCode(),
                    account.getAccountName(),
                    account.getAccountType().name(),
                    account.getNormalBalance().name(),
                    debits,
                    credits,
                    netBalance
            ));
        }

        boolean balanced = grandTotalDebits.compareTo(grandTotalCredits) == 0;
        return new TrialBalanceResponse(
                LocalDateTime.now(),
                "INR",
                grandTotalDebits,
                grandTotalCredits,
                balanced,
                items.size(),
                items
        );
    }

    private JournalEntryResponse buildJournalResponse(JournalEntry journal) {
        List<LedgerEntry> entries = ledgerEntryRepository.findByJournalIdOrderByIdAsc(journal.getId());
        return toJournalResponse(journal, entries);
    }

    private JournalEntryResponse toJournalResponse(JournalEntry journal, List<LedgerEntry> entries) {
        List<LedgerEntryResponse> entryResponses = entries.stream()
                .map(ledgerEntryMapper::toResponse)
                .collect(Collectors.toList());
        return new JournalEntryResponse(
                journal.getId(),
                journal.getJournalNumber(),
                journal.getTransactionId(),
                journal.getReferenceType() != null ? journal.getReferenceType().name() : null,
                journal.getPaymentId(),
                journal.getSubscriptionId(),
                journal.getUserId(),
                journal.getTotalDebit(),
                journal.getTotalCredit(),
                journal.isBalanced(),
                journal.getCurrency(),
                journal.getStatus() != null ? journal.getStatus().name() : null,
                journal.getDescription(),
                journal.getCreatedAt(),
                entryResponses
        );
    }

    private String generateEntryId() {
        return "LED-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private String generateJournalNumber() {
        return "JRN-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
