package com.incomeprotection.billing_ledger_service.service;

import com.incomeprotection.billing_ledger_service.client.NotificationServiceClient;
import com.incomeprotection.billing_ledger_service.config.RazorpayConfig;
import com.incomeprotection.billing_ledger_service.dto.request.CreateOrderRequest;
import com.incomeprotection.billing_ledger_service.dto.request.VerifyPaymentRequest;
import com.incomeprotection.billing_ledger_service.dto.response.CreateOrderResponse;
import com.incomeprotection.billing_ledger_service.dto.response.PaymentResponse;
import com.incomeprotection.billing_ledger_service.entity.*;
import com.incomeprotection.billing_ledger_service.exception.InvalidSignatureException;
import com.incomeprotection.billing_ledger_service.mapper.PaymentMapper;
import com.incomeprotection.billing_ledger_service.repository.LedgerEntryRepository;
import com.incomeprotection.billing_ledger_service.repository.PaymentRepository;
import com.incomeprotection.billing_ledger_service.repository.PremiumPlanRepository;
import com.incomeprotection.billing_ledger_service.repository.SubscriptionRepository;
import com.incomeprotection.billing_ledger_service.service.impl.BillingPaymentServiceImpl;
import com.incomeprotection.billing_ledger_service.service.impl.RazorpayServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentRazorpayIntegrationTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private PremiumPlanRepository premiumPlanRepository;

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private LedgerEntryRepository ledgerEntryRepository;

    @Mock
    private LedgerService ledgerService;

    @Mock
    private NotificationServiceClient notificationServiceClient;

    private RazorpayConfig razorpayConfig;
    private RazorpayService razorpayService;
    private PaymentMapper paymentMapper;
    private BillingPaymentService billingPaymentService;

    @BeforeEach
    void setUp() {
        razorpayConfig = new RazorpayConfig();
        razorpayConfig.setKeyId("rzp_test_51ZdummyKeyId");
        razorpayConfig.setKeySecret("dummySecretKey1234567890");
        razorpayConfig.setCurrency("INR");
        razorpayConfig.setCompanyName("Income Protection & Micro-Insurance Platform");

        razorpayService = new RazorpayServiceImpl(razorpayConfig, null);
        paymentMapper = new PaymentMapper();

        billingPaymentService = new BillingPaymentServiceImpl(
                paymentRepository,
                premiumPlanRepository,
                subscriptionRepository,
                ledgerEntryRepository,
                ledgerService,
                razorpayService,
                notificationServiceClient,
                paymentMapper
        );
    }

    @Test
    @DisplayName("Should create Razorpay order in test mode sandbox")
    void testCreateRazorpayOrder() {
        CreateOrderRequest request = new CreateOrderRequest(
                1L, 10L, 5L, new BigDecimal("499.00"), "INR", "Test order", "IDEMP-1"
        );

        when(paymentRepository.findByIdempotencyKey("IDEMP-1")).thenReturn(Optional.empty());
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> {
            Payment p = invocation.getArgument(0);
            p.setId(101L);
            return p;
        });

        CreateOrderResponse response = billingPaymentService.createRazorpayOrder(request, 1L, false);

        assertNotNull(response);
        assertNotNull(response.getRazorpayOrderId());
        assertTrue(response.getRazorpayOrderId().startsWith("ORDER_") || response.getRazorpayOrderId().startsWith("order_"));
        assertEquals(new BigDecimal("499.00"), response.getAmount());
        assertEquals(49900L, response.getAmountInPaise());
        assertEquals("INR", response.getCurrency());
        assertEquals(101L, response.getPaymentId());
        assertEquals(10L, response.getSubscriptionId());

        verify(paymentRepository, times(1)).save(any(Payment.class));
    }

    @Test
    @DisplayName("Should verify valid HMAC-SHA256 signature, update payment, activate subscription and post ledger")
    void testVerifyRazorpayPayment_Success() {
        String orderId = "order_TEST123456789";
        String paymentId = "pay_TEST987654321";
        String validSignature = razorpayService.calculateSignature(orderId, paymentId);

        VerifyPaymentRequest request = new VerifyPaymentRequest(orderId, paymentId, validSignature);

        Payment pendingPayment = new Payment();
        pendingPayment.setId(201L);
        pendingPayment.setTransactionId("TXN-TEST-1");
        pendingPayment.setUserId(1L);
        pendingPayment.setSubscriptionId(55L);
        pendingPayment.setAmount(new BigDecimal("299.00"));
        pendingPayment.setCurrency("INR");
        pendingPayment.setStatus(PaymentStatus.CREATED);
        pendingPayment.setRazorpayOrderId(orderId);

        Subscription pendingSub = new Subscription();
        pendingSub.setId(55L);
        pendingSub.setSubscriptionNumber("SUB-55");
        pendingSub.setStatus(SubscriptionStatus.PENDING);
        pendingSub.setNextBillingDate(LocalDate.of(2026, 11, 7));

        LedgerEntry postedLedger = new LedgerEntry();
        postedLedger.setId(1L);
        postedLedger.setEntryId("LED-1001");

        when(paymentRepository.findByRazorpayOrderId(orderId)).thenReturn(Optional.of(pendingPayment));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(subscriptionRepository.findById(55L)).thenReturn(Optional.of(pendingSub));
        when(subscriptionRepository.save(any(Subscription.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(ledgerService.recordPaymentLedgerEntry(any(Payment.class))).thenReturn(postedLedger);

        PaymentResponse response = billingPaymentService.verifyRazorpayPayment(request);

        assertNotNull(response);
        assertEquals("SUCCESS", response.getStatus());
        assertEquals(paymentId, response.getRazorpayPaymentId());
        assertTrue(response.isLedgerRecorded());
        assertEquals("LED-1001", response.getLedgerEntryId());

        // Verify subscription is activated and next billing date is incremented by 1 month
        assertEquals(SubscriptionStatus.ACTIVE, pendingSub.getStatus());
        assertEquals(LocalDate.of(2026, 12, 7), pendingSub.getNextBillingDate());

        verify(ledgerService, times(1)).recordPaymentLedgerEntry(any(Payment.class));
        verify(subscriptionRepository, times(1)).save(pendingSub);
        verify(notificationServiceClient, times(1)).sendPaymentSuccessNotification(
                eq(1L), isNull(), eq("TXN-TEST-1"), eq(new BigDecimal("299.00")), eq("SUB-55")
        );
    }

    @Test
    @DisplayName("Should prevent duplicate payment processing if payment is already SUCCESS")
    void testVerifyRazorpayPayment_IdempotentOnSuccess() {
        String orderId = "order_ALREADY_PAID";
        VerifyPaymentRequest request = new VerifyPaymentRequest(orderId, "pay_123", "sig_123");

        Payment completedPayment = new Payment();
        completedPayment.setId(301L);
        completedPayment.setTransactionId("TXN-DONE");
        completedPayment.setStatus(PaymentStatus.SUCCESS);
        completedPayment.setRazorpayOrderId(orderId);

        when(paymentRepository.findByRazorpayOrderId(orderId)).thenReturn(Optional.of(completedPayment));

        PaymentResponse response = billingPaymentService.verifyRazorpayPayment(request);

        assertEquals("SUCCESS", response.getStatus());
        // Should NOT re-verify or create duplicate ledger entries
        verify(ledgerService, never()).recordPaymentLedgerEntry(any());
        verify(subscriptionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should reject mismatched Razorpay signature with InvalidSignatureException")
    void testVerifyRazorpayPayment_InvalidSignature() {
        String orderId = "order_BAD_SIG";
        VerifyPaymentRequest request = new VerifyPaymentRequest(orderId, "pay_BAD", "wrong_signature_hash");

        Payment pendingPayment = new Payment();
        pendingPayment.setId(401L);
        pendingPayment.setStatus(PaymentStatus.CREATED);
        pendingPayment.setRazorpayOrderId(orderId);

        when(paymentRepository.findByRazorpayOrderId(orderId)).thenReturn(Optional.of(pendingPayment));

        assertThrows(InvalidSignatureException.class, () -> billingPaymentService.verifyRazorpayPayment(request));
        assertEquals(PaymentStatus.FAILED, pendingPayment.getStatus());
    }
}
