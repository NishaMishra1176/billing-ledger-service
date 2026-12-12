package com.incomeprotection.billing_ledger_service.repository;

import com.incomeprotection.billing_ledger_service.entity.LedgerEntry;
import com.incomeprotection.billing_ledger_service.entity.LedgerEntryType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {

    List<LedgerEntry> findAllByTransactionIdOrderByIdAsc(String transactionId);

    List<LedgerEntry> findByJournalNumberOrderByIdAsc(String journalNumber);

    List<LedgerEntry> findByJournalIdOrderByIdAsc(Long journalId);

    Optional<LedgerEntry> findFirstByTransactionIdAndAccountCodeOrderByIdDesc(String transactionId, String accountCode);

    Optional<LedgerEntry> findFirstByTransactionIdOrderByIdDesc(String transactionId);

    Optional<LedgerEntry> findByEntryId(String entryId);

    List<LedgerEntry> findByPaymentIdOrderByIdAsc(Long paymentId);

    List<LedgerEntry> findByAccountCodeOrderByCreatedAtDesc(String accountCode);

    @Query("SELECT l FROM LedgerEntry l WHERE l.userId = :userId " +
           "AND (l.accountCode IS NULL OR l.accountCode = CONCAT('USER_', CAST(:userId AS string))) " +
           "ORDER BY l.createdAt DESC, l.id DESC")
    List<LedgerEntry> findUserAccountEntriesByUserId(@Param("userId") Long userId);

    List<LedgerEntry> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<LedgerEntry> findBySubscriptionIdOrderByCreatedAtDesc(Long subscriptionId);

    List<LedgerEntry> findAllByOrderByCreatedAtDesc();

    boolean existsByTransactionId(String transactionId);

    boolean existsByPaymentId(Long paymentId);

    @Query("SELECT COALESCE(SUM(CASE WHEN l.entryType = com.incomeprotection.billing_ledger_service.entity.LedgerEntryType.CREDIT THEN l.amount ELSE -l.amount END), 0) " +
           "FROM LedgerEntry l WHERE l.userId = :userId " +
           "AND l.status = com.incomeprotection.billing_ledger_service.entity.LedgerStatus.POSTED " +
           "AND (l.accountCode IS NULL OR l.accountCode = CONCAT('USER_', CAST(:userId AS string)))")
    BigDecimal calculateUserBalance(@Param("userId") Long userId);

    @Query("SELECT COALESCE(SUM(l.amount), 0) FROM LedgerEntry l WHERE l.accountCode = :accountCode AND l.entryType = :entryType")
    BigDecimal sumByAccountCodeAndEntryType(@Param("accountCode") String accountCode, @Param("entryType") LedgerEntryType entryType);

    @Query("SELECT COALESCE(SUM(l.amount), 0) FROM LedgerEntry l WHERE l.entryType = :entryType")
    BigDecimal sumTotalByEntryType(@Param("entryType") LedgerEntryType entryType);
}
