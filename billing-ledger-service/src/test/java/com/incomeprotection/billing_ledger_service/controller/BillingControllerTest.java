package com.incomeprotection.billing_ledger_service.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.incomeprotection.billing_ledger_service.dto.request.PaymentRequest;
import com.incomeprotection.billing_ledger_service.dto.request.PremiumCalculationRequest;
import com.incomeprotection.billing_ledger_service.dto.request.PremiumPlanRequest;
import com.incomeprotection.billing_ledger_service.dto.response.LedgerEntryResponse;
import com.incomeprotection.billing_ledger_service.dto.response.PaymentResponse;
import com.incomeprotection.billing_ledger_service.dto.response.PremiumCalculationResponse;
import com.incomeprotection.billing_ledger_service.dto.response.PremiumPlanResponse;
import com.incomeprotection.billing_ledger_service.exception.GlobalExceptionHandler;
import com.incomeprotection.billing_ledger_service.exception.ResourceNotFoundException;
import com.incomeprotection.billing_ledger_service.service.BillingPaymentService;
import com.incomeprotection.billing_ledger_service.service.LedgerService;
import com.incomeprotection.billing_ledger_service.service.PremiumPlanService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class BillingControllerTest {

    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private PremiumPlanService premiumPlanService;

    @Mock
    private BillingPaymentService billingPaymentService;

    @Mock
    private LedgerService ledgerService;

    private BillingController billingController;

    @BeforeEach
    void setUp() {
        billingController = new BillingController(premiumPlanService, billingPaymentService, ledgerService);
        mockMvc = MockMvcBuilders.standaloneSetup(billingController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET /api/v1/billing/health - Should return health status")
    void testHealthCheck() throws Exception {
        mockMvc.perform(get("/api/v1/billing/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("UP"))
                .andExpect(jsonPath("$.data.service").value("billing-ledger-service"));
    }

    @Test
    @DisplayName("GET /api/v1/billing/plans - Should return premium plans")
    void testGetAllPlans() throws Exception {
        PremiumPlanResponse plan = new PremiumPlanResponse(
                1L, "GIG_STARTER", "Gig Starter Shield", "Desc",
                new BigDecimal("150.00"), new BigDecimal("15000.00"), 30,
                new BigDecimal("5000.00"), new BigDecimal("25000.00"),
                new BigDecimal("500.00"), 3, true,
                LocalDateTime.now(), LocalDateTime.now()
        );

        when(premiumPlanService.getAllPlans()).thenReturn(List.of(plan));

        mockMvc.perform(get("/api/v1/billing/plans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].planCode").value("GIG_STARTER"));
    }

    @Test
    @DisplayName("POST /api/v1/billing/plans - Should create plan and return 201 Created")
    void testCreatePlan() throws Exception {
        PremiumPlanRequest request = new PremiumPlanRequest(
                "CUSTOM_PLAN", "Custom Plan", "Description",
                new BigDecimal("200.00"), new BigDecimal("20000.00"), 30,
                new BigDecimal("10000.00"), new BigDecimal("40000.00"),
                new BigDecimal("800.00"), 2, true
        );

        PremiumPlanResponse response = new PremiumPlanResponse(
                2L, "CUSTOM_PLAN", "Custom Plan", "Description",
                new BigDecimal("200.00"), new BigDecimal("20000.00"), 30,
                new BigDecimal("10000.00"), new BigDecimal("40000.00"),
                new BigDecimal("800.00"), 2, true,
                LocalDateTime.now(), LocalDateTime.now()
        );

        when(premiumPlanService.createPlan(any(PremiumPlanRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/billing/plans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.planCode").value("CUSTOM_PLAN"));
    }

    @Test
    @DisplayName("POST /api/v1/billing/plans - Validation failure returns 400 Bad Request")
    void testCreatePlanValidationFailure() throws Exception {
        PremiumPlanRequest invalidRequest = new PremiumPlanRequest();

        mockMvc.perform(post("/api/v1/billing/plans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"))
                .andExpect(jsonPath("$.validationErrors").isMap());
    }

    @Test
    @DisplayName("POST /api/v1/billing/premium/calculate - Should calculate premium")
    void testCalculatePremium() throws Exception {
        PremiumCalculationRequest request = new PremiumCalculationRequest(
                1L, null, new BigDecimal("12000.00"), 1, "GIG_WORKER"
        );

        PremiumCalculationResponse response = new PremiumCalculationResponse(
                1L, "GIG_STARTER", "Gig Starter Shield",
                new BigDecimal("12000.00"), "LOW_INCOME (< ₹15,000)",
                new BigDecimal("150.00"), new BigDecimal("0.85"),
                new BigDecimal("127.50"), 1,
                BigDecimal.ZERO, BigDecimal.ZERO,
                new BigDecimal("127.50"), new BigDecimal("18.00"),
                new BigDecimal("22.95"), new BigDecimal("150.45"),
                new BigDecimal("15000.00"), new BigDecimal("500.00"), 3,
                "Calculation summary"
        );

        when(premiumPlanService.calculatePremium(any(PremiumCalculationRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/billing/premium/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.finalPremium").value(150.45))
                .andExpect(jsonPath("$.data.incomeMultiplier").value(0.85));
    }

    @Test
    @DisplayName("POST /api/v1/billing/payments - Should process payment")
    void testProcessPayment() throws Exception {
        PaymentRequest request = new PaymentRequest(
                101L, 1L, new BigDecimal("150.45"), "INR",
                "SIMULATED_UPI", "SUCCESS", "IDEM-001", "Demo payment", null
        );

        PaymentResponse response = new PaymentResponse(
                10L, "TXN-12345", 101L, 1L, new BigDecimal("150.45"),
                "INR", "SIMULATED_UPI", "SUCCESS", "IDEM-001", null,
                "Demo payment", true, "LED-001",
                LocalDateTime.now(), LocalDateTime.now()
        );

        when(billingPaymentService.processPayment(any(PaymentRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/billing/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.transactionId").value("TXN-12345"))
                .andExpect(jsonPath("$.data.status").value("SUCCESS"))
                .andExpect(jsonPath("$.data.ledgerRecorded").value(true));
    }

    @Test
    @DisplayName("GET /api/v1/billing/payments/user/{userId} - Should return user payments")
    void testGetPaymentsByUserId() throws Exception {
        PaymentResponse response = new PaymentResponse(
                10L, "TXN-12345", 101L, 1L, new BigDecimal("150.45"),
                "INR", "SIMULATED_UPI", "SUCCESS", null, null,
                "Demo payment", true, "LED-001",
                LocalDateTime.now(), LocalDateTime.now()
        );

        when(billingPaymentService.getPaymentsByUserId(101L)).thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/billing/payments/user/101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(1)));
    }

    @Test
    @DisplayName("GET /api/v1/billing/payments/{paymentId} - Should return payment by ID")
    void testGetPaymentById() throws Exception {
        PaymentResponse response = new PaymentResponse(
                10L, "TXN-12345", 101L, 1L, new BigDecimal("150.45"),
                "INR", "SIMULATED_UPI", "SUCCESS", null, null,
                "Demo payment", true, "LED-001",
                LocalDateTime.now(), LocalDateTime.now()
        );

        when(billingPaymentService.getPaymentById(10L)).thenReturn(response);

        mockMvc.perform(get("/api/v1/billing/payments/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(10));
    }

    @Test
    @DisplayName("GET /api/v1/billing/ledger/user/{userId} - Should return user ledger entries")
    void testGetLedgerByUserId() throws Exception {
        LedgerEntryResponse entry = new LedgerEntryResponse(
                1L, "LED-001", "TXN-12345", 10L, 101L,
                "CREDIT", new BigDecimal("150.45"), "INR",
                new BigDecimal("150.45"), "POSTED", "Demo payment",
                LocalDateTime.now()
        );

        when(ledgerService.getLedgerEntriesByUserId(101L)).thenReturn(List.of(entry));

        mockMvc.perform(get("/api/v1/billing/ledger/user/101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].entryId").value("LED-001"));
    }

    @Test
    @DisplayName("GET /api/v1/billing/ledger/{transactionId} - Should return ledger entry")
    void testGetLedgerByTransactionId() throws Exception {
        LedgerEntryResponse entry = new LedgerEntryResponse(
                1L, "LED-001", "TXN-12345", 10L, 101L,
                "CREDIT", new BigDecimal("150.45"), "INR",
                new BigDecimal("150.45"), "POSTED", "Demo payment",
                LocalDateTime.now()
        );

        when(ledgerService.getLedgerEntryByTransactionId("TXN-12345")).thenReturn(entry);

        mockMvc.perform(get("/api/v1/billing/ledger/TXN-12345"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.transactionId").value("TXN-12345"));
    }

    @Test
    @DisplayName("GET /api/v1/billing/payments/{id} - 404 when payment not found")
    void testPaymentNotFound() throws Exception {
        when(billingPaymentService.getPaymentById(999L))
                .thenThrow(new ResourceNotFoundException("Payment", "id", 999L));

        mockMvc.perform(get("/api/v1/billing/payments/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"));
    }
}
