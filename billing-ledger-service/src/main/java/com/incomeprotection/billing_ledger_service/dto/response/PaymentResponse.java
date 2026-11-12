package com.incomeprotection.billing_ledger_service.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "Response payload representing a payment transaction")
public class PaymentResponse {

    @Schema(description = "Payment database ID", example = "1")
    private Long id;

    @Schema(description = "Transaction reference ID", example = "TXN-1731000000-A1B2C3D4")
    private String transactionId;

    @Schema(description = "User ID", example = "1")
    private Long userId;

    @Schema(description = "Subscription ID if linked to a subscription", example = "1")
    private Long subscriptionId;

    @Schema(description = "Policy ID if linked directly to a policy", example = "1")
    private Long policyId;

    @Schema(description = "Premium plan ID if linked to a demo plan", example = "1")
    private Long planId;

    @Schema(description = "Payment amount", example = "499.00")
    private BigDecimal amount;

    @Schema(description = "Currency code", example = "INR")
    private String currency;

    @Schema(description = "Payment method", example = "RAZORPAY")
    private String paymentMethod;

    @Schema(description = "Payment status", example = "SUCCESS")
    private String status;

    @Schema(description = "Razorpay Order ID", example = "order_OqX9z5LdGk1234")
    private String razorpayOrderId;

    @Schema(description = "Razorpay Payment ID", example = "pay_OqXA56T123456")
    private String razorpayPaymentId;

    @Schema(description = "Idempotency key", example = "IDEMP-123456")
    private String idempotencyKey;

    @Schema(description = "Reason for failure if payment failed")
    private String failureReason;

    @Schema(description = "Payment description / purpose")
    private String description;

    @Schema(description = "Whether this transaction was recorded in the financial ledger")
    private boolean ledgerRecorded;

    @Schema(description = "Associated financial ledger entry ID")
    private String ledgerEntryId;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Last updated timestamp")
    private LocalDateTime updatedAt;

    public PaymentResponse() {
    }

    public PaymentResponse(Long id, String transactionId, Long userId, Long planId,
                           BigDecimal amount, String currency, String paymentMethod,
                           String status, String idempotencyKey, String failureReason,
                           String description, boolean ledgerRecorded, String ledgerEntryId,
                           LocalDateTime createdAt, LocalDateTime updatedAt) {
        this(id, transactionId, userId, null, null, planId, amount, currency,
                paymentMethod, status, null, null, idempotencyKey, failureReason,
                description, ledgerRecorded, ledgerEntryId, createdAt, updatedAt);
    }

    public PaymentResponse(Long id, String transactionId, Long userId, Long subscriptionId,
                           Long policyId, Long planId, BigDecimal amount, String currency,
                           String paymentMethod, String status, String razorpayOrderId,
                           String razorpayPaymentId, String idempotencyKey, String failureReason,
                           String description, boolean ledgerRecorded, String ledgerEntryId,
                           LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.transactionId = transactionId;
        this.userId = userId;
        this.subscriptionId = subscriptionId;
        this.policyId = policyId;
        this.planId = planId;
        this.amount = amount;
        this.currency = currency;
        this.paymentMethod = paymentMethod;
        this.status = status;
        this.razorpayOrderId = razorpayOrderId;
        this.razorpayPaymentId = razorpayPaymentId;
        this.idempotencyKey = idempotencyKey;
        this.failureReason = failureReason;
        this.description = description;
        this.ledgerRecorded = ledgerRecorded;
        this.ledgerEntryId = ledgerEntryId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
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

    public Long getPlanId() {
        return planId;
    }

    public void setPlanId(Long planId) {
        this.planId = planId;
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

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRazorpayOrderId() {
        return razorpayOrderId;
    }

    public void setRazorpayOrderId(String razorpayOrderId) {
        this.razorpayOrderId = razorpayOrderId;
    }

    public String getRazorpayPaymentId() {
        return razorpayPaymentId;
    }

    public void setRazorpayPaymentId(String razorpayPaymentId) {
        this.razorpayPaymentId = razorpayPaymentId;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isLedgerRecorded() {
        return ledgerRecorded;
    }

    public void setLedgerRecorded(boolean ledgerRecorded) {
        this.ledgerRecorded = ledgerRecorded;
    }

    public String getLedgerEntryId() {
        return ledgerEntryId;
    }

    public void setLedgerEntryId(String ledgerEntryId) {
        this.ledgerEntryId = ledgerEntryId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
