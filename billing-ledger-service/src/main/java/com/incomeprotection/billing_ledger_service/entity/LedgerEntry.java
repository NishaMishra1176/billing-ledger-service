package com.incomeprotection.billing_ledger_service.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "ledger_entries", uniqueConstraints = {
        @UniqueConstraint(name = "uk_ledger_entry_id", columnNames = "entry_id")
}, indexes = {
        @Index(name = "idx_ledger_transaction_id", columnList = "transaction_id"),
        @Index(name = "idx_ledger_journal_id", columnList = "journal_id"),
        @Index(name = "idx_ledger_account_code", columnList = "account_code"),
        @Index(name = "idx_ledger_user_id", columnList = "user_id"),
        @Index(name = "idx_ledger_payment_id", columnList = "payment_id"),
        @Index(name = "idx_ledger_subscription_id", columnList = "subscription_id")
})
public class LedgerEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "entry_id", nullable = false, unique = true, length = 64)
    private String entryId;

    @Column(name = "journal_id")
    private Long journalId;

    @Column(name = "journal_number", length = 64)
    private String journalNumber;

    @Column(name = "transaction_id", nullable = false, length = 64)
    private String transactionId;

    @Column(name = "account_code", length = 64)
    private String accountCode;

    @Column(name = "account_name", length = 150)
    private String accountName;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", length = 20)
    private AccountType accountType;

    @Enumerated(EnumType.STRING)
    @Column(name = "reference_type", length = 30)
    private LedgerReferenceType referenceType;

    @Column(name = "payment_id")
    private Long paymentId;

    @Column(name = "subscription_id")
    private Long subscriptionId;

    @Column(name = "user_id")
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "entry_type", nullable = false, length = 20)
    private LedgerEntryType entryType;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 10)
    private String currency = "INR";

    @Column(name = "balance_after", nullable = false, precision = 12, scale = 2)
    private BigDecimal balanceAfter;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LedgerStatus status;

    @Column(nullable = false, length = 255)
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public LedgerEntry() {
    }

    public LedgerEntry(String entryId, String transactionId, Long paymentId, Long subscriptionId,
                       Long userId, LedgerEntryType entryType, BigDecimal amount, String currency,
                       BigDecimal balanceAfter, LedgerStatus status, String description) {
        this.entryId = entryId;
        this.transactionId = transactionId;
        this.paymentId = paymentId;
        this.subscriptionId = subscriptionId;
        this.userId = userId;
        this.entryType = entryType;
        this.amount = amount;
        this.currency = currency != null ? currency : "INR";
        this.balanceAfter = balanceAfter;
        this.status = status;
        this.description = description;
    }

    public LedgerEntry(String entryId, Long journalId, String journalNumber, String transactionId,
                       String accountCode, String accountName, AccountType accountType,
                       LedgerReferenceType referenceType, Long paymentId, Long subscriptionId,
                       Long userId, LedgerEntryType entryType, BigDecimal amount, String currency,
                       BigDecimal balanceAfter, LedgerStatus status, String description) {
        this(entryId, transactionId, paymentId, subscriptionId, userId, entryType, amount, currency, balanceAfter, status, description);
        this.journalId = journalId;
        this.journalNumber = journalNumber;
        this.accountCode = accountCode;
        this.accountName = accountName;
        this.accountType = accountType;
        this.referenceType = referenceType;
    }

    public LedgerEntry(String entryId, String transactionId, Long paymentId, Long userId,
                       LedgerEntryType entryType, BigDecimal amount, String currency,
                       BigDecimal balanceAfter, LedgerStatus status, String description) {
        this(entryId, transactionId, paymentId, null, userId, entryType, amount, currency, balanceAfter, status, description);
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.currency == null) {
            this.currency = "INR";
        }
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

    public AccountType getAccountType() {
        return accountType;
    }

    public void setAccountType(AccountType accountType) {
        this.accountType = accountType;
    }

    public LedgerReferenceType getReferenceType() {
        return referenceType;
    }

    public void setReferenceType(LedgerReferenceType referenceType) {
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

    public LedgerStatus getStatus() {
        return status;
    }

    public void setStatus(LedgerStatus status) {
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LedgerEntry that = (LedgerEntry) o;
        return Objects.equals(id, that.id) || Objects.equals(entryId, that.entryId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(entryId);
    }
}
