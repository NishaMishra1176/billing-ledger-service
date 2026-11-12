package com.incomeprotection.billing_ledger_service.controller;

import com.incomeprotection.billing_ledger_service.dto.request.CancelSubscriptionRequest;
import com.incomeprotection.billing_ledger_service.dto.request.CreateSubscriptionRequest;
import com.incomeprotection.billing_ledger_service.dto.response.ApiResponse;
import com.incomeprotection.billing_ledger_service.dto.response.SubscriptionResponse;
import com.incomeprotection.billing_ledger_service.entity.SubscriptionStatus;
import com.incomeprotection.billing_ledger_service.security.UserPrincipal;
import com.incomeprotection.billing_ledger_service.service.SubscriptionService;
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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/v1/subscriptions", "/api/v1/billing/subscriptions"})
@Tag(name = "Subscription Management", description = "Endpoints for creating and managing insurance policy subscriptions, tracking billing cycles, and subscription lifecycles")
@SecurityRequirement(name = "bearerAuth")
public class SubscriptionController {

    private static final Logger log = LoggerFactory.getLogger(SubscriptionController.class);

    private final SubscriptionService subscriptionService;

    @Autowired
    public SubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @PostMapping
    @Operation(
            summary = "Create an insurance policy subscription",
            description = "Creates a new monthly policy subscription for a user. Automatically calculates monthly premium, sets subscription start date, and schedules next billing date (1 month after start date)."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Subscription created successfully",
                    content = @Content(schema = @Schema(implementation = SubscriptionResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid subscription request"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<ApiResponse<SubscriptionResponse>> createSubscription(
            @Valid @RequestBody CreateSubscriptionRequest request,
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal userPrincipal) {

        log.info("REST POST /api/v1/subscriptions for userId: {}, policyId: {}", request.getUserId(), request.getPolicyId());

        Long authUserId = userPrincipal != null ? userPrincipal.getId() : null;
        boolean isAdmin = userPrincipal != null && userPrincipal.isAdmin();

        SubscriptionResponse response = subscriptionService.createSubscription(request, authUserId, isAdmin);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Subscription created successfully", response));
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "View subscription details by ID",
            description = "Retrieves complete details of a specific policy subscription, including status, next billing date, monthly premium, and coverage details."
    )
    public ResponseEntity<ApiResponse<SubscriptionResponse>> getSubscriptionById(
            @PathVariable Long id,
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal userPrincipal) {

        log.info("REST GET /api/v1/subscriptions/{}", id);
        Long authUserId = userPrincipal != null ? userPrincipal.getId() : null;
        boolean isAdmin = userPrincipal != null && userPrincipal.isAdmin();

        SubscriptionResponse response = subscriptionService.getSubscriptionById(id, authUserId, isAdmin);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/user/{userId}")
    @Operation(
            summary = "View user subscriptions",
            description = "Retrieves all subscriptions for a given user. Supports optional status filtering (ACTIVE, PENDING, CANCELLED, EXPIRED, PAYMENT_FAILED)."
    )
    public ResponseEntity<ApiResponse<List<SubscriptionResponse>>> getUserSubscriptions(
            @PathVariable Long userId,
            @RequestParam(required = false) SubscriptionStatus status,
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal userPrincipal) {

        log.info("REST GET /api/v1/subscriptions/user/{} with status filter: {}", userId, status);
        Long authUserId = userPrincipal != null ? userPrincipal.getId() : null;
        boolean isAdmin = userPrincipal != null && userPrincipal.isAdmin();

        List<SubscriptionResponse> response = subscriptionService.getSubscriptionsByUserId(userId, status, authUserId, isAdmin);
        return ResponseEntity.ok(ApiResponse.ok("Retrieved " + response.size() + " subscriptions", response));
    }

    @GetMapping("/user/{userId}/active")
    @Operation(
            summary = "View active subscriptions for a user",
            description = "Retrieves currently active policy subscriptions for a given user."
    )
    public ResponseEntity<ApiResponse<List<SubscriptionResponse>>> getActiveSubscriptions(
            @PathVariable Long userId,
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal userPrincipal) {

        log.info("REST GET /api/v1/subscriptions/user/{}/active", userId);
        Long authUserId = userPrincipal != null ? userPrincipal.getId() : null;
        boolean isAdmin = userPrincipal != null && userPrincipal.isAdmin();

        List<SubscriptionResponse> response = subscriptionService.getActiveSubscriptions(userId, authUserId, isAdmin);
        return ResponseEntity.ok(ApiResponse.ok("Retrieved " + response.size() + " active subscriptions", response));
    }

    @GetMapping("/user/{userId}/expired")
    @Operation(
            summary = "View expired subscriptions for a user",
            description = "Retrieves past or expired policy subscriptions for a given user."
    )
    public ResponseEntity<ApiResponse<List<SubscriptionResponse>>> getExpiredSubscriptions(
            @PathVariable Long userId,
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal userPrincipal) {

        log.info("REST GET /api/v1/subscriptions/user/{}/expired", userId);
        Long authUserId = userPrincipal != null ? userPrincipal.getId() : null;
        boolean isAdmin = userPrincipal != null && userPrincipal.isAdmin();

        List<SubscriptionResponse> response = subscriptionService.getExpiredSubscriptions(userId, authUserId, isAdmin);
        return ResponseEntity.ok(ApiResponse.ok("Retrieved " + response.size() + " expired subscriptions", response));
    }

    @PostMapping("/{id}/cancel")
    @Operation(
            summary = "Cancel a subscription",
            description = "Cancels an active subscription. Updates status to CANCELLED and dispatches cancellation email notification to user."
    )
    public ResponseEntity<ApiResponse<SubscriptionResponse>> cancelSubscription(
            @PathVariable Long id,
            @RequestBody(required = false) CancelSubscriptionRequest request,
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal userPrincipal) {

        log.info("REST POST /api/v1/subscriptions/{}/cancel", id);
        Long authUserId = userPrincipal != null ? userPrincipal.getId() : null;
        boolean isAdmin = userPrincipal != null && userPrincipal.isAdmin();
        String reason = request != null ? request.getReason() : "Requested by user";

        SubscriptionResponse response = subscriptionService.cancelSubscription(id, reason, authUserId, isAdmin);
        return ResponseEntity.ok(ApiResponse.ok("Subscription cancelled successfully", response));
    }

    @GetMapping("/all")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or hasAuthority('ADMIN')")
    @Operation(
            summary = "Admin: View all subscriptions",
            description = "Admin-only endpoint to view all user subscriptions across the entire microservice."
    )
    public ResponseEntity<ApiResponse<List<SubscriptionResponse>>> getAllSubscriptions() {
        log.info("REST GET /api/v1/subscriptions/all (Admin)");
        List<SubscriptionResponse> response = subscriptionService.getAllSubscriptions();
        return ResponseEntity.ok(ApiResponse.ok("Retrieved " + response.size() + " total subscriptions", response));
    }
}
