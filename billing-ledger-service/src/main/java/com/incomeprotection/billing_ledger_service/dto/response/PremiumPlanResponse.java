package com.incomeprotection.billing_ledger_service.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PremiumPlanResponse {

    private Long id;
    private String planCode;
    private String name;
    private String description;
    private BigDecimal basePremium;
    private BigDecimal coverageAmount;
    private Integer durationDays;
    private BigDecimal minIncome;
    private BigDecimal maxIncome;
    private BigDecimal dailyBenefitAmount;
    private Integer waitingPeriodDays;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public PremiumPlanResponse() {
    }

    public PremiumPlanResponse(Long id, String planCode, String name, String description,
                               BigDecimal basePremium, BigDecimal coverageAmount, Integer durationDays,
                               BigDecimal minIncome, BigDecimal maxIncome, BigDecimal dailyBenefitAmount,
                               Integer waitingPeriodDays, boolean active, LocalDateTime createdAt,
                               LocalDateTime updatedAt) {
        this.id = id;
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
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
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
