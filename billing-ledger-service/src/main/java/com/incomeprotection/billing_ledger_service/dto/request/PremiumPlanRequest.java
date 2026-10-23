package com.incomeprotection.billing_ledger_service.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class PremiumPlanRequest {

    @NotBlank(message = "Plan code is required")
    private String planCode;

    @NotBlank(message = "Plan name is required")
    private String name;

    private String description;

    @NotNull(message = "Base premium is required")
    @DecimalMin(value = "0.01", message = "Base premium must be greater than 0")
    private BigDecimal basePremium;

    @NotNull(message = "Coverage amount is required")
    @DecimalMin(value = "1.00", message = "Coverage amount must be greater than 0")
    private BigDecimal coverageAmount;

    @NotNull(message = "Duration in days is required")
    @Min(value = 1, message = "Duration must be at least 1 day")
    private Integer durationDays;

    @NotNull(message = "Minimum income is required")
    @DecimalMin(value = "0.00", message = "Minimum income cannot be negative")
    private BigDecimal minIncome;

    @NotNull(message = "Maximum income is required")
    @DecimalMin(value = "0.01", message = "Maximum income must be greater than 0")
    private BigDecimal maxIncome;

    private BigDecimal dailyBenefitAmount;

    private Integer waitingPeriodDays;

    private Boolean active = true;

    public PremiumPlanRequest() {
    }

    public PremiumPlanRequest(String planCode, String name, String description,
                              BigDecimal basePremium, BigDecimal coverageAmount,
                              Integer durationDays, BigDecimal minIncome,
                              BigDecimal maxIncome, BigDecimal dailyBenefitAmount,
                              Integer waitingPeriodDays, Boolean active) {
        this.planCode = planCode;
        this.name = name;
        this.description = description;
        this.basePremium = basePremium;
        this.coverageAmount = coverageAmount;
        this.durationDays = durationDays;
        this.minIncome = minIncome;
        this.maxIncome = maxIncome;
        this.dailyBenefitAmount = dailyBenefitAmount;
        this.waitingPeriodDays = waitingPeriodDays;
        this.active = active != null ? active : true;
    }

    public String getPlanCode() {
        return planCode;
    }

    public void setPlanCode(String planCode) {
        this.planCode = planCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getBasePremium() {
        return basePremium;
    }

    public void setBasePremium(BigDecimal basePremium) {
        this.basePremium = basePremium;
    }

    public BigDecimal getCoverageAmount() {
        return coverageAmount;
    }

    public void setCoverageAmount(BigDecimal coverageAmount) {
        this.coverageAmount = coverageAmount;
    }

    public Integer getDurationDays() {
        return durationDays;
    }

    public void setDurationDays(Integer durationDays) {
        this.durationDays = durationDays;
    }

    public BigDecimal getMinIncome() {
        return minIncome;
    }

    public void setMinIncome(BigDecimal minIncome) {
        this.minIncome = minIncome;
    }

    public BigDecimal getMaxIncome() {
        return maxIncome;
    }

    public void setMaxIncome(BigDecimal maxIncome) {
        this.maxIncome = maxIncome;
    }

    public BigDecimal getDailyBenefitAmount() {
        return dailyBenefitAmount;
    }

    public void setDailyBenefitAmount(BigDecimal dailyBenefitAmount) {
        this.dailyBenefitAmount = dailyBenefitAmount;
    }

    public Integer getWaitingPeriodDays() {
        return waitingPeriodDays;
    }

    public void setWaitingPeriodDays(Integer waitingPeriodDays) {
        this.waitingPeriodDays = waitingPeriodDays;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
