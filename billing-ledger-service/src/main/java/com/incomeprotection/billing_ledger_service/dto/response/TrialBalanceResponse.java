package com.incomeprotection.billing_ledger_service.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Platform-wide double-entry trial balance verifying Total Debits == Total Credits")
public class TrialBalanceResponse {

    private LocalDateTime asOf;
    private String currency;
    private BigDecimal totalDebits;
    private BigDecimal totalCredits;
    private boolean balanced;
    private int accountCount;
    private List<TrialBalanceAccountItem> accounts;

    public TrialBalanceResponse() {
    }

    public TrialBalanceResponse(LocalDateTime asOf, String currency, BigDecimal totalDebits,
                                BigDecimal totalCredits, boolean balanced, int accountCount,
                                List<TrialBalanceAccountItem> accounts) {
        this.asOf = asOf;
        this.currency = currency;
        this.totalDebits = totalDebits;
        this.totalCredits = totalCredits;
        this.balanced = balanced;
        this.accountCount = accountCount;
        this.accounts = accounts;
    }

    public LocalDateTime getAsOf() { return asOf; }
    public void setAsOf(LocalDateTime asOf) { this.asOf = asOf; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public BigDecimal getTotalDebits() { return totalDebits; }
    public void setTotalDebits(BigDecimal totalDebits) { this.totalDebits = totalDebits; }
    public BigDecimal getTotalCredits() { return totalCredits; }
    public void setTotalCredits(BigDecimal totalCredits) { this.totalCredits = totalCredits; }
    public boolean isBalanced() { return balanced; }
    public void setBalanced(boolean balanced) { this.balanced = balanced; }
    public int getAccountCount() { return accountCount; }
    public void setAccountCount(int accountCount) { this.accountCount = accountCount; }
    public List<TrialBalanceAccountItem> getAccounts() { return accounts; }
    public void setAccounts(List<TrialBalanceAccountItem> accounts) { this.accounts = accounts; }
}
