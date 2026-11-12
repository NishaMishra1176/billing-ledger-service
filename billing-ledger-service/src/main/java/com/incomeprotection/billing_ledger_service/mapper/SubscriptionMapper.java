package com.incomeprotection.billing_ledger_service.mapper;

import com.incomeprotection.billing_ledger_service.dto.request.CreateSubscriptionRequest;
import com.incomeprotection.billing_ledger_service.dto.response.SubscriptionResponse;
import com.incomeprotection.billing_ledger_service.entity.Subscription;
import com.incomeprotection.billing_ledger_service.entity.SubscriptionStatus;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class SubscriptionMapper {

    public Subscription toEntity(CreateSubscriptionRequest request, String subscriptionNumber, SubscriptionStatus status) {
        if (request == null) {
            return null;
        }

        LocalDate start = request.getStartDate() != null ? request.getStartDate() : LocalDate.now();
        int months = request.getDurationMonths() != null && request.getDurationMonths() > 0 ? request.getDurationMonths() : 12;
        LocalDate nextBilling = start.plusMonths(1);
        LocalDate end = start.plusMonths(months);

        Subscription subscription = new Subscription();
        subscription.setSubscriptionNumber(subscriptionNumber);
        subscription.setUserId(request.getUserId());
        subscription.setPolicyId(request.getPolicyId());
        subscription.setPolicyName(request.getPolicyName() != null ? request.getPolicyName() : "Policy #" + request.getPolicyId());
        subscription.setMonthlyPremium(request.getPremiumAmount());
        subscription.setCoverageAmount(request.getCoverageAmount());
        subscription.setBillingCycle("MONTHLY");
        subscription.setStartDate(start);
        subscription.setNextBillingDate(nextBilling);
        subscription.setEndDate(end);
        subscription.setStatus(status != null ? status : SubscriptionStatus.PENDING);
        subscription.setAutoRenew(request.getAutoRenew() != null ? request.getAutoRenew() : true);
        return subscription;
    }

    public SubscriptionResponse toResponse(Subscription subscription) {
        if (subscription == null) {
            return null;
        }

        SubscriptionResponse response = new SubscriptionResponse();
        response.setId(subscription.getId());
        response.setSubscriptionNumber(subscription.getSubscriptionNumber());
        response.setUserId(subscription.getUserId());
        response.setPolicyId(subscription.getPolicyId());
        response.setPolicyName(subscription.getPolicyName());
        response.setMonthlyPremium(subscription.getMonthlyPremium());
        response.setCoverageAmount(subscription.getCoverageAmount());
        response.setBillingCycle(subscription.getBillingCycle());
        response.setStartDate(subscription.getStartDate());
        response.setNextBillingDate(subscription.getNextBillingDate());
        response.setEndDate(subscription.getEndDate());
        response.setStatus(subscription.getStatus());
        response.setAutoRenew(subscription.isAutoRenew());
        response.setCancellationReason(subscription.getCancellationReason());
        response.setCreatedAt(subscription.getCreatedAt());
        response.setUpdatedAt(subscription.getUpdatedAt());
        return response;
    }
}
