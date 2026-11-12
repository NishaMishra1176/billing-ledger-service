package com.incomeprotection.billing_ledger_service.repository;

import com.incomeprotection.billing_ledger_service.entity.Subscription;
import com.incomeprotection.billing_ledger_service.entity.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    Optional<Subscription> findBySubscriptionNumber(String subscriptionNumber);

    List<Subscription> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Subscription> findByUserIdAndStatusOrderByCreatedAtDesc(Long userId, SubscriptionStatus status);

    @Query("SELECT s FROM Subscription s WHERE s.userId = :userId AND s.status = 'ACTIVE' AND (s.endDate IS NULL OR s.endDate >= :today) ORDER BY s.nextBillingDate ASC")
    List<Subscription> findActiveSubscriptions(@Param("userId") Long userId, @Param("today") LocalDate today);

    @Query("SELECT s FROM Subscription s WHERE s.userId = :userId AND (s.status = 'EXPIRED' OR (s.endDate IS NOT NULL AND s.endDate < :today)) ORDER BY s.endDate DESC")
    List<Subscription> findExpiredSubscriptions(@Param("userId") Long userId, @Param("today") LocalDate today);

    @Query("SELECT s FROM Subscription s WHERE s.status = 'ACTIVE' AND (s.endDate IS NULL OR s.endDate >= :today) ORDER BY s.createdAt DESC")
    List<Subscription> findAllActiveSubscriptions(@Param("today") LocalDate today);

    @Query("SELECT s FROM Subscription s WHERE s.status = 'EXPIRED' OR (s.endDate IS NOT NULL AND s.endDate < :today) ORDER BY s.createdAt DESC")
    List<Subscription> findAllExpiredSubscriptions(@Param("today") LocalDate today);
}
