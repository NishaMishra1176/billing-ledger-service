package com.incomeprotection.billing_ledger_service.service;

import com.incomeprotection.billing_ledger_service.dto.request.CreateJournalRequest;
import com.incomeprotection.billing_ledger_service.dto.response.*;
import com.incomeprotection.billing_ledger_service.entity.LedgerEntry;
import com.incomeprotection.billing_ledger_service.entity.Payment;

import java.util.List;

public interface LedgerService {

    void ensureDefaultAccounts();

    LedgerEntry recordPaymentLedgerEntry(Payment payment);

    JournalEntryResponse recordRefundLedgerEntry(Payment payment, String reason);

    JournalEntryResponse postJournal(CreateJournalRequest request);

    List<LedgerEntryResponse> getLedgerEntriesByUserId(Long userId);

    List<LedgerEntryResponse> getLedgerEntriesByUserId(Long userId, Long authUserId, boolean isAdmin);

    UserLedgerSummaryResponse getUserLedgerSummary(Long userId, Long authUserId, boolean isAdmin);

    LedgerEntryResponse getLedgerEntryByTransactionId(String transactionId);

    LedgerEntryResponse getLedgerEntryByTransactionId(String transactionId, Long authUserId, boolean isAdmin);

    LedgerEntryResponse getLedgerEntryByEntryId(String entryId, Long authUserId, boolean isAdmin);

    JournalEntryResponse getJournalByTransactionId(String transactionId, Long authUserId, boolean isAdmin);

    JournalEntryResponse getJournalByNumber(String journalNumber, Long authUserId, boolean isAdmin);

    List<JournalEntryResponse> getAllJournals();

    List<LedgerEntryResponse> getAllLedgerEntries();

    List<LedgerAccountResponse> getAllAccounts();

    List<LedgerEntryResponse> getAccountStatement(String accountCode);

    TrialBalanceResponse getTrialBalance();
}
