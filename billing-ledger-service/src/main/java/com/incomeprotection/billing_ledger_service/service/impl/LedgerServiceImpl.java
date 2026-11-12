package com.incomeprotection.billing_ledger_service.service.impl;

import com.incomeprotection.billing_ledger_service.dto.response.LedgerEntryResponse;
import com.incomeprotection.billing_ledger_service.entity.*;
import com.incomeprotection.billing_ledger_service.exception.ResourceNotFoundException;
import com.incomeprotection.billing_ledger_service.exception.UnauthorizedAccessException;
import com.incomeprotection.billing_ledger_service.mapper.LedgerEntryMapper;
import com.incomeprotection.billing_ledger_service.repository.LedgerEntryRepository;
import com.incomeprotection.billing_ledger_service.service.LedgerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class LedgerServiceImpl implements LedgerService {

    private static final Logger log = LoggerFactory.getLogger(LedgerServiceImpl.class);

    private final LedgerEntryRepository ledgerEntryRepository;
    private final LedgerEntryMapper ledgerEntryMapper;

    public LedgerServiceImpl(LedgerEntryRepository ledgerEntryRepository,
                             LedgerEntryMapper ledgerEntryMapper) {
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.ledgerEntryMapper = ledgerEntryMapper;
    }

    @Override
    @Transactional
    public LedgerEntry recordPaymentLedgerEntry(Payment payment) {
        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null when recording ledger entry");
        }

        // Prevent duplicate ledger entry for the same payment transaction
        Optional<LedgerEntry> existing = ledgerEntryRepository.findByTransactionId(payment.getTransactionId());
        if (existing.isPresent()) {
            log.warn("Ledger entry already exists for transactionId: {}", payment.getTransactionId());
            return existing.get();
        }

        // Calculate running ledger balance for this user
        BigDecimal previousBalance = ledgerEntryRepository.calculateUserBalance(payment.getUserId());
        if (previousBalance == null) {
            previousBalance = BigDecimal.ZERO;
        }

        BigDecimal balanceAfter = previousBalance.add(payment.getAmount());

        // Generate unique ledger entry ID
        String entryId = "LED-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        String description = (payment.getDescription() != null && !payment.getDescription().trim().isEmpty())
                ? payment.getDescription()
                : "Premium payment recorded via " + payment.getPaymentMethod();

        LedgerEntry entry = new LedgerEntry(
                entryId,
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

        List<LedgerEntry> entries = ledgerEntryRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return entries.stream()
                .map(ledgerEntryMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public LedgerEntryResponse getLedgerEntryByTransactionId(String transactionId) {
        return getLedgerEntryByTransactionId(transactionId, null, true);
    }

    @Override
    @Transactional(readOnly = true)
    public LedgerEntryResponse getLedgerEntryByTransactionId(String transactionId, Long authUserId, boolean isAdmin) {
        LedgerEntry entry = ledgerEntryRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Ledger entry not found for transaction: " + transactionId));

        if (authUserId != null && !isAdmin && !authUserId.equals(entry.getUserId())) {
            throw new UnauthorizedAccessException("Access denied: You cannot view ledger entries for another user.");
        }

        return ledgerEntryMapper.toResponse(entry);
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
    public List<LedgerEntryResponse> getAllLedgerEntries() {
        return ledgerEntryRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(ledgerEntryMapper::toResponse)
                .collect(Collectors.toList());
    }
}
