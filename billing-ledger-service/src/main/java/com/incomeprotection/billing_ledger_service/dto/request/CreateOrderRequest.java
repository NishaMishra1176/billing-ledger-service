package com.incomeprotection.billing_ledger_service.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Schema(description = "Request payload to create a Razorpay payment order for insurance premiums")
public class CreateOrderRequest {

    @Schema(description = "User ID making the payment", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "User ID is required")
    private Long userId;

    @Schema(description = "Subscription ID (optional if paying for a specific policy subscription)", example = "1")
    private Long subscriptionId;

    @Schema(description = "Policy ID (optional if paying directly)", example = "1")
    private Long policyId;

    @Schema(description = "Amount in INR to charge for premium", example = "499.00", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "1.00", message = "Amount must be greater than or equal to 1.00 INR")
    private BigDecimal amount;

    @Schema(description = "Currency code", example = "INR")
    private String currency = "INR";

    @Schema(description = "Payment description / purpose", example = "Monthly Premium for Income Shield Policy")
    private String description;

    @Schema(description = "Optional idempotency key to prevent duplicate orders", example = "ORD-KEY-987654")
    private String idempotencyKey;

    public CreateOrderRequest() {
    }

    public CreateOrderRequest(Long userId, Long subscriptionId, Long policyId,
                              BigDecimal amount, String currency, String description,
                              String idempotencyKey) {
        this.userId = userId;
        this.subscriptionId = subscriptionId;
        this.policyId = policyId;
        this.amount = amount;
        this.currency = currency != null ? currency : "INR";
        this.description = description;
        this.idempotencyKey = idempotencyKey;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getSubscriptionId() {
        return subscriptionId;
    }

    public void setSubscriptionId(Long subscriptionId) {
        this.subscriptionId = subscriptionId;
    }

    public Long getPolicyId() {
        return policyId;
    }

    public void setPolicyId(Long policyId) {
        this.policyId = policyId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }
}
