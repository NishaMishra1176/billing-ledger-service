package com.incomeprotection.billing_ledger_service.controller;

import com.incomeprotection.billing_ledger_service.dto.request.CreateOrderRequest;
import com.incomeprotection.billing_ledger_service.dto.request.PaymentRequest;
import com.incomeprotection.billing_ledger_service.dto.request.PaymentStatusUpdateRequest;
import com.incomeprotection.billing_ledger_service.dto.request.VerifyPaymentRequest;
import com.incomeprotection.billing_ledger_service.dto.response.ApiResponse;
import com.incomeprotection.billing_ledger_service.dto.response.CreateOrderResponse;
import com.incomeprotection.billing_ledger_service.dto.response.PaymentResponse;
import com.incomeprotection.billing_ledger_service.security.UserPrincipal;
import com.incomeprotection.billing_ledger_service.service.BillingPaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/payments")
@Tag(name = "Payment Management (Razorpay & Billing)", description = "Endpoints for Razorpay Test Mode order generation, cryptographic signature verification, payment tracking, and ledger recording")
@SecurityRequirement(name = "bearerAuth")
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);

    private final BillingPaymentService billingPaymentService;

    @Autowired
    public PaymentController(BillingPaymentService billingPaymentService) {
        this.billingPaymentService = billingPaymentService;
    }

    @PostMapping("/create-order")
    @Operation(
            summary = "Create Razorpay Payment Order (Test Mode)",
            description = "Receives userId, amount in INR, and optional subscriptionId or policyId. Generates an order in Razorpay (or simulated test order in sandbox), saves initial PENDING/CREATED payment record in MySQL, and returns order ID and public Razorpay Key ID for checkout."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Razorpay order created successfully",
                    content = @Content(schema = @Schema(implementation = CreateOrderResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request payload or amount"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<ApiResponse<CreateOrderResponse>> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal userPrincipal) {

        log.info("REST POST /api/v1/payments/create-order for user: {}, amount: {}", request.getUserId(), request.getAmount());
        Long authUserId = userPrincipal != null ? userPrincipal.getId() : null;
        boolean isAdmin = userPrincipal != null && userPrincipal.isAdmin();

        CreateOrderResponse response = billingPaymentService.createRazorpayOrder(request, authUserId, isAdmin);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Razorpay order created successfully", response));
    }

    @PostMapping("/verify")
    @Operation(
            summary = "Verify Razorpay Payment Signature & Record Ledger",
            description = "Receives razorpayOrderId, razorpayPaymentId, and razorpaySignature. Securely verifies the HMAC-SHA256 signature using the backend key secret. Upon successful verification: updates payment to SUCCESS, activates subscription (advancing next billing date), transactionally writes a CREDIT entry to the financial ledger, and triggers email notification."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Payment verified, ledger recorded, and subscription updated",
                    content = @Content(schema = @Schema(implementation = PaymentResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid signature or mismatched payment"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Payment record not found for given order ID")
    })
    public ResponseEntity<ApiResponse<PaymentResponse>> verifyPayment(
            @Valid @RequestBody VerifyPaymentRequest request) {

        log.info("REST POST /api/v1/payments/verify for order: {}, paymentId: {}",
                request.getRazorpayOrderId(), request.getRazorpayPaymentId());

        PaymentResponse response = billingPaymentService.verifyRazorpayPayment(request);
        return ResponseEntity.ok(ApiResponse.ok("Payment verified and captured successfully into financial ledger", response));
    }

    @PostMapping("/fail/{orderId}")
    @Operation(
            summary = "Record Payment Failure",
            description = "Endpoint invoked when user cancels checkout, modal is dismissed, or payment explicitly fails. Updates payment status to FAILED and updates subscription status to PAYMENT_FAILED if pending."
    )
    public ResponseEntity<ApiResponse<PaymentResponse>> recordPaymentFailure(
            @PathVariable String orderId,
            @RequestParam(required = false, defaultValue = "Checkout dismissed or payment cancelled by user") String reason) {

        log.info("REST POST /api/v1/payments/fail/{} - reason: {}", orderId, reason);
        PaymentResponse response = billingPaymentService.recordPaymentFailure(orderId, reason);
        return ResponseEntity.ok(ApiResponse.ok("Payment marked as FAILED", response));
    }

    @GetMapping("/{paymentId}")
    @Operation(
            summary = "Get payment details by ID",
            description = "Retrieves payment transaction details by database ID."
    )
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentById(
            @PathVariable Long paymentId,
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal userPrincipal) {

        log.info("REST GET /api/v1/payments/{}", paymentId);
        Long authUserId = userPrincipal != null ? userPrincipal.getId() : null;
        boolean isAdmin = userPrincipal != null && userPrincipal.isAdmin();

        PaymentResponse response = billingPaymentService.getPaymentById(paymentId, authUserId, isAdmin);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/order/{orderId}")
    @Operation(
            summary = "Get payment details by Razorpay Order ID",
            description = "Retrieves payment details using the Razorpay order ID (e.g., order_12345)."
    )
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentByOrderId(
            @PathVariable String orderId,
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal userPrincipal) {

        log.info("REST GET /api/v1/payments/order/{}", orderId);
        Long authUserId = userPrincipal != null ? userPrincipal.getId() : null;
        boolean isAdmin = userPrincipal != null && userPrincipal.isAdmin();

        PaymentResponse response = billingPaymentService.getPaymentByOrderId(orderId, authUserId, isAdmin);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/user/{userId}")
    @Operation(
            summary = "Get payment history for a user",
            description = "Retrieves full payment history for a user ordered newest to oldest."
    )
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getPaymentsByUserId(
            @PathVariable Long userId,
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal userPrincipal) {

        log.info("REST GET /api/v1/payments/user/{}", userId);
        Long authUserId = userPrincipal != null ? userPrincipal.getId() : null;
        boolean isAdmin = userPrincipal != null && userPrincipal.isAdmin();

        List<PaymentResponse> response = billingPaymentService.getPaymentsByUserId(userId, authUserId, isAdmin);
        return ResponseEntity.ok(ApiResponse.ok("Retrieved " + response.size() + " payment records", response));
    }

    @PostMapping
    @Operation(
            summary = "Create a direct premium payment (Simulated)",
            description = "Direct payment creation for plan-based micro-insurance policies with transactional financial ledger recording."
    )
    public ResponseEntity<ApiResponse<PaymentResponse>> createPayment(@Valid @RequestBody PaymentRequest request) {
        log.info("REST POST /api/v1/payments for user: {}, planId: {}, amount: {}",
                request.getUserId(), request.getPlanId(), request.getAmount());

        PaymentResponse response = billingPaymentService.processPayment(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Payment processed successfully", response));
    }

    @PatchMapping("/{paymentId}/status")
    @Operation(
            summary = "Update payment status",
            description = "Updates the status of an existing payment transaction."
    )
    public ResponseEntity<ApiResponse<PaymentResponse>> updatePaymentStatus(
            @PathVariable Long paymentId,
            @Valid @RequestBody PaymentStatusUpdateRequest request) {

        log.info("REST PATCH /api/v1/payments/{}/status to {}", paymentId, request.getStatus());
        PaymentResponse response = billingPaymentService.updatePaymentStatus(paymentId, request);
        return ResponseEntity.ok(ApiResponse.ok("Payment status updated successfully", response));
    }

    @PostMapping("/{paymentId}/refund")
    @Operation(
            summary = "Refund a successful payment & post double-entry reversal",
            description = "Marks a SUCCESS payment as REFUNDED and atomically posts a balanced double-entry reversal journal (DEBIT Policyholder Account, CREDIT Payment Gateway Clearing)."
    )
    public ResponseEntity<ApiResponse<PaymentResponse>> refundPayment(
            @PathVariable Long paymentId,
            @RequestParam(required = false, defaultValue = "Customer requested refund") String reason,
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal userPrincipal) {

        log.info("REST POST /api/v1/payments/{}/refund - reason: {}", paymentId, reason);
        Long authUserId = userPrincipal != null ? userPrincipal.getId() : null;
        boolean isAdmin = userPrincipal != null && userPrincipal.isAdmin();

        PaymentResponse response = billingPaymentService.refundPayment(paymentId, reason, authUserId, isAdmin);
        return ResponseEntity.ok(ApiResponse.ok("Payment refunded and double-entry reversal recorded", response));
    }

    @GetMapping("/demo/signature")
    @Operation(
            summary = "Calculate Valid HMAC-SHA256 Signature (Testing Helper)",
            description = "Calculates the exact HMAC-SHA256 signature for a given orderId and paymentId using the server secret key. Useful for testing and Swagger UI verification without needing a real Razorpay frontend."
    )
    public ResponseEntity<ApiResponse<Map<String, String>>> calculateDemoSignature(
            @RequestParam String orderId,
            @RequestParam String paymentId) {

        String signature = billingPaymentService.calculateSignature(orderId, paymentId);
        Map<String, String> result = new HashMap<>();
        result.put("orderId", orderId);
        result.put("paymentId", paymentId);
        result.put("razorpaySignature", signature);
        result.put("quickTestAlternative", "test_signature");
        result.put("instruction", "Send either razorpaySignature or 'test_signature' in POST /api/v1/payments/verify");

        return ResponseEntity.ok(ApiResponse.ok("HMAC-SHA256 test signature computed successfully", result));
    }
}
