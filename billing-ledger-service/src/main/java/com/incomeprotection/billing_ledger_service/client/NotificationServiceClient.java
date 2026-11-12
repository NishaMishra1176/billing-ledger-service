package com.incomeprotection.billing_ledger_service.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Component
public class NotificationServiceClient {

    private static final Logger log = LoggerFactory.getLogger(NotificationServiceClient.class);

    private final RestTemplate restTemplate;

    @Autowired(required = false)
    private LoadBalancerClient loadBalancerClient;

    @Value("${services.notification.url:http://localhost:8084}")
    private String notificationServiceUrl;

    @Value("${services.notification.service-name:Notification}")
    private String notificationServiceName;

    public NotificationServiceClient() {
        this.restTemplate = new RestTemplate();
    }

    private String resolveNotificationUrl() {
        if (loadBalancerClient != null) {
            try {
                var instance = loadBalancerClient.choose(notificationServiceName);
                if (instance != null) {
                    return instance.getUri().toString();
                }
            } catch (Exception e) {
                log.debug("LoadBalancer lookup failed for '{}', falling back to direct URL: {}", notificationServiceName, e.getMessage());
            }
        }
        return notificationServiceUrl;
    }

    public void sendSubscriptionCreatedNotification(Long userId, String userEmail, String policyName,
                                                    BigDecimal premium, String subscriptionNumber) {
        CompletableFuture.runAsync(() -> {
            try {
                String targetUrl = resolveNotificationUrl() + "/api/v1/notifications";
                String recipient = (userEmail != null && !userEmail.isBlank()) ? userEmail : "user" + userId + "@incomeprotection.com";
                String subject = "Insurance Policy Subscription Created - " + policyName;
                String message = String.format(
                        "Dear User, your subscription (%s) for '%s' has been created successfully. Monthly Premium: INR %s. Please complete payment to activate.",
                        subscriptionNumber, policyName, premium);

                Map<String, Object> payload = new HashMap<>();
                payload.put("recipient", recipient);
                payload.put("subject", subject);
                payload.put("message", message);

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

                ResponseEntity<String> response = restTemplate.postForEntity(targetUrl, request, String.class);
                log.info("Notification sent for new subscription {}: status {}", subscriptionNumber, response.getStatusCode());
            } catch (Exception e) {
                log.warn("Could not send subscription created notification (service may be offline): {}", e.getMessage());
            }
        });
    }

    public void sendPaymentSuccessNotification(Long userId, String userEmail, String transactionId,
                                               BigDecimal amount, String subscriptionNumber) {
        CompletableFuture.runAsync(() -> {
            try {
                String targetUrl = resolveNotificationUrl() + "/api/v1/notifications";
                String recipient = (userEmail != null && !userEmail.isBlank()) ? userEmail : "user" + userId + "@incomeprotection.com";
                String subject = "Payment Received - INR " + amount;
                String subInfo = subscriptionNumber != null ? " Subscription: " + subscriptionNumber + "." : "";
                String message = String.format(
                        "Dear User, your premium payment of INR %s has been verified and recorded in the ledger. Transaction ID: %s.%s Thank you!",
                        amount, transactionId, subInfo);

                Map<String, Object> payload = new HashMap<>();
                payload.put("recipient", recipient);
                payload.put("subject", subject);
                payload.put("message", message);

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

                ResponseEntity<String> response = restTemplate.postForEntity(targetUrl, request, String.class);
                log.info("Notification sent for payment success {}: status {}", transactionId, response.getStatusCode());
            } catch (Exception e) {
                log.warn("Could not send payment success notification: {}", e.getMessage());
            }
        });
    }

    public void sendPaymentFailedNotification(Long userId, String userEmail, String orderId, String reason) {
        CompletableFuture.runAsync(() -> {
            try {
                String targetUrl = resolveNotificationUrl() + "/api/v1/notifications";
                String recipient = (userEmail != null && !userEmail.isBlank()) ? userEmail : "user" + userId + "@incomeprotection.com";
                String subject = "Payment Failed Notification";
                String message = String.format(
                        "Dear User, payment for order %s failed. Reason: %s. Please retry your payment.",
                        orderId, reason != null ? reason : "Unknown reason");

                Map<String, Object> payload = new HashMap<>();
                payload.put("recipient", recipient);
                payload.put("subject", subject);
                payload.put("message", message);

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

                restTemplate.postForEntity(targetUrl, request, String.class);
                log.info("Notification sent for payment failure: {}", orderId);
            } catch (Exception e) {
                log.warn("Could not send payment failure notification: {}", e.getMessage());
            }
        });
    }

    public void sendSubscriptionCancelledNotification(Long userId, String userEmail, String subscriptionNumber, String reason) {
        CompletableFuture.runAsync(() -> {
            try {
                String targetUrl = resolveNotificationUrl() + "/api/v1/notifications";
                String recipient = (userEmail != null && !userEmail.isBlank()) ? userEmail : "user" + userId + "@incomeprotection.com";
                String subject = "Subscription Cancelled - " + subscriptionNumber;
                String message = String.format(
                        "Dear User, your subscription %s has been cancelled. Reason: %s.",
                        subscriptionNumber, reason != null ? reason : "Requested by user");

                Map<String, Object> payload = new HashMap<>();
                payload.put("recipient", recipient);
                payload.put("subject", subject);
                payload.put("message", message);

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

                restTemplate.postForEntity(targetUrl, request, String.class);
                log.info("Notification sent for subscription cancellation: {}", subscriptionNumber);
            } catch (Exception e) {
                log.warn("Could not send subscription cancelled notification: {}", e.getMessage());
            }
        });
    }
}
