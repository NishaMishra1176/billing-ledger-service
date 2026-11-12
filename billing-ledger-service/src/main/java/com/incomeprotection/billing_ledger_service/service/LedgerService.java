package com.incomeprotection.billing_ledger_service.service;

import com.incomeprotection.billing_ledger_service.dto.response.LedgerEntryResponse;
import com.incomeprotection.billing_ledger_service.entity.LedgerEntry;
import com.incomeprotection.billing_ledger_service.entity.Payment;

import java.util.List;

public interface LedgerService {

    LedgerEntry recordPaymentLedgerEntry(Payment payment);

    List<LedgerEntryResponse> getLedgerEntriesByUserId(Long userId);

    List<LedgerEntryResponse> getLedgerEntriesByUserId(Long userId, Long authUserId, boolean isAdmin);

    LedgerEntryResponse getLedgerEntryByTransactionId(String transactionId);

    LedgerEntryResponse getLedgerEntryByTransactionId(String transactionId, Long authUserId, boolean isAdmin);

    LedgerEntryResponse getLedgerEntryByEntryId(String entryId, Long authUserId, boolean isAdmin);

    List<LedgerEntryResponse> getAllLedgerEntries();
}
