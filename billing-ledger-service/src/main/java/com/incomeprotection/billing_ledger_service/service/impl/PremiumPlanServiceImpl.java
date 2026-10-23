package com.incomeprotection.billing_ledger_service.service.impl;

import com.incomeprotection.billing_ledger_service.dto.request.PremiumCalculationRequest;
import com.incomeprotection.billing_ledger_service.dto.request.PremiumPlanRequest;
import com.incomeprotection.billing_ledger_service.dto.response.PremiumCalculationResponse;
import com.incomeprotection.billing_ledger_service.dto.response.PremiumPlanResponse;
import com.incomeprotection.billing_ledger_service.entity.PremiumPlan;
import com.incomeprotection.billing_ledger_service.exception.BadRequestException;
import com.incomeprotection.billing_ledger_service.exception.DuplicateTransactionException;
import com.incomeprotection.billing_ledger_service.exception.ResourceNotFoundException;
import com.incomeprotection.billing_ledger_service.mapper.PremiumPlanMapper;
import com.incomeprotection.billing_ledger_service.repository.PremiumPlanRepository;
import com.incomeprotection.billing_ledger_service.service.PremiumPlanService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PremiumPlanServiceImpl implements PremiumPlanService {

    private static final Logger log = LoggerFactory.getLogger(PremiumPlanServiceImpl.class);

    private static final BigDecimal GST_RATE = new BigDecimal("0.18");
    private static final BigDecimal GST_PERCENT = new BigDecimal("18.00");

    private final PremiumPlanRepository premiumPlanRepository;
    private final PremiumPlanMapper premiumPlanMapper;

    public PremiumPlanServiceImpl(PremiumPlanRepository premiumPlanRepository,
                                  PremiumPlanMapper premiumPlanMapper) {
        this.premiumPlanRepository = premiumPlanRepository;
        this.premiumPlanMapper = premiumPlanMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PremiumPlanResponse> getAllPlans() {
        return premiumPlanRepository.findAll().stream()
                .map(premiumPlanMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PremiumPlanResponse getPlanById(Long id) {
        PremiumPlan plan = premiumPlanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Premium plan", "id", id));
        return premiumPlanMapper.toResponse(plan);
    }

    @Override
    @Transactional(readOnly = true)
    public PremiumPlanResponse getPlanByCode(String planCode) {
        PremiumPlan plan = premiumPlanRepository.findByPlanCode(planCode.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Premium plan", "planCode", planCode));
        return premiumPlanMapper.toResponse(plan);
    }

    @Override
    @Transactional
    public PremiumPlanResponse createPlan(PremiumPlanRequest request) {
        String normalizedCode = request.getPlanCode().trim().toUpperCase();
        if (premiumPlanRepository.existsByPlanCode(normalizedCode)) {
            throw new DuplicateTransactionException("Premium plan with code '" + normalizedCode + "' already exists");
        }

        if (request.getMinIncome().compareTo(request.getMaxIncome()) > 0) {
            throw new BadRequestException("Minimum income cannot exceed maximum income");
        }

        PremiumPlan plan = premiumPlanMapper.toEntity(request);
        PremiumPlan savedPlan = premiumPlanRepository.save(plan);
        log.info("Successfully created premium plan: {} with code {}", savedPlan.getName(), savedPlan.getPlanCode());
        return premiumPlanMapper.toResponse(savedPlan);
    }

    @Override
    @Transactional(readOnly = true)
    public PremiumCalculationResponse calculatePremium(PremiumCalculationRequest request) {
        PremiumPlan plan;
        if (request.getPlanId() != null) {
            plan = premiumPlanRepository.findById(request.getPlanId())
                    .orElseThrow(() -> new ResourceNotFoundException("Premium plan", "planId", request.getPlanId()));
        } else if (request.getPlanCode() != null && !request.getPlanCode().trim().isEmpty()) {
            plan = premiumPlanRepository.findByPlanCode(request.getPlanCode().trim().toUpperCase())
                    .orElseThrow(() -> new ResourceNotFoundException("Premium plan", "planCode", request.getPlanCode()));
        } else {
            throw new BadRequestException("Either 'planId' or 'planCode' must be provided for premium calculation");
        }

        BigDecimal monthlyIncome = request.getMonthlyIncome();
        int tenureMonths = (request.getTenureMonths() != null && request.getTenureMonths() > 0)
                ? request.getTenureMonths() : 1;

        // Income Bracket Classification and Multiplier
        String bracketName;
        BigDecimal incomeMultiplier;
        String bracketExplanation;

        if (monthlyIncome.compareTo(new BigDecimal("15000.00")) < 0) {
            bracketName = "LOW_INCOME (< ₹15,000)";
            incomeMultiplier = new BigDecimal("0.85");
            bracketExplanation = "15% subsidized micro-insurance concession applied to support low-income gig workers.";
        } else if (monthlyIncome.compareTo(new BigDecimal("30000.00")) <= 0) {
            bracketName = "MODERATE_INCOME (₹15,000 - ₹30,000)";
            incomeMultiplier = new BigDecimal("1.00");
            bracketExplanation = "Standard baseline rate applied for core gig economy earners.";
        } else if (monthlyIncome.compareTo(new BigDecimal("60000.00")) <= 0) {
            bracketName = "MID_INCOME (₹30,001 - ₹60,000)";
            incomeMultiplier = new BigDecimal("1.15");
            bracketExplanation = "15% adjustment applied for elevated coverage capacity.";
        } else {
            bracketName = "HIGH_INCOME (> ₹60,000)";
            incomeMultiplier = new BigDecimal("1.30");
            bracketExplanation = "30% risk adjustment applied for high-bracket freelance income.";
        }

        // Base monthly premium from plan
        BigDecimal basePremium = plan.getBasePremium();

        // Adjusted monthly premium = basePremium * incomeMultiplier
        BigDecimal adjustedMonthlyPremium = basePremium.multiply(incomeMultiplier).setScale(2, RoundingMode.HALF_UP);

        // Gross tenure cost = adjustedMonthlyPremium * tenureMonths
        BigDecimal grossTenureCost = adjustedMonthlyPremium.multiply(new BigDecimal(tenureMonths)).setScale(2, RoundingMode.HALF_UP);

        // Tenure Discount
        BigDecimal tenureDiscountPercent;
        BigDecimal tenureDiscountRate;
        if (tenureMonths >= 12) {
            tenureDiscountPercent = new BigDecimal("15.00");
            tenureDiscountRate = new BigDecimal("0.15");
        } else if (tenureMonths >= 6) {
            tenureDiscountPercent = new BigDecimal("10.00");
            tenureDiscountRate = new BigDecimal("0.10");
        } else if (tenureMonths >= 3) {
            tenureDiscountPercent = new BigDecimal("5.00");
            tenureDiscountRate = new BigDecimal("0.05");
        } else {
            tenureDiscountPercent = new BigDecimal("0.00");
            tenureDiscountRate = BigDecimal.ZERO;
        }

        BigDecimal tenureDiscountAmount = grossTenureCost.multiply(tenureDiscountRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal subtotal = grossTenureCost.subtract(tenureDiscountAmount).setScale(2, RoundingMode.HALF_UP);

        // Statutory GST (18%)
        BigDecimal taxAmount = subtotal.multiply(GST_RATE).setScale(2, RoundingMode.HALF_UP);

        // Final Payable Premium
        BigDecimal finalPremium = subtotal.add(taxAmount).setScale(2, RoundingMode.HALF_UP);

        // Format calculation narrative
        String summary = String.format(
                "Calculation Breakdown: Plan '%s' (Base: ₹%s/mo) x Income Multiplier %s (%s) = ₹%s/mo. " +
                "Duration: %d month(s) (Gross: ₹%s). Tenure Discount (%s%%): -₹%s. Subtotal: ₹%s. " +
                "GST (18%%): +₹%s. Final Total Premium: ₹%s. Coverage: ₹%s.",
                plan.getName(),
                basePremium.toPlainString(),
                incomeMultiplier.toPlainString(),
                bracketName,
                adjustedMonthlyPremium.toPlainString(),
                tenureMonths,
                grossTenureCost.toPlainString(),
                tenureDiscountPercent.toPlainString(),
                tenureDiscountAmount.toPlainString(),
                subtotal.toPlainString(),
                taxAmount.toPlainString(),
                finalPremium.toPlainString(),
                plan.getCoverageAmount().toPlainString()
        );

        log.info("Calculated premium for plan '{}': final amount ₹{}", plan.getPlanCode(), finalPremium);

        return new PremiumCalculationResponse(
                plan.getId(),
                plan.getPlanCode(),
                plan.getName(),
                monthlyIncome,
                bracketName,
                basePremium,
                incomeMultiplier,
                adjustedMonthlyPremium,
                tenureMonths,
                tenureDiscountPercent,
                tenureDiscountAmount,
                subtotal,
                GST_PERCENT,
                taxAmount,
                finalPremium,
                plan.getCoverageAmount(),
                plan.getDailyBenefitAmount(),
                plan.getWaitingPeriodDays(),
                summary
        );
    }
}
