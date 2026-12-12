package com.incomeprotection.billing_ledger_service.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "Financial ledger entry response")
public class LedgerEntryResponse {

    @Schema(description = "Primary ID", example = "1")
    private Long id;

    @Schema(description = "Formatted entry ID", example = "LED-1731000000-A1B2C3D4")
    private String entryId;

    @Schema(description = "Journal ID grouping debit and credit legs", example = "1")
    private Long journalId;

    @Schema(description = "Journal number", example = "JRN-1731000000-A1B2C3D4")
    private String journalNumber;

    @Schema(description = "Payment transaction ID", example = "TXN-1731000000-A1B2C3D4")
    private String transactionId;

    @Schema(description = "Ledger account code", example = "USER_1")
    private String accountCode;

    @Schema(description = "Ledger account name", example = "Policyholder Account #1")
    private String accountName;

    @Schema(description = "Account type: ASSET, LIABILITY, EQUITY, REVENUE, EXPENSE", example = "LIABILITY")
    private String accountType;

    @Schema(description = "Reference type: PAYMENT, REFUND, CLAIM_PAYOUT, REVERSAL, ADJUSTMENT", example = "PAYMENT")
    private String referenceType;

    @Schema(description = "Associated payment ID", example = "1")
    private Long paymentId;

    @Schema(description = "Associated subscription ID", example = "1")
    private Long subscriptionId;

    @Schema(description = "User ID", example = "1")
    private Long userId;

    @Schema(description = "Entry type: CREDIT or DEBIT", example = "CREDIT")
    private String entryType;

    @Schema(description = "Entry amount", example = "499.00")
    private BigDecimal amount;

    @Schema(description = "Currency", example = "INR")
    private String currency;

    @Schema(description = "Running user account balance after transaction", example = "499.00")
    private BigDecimal balanceAfter;

    @Schema(description = "Ledger entry status", example = "POSTED")
    private String status;

    @Schema(description = "Audit description")
    private String description;

    @Schema(description = "Recorded timestamp")
    private LocalDateTime createdAt;

    public LedgerEntryResponse() {
    }

    public LedgerEntryResponse(Long id, String entryId, String transactionId, Long paymentId,
                               Long subscriptionId, Long userId, String entryType, BigDecimal amount,
                               String currency, BigDecimal balanceAfter, String status,
                               String description, LocalDateTime createdAt) {
        this.id = id;
        this.entryId = entryId;
        this.transactionId = transactionId;
        this.paymentId = paymentId;
        this.subscriptionId = subscriptionId;
        this.userId = userId;
        this.entryType = entryType;
        this.amount = amount;
        this.currency = currency;
        this.balanceAfter = balanceAfter;
        this.status = status;
        this.description = description;
        this.createdAt = createdAt;
    }

    public LedgerEntryResponse(Long id, String entryId, String transactionId, Long paymentId,
                               Long userId, String entryType, BigDecimal amount,
                               String currency, BigDecimal balanceAfter, String status,
                               String description, LocalDateTime createdAt) {
        this(id, entryId, transactionId, paymentId, null, userId, entryType, amount, currency, balanceAfter, status, description, createdAt);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEntryId() {
        return entryId;
    }

    public void setEntryId(String entryId) {
        this.entryId = entryId;
    }

    public Long getJournalId() {
        return journalId;
    }

    public void setJournalId(Long journalId) {
        this.journalId = journalId;
    }

    public String getJournalNumber() {
        return journalNumber;
    }

    public void setJournalNumber(String journalNumber) {
        this.journalNumber = journalNumber;
    }

    public String getAccountCode() {
        return accountCode;
    }

    public void setAccountCode(String accountCode) {
        this.accountCode = accountCode;
    }

    public String getAccountName() {
        return accountName;
    }

    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }

    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public String getReferenceType() {
        return referenceType;
    }

    public void setReferenceType(String referenceType) {
        this.referenceType = referenceType;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(Long paymentId) {
        this.paymentId = paymentId;
    }

    public Long getSubscriptionId() {
        return subscriptionId;
    }

    public void setSubscriptionId(Long subscriptionId) {
        this.subscriptionId = subscriptionId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getEntryType() {
        return entryType;
    }

    public void setEntryType(String entryType) {
        this.entryType = entryType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    public void setBalanceAfter(BigDecimal balanceAfter) {
        this.balanceAfter = balanceAfter;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
