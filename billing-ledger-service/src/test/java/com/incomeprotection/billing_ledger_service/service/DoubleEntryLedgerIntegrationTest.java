package com.incomeprotection.billing_ledger_service.service;

import com.incomeprotection.billing_ledger_service.dto.request.CreateJournalRequest;
import com.incomeprotection.billing_ledger_service.dto.request.JournalLineRequest;
import com.incomeprotection.billing_ledger_service.dto.request.PaymentRequest;
import com.incomeprotection.billing_ledger_service.dto.response.JournalEntryResponse;
import com.incomeprotection.billing_ledger_service.dto.response.PaymentResponse;
import com.incomeprotection.billing_ledger_service.dto.response.TrialBalanceResponse;
import com.incomeprotection.billing_ledger_service.dto.response.UserLedgerSummaryResponse;
import com.incomeprotection.billing_ledger_service.entity.LedgerEntryType;
import com.incomeprotection.billing_ledger_service.entity.LedgerReferenceType;
import com.incomeprotection.billing_ledger_service.exception.BadRequestException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class DoubleEntryLedgerIntegrationTest {

    @Autowired
    private BillingPaymentService billingPaymentService;

    @Autowired
    private LedgerService ledgerService;

    @Test
    @DisplayName("Should post balanced DEBIT/CREDIT journal on payment, support refund reversal, and keep Trial Balance balanced")
    void testDoubleEntryPaymentRefundAndTrialBalance() {
        PaymentRequest paymentReq = new PaymentRequest(
                42L,
                null,
                new BigDecimal("590.00"),
                "INR",
                "RAZORPAY",
                "SUCCESS",
                "IDEM-DOUBLE-ENTRY-1",
                "Double-entry test premium payment",
                null
        );

        PaymentResponse payment = billingPaymentService.processPayment(paymentReq);
        assertEquals("SUCCESS", payment.getStatus());
        assertTrue(payment.isLedgerRecorded());

        JournalEntryResponse journal = ledgerService.getJournalByTransactionId(payment.getTransactionId(), 42L, false);
        assertTrue(journal.isBalanced());
        assertEquals(0, new BigDecimal("590.00").compareTo(journal.getTotalDebit()));
        assertEquals(0, new BigDecimal("590.00").compareTo(journal.getTotalCredit()));
        assertEquals(2, journal.getEntries().size());
        assertTrue(journal.getEntries().stream().anyMatch(e -> "DEBIT".equals(e.getEntryType()) && "1001".equals(e.getAccountCode())));
        assertTrue(journal.getEntries().stream().anyMatch(e -> "CREDIT".equals(e.getEntryType()) && "USER_42".equals(e.getAccountCode())));

        UserLedgerSummaryResponse summaryAfterPay = ledgerService.getUserLedgerSummary(42L, 42L, false);
        assertEquals(0, new BigDecimal("590.00").compareTo(summaryAfterPay.getCurrentBalance()));

        // Refund the payment -> posts balanced DEBIT USER_42 / CREDIT 1001 reversal
        PaymentResponse refunded = billingPaymentService.refundPayment(payment.getId(), "Policy cancelled in cooling-off", 42L, false);
        assertEquals("REFUNDED", refunded.getStatus());

        UserLedgerSummaryResponse summaryAfterRefund = ledgerService.getUserLedgerSummary(42L, 42L, false);
        assertEquals(0, BigDecimal.ZERO.compareTo(summaryAfterRefund.getCurrentBalance()));

        TrialBalanceResponse trialBalance = ledgerService.getTrialBalance();
        assertTrue(trialBalance.isBalanced());
        assertEquals(0, trialBalance.getTotalDebits().compareTo(trialBalance.getTotalCredits()));
    }

    @Test
    @DisplayName("Should post balanced multi-leg manual journal and reject unbalanced journals")
    void testManualBalancedAndUnbalancedJournals() {
        CreateJournalRequest unbalanced = new CreateJournalRequest();
        unbalanced.setDescription("Unbalanced test");
        unbalanced.setLines(List.of(
                new JournalLineRequest("5001", LedgerEntryType.DEBIT, new BigDecimal("100.00"), "Debit 100"),
                new JournalLineRequest("1001", LedgerEntryType.CREDIT, new BigDecimal("90.00"), "Credit 90")
        ));

        assertThrows(BadRequestException.class, () -> ledgerService.postJournal(unbalanced));

        CreateJournalRequest balanced = new CreateJournalRequest();
        balanced.setReferenceType(LedgerReferenceType.CLAIM_PAYOUT);
        balanced.setDescription("Approved claim payout");
        balanced.setLines(List.of(
                new JournalLineRequest("5001", LedgerEntryType.DEBIT, new BigDecimal("1000.00"), "Claim expense"),
                new JournalLineRequest("1001", LedgerEntryType.CREDIT, new BigDecimal("1000.00"), "Cash paid out")
        ));

        JournalEntryResponse posted = ledgerService.postJournal(balanced);
        assertTrue(posted.isBalanced());
        assertEquals(0, new BigDecimal("1000.00").compareTo(posted.getTotalDebit()));
        assertEquals(0, new BigDecimal("1000.00").compareTo(posted.getTotalCredit()));

        TrialBalanceResponse trialBalance = ledgerService.getTrialBalance();
        assertTrue(trialBalance.isBalanced());
        assertEquals(0, trialBalance.getTotalDebits().compareTo(trialBalance.getTotalCredits()));
    }
}
