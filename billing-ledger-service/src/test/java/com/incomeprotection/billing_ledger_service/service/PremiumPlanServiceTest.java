package com.incomeprotection.billing_ledger_service.service;

import com.incomeprotection.billing_ledger_service.dto.request.PremiumCalculationRequest;
import com.incomeprotection.billing_ledger_service.dto.request.PremiumPlanRequest;
import com.incomeprotection.billing_ledger_service.dto.response.PremiumCalculationResponse;
import com.incomeprotection.billing_ledger_service.dto.response.PremiumPlanResponse;
import com.incomeprotection.billing_ledger_service.entity.PremiumPlan;
import com.incomeprotection.billing_ledger_service.exception.BadRequestException;
import com.incomeprotection.billing_ledger_service.exception.DuplicateTransactionException;
import com.incomeprotection.billing_ledger_service.mapper.PremiumPlanMapper;
import com.incomeprotection.billing_ledger_service.repository.PremiumPlanRepository;
import com.incomeprotection.billing_ledger_service.service.impl.PremiumPlanServiceImpl;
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
class PremiumPlanServiceTest {

    @Mock
    private PremiumPlanRepository premiumPlanRepository;

    private final PremiumPlanMapper premiumPlanMapper = new PremiumPlanMapper();

    private PremiumPlanServiceImpl premiumPlanService;

    private PremiumPlan samplePlan;

    @BeforeEach
    void setUp() {
        premiumPlanService = new PremiumPlanServiceImpl(premiumPlanRepository, premiumPlanMapper);

        samplePlan = new PremiumPlan(
                "TEST_PLAN",
                "Test Shield Plan",
                "Shield plan for gig workers",
                new BigDecimal("200.00"),
                new BigDecimal("20000.00"),
                30,
                new BigDecimal("10000.00"),
                new BigDecimal("50000.00"),
                new BigDecimal("800.00"),
                3,
                true
        );
        samplePlan.setId(1L);
    }

    @Test
    @DisplayName("Should return all premium plans")
    void shouldReturnAllPlans() {
        when(premiumPlanRepository.findAll()).thenReturn(List.of(samplePlan));

        List<PremiumPlanResponse> result = premiumPlanService.getAllPlans();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("TEST_PLAN", result.get(0).getPlanCode());
    }

    @Test
    @DisplayName("Should create premium plan successfully")
    void shouldCreatePlanSuccessfully() {
        PremiumPlanRequest request = new PremiumPlanRequest(
                "NEW_PLAN",
                "New Plan",
                "Description",
                new BigDecimal("150.00"),
                new BigDecimal("15000.00"),
                30,
                new BigDecimal("5000.00"),
                new BigDecimal("30000.00"),
                new BigDecimal("500.00"),
                2,
                true
        );

        when(premiumPlanRepository.existsByPlanCode("NEW_PLAN")).thenReturn(false);
        when(premiumPlanRepository.save(any(PremiumPlan.class))).thenAnswer(invocation -> {
            PremiumPlan p = invocation.getArgument(0);
            p.setId(2L);
            return p;
        });

        PremiumPlanResponse response = premiumPlanService.createPlan(request);

        assertNotNull(response);
        assertEquals("NEW_PLAN", response.getPlanCode());
        verify(premiumPlanRepository, times(1)).save(any(PremiumPlan.class));
    }

    @Test
    @DisplayName("Should throw DuplicateTransactionException when plan code already exists")
    void shouldThrowWhenPlanCodeExists() {
        PremiumPlanRequest request = new PremiumPlanRequest();
        request.setPlanCode("TEST_PLAN");
        request.setName("Duplicate Plan");

        when(premiumPlanRepository.existsByPlanCode("TEST_PLAN")).thenReturn(true);

        assertThrows(DuplicateTransactionException.class, () -> premiumPlanService.createPlan(request));
    }

    @Test
    @DisplayName("Should calculate premium with Low Income bracket subsidy (0.85x multiplier)")
    void shouldCalculatePremiumLowIncome() {
        when(premiumPlanRepository.findById(1L)).thenReturn(Optional.of(samplePlan));

        // Income < 15,000 -> 0.85 multiplier
        PremiumCalculationRequest request = new PremiumCalculationRequest(
                1L, null, new BigDecimal("12000.00"), 1, "GIG_WORKER"
        );

        PremiumCalculationResponse response = premiumPlanService.calculatePremium(request);

        assertNotNull(response);
        assertEquals(new BigDecimal("0.85"), response.getIncomeMultiplier());
        // Base = 200.00 * 0.85 = 170.00
        assertEquals(new BigDecimal("170.00"), response.getAdjustedMonthlyPremium());
        // 1 month -> Subtotal = 170.00, GST 18% = 30.60, Final = 200.60
        assertEquals(new BigDecimal("30.60"), response.getTaxAmount());
        assertEquals(new BigDecimal("200.60"), response.getFinalPremium());
        assertTrue(response.getIncomeBracket().contains("LOW_INCOME"));
    }

    @Test
    @DisplayName("Should calculate premium with Moderate Income bracket (1.00x multiplier) and 6-month tenure discount (10%)")
    void shouldCalculatePremiumModerateIncomeWithTenureDiscount() {
        when(premiumPlanRepository.findById(1L)).thenReturn(Optional.of(samplePlan));

        // Income = 25,000 -> 1.00 multiplier, 6 months -> 10% discount
        PremiumCalculationRequest request = new PremiumCalculationRequest(
                1L, null, new BigDecimal("25000.00"), 6, "GIG_WORKER"
        );

        PremiumCalculationResponse response = premiumPlanService.calculatePremium(request);

        assertNotNull(response);
        assertEquals(new BigDecimal("1.00"), response.getIncomeMultiplier());
        assertEquals(new BigDecimal("200.00"), response.getAdjustedMonthlyPremium());
        // Gross = 200 * 6 = 1200.00
        // Discount (10%) = 120.00 -> Subtotal = 1080.00
        assertEquals(new BigDecimal("120.00"), response.getTenureDiscountAmount());
        assertEquals(new BigDecimal("1080.00"), response.getSubtotal());
        // GST (18%) on 1080.00 = 194.40 -> Final = 1274.40
        assertEquals(new BigDecimal("194.40"), response.getTaxAmount());
        assertEquals(new BigDecimal("1274.40"), response.getFinalPremium());
    }

    @Test
    @DisplayName("Should throw BadRequestException if minIncome exceeds maxIncome")
    void shouldThrowWhenMinIncomeExceedsMaxIncome() {
        PremiumPlanRequest request = new PremiumPlanRequest();
        request.setPlanCode("INVALID_PLAN");
        request.setName("Invalid Plan");
        request.setMinIncome(new BigDecimal("50000.00"));
        request.setMaxIncome(new BigDecimal("20000.00"));

        assertThrows(BadRequestException.class, () -> premiumPlanService.createPlan(request));
    }
}
