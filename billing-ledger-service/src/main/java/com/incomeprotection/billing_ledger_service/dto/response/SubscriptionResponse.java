package com.incomeprotection.billing_ledger_service.dto.response;

import com.incomeprotection.billing_ledger_service.entity.SubscriptionStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "Response payload representing an insurance policy subscription")
public class SubscriptionResponse {

    @Schema(description = "Unique subscription database ID", example = "1")
    private Long id;

    @Schema(description = "Formatted subscription number", example = "SUB-20261107-ABCD12")
    private String subscriptionNumber;

    @Schema(description = "User ID subscriber", example = "1")
    private Long userId;

    @Schema(description = "Policy ID", example = "1")
    private Long policyId;

    @Schema(description = "Policy name", example = "Gig Worker Income Shield")
    private String policyName;

    @Schema(description = "Monthly premium amount in INR", example = "250.00")
    private BigDecimal monthlyPremium;

    @Schema(description = "Coverage benefit amount", example = "30000.00")
    private BigDecimal coverageAmount;

    @Schema(description = "Billing cycle", example = "MONTHLY")
    private String billingCycle;

    @Schema(description = "Subscription start date", example = "2026-11-07")
    private LocalDate startDate;

    @Schema(description = "Next monthly premium billing date", example = "2026-12-07")
    private LocalDate nextBillingDate;

    @Schema(description = "Subscription expiry date", example = "2027-11-07")
    private LocalDate endDate;

    @Schema(description = "Current subscription status", example = "ACTIVE")
    private SubscriptionStatus status;

    @Schema(description = "Auto-renew status", example = "true")
    private boolean autoRenew;

    @Schema(description = "Cancellation reason if cancelled", example = "Job change")
    private String cancellationReason;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;

    public SubscriptionResponse() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSubscriptionNumber() {
        return subscriptionNumber;
    }

    public void setSubscriptionNumber(String subscriptionNumber) {
        this.subscriptionNumber = subscriptionNumber;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getPolicyId() {
        return policyId;
    }

    public void setPolicyId(Long policyId) {
        this.policyId = policyId;
    }

    public String getPolicyName() {
        return policyName;
    }

    public void setPolicyName(String policyName) {
        this.policyName = policyName;
    }

    public BigDecimal getMonthlyPremium() {
        return monthlyPremium;
    }

    public void setMonthlyPremium(BigDecimal monthlyPremium) {
        this.monthlyPremium = monthlyPremium;
    }

    public BigDecimal getCoverageAmount() {
        return coverageAmount;
    }

    public void setCoverageAmount(BigDecimal coverageAmount) {
        this.coverageAmount = coverageAmount;
    }

    public String getBillingCycle() {
        return billingCycle;
    }

    public void setBillingCycle(String billingCycle) {
        this.billingCycle = billingCycle;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getNextBillingDate() {
        return nextBillingDate;
    }

    public void setNextBillingDate(LocalDate nextBillingDate) {
        this.nextBillingDate = nextBillingDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public SubscriptionStatus getStatus() {
        return status;
    }

    public void setStatus(SubscriptionStatus status) {
        this.status = status;
    }

    public boolean isAutoRenew() {
        return autoRenew;
    }

    public void setAutoRenew(boolean autoRenew) {
        this.autoRenew = autoRenew;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public void setCancellationReason(String cancellationReason) {
        this.cancellationReason = cancellationReason;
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
