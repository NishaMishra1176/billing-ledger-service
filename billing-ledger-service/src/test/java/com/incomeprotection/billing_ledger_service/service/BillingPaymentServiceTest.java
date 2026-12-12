package com.incomeprotection.billing_ledger_service.service;

import com.incomeprotection.billing_ledger_service.dto.request.PaymentRequest;
import com.incomeprotection.billing_ledger_service.dto.request.PaymentStatusUpdateRequest;
import com.incomeprotection.billing_ledger_service.dto.response.PaymentResponse;
import com.incomeprotection.billing_ledger_service.entity.*;
import com.incomeprotection.billing_ledger_service.exception.BadRequestException;
import com.incomeprotection.billing_ledger_service.mapper.PaymentMapper;
import com.incomeprotection.billing_ledger_service.repository.LedgerEntryRepository;
import com.incomeprotection.billing_ledger_service.repository.PaymentRepository;
import com.incomeprotection.billing_ledger_service.repository.PremiumPlanRepository;
import com.incomeprotection.billing_ledger_service.service.impl.BillingPaymentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BillingPaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private PremiumPlanRepository premiumPlanRepository;

    @Mock
    private LedgerEntryRepository ledgerEntryRepository;

    @Mock
    private LedgerService ledgerService;

    private final PaymentMapper paymentMapper = new PaymentMapper();

    private BillingPaymentServiceImpl billingPaymentService;

    private PaymentRequest validSuccessRequest;
    private LedgerEntry mockLedgerEntry;

    @BeforeEach
    void setUp() {
        billingPaymentService = new BillingPaymentServiceImpl(
                paymentRepository, premiumPlanRepository, ledgerEntryRepository, ledgerService, paymentMapper);

        validSuccessRequest = new PaymentRequest(
                101L,
                1L,
                new BigDecimal("200.60"),
                "INR",
                "SIMULATED_UPI",
                "SUCCESS",
                "IDEM-12345",
                "Demo test payment",
                null
        );

        mockLedgerEntry = new LedgerEntry(
                "LED-TEST-001",
                "TXN-123",
                1L,
                101L,
                LedgerEntryType.CREDIT,
                new BigDecimal("200.60"),
                "INR",
                new BigDecimal("200.60"),
                LedgerStatus.POSTED,
                "Demo payment recorded"
        );
    }

    @Test
    @DisplayName("Should process successful payment and record ledger entry transactionally")
    void shouldProcessSuccessfulPayment() {
        when(premiumPlanRepository.existsById(1L)).thenReturn(true);
        when(paymentRepository.findByIdempotencyKey("IDEM-12345")).thenReturn(Optional.empty());

        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> {
            Payment p = invocation.getArgument(0);
            p.setId(10L);
            return p;
        });

        when(ledgerService.recordPaymentLedgerEntry(any(Payment.class))).thenReturn(mockLedgerEntry);

        PaymentResponse response = billingPaymentService.processPayment(validSuccessRequest);

        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals("SUCCESS", response.getStatus());
        assertTrue(response.isLedgerRecorded());
        assertEquals("LED-TEST-001", response.getLedgerEntryId());
        verify(ledgerService, times(1)).recordPaymentLedgerEntry(any(Payment.class));
    }

    @Test
    @DisplayName("Should process PENDING payment without recording ledger entry")
    void shouldProcessPendingPaymentWithoutLedger() {
        PaymentRequest pendingRequest = new PaymentRequest(
                101L,
                1L,
                new BigDecimal("200.60"),
                "INR",
                "SIMULATED_NET_BANKING",
                "PENDING",
                null,
                "Awaiting user authorization",
                null
        );

        when(premiumPlanRepository.existsById(1L)).thenReturn(true);
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> {
            Payment p = invocation.getArgument(0);
            p.setId(11L);
            return p;
        });

        PaymentResponse response = billingPaymentService.processPayment(pendingRequest);

        assertNotNull(response);
        assertEquals("PENDING", response.getStatus());
        assertFalse(response.isLedgerRecorded());
        assertNull(response.getLedgerEntryId());
        verify(ledgerService, never()).recordPaymentLedgerEntry(any(Payment.class));
    }

    @Test
    @DisplayName("Should process FAILED payment and record failure reason without ledger entry")
    void shouldProcessFailedPayment() {
        PaymentRequest failedRequest = new PaymentRequest(
                101L,
                1L,
                new BigDecimal("200.60"),
                "INR",
                "SIMULATED_UPI",
                "FAILED",
                null,
                "Simulated declined payment",
                "Declined by bank server"
        );

        when(premiumPlanRepository.existsById(1L)).thenReturn(true);
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> {
            Payment p = invocation.getArgument(0);
            p.setId(12L);
            return p;
        });

        PaymentResponse response = billingPaymentService.processPayment(failedRequest);

        assertNotNull(response);
        assertEquals("FAILED", response.getStatus());
        assertEquals("Declined by bank server", response.getFailureReason());
        assertFalse(response.isLedgerRecorded());
        verify(ledgerService, never()).recordPaymentLedgerEntry(any(Payment.class));
    }

    @Test
    @DisplayName("Payment Safety: Should reject request if card numbers or sensitive CVV/PIN are provided")
    void shouldRejectSensitiveCardCredentials() {
        PaymentRequest unsafeRequest = new PaymentRequest();
        unsafeRequest.setUserId(101L);
        unsafeRequest.setAmount(new BigDecimal("100.00"));
        unsafeRequest.setPaymentMethod("CARD");
        unsafeRequest.setCardNumber("4111111111111111"); // Sensitive!
        unsafeRequest.setCvv("123");

        assertThrows(BadRequestException.class, () -> billingPaymentService.processPayment(unsafeRequest));
        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    @DisplayName("Should return existing payment when idempotency key is repeated")
    void shouldReturnExistingPaymentForIdempotency() {
        Payment existing = new Payment(
                "TXN-EXISTING-123",
                101L,
                1L,
                new BigDecimal("200.60"),
                "INR",
                "SIMULATED_UPI",
                PaymentStatus.SUCCESS,
                "IDEM-12345",
                "Original payment"
        );
        existing.setId(5L);
        existing.setLedgerRecorded(true);

        when(paymentRepository.findByIdempotencyKey("IDEM-12345")).thenReturn(Optional.of(existing));
        when(ledgerEntryRepository.findFirstByTransactionIdOrderByIdDesc("TXN-EXISTING-123")).thenReturn(Optional.of(mockLedgerEntry));

        PaymentResponse response = billingPaymentService.processPayment(validSuccessRequest);

        assertNotNull(response);
        assertEquals(5L, response.getId());
        assertEquals("TXN-EXISTING-123", response.getTransactionId());
        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    @DisplayName("Should transition PENDING payment to SUCCESS and record ledger")
    void shouldTransitionPendingToSuccess() {
        Payment pendingPayment = new Payment(
                "TXN-PENDING-456",
                102L,
                1L,
                new BigDecimal("150.00"),
                "INR",
                "SIMULATED_WALLET",
                PaymentStatus.PENDING,
                null,
                "Pending transaction"
        );
        pendingPayment.setId(20L);

        when(paymentRepository.findById(20L)).thenReturn(Optional.of(pendingPayment));
        when(ledgerService.recordPaymentLedgerEntry(pendingPayment)).thenReturn(mockLedgerEntry);
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PaymentStatusUpdateRequest updateRequest = new PaymentStatusUpdateRequest("SUCCESS", null);
        PaymentResponse response = billingPaymentService.updatePaymentStatus(20L, updateRequest);

        assertNotNull(response);
        assertEquals("SUCCESS", response.getStatus());
        assertTrue(response.isLedgerRecorded());
        verify(ledgerService, times(1)).recordPaymentLedgerEntry(pendingPayment);
    }

    @Test
    @DisplayName("Should prevent failing an already successful and ledger-posted payment")
    void shouldPreventFailingSuccessfulPayment() {
        Payment successfulPayment = new Payment(
                "TXN-SUCCESS-789",
                103L,
                1L,
                new BigDecimal("350.00"),
                "INR",
                "SIMULATED_UPI",
                PaymentStatus.SUCCESS,
                null,
                "Success transaction"
        );
        successfulPayment.setId(30L);
        successfulPayment.setLedgerRecorded(true);

        when(paymentRepository.findById(30L)).thenReturn(Optional.of(successfulPayment));

        PaymentStatusUpdateRequest failRequest = new PaymentStatusUpdateRequest("FAILED", "Late rejection");

        assertThrows(BadRequestException.class, () -> billingPaymentService.updatePaymentStatus(30L, failRequest));
    }
}
