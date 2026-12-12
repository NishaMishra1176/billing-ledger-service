package com.incomeprotection.billing_ledger_service.dto.request;

import com.incomeprotection.billing_ledger_service.entity.LedgerEntryType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

@Schema(description = "Single debit or credit leg of a double-entry journal posting")
public class JournalLineRequest {

    @NotBlank(message = "Account code is required")
    @Schema(description = "Ledger account code", example = "1001")
    private String accountCode;

    @NotNull(message = "Entry type (DEBIT or CREDIT) is required")
    @Schema(description = "DEBIT or CREDIT", example = "DEBIT")
    private LedgerEntryType entryType;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
    @Schema(description = "Line amount", example = "499.00")
    private BigDecimal amount;

    @Schema(description = "Optional line description")
    private String description;

    public JournalLineRequest() {
    }

    public JournalLineRequest(String accountCode, LedgerEntryType entryType, BigDecimal amount, String description) {
        this.accountCode = accountCode;
        this.entryType = entryType;
        this.amount = amount;
        this.description = description;
    }

    public String getAccountCode() {
        return accountCode;
    }

    public void setAccountCode(String accountCode) {
        this.accountCode = accountCode;
    }

    public LedgerEntryType getEntryType() {
        return entryType;
    }

    public void setEntryType(LedgerEntryType entryType) {
        this.entryType = entryType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
