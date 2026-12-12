package com.incomeprotection.billing_ledger_service.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "journal_entries", uniqueConstraints = {
        @UniqueConstraint(name = "uk_journal_number", columnNames = "journal_number"),
        @UniqueConstraint(name = "uk_journal_transaction_id", columnNames = "transaction_id")
}, indexes = {
        @Index(name = "idx_journal_user_id", columnList = "user_id"),
        @Index(name = "idx_journal_payment_id", columnList = "payment_id"),
        @Index(name = "idx_journal_reference_type", columnList = "reference_type")
})
public class JournalEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "journal_number", nullable = false, unique = true, length = 64)
    private String journalNumber;

    @Column(name = "transaction_id", nullable = false, unique = true, length = 64)
    private String transactionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "reference_type", nullable = false, length = 30)
    private LedgerReferenceType referenceType;

    @Column(name = "payment_id")
    private Long paymentId;

    @Column(name = "subscription_id")
    private Long subscriptionId;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "total_debit", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalDebit;

    @Column(name = "total_credit", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalCredit;

    @Column(nullable = false)
    private boolean balanced = true;

    @Column(nullable = false, length = 10)
    private String currency = "INR";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LedgerStatus status = LedgerStatus.POSTED;

    @Column(nullable = false, length = 255)
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public JournalEntry() {
    }

    public JournalEntry(String journalNumber, String transactionId, LedgerReferenceType referenceType,
                        Long paymentId, Long subscriptionId, Long userId, BigDecimal totalDebit,
                        BigDecimal totalCredit, String currency, LedgerStatus status, String description) {
        this.journalNumber = journalNumber;
        this.transactionId = transactionId;
        this.referenceType = referenceType;
        this.paymentId = paymentId;
        this.subscriptionId = subscriptionId;
        this.userId = userId;
        this.totalDebit = totalDebit;
        this.totalCredit = totalCredit;
        this.balanced = totalDebit != null && totalCredit != null && totalDebit.compareTo(totalCredit) == 0;
        this.currency = currency != null ? currency : "INR";
        this.status = status != null ? status : LedgerStatus.POSTED;
        this.description = description;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.currency == null) {
            this.currency = "INR";
        }
        if (this.status == null) {
            this.status = LedgerStatus.POSTED;
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getJournalNumber() {
        return journalNumber;
    }

    public void setJournalNumber(String journalNumber) {
        this.journalNumber = journalNumber;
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

    public BigDecimal getTotalDebit() {
        return totalDebit;
    }

    public void setTotalDebit(BigDecimal totalDebit) {
        this.totalDebit = totalDebit;
    }

    public BigDecimal getTotalCredit() {
        return totalCredit;
    }

    public void setTotalCredit(BigDecimal totalCredit) {
        this.totalCredit = totalCredit;
    }

    public boolean isBalanced() {
        return balanced;
    }

    public void setBalanced(boolean balanced) {
        this.balanced = balanced;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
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
        JournalEntry that = (JournalEntry) o;
        return Objects.equals(id, that.id) || Objects.equals(journalNumber, that.journalNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(journalNumber);
    }
}
