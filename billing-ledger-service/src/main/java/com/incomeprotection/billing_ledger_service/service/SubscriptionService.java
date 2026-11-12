package com.incomeprotection.billing_ledger_service.service;

import com.incomeprotection.billing_ledger_service.dto.request.CreateSubscriptionRequest;
import com.incomeprotection.billing_ledger_service.dto.response.SubscriptionResponse;
import com.incomeprotection.billing_ledger_service.entity.SubscriptionStatus;

import java.util.List;

public interface SubscriptionService {

    SubscriptionResponse createSubscription(CreateSubscriptionRequest request, Long authUserId, boolean isAdmin);

    SubscriptionResponse getSubscriptionById(Long id, Long authUserId, boolean isAdmin);

    SubscriptionResponse getSubscriptionByNumber(String subscriptionNumber, Long authUserId, boolean isAdmin);

    List<SubscriptionResponse> getSubscriptionsByUserId(Long userId, SubscriptionStatus status, Long authUserId, boolean isAdmin);

    List<SubscriptionResponse> getActiveSubscriptions(Long userId, Long authUserId, boolean isAdmin);

    List<SubscriptionResponse> getExpiredSubscriptions(Long userId, Long authUserId, boolean isAdmin);

    SubscriptionResponse cancelSubscription(Long id, String reason, Long authUserId, boolean isAdmin);

    List<SubscriptionResponse> getAllSubscriptions();
}
