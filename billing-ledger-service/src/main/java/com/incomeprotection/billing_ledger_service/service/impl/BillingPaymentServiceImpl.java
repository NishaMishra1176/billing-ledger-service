package com.incomeprotection.billing_ledger_service.service.impl;

import com.incomeprotection.billing_ledger_service.dto.request.PaymentRequest;
import com.incomeprotection.billing_ledger_service.dto.request.PaymentStatusUpdateRequest;
import com.incomeprotection.billing_ledger_service.dto.response.PaymentResponse;
import com.incomeprotection.billing_ledger_service.entity.LedgerEntry;
import com.incomeprotection.billing_ledger_service.entity.Payment;
import com.incomeprotection.billing_ledger_service.entity.PaymentStatus;
import com.incomeprotection.billing_ledger_service.exception.BadRequestException;
import com.incomeprotection.billing_ledger_service.exception.ResourceNotFoundException;
import com.incomeprotection.billing_ledger_service.mapper.PaymentMapper;
import com.incomeprotection.billing_ledger_service.repository.LedgerEntryRepository;
import com.incomeprotection.billing_ledger_service.repository.PaymentRepository;
import com.incomeprotection.billing_ledger_service.repository.PremiumPlanRepository;
import com.incomeprotection.billing_ledger_service.service.BillingPaymentService;
import com.incomeprotection.billing_ledger_service.service.LedgerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BillingPaymentServiceImpl implements BillingPaymentService {

    private static final Logger log = LoggerFactory.getLogger(BillingPaymentServiceImpl.class);

    private final PaymentRepository paymentRepository;
    private final PremiumPlanRepository premiumPlanRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final LedgerService ledgerService;
    private final PaymentMapper paymentMapper;

    public BillingPaymentServiceImpl(PaymentRepository paymentRepository,
                                     PremiumPlanRepository premiumPlanRepository,
                                     LedgerEntryRepository ledgerEntryRepository,
                                     LedgerService ledgerService,
                                     PaymentMapper paymentMapper) {
        this.paymentRepository = paymentRepository;
        this.premiumPlanRepository = premiumPlanRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.ledgerService = ledgerService;
        this.paymentMapper = paymentMapper;
    }

    @Override
    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        // Payment Safety Check: Reject sensitive credentials
        if (request.getCardNumber() != null || request.getCvv() != null || request.getPin() != null) {
            throw new BadRequestException(
                    "Security Violation: Sensitive payment credentials (card numbers, CVVs, PINs) must never be collected or submitted."
            );
        }

        // Idempotency check
        if (request.getIdempotencyKey() != null && !request.getIdempotencyKey().trim().isEmpty()) {
            Optional<Payment> existing = paymentRepository.findByIdempotencyKey(request.getIdempotencyKey().trim());
            if (existing.isPresent()) {
                Payment existingPayment = existing.get();
                log.info("Idempotent request detected. Returning existing payment with transactionId: {}", existingPayment.getTransactionId());
                String ledgerEntryId = findLedgerEntryId(existingPayment.getTransactionId());
                return paymentMapper.toResponse(existingPayment, ledgerEntryId);
            }
        }

        // Verify plan exists if planId is provided
        if (request.getPlanId() != null) {
            if (!premiumPlanRepository.existsById(request.getPlanId())) {
                throw new ResourceNotFoundException("Premium plan", "id", request.getPlanId());
            }
        }

        // Parse desired payment status
        PaymentStatus initialStatus = PaymentStatus.SUCCESS;
        if (request.getStatus() != null && !request.getStatus().trim().isEmpty()) {
            try {
                initialStatus = PaymentStatus.valueOf(request.getStatus().trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Invalid payment status '" + request.getStatus() + "'. Allowed values: PENDING, SUCCESS, FAILED");
            }
        }

        // Generate unique transaction ID
        String transactionId = "TXN-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Payment payment = paymentMapper.toEntity(request, transactionId, initialStatus);

        if (initialStatus == PaymentStatus.FAILED) {
            String reason = (request.getFailureReason() != null && !request.getFailureReason().trim().isEmpty())
                    ? request.getFailureReason()
                    : "Simulated payment declined by user payment method (demo test)";
            payment.setFailureReason(reason);
        }

        Payment savedPayment = paymentRepository.save(payment);
        String ledgerEntryId = null;

        // Transactional ledger recording only when payment is explicitly SUCCESS
        if (initialStatus == PaymentStatus.SUCCESS) {
            LedgerEntry ledgerEntry = ledgerService.recordPaymentLedgerEntry(savedPayment);
            savedPayment.setLedgerRecorded(true);
            savedPayment = paymentRepository.save(savedPayment);
            ledgerEntryId = ledgerEntry.getEntryId();
        }

        log.info("Processed payment with ID {} and transactionId {}, status: {}",
                savedPayment.getId(), savedPayment.getTransactionId(), savedPayment.getStatus());

        return paymentMapper.toResponse(savedPayment, ledgerEntryId);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "id", paymentId));
        String ledgerEntryId = findLedgerEntryId(payment.getTransactionId());
        return paymentMapper.toResponse(payment, ledgerEntryId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsByUserId(Long userId) {
        return paymentRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(p -> {
                    String ledgerEntryId = findLedgerEntryId(p.getTransactionId());
                    return paymentMapper.toResponse(p, ledgerEntryId);
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public PaymentResponse updatePaymentStatus(Long paymentId, PaymentStatusUpdateRequest request) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "id", paymentId));

        PaymentStatus newStatus;
        try {
            newStatus = PaymentStatus.valueOf(request.getStatus().trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid status '" + request.getStatus() + "'. Allowed values: SUCCESS, FAILED");
        }

        // Idempotent: If already in that status, return directly
        if (payment.getStatus() == newStatus) {
            String ledgerEntryId = findLedgerEntryId(payment.getTransactionId());
            return paymentMapper.toResponse(payment, ledgerEntryId);
        }

        // If payment was already successful, prevent changing to FAILED (financial consistency)
        if (payment.getStatus() == PaymentStatus.SUCCESS && newStatus == PaymentStatus.FAILED) {
            throw new BadRequestException("Cannot fail a payment that has already succeeded and been posted to the ledger.");
        }

        payment.setStatus(newStatus);
        String ledgerEntryId = null;

        if (newStatus == PaymentStatus.SUCCESS) {
            payment.setFailureReason(null);
            LedgerEntry entry = ledgerService.recordPaymentLedgerEntry(payment);
            payment.setLedgerRecorded(true);
            ledgerEntryId = entry.getEntryId();
        } else if (newStatus == PaymentStatus.FAILED) {
            String reason = (request.getFailureReason() != null && !request.getFailureReason().trim().isEmpty())
                    ? request.getFailureReason()
                    : "Payment failed during processing";
            payment.setFailureReason(reason);
        }

        Payment updatedPayment = paymentRepository.save(payment);
        log.info("Updated payment {} status to {}", paymentId, newStatus);
        return paymentMapper.toResponse(updatedPayment, ledgerEntryId);
    }

    private String findLedgerEntryId(String transactionId) {
        return ledgerEntryRepository.findByTransactionId(transactionId)
                .map(LedgerEntry::getEntryId)
                .orElse(null);
    }
}
