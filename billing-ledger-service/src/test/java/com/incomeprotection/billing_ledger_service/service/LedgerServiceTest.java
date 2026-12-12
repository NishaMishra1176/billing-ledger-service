package com.incomeprotection.billing_ledger_service.service;

import com.incomeprotection.billing_ledger_service.dto.response.LedgerEntryResponse;
import com.incomeprotection.billing_ledger_service.entity.*;
import com.incomeprotection.billing_ledger_service.mapper.LedgerEntryMapper;
import com.incomeprotection.billing_ledger_service.repository.LedgerEntryRepository;
import com.incomeprotection.billing_ledger_service.service.impl.LedgerServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LedgerServiceTest {

    @Mock
    private LedgerEntryRepository ledgerEntryRepository;

    private LedgerEntryMapper ledgerEntryMapper;
    private LedgerService ledgerService;

    @BeforeEach
    void setUp() {
        ledgerEntryMapper = new LedgerEntryMapper();
        ledgerService = new LedgerServiceImpl(ledgerEntryRepository, ledgerEntryMapper);
    }

    @Test
    @DisplayName("Should accurately record ledger entry and calculate running balance")
    void testRecordPaymentLedgerEntry_Success() {
        Payment payment = new Payment();
        payment.setId(10L);
        payment.setTransactionId("TXN-LEDGER-001");
        payment.setUserId(5L);
        payment.setSubscriptionId(20L);
        payment.setAmount(new BigDecimal("500.00"));
        payment.setCurrency("INR");
        payment.setPaymentMethod("RAZORPAY");

        // Previous user balance was 1500.00
        when(ledgerEntryRepository.findFirstByTransactionIdOrderByIdDesc("TXN-LEDGER-001")).thenReturn(Optional.empty());
        when(ledgerEntryRepository.calculateUserBalance(5L)).thenReturn(new BigDecimal("1500.00"));
        when(ledgerEntryRepository.save(any(LedgerEntry.class))).thenAnswer(invocation -> {
            LedgerEntry entry = invocation.getArgument(0);
            entry.setId(1L);
            return entry;
        });

        LedgerEntry recorded = ledgerService.recordPaymentLedgerEntry(payment);

        assertNotNull(recorded);
        assertEquals("TXN-LEDGER-001", recorded.getTransactionId());
        assertEquals(5L, recorded.getUserId());
        assertEquals(20L, recorded.getSubscriptionId());
        assertEquals(LedgerEntryType.CREDIT, recorded.getEntryType());
        assertEquals(new BigDecimal("500.00"), recorded.getAmount());
        // 1500 + 500 = 2000.00
        assertEquals(new BigDecimal("2000.00"), recorded.getBalanceAfter());
        assertEquals(LedgerStatus.POSTED, recorded.getStatus());

        verify(ledgerEntryRepository, times(1)).save(any(LedgerEntry.class));
    }

    @Test
    @DisplayName("Should prevent duplicate ledger entry for the same transactionId")
    void testRecordPaymentLedgerEntry_DuplicatePrevention() {
        Payment payment = new Payment();
        payment.setId(11L);
        payment.setTransactionId("TXN-EXISTING");
        payment.setUserId(5L);
        payment.setAmount(new BigDecimal("200.00"));

        LedgerEntry existingEntry = new LedgerEntry();
        existingEntry.setId(99L);
        existingEntry.setEntryId("LED-EXISTING");
        existingEntry.setTransactionId("TXN-EXISTING");

        when(ledgerEntryRepository.findFirstByTransactionIdOrderByIdDesc("TXN-EXISTING")).thenReturn(Optional.of(existingEntry));

        LedgerEntry result = ledgerService.recordPaymentLedgerEntry(payment);

        assertEquals("LED-EXISTING", result.getEntryId());
        verify(ledgerEntryRepository, never()).save(any(LedgerEntry.class));
    }

    @Test
    @DisplayName("Should retrieve ledger entries by userId")
    void testGetLedgerEntriesByUserId() {
        LedgerEntry entry1 = new LedgerEntry("LED-1", "TXN-1", 1L, 5L, LedgerEntryType.CREDIT, new BigDecimal("300.00"), "INR", new BigDecimal("300.00"), LedgerStatus.POSTED, "Payment 1");
        LedgerEntry entry2 = new LedgerEntry("LED-2", "TXN-2", 2L, 5L, LedgerEntryType.CREDIT, new BigDecimal("300.00"), "INR", new BigDecimal("600.00"), LedgerStatus.POSTED, "Payment 2");

        when(ledgerEntryRepository.findUserAccountEntriesByUserId(5L)).thenReturn(List.of(entry2, entry1));

        List<LedgerEntryResponse> list = ledgerService.getLedgerEntriesByUserId(5L, 5L, false);

        assertEquals(2, list.size());
        assertEquals("LED-2", list.get(0).getEntryId());
        assertEquals(new BigDecimal("600.00"), list.get(0).getBalanceAfter());
    }
}
