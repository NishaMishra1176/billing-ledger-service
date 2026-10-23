package com.incomeprotection.billing_ledger_service.service.impl;

import com.incomeprotection.billing_ledger_service.dto.response.LedgerEntryResponse;
import com.incomeprotection.billing_ledger_service.entity.*;
import com.incomeprotection.billing_ledger_service.exception.DuplicateTransactionException;
import com.incomeprotection.billing_ledger_service.exception.ResourceNotFoundException;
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
                : "Premium payment recorded for transaction " + payment.getTransactionId();

        LedgerEntry entry = new LedgerEntry(
                entryId,
                payment.getTransactionId(),
                payment.getId(),
                payment.getUserId(),
                LedgerEntryType.CREDIT,
                payment.getAmount(),
                payment.getCurrency(),
                balanceAfter,
                LedgerStatus.POSTED,
                description
        );

        LedgerEntry savedEntry = ledgerEntryRepository.save(entry);
        log.info("Recorded ledger entry {} for user {} transaction {} amount {} {}",
                savedEntry.getEntryId(), payment.getUserId(), payment.getTransactionId(),
                payment.getAmount(), payment.getCurrency());

        return savedEntry;
    }

    @Override
    @Transactional(readOnly = true)
    public List<LedgerEntryResponse> getLedgerEntriesByUserId(Long userId) {
        return ledgerEntryRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(ledgerEntryMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public LedgerEntryResponse getLedgerEntryByTransactionId(String transactionId) {
        LedgerEntry entry = ledgerEntryRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Ledger entry", "transactionId", transactionId));
        return ledgerEntryMapper.toResponse(entry);
    }
}
