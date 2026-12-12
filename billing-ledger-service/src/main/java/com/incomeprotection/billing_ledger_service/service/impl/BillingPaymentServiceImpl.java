package com.incomeprotection.billing_ledger_service.service.impl;

import com.incomeprotection.billing_ledger_service.client.NotificationServiceClient;
import com.incomeprotection.billing_ledger_service.dto.request.CreateOrderRequest;
import com.incomeprotection.billing_ledger_service.dto.request.PaymentRequest;
import com.incomeprotection.billing_ledger_service.dto.request.PaymentStatusUpdateRequest;
import com.incomeprotection.billing_ledger_service.dto.request.VerifyPaymentRequest;
import com.incomeprotection.billing_ledger_service.dto.response.CreateOrderResponse;
import com.incomeprotection.billing_ledger_service.dto.response.PaymentResponse;
import com.incomeprotection.billing_ledger_service.entity.LedgerEntry;
import com.incomeprotection.billing_ledger_service.entity.Payment;
import com.incomeprotection.billing_ledger_service.entity.PaymentStatus;
import com.incomeprotection.billing_ledger_service.entity.Subscription;
import com.incomeprotection.billing_ledger_service.entity.SubscriptionStatus;
import com.incomeprotection.billing_ledger_service.exception.BadRequestException;
import com.incomeprotection.billing_ledger_service.exception.InvalidSignatureException;
import com.incomeprotection.billing_ledger_service.exception.ResourceNotFoundException;
import com.incomeprotection.billing_ledger_service.exception.UnauthorizedAccessException;
import com.incomeprotection.billing_ledger_service.mapper.PaymentMapper;
import com.incomeprotection.billing_ledger_service.repository.LedgerEntryRepository;
import com.incomeprotection.billing_ledger_service.repository.PaymentRepository;
import com.incomeprotection.billing_ledger_service.repository.PremiumPlanRepository;
import com.incomeprotection.billing_ledger_service.repository.SubscriptionRepository;
import com.incomeprotection.billing_ledger_service.service.BillingPaymentService;
import com.incomeprotection.billing_ledger_service.service.LedgerService;
import com.incomeprotection.billing_ledger_service.service.RazorpayService;
import com.razorpay.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class BillingPaymentServiceImpl implements BillingPaymentService {

    private static final Logger log = LoggerFactory.getLogger(BillingPaymentServiceImpl.class);

    private final PaymentRepository paymentRepository;
    private final PremiumPlanRepository premiumPlanRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final LedgerService ledgerService;
    private final RazorpayService razorpayService;
    private final NotificationServiceClient notificationServiceClient;
    private final PaymentMapper paymentMapper;

    @Autowired
    public BillingPaymentServiceImpl(PaymentRepository paymentRepository,
                                     PremiumPlanRepository premiumPlanRepository,
                                     SubscriptionRepository subscriptionRepository,
                                     LedgerEntryRepository ledgerEntryRepository,
                                     LedgerService ledgerService,
                                     @Autowired(required = false) RazorpayService razorpayService,
                                     @Autowired(required = false) NotificationServiceClient notificationServiceClient,
                                     PaymentMapper paymentMapper) {
        this.paymentRepository = paymentRepository;
        this.premiumPlanRepository = premiumPlanRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.ledgerService = ledgerService;
        this.razorpayService = razorpayService;
        this.notificationServiceClient = notificationServiceClient;
        this.paymentMapper = paymentMapper;
    }

    public BillingPaymentServiceImpl(PaymentRepository paymentRepository,
                                     PremiumPlanRepository premiumPlanRepository,
                                     LedgerEntryRepository ledgerEntryRepository,
                                     LedgerService ledgerService,
                                     PaymentMapper paymentMapper) {
        this(paymentRepository, premiumPlanRepository, null, ledgerEntryRepository, ledgerService, null, null, paymentMapper);
    }

    @Override
    public CreateOrderResponse createRazorpayOrder(CreateOrderRequest request, Long authUserId, boolean isAdmin) {
        if (request == null) {
            throw new BadRequestException("Create order request cannot be null");
        }

        if (authUserId != null && !isAdmin && !authUserId.equals(request.getUserId())) {
            throw new UnauthorizedAccessException("You are not authorized to create a payment order for another user.");
        }

        BigDecimal amount = request.getAmount();
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Payment amount must be greater than zero.");
        }

        // Check idempotency
        if (request.getIdempotencyKey() != null && !request.getIdempotencyKey().isBlank()) {
            Optional<Payment> existing = paymentRepository.findByIdempotencyKey(request.getIdempotencyKey());
            if (existing.isPresent()) {
                Payment p = existing.get();
                long paise = p.getAmount().multiply(BigDecimal.valueOf(100)).longValue();
                return new CreateOrderResponse(
                        p.getRazorpayOrderId(),
                        p.getAmount(),
                        paise,
                        p.getCurrency(),
                        razorpayService.getKeyId(),
                        p.getId(),
                        p.getTransactionId(),
                        p.getSubscriptionId()
                );
            }
        }

        String transactionId = "TXN-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String receipt = "rcpt_" + UUID.randomUUID().toString().replace("-", "").substring(0, 14);

        Map<String, String> notes = new HashMap<>();
        notes.put("userId", String.valueOf(request.getUserId()));
        notes.put("transactionId", transactionId);
        if (request.getSubscriptionId() != null) {
            notes.put("subscriptionId", String.valueOf(request.getSubscriptionId()));
        }
        if (request.getPolicyId() != null) {
            notes.put("policyId", String.valueOf(request.getPolicyId()));
        }

        Order razorpayOrder = razorpayService.createOrder(amount, request.getCurrency(), receipt, notes);
        String orderId = razorpayOrder.get("id");
        long amountInPaise = amount.multiply(BigDecimal.valueOf(100)).longValue();

        Payment payment = new Payment();
        payment.setTransactionId(transactionId);
        payment.setUserId(request.getUserId());
        payment.setSubscriptionId(request.getSubscriptionId());
        payment.setPolicyId(request.getPolicyId());
        payment.setAmount(amount);
        payment.setCurrency(request.getCurrency() != null ? request.getCurrency() : "INR");
        payment.setPaymentMethod("RAZORPAY");
        payment.setStatus(PaymentStatus.CREATED);
        payment.setRazorpayOrderId(orderId);
        payment.setIdempotencyKey(request.getIdempotencyKey());
        payment.setDescription(request.getDescription() != null ? request.getDescription() : "Premium payment via Razorpay");
        payment.setLedgerRecorded(false);

        Payment saved = paymentRepository.save(payment);
        log.info("Created Razorpay order {} for user {}, payment ID: {}", orderId, request.getUserId(), saved.getId());

        return new CreateOrderResponse(
                orderId,
                amount,
                amountInPaise,
                payment.getCurrency(),
                razorpayService.getKeyId(),
                saved.getId(),
                saved.getTransactionId(),
                saved.getSubscriptionId()
        );
    }

    @Override
    public PaymentResponse verifyRazorpayPayment(VerifyPaymentRequest request) {
        if (request == null) {
            throw new BadRequestException("Verification request cannot be null");
        }

        Payment payment = paymentRepository.findByRazorpayOrderId(request.getRazorpayOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment record not found for Razorpay Order ID: " + request.getRazorpayOrderId()));

        // Prevent duplicate payment processing: If already SUCCESS, return existing record
        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            log.info("Payment with orderId {} already verified and successful. Returning existing record.", request.getRazorpayOrderId());
            String ledgerEntryId = ledgerEntryRepository.findFirstByTransactionIdOrderByIdDesc(payment.getTransactionId())
                    .map(LedgerEntry::getEntryId).orElse(null);
            return paymentMapper.toResponse(payment, ledgerEntryId);
        }

        // Verify cryptographic signature
        boolean isValid = razorpayService.verifySignature(
                request.getRazorpayOrderId(),
                request.getRazorpayPaymentId(),
                request.getRazorpaySignature()
        );

        if (!isValid) {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason("Cryptographic signature mismatch");
            paymentRepository.save(payment);
            throw new InvalidSignatureException("Razorpay signature verification failed. The payment could not be authenticated.");
        }

        // Update payment to SUCCESS
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setRazorpayPaymentId(request.getRazorpayPaymentId());
        payment.setRazorpaySignature(request.getRazorpaySignature());

        // Transactionally record ledger entry
        LedgerEntry ledgerEntry = ledgerService.recordPaymentLedgerEntry(payment);
        payment.setLedgerRecorded(true);
        Payment savedPayment = paymentRepository.save(payment);

        // If tied to a subscription, activate it and advance next billing date
        String subNumber = null;
        if (payment.getSubscriptionId() != null) {
            Optional<Subscription> subOpt = subscriptionRepository.findById(payment.getSubscriptionId());
            if (subOpt.isPresent()) {
                Subscription sub = subOpt.get();
                sub.setStatus(SubscriptionStatus.ACTIVE);
                if (sub.getNextBillingDate() != null) {
                    sub.setNextBillingDate(sub.getNextBillingDate().plusMonths(1));
                }
                subscriptionRepository.save(sub);
                subNumber = sub.getSubscriptionNumber();
                log.info("Subscription {} status updated to ACTIVE after successful payment", sub.getSubscriptionNumber());
            }
        }

        // Dispatch asynchronous notification to user
        if (notificationServiceClient != null) {
            notificationServiceClient.sendPaymentSuccessNotification(
                    savedPayment.getUserId(),
                    null,
                    savedPayment.getTransactionId(),
                    savedPayment.getAmount(),
                    subNumber
            );
        }

        log.info("Payment verified successfully: ID={}, orderId={}, txnId={}",
                savedPayment.getId(), savedPayment.getRazorpayOrderId(), savedPayment.getTransactionId());

        return paymentMapper.toResponse(savedPayment, ledgerEntry.getEntryId());
    }

    @Override
    public PaymentResponse recordPaymentFailure(String orderId, String reason) {
        Payment payment = paymentRepository.findByRazorpayOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment record not found for Razorpay Order ID: " + orderId));

        payment.setStatus(PaymentStatus.FAILED);
        payment.setFailureReason(reason != null ? reason : "Payment cancelled or dismissed by user");
        Payment saved = paymentRepository.save(payment);

        // Update subscription if pending
        if (payment.getSubscriptionId() != null) {
            subscriptionRepository.findById(payment.getSubscriptionId()).ifPresent(sub -> {
                if (sub.getStatus() == SubscriptionStatus.PENDING) {
                    sub.setStatus(SubscriptionStatus.PAYMENT_FAILED);
                    subscriptionRepository.save(sub);
                }
            });
        }

        if (notificationServiceClient != null) {
            notificationServiceClient.sendPaymentFailedNotification(payment.getUserId(), null, orderId, reason);
        }

        return paymentMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByOrderId(String orderId, Long authUserId, boolean isAdmin) {
        Payment payment = paymentRepository.findByRazorpayOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment record not found for Order ID: " + orderId));

        validateOwnership(payment.getUserId(), authUserId, isAdmin);
        String ledgerEntryId = ledgerEntryRepository.findFirstByTransactionIdOrderByIdDesc(payment.getTransactionId())
                .map(LedgerEntry::getEntryId).orElse(null);
        return paymentMapper.toResponse(payment, ledgerEntryId);
    }

    @Override
    public String calculateSignature(String orderId, String paymentId) {
        return razorpayService.calculateSignature(orderId, paymentId);
    }

    @Override
    public PaymentResponse processPayment(PaymentRequest request) {
        // Payment Safety Check
        if (request.getCardNumber() != null || request.getCvv() != null || request.getPin() != null) {
            throw new BadRequestException("Security Violation: Sensitive payment credentials must never be collected or submitted.");
        }

        // Idempotency check
        if (request.getIdempotencyKey() != null && !request.getIdempotencyKey().trim().isEmpty()) {
            Optional<Payment> existing = paymentRepository.findByIdempotencyKey(request.getIdempotencyKey());
            if (existing.isPresent()) {
                Payment payment = existing.get();
                String ledgerEntryId = ledgerEntryRepository.findFirstByTransactionIdOrderByIdDesc(payment.getTransactionId())
                        .map(LedgerEntry::getEntryId).orElse(null);
                return paymentMapper.toResponse(payment, ledgerEntryId);
            }
        }

        if (request.getPlanId() != null && !premiumPlanRepository.existsById(request.getPlanId())) {
            throw new ResourceNotFoundException("Premium plan not found with id: " + request.getPlanId());
        }

        String transactionId = "TXN-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        PaymentStatus initialStatus = PaymentStatus.SUCCESS;
        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            try {
                initialStatus = PaymentStatus.valueOf(request.getStatus().trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                initialStatus = PaymentStatus.SUCCESS;
            }
        }

        Payment payment = paymentMapper.toEntity(request, transactionId, initialStatus);
        Payment savedPayment = paymentRepository.save(payment);

        String ledgerEntryId = null;
        if (initialStatus == PaymentStatus.SUCCESS) {
            LedgerEntry ledgerEntry = ledgerService.recordPaymentLedgerEntry(savedPayment);
            savedPayment.setLedgerRecorded(true);
            paymentRepository.save(savedPayment);
            ledgerEntryId = ledgerEntry.getEntryId();

            // Update subscription status and advance next billing date
            String subNumber = null;
            if (savedPayment.getSubscriptionId() != null) {
                Optional<Subscription> subOpt = subscriptionRepository.findById(savedPayment.getSubscriptionId());
                if (subOpt.isPresent()) {
                    Subscription sub = subOpt.get();
                    sub.setStatus(SubscriptionStatus.ACTIVE);
                    if (sub.getNextBillingDate() != null) {
                        sub.setNextBillingDate(sub.getNextBillingDate().plusMonths(1));
                    }
                    subscriptionRepository.save(sub);
                    subNumber = sub.getSubscriptionNumber();
                    log.info("Subscription {} status updated to ACTIVE & next billing date extended after payment", sub.getSubscriptionNumber());
                }
            } else if (savedPayment.getPolicyId() != null) {
                List<Subscription> subs = subscriptionRepository.findByUserIdOrderByCreatedAtDesc(savedPayment.getUserId());
                for (Subscription sub : subs) {
                    if (sub.getPolicyId().equals(savedPayment.getPolicyId()) && sub.getStatus() != SubscriptionStatus.CANCELLED) {
                        sub.setStatus(SubscriptionStatus.ACTIVE);
                        if (sub.getNextBillingDate() != null) {
                            sub.setNextBillingDate(sub.getNextBillingDate().plusMonths(1));
                        }
                        subscriptionRepository.save(sub);
                        subNumber = sub.getSubscriptionNumber();
                        log.info("Subscription {} status updated to ACTIVE & next billing date extended after payment", sub.getSubscriptionNumber());
                        break;
                    }
                }
            }

            if (notificationServiceClient != null) {
                notificationServiceClient.sendPaymentSuccessNotification(
                        savedPayment.getUserId(),
                        subNumber,
                        savedPayment.getTransactionId(),
                        savedPayment.getAmount(),
                        null
                );
            }
        }

        return paymentMapper.toResponse(savedPayment, ledgerEntryId);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(Long paymentId) {
        return getPaymentById(paymentId, null, true);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(Long paymentId, Long authUserId, boolean isAdmin) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: '" + paymentId + "'"));

        validateOwnership(payment.getUserId(), authUserId, isAdmin);
        String ledgerEntryId = ledgerEntryRepository.findFirstByTransactionIdOrderByIdDesc(payment.getTransactionId())
                .map(LedgerEntry::getEntryId).orElse(null);
        return paymentMapper.toResponse(payment, ledgerEntryId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsByUserId(Long userId) {
        return getPaymentsByUserId(userId, null, true);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsByUserId(Long userId, Long authUserId, boolean isAdmin) {
        validateOwnership(userId, authUserId, isAdmin);

        List<Payment> payments = paymentRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return payments.stream()
                .map(payment -> {
                    String ledgerEntryId = ledgerEntryRepository.findFirstByTransactionIdOrderByIdDesc(payment.getTransactionId())
                            .map(LedgerEntry::getEntryId).orElse(null);
                    return paymentMapper.toResponse(payment, ledgerEntryId);
                })
                .collect(Collectors.toList());
    }

    @Override
    public PaymentResponse updatePaymentStatus(Long paymentId, PaymentStatusUpdateRequest request) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: '" + paymentId + "'"));

        PaymentStatus newStatus;
        try {
            newStatus = PaymentStatus.valueOf(request.getStatus().trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid payment status: " + request.getStatus());
        }

        if (payment.getStatus() == PaymentStatus.SUCCESS && newStatus == PaymentStatus.FAILED) {
            throw new BadRequestException("Cannot change payment status from SUCCESS to FAILED for an already settled payment.");
        }
        if (newStatus == PaymentStatus.REFUNDED) {
            return refundPayment(paymentId, request.getFailureReason(), null, true);
        }
        payment.setStatus(newStatus);
        if (request.getFailureReason() != null) {
            payment.setFailureReason(request.getFailureReason());
        }

        String ledgerEntryId = null;
        if (newStatus == PaymentStatus.SUCCESS && !payment.isLedgerRecorded()) {
            LedgerEntry ledgerEntry = ledgerService.recordPaymentLedgerEntry(payment);
            payment.setLedgerRecorded(true);
            ledgerEntryId = ledgerEntry.getEntryId();
        } else if (payment.isLedgerRecorded()) {
            ledgerEntryId = ledgerEntryRepository.findFirstByTransactionIdOrderByIdDesc(payment.getTransactionId())
                    .map(LedgerEntry::getEntryId).orElse(null);
        }

        Payment updatedPayment = paymentRepository.save(payment);
        return paymentMapper.toResponse(updatedPayment, ledgerEntryId);
    }

    @Override
    public PaymentResponse refundPayment(Long paymentId, String reason, Long authUserId, boolean isAdmin) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: '" + paymentId + "'"));

        validateOwnership(payment.getUserId(), authUserId, isAdmin);

        if (payment.getStatus() == PaymentStatus.REFUNDED) {
            String ledgerEntryId = ledgerEntryRepository.findFirstByTransactionIdOrderByIdDesc(payment.getTransactionId() + "-REFUND")
                    .map(LedgerEntry::getEntryId).orElse(null);
            return paymentMapper.toResponse(payment, ledgerEntryId);
        }

        if (payment.getStatus() != PaymentStatus.SUCCESS) {
            throw new BadRequestException("Only SUCCESS payments can be refunded. Current status: " + payment.getStatus());
        }

        payment.setStatus(PaymentStatus.REFUNDED);
        if (reason != null && !reason.isBlank()) {
            payment.setFailureReason(reason);
        }
        Payment saved = paymentRepository.save(payment);

        var refundJournal = ledgerService.recordRefundLedgerEntry(saved, reason);
        String refundEntryId = (refundJournal != null && refundJournal.getEntries() != null && !refundJournal.getEntries().isEmpty())
                ? refundJournal.getEntries().get(0).getEntryId()
                : null;

        log.info("Refunded payment ID={} (txnId={}) and posted double-entry reversal journal", saved.getId(), saved.getTransactionId());
        return paymentMapper.toResponse(saved, refundEntryId);
    }

    private void validateOwnership(Long resourceUserId, Long authUserId, boolean isAdmin) {
        if (authUserId != null && !isAdmin && !authUserId.equals(resourceUserId)) {
            throw new UnauthorizedAccessException("Access denied: You do not have permission to access another user's payments.");
        }
    }
}
