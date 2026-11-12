package com.incomeprotection.billing_ledger_service.repository;

import com.incomeprotection.billing_ledger_service.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByTransactionId(String transactionId);

    Optional<Payment> findByRazorpayOrderId(String razorpayOrderId);

    List<Payment> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Payment> findBySubscriptionIdOrderByCreatedAtDesc(Long subscriptionId);

    Optional<Payment> findByIdempotencyKey(String idempotencyKey);

    boolean existsByTransactionId(String transactionId);

    boolean existsByRazorpayOrderId(String razorpayOrderId);

    boolean existsByIdempotencyKey(String idempotencyKey);
}
