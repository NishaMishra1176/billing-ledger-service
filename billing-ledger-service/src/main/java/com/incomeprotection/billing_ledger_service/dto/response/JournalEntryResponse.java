package com.incomeprotection.billing_ledger_service.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Balanced double-entry journal entry with all debit and credit legs")
public class JournalEntryResponse {

    private Long id;
    private String journalNumber;
    private String transactionId;
    private String referenceType;
    private Long paymentId;
    private Long subscriptionId;
    private Long userId;
    private BigDecimal totalDebit;
    private BigDecimal totalCredit;
    private boolean balanced;
    private String currency;
    private String status;
    private String description;
    private LocalDateTime createdAt;
    private List<LedgerEntryResponse> entries;

    public JournalEntryResponse() {
    }

    public JournalEntryResponse(Long id, String journalNumber, String transactionId, String referenceType,
                                Long paymentId, Long subscriptionId, Long userId, BigDecimal totalDebit,
                                BigDecimal totalCredit, boolean balanced, String currency, String status,
                                String description, LocalDateTime createdAt, List<LedgerEntryResponse> entries) {
        this.id = id;
        this.journalNumber = journalNumber;
        this.transactionId = transactionId;
        this.referenceType = referenceType;
        this.paymentId = paymentId;
        this.subscriptionId = subscriptionId;
        this.userId = userId;
        this.totalDebit = totalDebit;
        this.totalCredit = totalCredit;
        this.balanced = balanced;
        this.currency = currency;
        this.status = status;
        this.description = description;
        this.createdAt = createdAt;
        this.entries = entries;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getJournalNumber() { return journalNumber; }
    public void setJournalNumber(String journalNumber) { this.journalNumber = journalNumber; }
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    public String getReferenceType() { return referenceType; }
    public void setReferenceType(String referenceType) { this.referenceType = referenceType; }
    public Long getPaymentId() { return paymentId; }
    public void setPaymentId(Long paymentId) { this.paymentId = paymentId; }
    public Long getSubscriptionId() { return subscriptionId; }
    public void setSubscriptionId(Long subscriptionId) { this.subscriptionId = subscriptionId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public BigDecimal getTotalDebit() { return totalDebit; }
    public void setTotalDebit(BigDecimal totalDebit) { this.totalDebit = totalDebit; }
    public BigDecimal getTotalCredit() { return totalCredit; }
    public void setTotalCredit(BigDecimal totalCredit) { this.totalCredit = totalCredit; }
    public boolean isBalanced() { return balanced; }
    public void setBalanced(boolean balanced) { this.balanced = balanced; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public List<LedgerEntryResponse> getEntries() { return entries; }
    public void setEntries(List<LedgerEntryResponse> entries) { this.entries = entries; }
}
