package com.incomeprotection.billing_ledger_service.repository;

import com.incomeprotection.billing_ledger_service.entity.JournalEntry;
import com.incomeprotection.billing_ledger_service.entity.LedgerReferenceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JournalEntryRepository extends JpaRepository<JournalEntry, Long> {

    Optional<JournalEntry> findByJournalNumber(String journalNumber);

    Optional<JournalEntry> findByTransactionId(String transactionId);

    boolean existsByTransactionId(String transactionId);

    List<JournalEntry> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<JournalEntry> findByReferenceTypeOrderByCreatedAtDesc(LedgerReferenceType referenceType);

    List<JournalEntry> findAllByOrderByCreatedAtDesc();
}
