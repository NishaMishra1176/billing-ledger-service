package com.incomeprotection.billing_ledger_service.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Single account row in the double-entry trial balance")
public class TrialBalanceAccountItem {

    private String accountCode;
    private String accountName;
    private String accountType;
    private String normalBalance;
    private BigDecimal totalDebits;
    private BigDecimal totalCredits;
    private BigDecimal netBalance;

    public TrialBalanceAccountItem() {
    }

    public TrialBalanceAccountItem(String accountCode, String accountName, String accountType,
                                   String normalBalance, BigDecimal totalDebits,
                                   BigDecimal totalCredits, BigDecimal netBalance) {
        this.accountCode = accountCode;
        this.accountName = accountName;
        this.accountType = accountType;
        this.normalBalance = normalBalance;
        this.totalDebits = totalDebits;
        this.totalCredits = totalCredits;
        this.netBalance = netBalance;
    }

    public String getAccountCode() { return accountCode; }
    public void setAccountCode(String accountCode) { this.accountCode = accountCode; }
    public String getAccountName() { return accountName; }
    public void setAccountName(String accountName) { this.accountName = accountName; }
    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }
    public String getNormalBalance() { return normalBalance; }
    public void setNormalBalance(String normalBalance) { this.normalBalance = normalBalance; }
    public BigDecimal getTotalDebits() { return totalDebits; }
    public void setTotalDebits(BigDecimal totalDebits) { this.totalDebits = totalDebits; }
    public BigDecimal getTotalCredits() { return totalCredits; }
    public void setTotalCredits(BigDecimal totalCredits) { this.totalCredits = totalCredits; }
    public BigDecimal getNetBalance() { return netBalance; }
    public void setNetBalance(BigDecimal netBalance) { this.netBalance = netBalance; }
}
