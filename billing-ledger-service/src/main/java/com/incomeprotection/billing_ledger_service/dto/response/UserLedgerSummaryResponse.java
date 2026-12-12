package com.incomeprotection.billing_ledger_service.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.List;

@Schema(description = "User financial ledger balance summary and statement")
public class UserLedgerSummaryResponse {

    private Long userId;
    private String accountCode;
    private String currency;
    private BigDecimal currentBalance;
    private BigDecimal totalCredits;
    private BigDecimal totalDebits;
    private int entryCount;
    private List<LedgerEntryResponse> entries;

    public UserLedgerSummaryResponse() {
    }

    public UserLedgerSummaryResponse(Long userId, String accountCode, String currency,
                                     BigDecimal currentBalance, BigDecimal totalCredits,
                                     BigDecimal totalDebits, int entryCount,
                                     List<LedgerEntryResponse> entries) {
        this.userId = userId;
        this.accountCode = accountCode;
        this.currency = currency;
        this.currentBalance = currentBalance;
        this.totalCredits = totalCredits;
        this.totalDebits = totalDebits;
        this.entryCount = entryCount;
        this.entries = entries;
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getAccountCode() { return accountCode; }
    public void setAccountCode(String accountCode) { this.accountCode = accountCode; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public BigDecimal getCurrentBalance() { return currentBalance; }
    public void setCurrentBalance(BigDecimal currentBalance) { this.currentBalance = currentBalance; }
    public BigDecimal getTotalCredits() { return totalCredits; }
    public void setTotalCredits(BigDecimal totalCredits) { this.totalCredits = totalCredits; }
    public BigDecimal getTotalDebits() { return totalDebits; }
    public void setTotalDebits(BigDecimal totalDebits) { this.totalDebits = totalDebits; }
    public int getEntryCount() { return entryCount; }
    public void setEntryCount(int entryCount) { this.entryCount = entryCount; }
    public List<LedgerEntryResponse> getEntries() { return entries; }
    public void setEntries(List<LedgerEntryResponse> entries) { this.entries = entries; }
}
