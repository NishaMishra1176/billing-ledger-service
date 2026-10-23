package com.incomeprotection.billing_ledger_service.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class PremiumCalculationRequest {

    private Long planId;

    private String planCode;

    @NotNull(message = "Monthly income is required")
    @DecimalMin(value = "0.01", message = "Monthly income must be greater than 0")
    private BigDecimal monthlyIncome;

    private Integer tenureMonths = 1;

    private String employmentType = "GIG_WORKER";

    public PremiumCalculationRequest() {
    }

    public PremiumCalculationRequest(Long planId, String planCode, BigDecimal monthlyIncome,
                                     Integer tenureMonths, String employmentType) {
        this.planId = planId;
        this.planCode = planCode;
        this.monthlyIncome = monthlyIncome;
        this.tenureMonths = (tenureMonths != null && tenureMonths > 0) ? tenureMonths : 1;
        this.employmentType = employmentType != null ? employmentType : "GIG_WORKER";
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

    public BigDecimal getMonthlyIncome() {
        return monthlyIncome;
    }

    public void setMonthlyIncome(BigDecimal monthlyIncome) {
        this.monthlyIncome = monthlyIncome;
    }

    public Integer getTenureMonths() {
        return tenureMonths;
    }

    public void setTenureMonths(Integer tenureMonths) {
        this.tenureMonths = tenureMonths;
    }

    public String getEmploymentType() {
        return employmentType;
    }

    public void setEmploymentType(String employmentType) {
        this.employmentType = employmentType;
    }
}
