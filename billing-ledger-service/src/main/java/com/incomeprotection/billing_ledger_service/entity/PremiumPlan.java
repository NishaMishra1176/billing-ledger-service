package com.incomeprotection.billing_ledger_service.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "premium_plans", uniqueConstraints = {
        @UniqueConstraint(columnNames = "plan_code")
})
public class PremiumPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "plan_code", nullable = false, unique = true, length = 50)
    private String planCode;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(name = "base_premium", nullable = false, precision = 10, scale = 2)
    private BigDecimal basePremium;

    @Column(name = "coverage_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal coverageAmount;

    @Column(name = "duration_days", nullable = false)
    private Integer durationDays;

    @Column(name = "min_income", nullable = false, precision = 10, scale = 2)
    private BigDecimal minIncome;

    @Column(name = "max_income", nullable = false, precision = 10, scale = 2)
    private BigDecimal maxIncome;

    @Column(name = "daily_benefit_amount", precision = 10, scale = 2)
    private BigDecimal dailyBenefitAmount;

    @Column(name = "waiting_period_days")
    private Integer waitingPeriodDays;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public PremiumPlan() {
    }

    public PremiumPlan(String planCode, String name, String description, BigDecimal basePremium,
                       BigDecimal coverageAmount, Integer durationDays, BigDecimal minIncome,
                       BigDecimal maxIncome, BigDecimal dailyBenefitAmount, Integer waitingPeriodDays,
                       boolean active) {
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
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PremiumPlan that = (PremiumPlan) o;
        return Objects.equals(id, that.id) || Objects.equals(planCode, that.planCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(planCode);
    }
}
