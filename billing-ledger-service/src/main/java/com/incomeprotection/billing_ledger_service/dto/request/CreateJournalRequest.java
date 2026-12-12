package com.incomeprotection.billing_ledger_service.dto.request;

import com.incomeprotection.billing_ledger_service.entity.LedgerReferenceType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

@Schema(description = "Request to post a balanced double-entry journal transaction")
public class CreateJournalRequest {

    @Schema(description = "Optional idempotency transaction ID; auto-generated if omitted")
    private String transactionId;

    @Schema(description = "Reference type", example = "ADJUSTMENT")
    private LedgerReferenceType referenceType = LedgerReferenceType.ADJUSTMENT;

    @Schema(description = "Optional user ID associated with the journal")
    private Long userId;

    @Schema(description = "Optional subscription ID associated with the journal")
    private Long subscriptionId;

    @Schema(description = "Currency code", example = "INR")
    private String currency = "INR";

    @NotBlank(message = "Journal description is required")
    @Schema(description = "Audit description for the journal entry", example = "Manual premium adjustment")
    private String description;

    @NotEmpty(message = "Journal lines are required")
    @Size(min = 2, message = "Double-entry journal requires at least 2 lines (one DEBIT and one CREDIT)")
    @Valid
    @Schema(description = "Balanced debit and credit lines")
    private List<JournalLineRequest> lines;

    public CreateJournalRequest() {
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public LedgerReferenceType getReferenceType() {
        return referenceType;
    }

    public void setReferenceType(LedgerReferenceType referenceType) {
        this.referenceType = referenceType;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getSubscriptionId() {
        return subscriptionId;
    }

    public void setSubscriptionId(Long subscriptionId) {
        this.subscriptionId = subscriptionId;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<JournalLineRequest> getLines() {
        return lines;
    }

    public void setLines(List<JournalLineRequest> lines) {
        this.lines = lines;
    }
}
