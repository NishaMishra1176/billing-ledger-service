package com.incomeprotection.billing_ledger_service.mapper;

import com.incomeprotection.billing_ledger_service.dto.request.PremiumPlanRequest;
import com.incomeprotection.billing_ledger_service.dto.response.PremiumPlanResponse;
import com.incomeprotection.billing_ledger_service.entity.PremiumPlan;
import org.springframework.stereotype.Component;

@Component
public class PremiumPlanMapper {

    public PremiumPlan toEntity(PremiumPlanRequest request) {
        if (request == null) {
            return null;
        }

        PremiumPlan plan = new PremiumPlan();
        plan.setPlanCode(request.getPlanCode().trim().toUpperCase());
        plan.setName(request.getName().trim());
        plan.setDescription(request.getDescription());
        plan.setBasePremium(request.getBasePremium());
        plan.setCoverageAmount(request.getCoverageAmount());
        plan.setDurationDays(request.getDurationDays());
        plan.setMinIncome(request.getMinIncome());
        plan.setMaxIncome(request.getMaxIncome());
        plan.setDailyBenefitAmount(request.getDailyBenefitAmount());
        plan.setWaitingPeriodDays(request.getWaitingPeriodDays());
        plan.setActive(request.getActive() != null ? request.getActive() : true);
        return plan;
    }

    public PremiumPlanResponse toResponse(PremiumPlan entity) {
        if (entity == null) {
            return null;
        }

        return new PremiumPlanResponse(
                entity.getId(),
                entity.getPlanCode(),
                entity.getName(),
                entity.getDescription(),
                entity.getBasePremium(),
                entity.getCoverageAmount(),
                entity.getDurationDays(),
                entity.getMinIncome(),
                entity.getMaxIncome(),
                entity.getDailyBenefitAmount(),
                entity.getWaitingPeriodDays(),
                entity.isActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
