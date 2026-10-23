package com.incomeprotection.billing_ledger_service.dto.response;

import java.math.BigDecimal;

public class PremiumCalculationResponse {

    private Long planId;
    private String planCode;
    private String planName;
    private BigDecimal monthlyIncome;
    private String incomeBracket;
    private BigDecimal basePremium;
    private BigDecimal incomeMultiplier;
    private BigDecimal adjustedMonthlyPremium;
    private Integer tenureMonths;
    private BigDecimal tenureDiscountPercent;
    private BigDecimal tenureDiscountAmount;
    private BigDecimal subtotal;
    private BigDecimal taxPercent;
    private BigDecimal taxAmount;
    private BigDecimal finalPremium;
    private BigDecimal coverageAmount;
    private BigDecimal dailyBenefitAmount;
    private Integer waitingPeriodDays;
    private String calculationSummary;

    public PremiumCalculationResponse() {
    }

    public PremiumCalculationResponse(Long planId, String planCode, String planName,
                                      BigDecimal monthlyIncome, String incomeBracket,
                                      BigDecimal basePremium, BigDecimal incomeMultiplier,
                                      BigDecimal adjustedMonthlyPremium, Integer tenureMonths,
                                      BigDecimal tenureDiscountPercent, BigDecimal tenureDiscountAmount,
                                      BigDecimal subtotal, BigDecimal taxPercent, BigDecimal taxAmount,
                                      BigDecimal finalPremium, BigDecimal coverageAmount,
                                      BigDecimal dailyBenefitAmount, Integer waitingPeriodDays,
                                      String calculationSummary) {
        this.planId = planId;
        this.planCode = planCode;
        this.planName = planName;
        this.monthlyIncome = monthlyIncome;
        this.incomeBracket = incomeBracket;
        this.basePremium = basePremium;
        this.incomeMultiplier = incomeMultiplier;
        this.adjustedMonthlyPremium = adjustedMonthlyPremium;
        this.tenureMonths = tenureMonths;
        this.tenureDiscountPercent = tenureDiscountPercent;
        this.tenureDiscountAmount = tenureDiscountAmount;
        this.subtotal = subtotal;
        this.taxPercent = taxPercent;
        this.taxAmount = taxAmount;
        this.finalPremium = finalPremium;
        this.coverageAmount = coverageAmount;
        this.dailyBenefitAmount = dailyBenefitAmount;
        this.waitingPeriodDays = waitingPeriodDays;
        this.calculationSummary = calculationSummary;
    }

    public Long getPlanId() {
        return planId;
    }

    public void setPlanId(Long planId) {
        this.planId = planId;
    }

    public String getPlanCode() {
        return planCode;
    }

    public void setPlanCode(String planCode) {
        this.planCode = planCode;
    }

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public BigDecimal getMonthlyIncome() {
        return monthlyIncome;
    }

    public void setMonthlyIncome(BigDecimal monthlyIncome) {
        this.monthlyIncome = monthlyIncome;
    }

    public String getIncomeBracket() {
        return incomeBracket;
    }

    public void setIncomeBracket(String incomeBracket) {
        this.incomeBracket = incomeBracket;
    }

    public BigDecimal getBasePremium() {
        return basePremium;
    }

    public void setBasePremium(BigDecimal basePremium) {
        this.basePremium = basePremium;
    }

    public BigDecimal getIncomeMultiplier() {
        return incomeMultiplier;
    }

    public void setIncomeMultiplier(BigDecimal incomeMultiplier) {
        this.incomeMultiplier = incomeMultiplier;
    }

    public BigDecimal getAdjustedMonthlyPremium() {
        return adjustedMonthlyPremium;
    }

    public void setAdjustedMonthlyPremium(BigDecimal adjustedMonthlyPremium) {
        this.adjustedMonthlyPremium = adjustedMonthlyPremium;
    }

    public Integer getTenureMonths() {
        return tenureMonths;
    }

    public void setTenureMonths(Integer tenureMonths) {
        this.tenureMonths = tenureMonths;
    }

    public BigDecimal getTenureDiscountPercent() {
        return tenureDiscountPercent;
    }

    public void setTenureDiscountPercent(BigDecimal tenureDiscountPercent) {
        this.tenureDiscountPercent = tenureDiscountPercent;
    }

    public BigDecimal getTenureDiscountAmount() {
        return tenureDiscountAmount;
    }

    public void setTenureDiscountAmount(BigDecimal tenureDiscountAmount) {
        this.tenureDiscountAmount = tenureDiscountAmount;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getTaxPercent() {
        return taxPercent;
    }

    public void setTaxPercent(BigDecimal taxPercent) {
        this.taxPercent = taxPercent;
    }

    public BigDecimal getTaxAmount() {
        return taxAmount;
    }

    public void setTaxAmount(BigDecimal taxAmount) {
        this.taxAmount = taxAmount;
    }

    public BigDecimal getFinalPremium() {
        return finalPremium;
    }

    public void setFinalPremium(BigDecimal finalPremium) {
        this.finalPremium = finalPremium;
    }

    public BigDecimal getCoverageAmount() {
        return coverageAmount;
    }

    public void setCoverageAmount(BigDecimal coverageAmount) {
        this.coverageAmount = coverageAmount;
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

    public String getCalculationSummary() {
        return calculationSummary;
    }

    public void setCalculationSummary(String calculationSummary) {
        this.calculationSummary = calculationSummary;
    }
}
