package com.incomeprotection.billing_ledger_service.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Request to create an insurance policy subscription")
public class CreateSubscriptionRequest {

    @Schema(description = "User ID subscribing to the policy", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "User ID is required")
    private Long userId;

    @Schema(description = "Policy ID to subscribe to", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Policy ID is required")
    private Long policyId;

    @Schema(description = "Policy name", example = "Gig Worker Income Shield")
    private String policyName;

    @Schema(description = "Optional custom monthly premium amount. If omitted, will be calculated dynamically from policy.", example = "250.00")
    @DecimalMin(value = "1.00", message = "Premium amount must be greater than or equal to 1.00")
    private BigDecimal premiumAmount;

    @Schema(description = "Coverage benefit amount", example = "30000.00")
    private BigDecimal coverageAmount;

    @Schema(description = "Duration in months", example = "12")
    private Integer durationMonths = 12;

    @Schema(description = "Subscription start date (defaults to today)", example = "2026-11-07")
    private LocalDate startDate;

    @Schema(description = "Whether to enable auto-renewal for monthly premiums", example = "true")
    private Boolean autoRenew = true;

    public CreateSubscriptionRequest() {
    }

    public CreateSubscriptionRequest(Long userId, Long policyId, String policyName,
                                   BigDecimal premiumAmount, BigDecimal coverageAmount,
                                   Integer durationMonths, LocalDate startDate, Boolean autoRenew) {
        this.userId = userId;
        this.policyId = policyId;
        this.policyName = policyName;
        this.premiumAmount = premiumAmount;
        this.coverageAmount = coverageAmount;
        this.durationMonths = durationMonths != null ? durationMonths : 12;
        this.startDate = startDate != null ? startDate : LocalDate.now();
        this.autoRenew = autoRenew != null ? autoRenew : true;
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

    public BigDecimal getPremiumAmount() {
        return premiumAmount;
    }

    public void setPremiumAmount(BigDecimal premiumAmount) {
        this.premiumAmount = premiumAmount;
    }

    public BigDecimal getCoverageAmount() {
        return coverageAmount;
    }

    public void setCoverageAmount(BigDecimal coverageAmount) {
        this.coverageAmount = coverageAmount;
    }

    public Integer getDurationMonths() {
        return durationMonths;
    }

    public void setDurationMonths(Integer durationMonths) {
        this.durationMonths = durationMonths;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public Boolean getAutoRenew() {
        return autoRenew;
    }

    public void setAutoRenew(Boolean autoRenew) {
        this.autoRenew = autoRenew;
    }
}
