package com.incomeprotection.billing_ledger_service.service;

import com.incomeprotection.billing_ledger_service.dto.request.PremiumCalculationRequest;
import com.incomeprotection.billing_ledger_service.dto.request.PremiumPlanRequest;
import com.incomeprotection.billing_ledger_service.dto.response.PremiumCalculationResponse;
import com.incomeprotection.billing_ledger_service.dto.response.PremiumPlanResponse;

import java.util.List;

public interface PremiumPlanService {

    List<PremiumPlanResponse> getAllPlans();

    PremiumPlanResponse getPlanById(Long id);

    PremiumPlanResponse getPlanByCode(String planCode);

    PremiumPlanResponse createPlan(PremiumPlanRequest request);

    PremiumCalculationResponse calculatePremium(PremiumCalculationRequest request);
}
