package com.incomeprotection.billing_ledger_service.service.impl;

import com.incomeprotection.billing_ledger_service.client.NotificationServiceClient;
import com.incomeprotection.billing_ledger_service.client.PolicyServiceClient;
import com.incomeprotection.billing_ledger_service.dto.request.CreateSubscriptionRequest;
import com.incomeprotection.billing_ledger_service.dto.response.SubscriptionResponse;
import com.incomeprotection.billing_ledger_service.entity.Subscription;
import com.incomeprotection.billing_ledger_service.entity.SubscriptionStatus;
import com.incomeprotection.billing_ledger_service.exception.BadRequestException;
import com.incomeprotection.billing_ledger_service.exception.ResourceNotFoundException;
import com.incomeprotection.billing_ledger_service.exception.UnauthorizedAccessException;
import com.incomeprotection.billing_ledger_service.mapper.SubscriptionMapper;
import com.incomeprotection.billing_ledger_service.repository.SubscriptionRepository;
import com.incomeprotection.billing_ledger_service.service.SubscriptionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class SubscriptionServiceImpl implements SubscriptionService {

    private static final Logger log = LoggerFactory.getLogger(SubscriptionServiceImpl.class);

    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionMapper subscriptionMapper;
    private final PolicyServiceClient policyServiceClient;
    private final NotificationServiceClient notificationServiceClient;

    @Autowired
    public SubscriptionServiceImpl(SubscriptionRepository subscriptionRepository,
                                   SubscriptionMapper subscriptionMapper,
                                   PolicyServiceClient policyServiceClient,
                                   NotificationServiceClient notificationServiceClient) {
        this.subscriptionRepository = subscriptionRepository;
        this.subscriptionMapper = subscriptionMapper;
        this.policyServiceClient = policyServiceClient;
        this.notificationServiceClient = notificationServiceClient;
    }

    @Override
    public SubscriptionResponse createSubscription(CreateSubscriptionRequest request, Long authUserId, boolean isAdmin) {
        if (request == null) {
            throw new BadRequestException("Subscription request cannot be null.");
        }

        if (authUserId != null && !isAdmin && !authUserId.equals(request.getUserId())) {
            throw new UnauthorizedAccessException("You are not authorized to create a subscription for another user.");
        }

        // Fetch policy information if needed
        String policyName = request.getPolicyName();
        BigDecimal monthlyPremium = request.getPremiumAmount();
        BigDecimal coverageAmount = request.getCoverageAmount();

        if (policyName == null || policyName.isBlank() || monthlyPremium == null) {
            PolicyServiceClient.PolicyInfo policyInfo = policyServiceClient.getPolicyDetails(request.getPolicyId());
            if (policyName == null || policyName.isBlank()) {
                policyName = policyInfo.getPolicyName();
            }
            if (monthlyPremium == null) {
                monthlyPremium = policyInfo.getMonthlyPremium();
            }
            if (coverageAmount == null) {
                coverageAmount = policyInfo.getCoverageAmount();
            }
        }

        if (monthlyPremium == null || monthlyPremium.compareTo(BigDecimal.ZERO) <= 0) {
            monthlyPremium = new BigDecimal("250.00");
        }

        request.setPolicyName(policyName);
        request.setPremiumAmount(monthlyPremium);
        request.setCoverageAmount(coverageAmount);

        String subNumber = "SUB-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        Subscription subscription = subscriptionMapper.toEntity(request, subNumber, SubscriptionStatus.PENDING);
        Subscription saved = subscriptionRepository.save(subscription);

        log.info("Created new subscription: {} for userId: {}, policyId: {}, monthlyPremium: {}",
                saved.getSubscriptionNumber(), saved.getUserId(), saved.getPolicyId(), saved.getMonthlyPremium());

        // Notify user about subscription creation
        notificationServiceClient.sendSubscriptionCreatedNotification(
                saved.getUserId(),
                null,
                saved.getPolicyName(),
                saved.getMonthlyPremium(),
                saved.getSubscriptionNumber()
        );

        return subscriptionMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public SubscriptionResponse getSubscriptionById(Long id, Long authUserId, boolean isAdmin) {
        Subscription subscription = subscriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found with id: " + id));

        validateOwnership(subscription.getUserId(), authUserId, isAdmin);
        return subscriptionMapper.toResponse(subscription);
    }

    @Override
    @Transactional(readOnly = true)
    public SubscriptionResponse getSubscriptionByNumber(String subscriptionNumber, Long authUserId, boolean isAdmin) {
        Subscription subscription = subscriptionRepository.findBySubscriptionNumber(subscriptionNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found with number: " + subscriptionNumber));

        validateOwnership(subscription.getUserId(), authUserId, isAdmin);
        return subscriptionMapper.toResponse(subscription);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionResponse> getSubscriptionsByUserId(Long userId, SubscriptionStatus status, Long authUserId, boolean isAdmin) {
        validateOwnership(userId, authUserId, isAdmin);

        List<Subscription> subscriptions;
        if (status != null) {
            subscriptions = subscriptionRepository.findByUserIdAndStatusOrderByCreatedAtDesc(userId, status);
        } else {
            subscriptions = subscriptionRepository.findByUserIdOrderByCreatedAtDesc(userId);
        }

        return subscriptions.stream()
                .map(subscriptionMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionResponse> getActiveSubscriptions(Long userId, Long authUserId, boolean isAdmin) {
        validateOwnership(userId, authUserId, isAdmin);
        LocalDate today = LocalDate.now();
        List<Subscription> active = subscriptionRepository.findActiveSubscriptions(userId, today);
        return active.stream().map(subscriptionMapper::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionResponse> getExpiredSubscriptions(Long userId, Long authUserId, boolean isAdmin) {
        validateOwnership(userId, authUserId, isAdmin);
        LocalDate today = LocalDate.now();
        List<Subscription> expired = subscriptionRepository.findExpiredSubscriptions(userId, today);
        return expired.stream().map(subscriptionMapper::toResponse).collect(Collectors.toList());
    }

    @Override
    public SubscriptionResponse cancelSubscription(Long id, String reason, Long authUserId, boolean isAdmin) {
        Subscription subscription = subscriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found with id: " + id));

        validateOwnership(subscription.getUserId(), authUserId, isAdmin);

        if (subscription.getStatus() == SubscriptionStatus.CANCELLED) {
            throw new BadRequestException("Subscription is already cancelled.");
        }

        subscription.setStatus(SubscriptionStatus.CANCELLED);
        subscription.setCancellationReason(reason != null && !reason.isBlank() ? reason : "Cancelled by user request");
        Subscription updated = subscriptionRepository.save(subscription);

        log.info("Subscription {} cancelled. Reason: {}", updated.getSubscriptionNumber(), updated.getCancellationReason());

        notificationServiceClient.sendSubscriptionCancelledNotification(
                updated.getUserId(),
                null,
                updated.getSubscriptionNumber(),
                updated.getCancellationReason()
        );

        return subscriptionMapper.toResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionResponse> getAllSubscriptions() {
        return subscriptionRepository.findAll().stream()
                .map(subscriptionMapper::toResponse)
                .collect(Collectors.toList());
    }

    private void validateOwnership(Long resourceUserId, Long authUserId, boolean isAdmin) {
        if (authUserId != null && !isAdmin && !authUserId.equals(resourceUserId)) {
            throw new UnauthorizedAccessException("Access denied: You do not have permission to view or manage this subscription.");
        }
    }
}
