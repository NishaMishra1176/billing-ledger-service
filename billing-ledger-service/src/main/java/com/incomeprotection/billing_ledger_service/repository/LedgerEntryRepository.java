package com.incomeprotection.billing_ledger_service.repository;

import com.incomeprotection.billing_ledger_service.entity.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {

    Optional<LedgerEntry> findByTransactionId(String transactionId);

    Optional<LedgerEntry> findByEntryId(String entryId);

    Optional<LedgerEntry> findByPaymentId(Long paymentId);

    List<LedgerEntry> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<LedgerEntry> findBySubscriptionIdOrderByCreatedAtDesc(Long subscriptionId);

    List<LedgerEntry> findAllByOrderByCreatedAtDesc();

    boolean existsByTransactionId(String transactionId);

    boolean existsByPaymentId(Long paymentId);

    @Query("SELECT COALESCE(SUM(CASE WHEN l.entryType = com.incomeprotection.billing_ledger_service.entity.LedgerEntryType.CREDIT THEN l.amount ELSE -l.amount END), 0) " +
           "FROM LedgerEntry l WHERE l.userId = :userId AND l.status = com.incomeprotection.billing_ledger_service.entity.LedgerStatus.POSTED")
    BigDecimal calculateUserBalance(@Param("userId") Long userId);
}
