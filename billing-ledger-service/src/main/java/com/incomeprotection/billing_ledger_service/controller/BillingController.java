package com.incomeprotection.billing_ledger_service.controller;

import com.incomeprotection.billing_ledger_service.dto.request.PaymentRequest;
import com.incomeprotection.billing_ledger_service.dto.request.PaymentStatusUpdateRequest;
import com.incomeprotection.billing_ledger_service.dto.request.PremiumCalculationRequest;
import com.incomeprotection.billing_ledger_service.dto.request.PremiumPlanRequest;
import com.incomeprotection.billing_ledger_service.dto.response.*;
import com.incomeprotection.billing_ledger_service.service.BillingPaymentService;
import com.incomeprotection.billing_ledger_service.service.LedgerService;
import com.incomeprotection.billing_ledger_service.service.PremiumPlanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/billing")
@CrossOrigin(origins = "*")
@Tag(name = "Billing & Ledger", description = "Endpoints for premium plans, premium calculation, payment processing, and ledger auditing")
public class BillingController {

    private final PremiumPlanService premiumPlanService;
    private final BillingPaymentService billingPaymentService;
    private final LedgerService ledgerService;

    public BillingController(PremiumPlanService premiumPlanService,
                             BillingPaymentService billingPaymentService,
                             LedgerService ledgerService) {
        this.premiumPlanService = premiumPlanService;
        this.billingPaymentService = billingPaymentService;
        this.ledgerService = ledgerService;
    }

    /**
     * Health check endpoint for the billing-ledger-service
     */
    @GetMapping("/health")
    @Operation(summary = "Check billing service health")
    public ResponseEntity<ApiResponse<Map<String, Object>>> healthCheck() {
        return ResponseEntity.ok(ApiResponse.success("Billing and Ledger Service is running", Map.of(
                "status", "UP",
                "service", "billing-ledger-service",
                "port", 8082
        )));
    }

    // =========================================================================
    // 1. Premium Plans Endpoints
    // =========================================================================

    /**
     * Retrieve all available premium plans.
     * GET /api/v1/billing/plans
     */
    @GetMapping("/plans")
    @Operation(summary = "Get all premium plans", description = "Retrieves all active micro-insurance income protection plans")
    public ResponseEntity<ApiResponse<List<PremiumPlanResponse>>> getAllPlans() {
        List<PremiumPlanResponse> plans = premiumPlanService.getAllPlans();
        return ResponseEntity.ok(ApiResponse.success("Premium plans retrieved successfully", plans));
    }

    /**
     * Create a new premium plan.
     * POST /api/v1/billing/plans
     */
    @PostMapping("/plans")
    @Operation(summary = "Create a premium plan", description = "Creates a new micro-insurance premium plan")
    public ResponseEntity<ApiResponse<PremiumPlanResponse>> createPlan(
            @Valid @RequestBody PremiumPlanRequest request) {
        PremiumPlanResponse plan = premiumPlanService.createPlan(request);
        return new ResponseEntity<>(ApiResponse.success("Premium plan created successfully", plan), HttpStatus.CREATED);
    }

    // =========================================================================
    // 2. Premium Calculation Endpoint
    // =========================================================================

    /**
     * Calculate premium based on plan and income bracket.
     * POST /api/v1/billing/premium/calculate
     */
    @PostMapping("/premium/calculate")
    @Operation(summary = "Calculate premium", description = "Calculates monthly/tenure premium according to micro-insurance income bracket rules and tenure discounts")
    public ResponseEntity<ApiResponse<PremiumCalculationResponse>> calculatePremium(
            @Valid @RequestBody PremiumCalculationRequest request) {
        PremiumCalculationResponse response = premiumPlanService.calculatePremium(request);
        return ResponseEntity.ok(ApiResponse.success("Premium calculated successfully", response));
    }

    // =========================================================================
    // 3. Payment Processing Endpoints
    // =========================================================================

    /**
     * Create a simulated payment record (with transactional ledger posting when SUCCESS).
     * POST /api/v1/billing/payments
     */
    @PostMapping("/payments")
    @Operation(summary = "Process simulated payment", description = "Creates a payment record (PENDING, SUCCESS, FAILED) and automatically records transactional ledger entry upon success")
    public ResponseEntity<ApiResponse<PaymentResponse>> processPayment(
            @Valid @RequestBody PaymentRequest request) {
        PaymentResponse response = billingPaymentService.processPayment(request);
        return new ResponseEntity<>(ApiResponse.success("Payment processed successfully", response), HttpStatus.CREATED);
    }

    /**
     * Retrieve payment history for a user.
     * GET /api/v1/billing/payments/user/{userId}
     */
    @GetMapping("/payments/user/{userId}")
    @Operation(summary = "Get user payments", description = "Retrieves complete payment transaction history for a specified user")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getPaymentsByUser(
            @PathVariable Long userId) {
        List<PaymentResponse> payments = billingPaymentService.getPaymentsByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success("User payments retrieved successfully", payments));
    }

    /**
     * Retrieve payment details by payment ID.
     * GET /api/v1/billing/payments/{paymentId}
     */
    @GetMapping("/payments/{paymentId}")
    @Operation(summary = "Get payment by ID", description = "Retrieves payment details by primary payment ID")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentById(
            @PathVariable Long paymentId) {
        PaymentResponse payment = billingPaymentService.getPaymentById(paymentId);
        return ResponseEntity.ok(ApiResponse.success("Payment details retrieved successfully", payment));
    }

    /**
     * Update payment status (e.g., transition PENDING to SUCCESS / FAILED).
     * PATCH /api/v1/billing/payments/{paymentId}/status
     */
    @PatchMapping("/payments/{paymentId}/status")
    @Operation(summary = "Update payment status", description = "Updates a pending payment status to SUCCESS or FAILED with transactional ledger recording")
    public ResponseEntity<ApiResponse<PaymentResponse>> updatePaymentStatus(
            @PathVariable Long paymentId,
            @Valid @RequestBody PaymentStatusUpdateRequest request) {
        PaymentResponse response = billingPaymentService.updatePaymentStatus(paymentId, request);
        return ResponseEntity.ok(ApiResponse.success("Payment status updated successfully", response));
    }

    /**
     * Refund a successful payment and post double-entry reversal journal.
     * POST /api/v1/billing/payments/{paymentId}/refund
     */
    @PostMapping("/payments/{paymentId}/refund")
    @Operation(summary = "Refund a successful payment", description = "Marks payment as REFUNDED and posts a balanced double-entry reversal journal")
    public ResponseEntity<ApiResponse<PaymentResponse>> refundPayment(
            @PathVariable Long paymentId,
            @RequestParam(required = false, defaultValue = "Customer requested refund") String reason) {
        PaymentResponse response = billingPaymentService.refundPayment(paymentId, reason, null, true);
        return ResponseEntity.ok(ApiResponse.success("Payment refunded and double-entry reversal recorded", response));
    }

    // =========================================================================
    // 4. Ledger Audit Endpoints
    // =========================================================================

    /**
     * Retrieve ledger entries for a user.
     * GET /api/v1/billing/ledger/user/{userId}
     */
    @GetMapping("/ledger/user/{userId}")
    @Operation(summary = "Get user ledger entries", description = "Retrieves immutable financial ledger entries and balance tracking for a specific user")
    public ResponseEntity<ApiResponse<List<LedgerEntryResponse>>> getLedgerByUser(
            @PathVariable Long userId) {
        List<LedgerEntryResponse> ledgerEntries = ledgerService.getLedgerEntriesByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success("User ledger entries retrieved successfully", ledgerEntries));
    }

    /**
     * Retrieve ledger entry by transaction ID.
     * GET /api/v1/billing/ledger/{transactionId}
     */
    @GetMapping("/ledger/{transactionId}")
    @Operation(summary = "Get ledger entry by transaction ID", description = "Retrieves exact ledger entry linked to a specific transaction ID")
    public ResponseEntity<ApiResponse<LedgerEntryResponse>> getLedgerByTransactionId(
            @PathVariable String transactionId) {
        LedgerEntryResponse ledgerEntry = ledgerService.getLedgerEntryByTransactionId(transactionId);
        return ResponseEntity.ok(ApiResponse.success("Ledger entry retrieved successfully", ledgerEntry));
    }

    @GetMapping("/ledger/journal/{transactionId}")
    @Operation(summary = "Get double-entry journal by transaction ID", description = "Retrieves balanced DEBIT/CREDIT journal legs for a transaction")
    public ResponseEntity<ApiResponse<JournalEntryResponse>> getJournalByTransactionId(
            @PathVariable String transactionId) {
        JournalEntryResponse journal = ledgerService.getJournalByTransactionId(transactionId, null, true);
        return ResponseEntity.ok(ApiResponse.success("Double-entry journal retrieved successfully", journal));
    }

    @GetMapping("/ledger/trial-balance")
    @Operation(summary = "Get double-entry trial balance", description = "Verifies Total Debits == Total Credits across all accounts")
    public ResponseEntity<ApiResponse<TrialBalanceResponse>> getTrialBalance() {
        TrialBalanceResponse trialBalance = ledgerService.getTrialBalance();
        return ResponseEntity.ok(ApiResponse.success("Trial balance generated successfully", trialBalance));
    }
}
