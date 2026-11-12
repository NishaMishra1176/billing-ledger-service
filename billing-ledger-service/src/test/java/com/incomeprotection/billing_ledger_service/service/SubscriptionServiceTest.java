package com.incomeprotection.billing_ledger_service.service;

import com.incomeprotection.billing_ledger_service.client.NotificationServiceClient;
import com.incomeprotection.billing_ledger_service.client.PolicyServiceClient;
import com.incomeprotection.billing_ledger_service.dto.request.CreateSubscriptionRequest;
import com.incomeprotection.billing_ledger_service.dto.response.SubscriptionResponse;
import com.incomeprotection.billing_ledger_service.entity.Subscription;
import com.incomeprotection.billing_ledger_service.entity.SubscriptionStatus;
import com.incomeprotection.billing_ledger_service.exception.BadRequestException;
import com.incomeprotection.billing_ledger_service.exception.ResourceNotFoundException;
import com.incomeprotection.billing_ledger_service.mapper.SubscriptionMapper;
import com.incomeprotection.billing_ledger_service.repository.SubscriptionRepository;
import com.incomeprotection.billing_ledger_service.service.impl.SubscriptionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubscriptionServiceTest {

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private PolicyServiceClient policyServiceClient;

    @Mock
    private NotificationServiceClient notificationServiceClient;

    private SubscriptionMapper subscriptionMapper;
    private SubscriptionService subscriptionService;

    @BeforeEach
    void setUp() {
        subscriptionMapper = new SubscriptionMapper();
        subscriptionService = new SubscriptionServiceImpl(
                subscriptionRepository,
                subscriptionMapper,
                policyServiceClient,
                notificationServiceClient
        );
    }

    @Test
    @DisplayName("Should successfully create subscription and calculate dates")
    void testCreateSubscription_Success() {
        CreateSubscriptionRequest request = new CreateSubscriptionRequest(
                1L, 10L, "Income Shield Plan", new BigDecimal("350.00"),
                new BigDecimal("40000.00"), 12, LocalDate.of(2026, 11, 1), true
        );

        when(subscriptionRepository.save(any(Subscription.class))).thenAnswer(invocation -> {
            Subscription s = invocation.getArgument(0);
            s.setId(100L);
            return s;
        });

        SubscriptionResponse response = subscriptionService.createSubscription(request, 1L, false);

        assertNotNull(response);
        assertEquals(100L, response.getId());
        assertEquals(1L, response.getUserId());
        assertEquals(10L, response.getPolicyId());
        assertEquals("Income Shield Plan", response.getPolicyName());
        assertEquals(new BigDecimal("350.00"), response.getMonthlyPremium());
        assertEquals(LocalDate.of(2026, 11, 1), response.getStartDate());
        assertEquals(LocalDate.of(2026, 12, 1), response.getNextBillingDate());
        assertEquals(LocalDate.of(2027, 11, 1), response.getEndDate());
        assertEquals(SubscriptionStatus.PENDING, response.getStatus());

        verify(subscriptionRepository, times(1)).save(any(Subscription.class));
        verify(notificationServiceClient, times(1)).sendSubscriptionCreatedNotification(
                eq(1L), isNull(), eq("Income Shield Plan"), eq(new BigDecimal("350.00")), anyString()
        );
    }

    @Test
    @DisplayName("Should fallback to PolicyServiceClient when premium or name is omitted")
    void testCreateSubscription_WithPolicyServiceFallback() {
        CreateSubscriptionRequest request = new CreateSubscriptionRequest();
        request.setUserId(2L);
        request.setPolicyId(5L);

        when(policyServiceClient.getPolicyDetails(5L)).thenReturn(
                new PolicyServiceClient.PolicyInfo(5L, "Auto Fetched Policy", new BigDecimal("499.00"), new BigDecimal("50000.00"))
        );

        when(subscriptionRepository.save(any(Subscription.class))).thenAnswer(invocation -> {
            Subscription s = invocation.getArgument(0);
            s.setId(200L);
            return s;
        });

        SubscriptionResponse response = subscriptionService.createSubscription(request, 2L, false);

        assertNotNull(response);
        assertEquals("Auto Fetched Policy", response.getPolicyName());
        assertEquals(new BigDecimal("499.00"), response.getMonthlyPremium());
        verify(policyServiceClient, times(1)).getPolicyDetails(5L);
    }

    @Test
    @DisplayName("Should retrieve active subscriptions for user")
    void testGetActiveSubscriptions() {
        Subscription activeSub = new Subscription(
                "SUB-ACTIVE-1", 1L, 10L, "Plan A", new BigDecimal("300.00"),
                new BigDecimal("30000.00"), LocalDate.now(), LocalDate.now().plusMonths(1),
                LocalDate.now().plusYears(1), SubscriptionStatus.ACTIVE
        );
        activeSub.setId(1L);

        when(subscriptionRepository.findActiveSubscriptions(eq(1L), any(LocalDate.class)))
                .thenReturn(List.of(activeSub));

        List<SubscriptionResponse> results = subscriptionService.getActiveSubscriptions(1L, 1L, false);

        assertEquals(1, results.size());
        assertEquals(SubscriptionStatus.ACTIVE, results.get(0).getStatus());
    }

    @Test
    @DisplayName("Should cancel subscription successfully")
    void testCancelSubscription_Success() {
        Subscription activeSub = new Subscription(
                "SUB-TO-CANCEL", 1L, 10L, "Plan B", new BigDecimal("250.00"),
                new BigDecimal("25000.00"), LocalDate.now(), LocalDate.now().plusMonths(1),
                LocalDate.now().plusYears(1), SubscriptionStatus.ACTIVE
        );
        activeSub.setId(50L);

        when(subscriptionRepository.findById(50L)).thenReturn(Optional.of(activeSub));
        when(subscriptionRepository.save(any(Subscription.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SubscriptionResponse response = subscriptionService.cancelSubscription(50L, "User moving abroad", 1L, false);

        assertEquals(SubscriptionStatus.CANCELLED, response.getStatus());
        assertEquals("User moving abroad", response.getCancellationReason());
        verify(notificationServiceClient, times(1)).sendSubscriptionCancelledNotification(
                eq(1L), isNull(), eq("SUB-TO-CANCEL"), eq("User moving abroad")
        );
    }

    @Test
    @DisplayName("Should throw BadRequestException if cancelling already cancelled subscription")
    void testCancelSubscription_AlreadyCancelled() {
        Subscription sub = new Subscription();
        sub.setId(60L);
        sub.setUserId(1L);
        sub.setStatus(SubscriptionStatus.CANCELLED);

        when(subscriptionRepository.findById(60L)).thenReturn(Optional.of(sub));

        assertThrows(BadRequestException.class, () -> subscriptionService.cancelSubscription(60L, "Reason", 1L, false));
    }
}
