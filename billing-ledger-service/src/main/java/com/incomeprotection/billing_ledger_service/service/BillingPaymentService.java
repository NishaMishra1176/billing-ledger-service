package com.incomeprotection.billing_ledger_service.service;

import com.incomeprotection.billing_ledger_service.dto.request.CreateOrderRequest;
import com.incomeprotection.billing_ledger_service.dto.request.PaymentRequest;
import com.incomeprotection.billing_ledger_service.dto.request.PaymentStatusUpdateRequest;
import com.incomeprotection.billing_ledger_service.dto.request.VerifyPaymentRequest;
import com.incomeprotection.billing_ledger_service.dto.response.CreateOrderResponse;
import com.incomeprotection.billing_ledger_service.dto.response.PaymentResponse;

import java.util.List;

public interface BillingPaymentService {

    // Razorpay Integration
    CreateOrderResponse createRazorpayOrder(CreateOrderRequest request, Long authUserId, boolean isAdmin);

    PaymentResponse verifyRazorpayPayment(VerifyPaymentRequest request);

    PaymentResponse recordPaymentFailure(String orderId, String reason);

    PaymentResponse getPaymentByOrderId(String orderId, Long authUserId, boolean isAdmin);

    String calculateSignature(String orderId, String paymentId);

    // Core Billing Payments
    PaymentResponse processPayment(PaymentRequest request);

    PaymentResponse getPaymentById(Long paymentId);

    PaymentResponse getPaymentById(Long paymentId, Long authUserId, boolean isAdmin);

    List<PaymentResponse> getPaymentsByUserId(Long userId);

    List<PaymentResponse> getPaymentsByUserId(Long userId, Long authUserId, boolean isAdmin);

    PaymentResponse updatePaymentStatus(Long paymentId, PaymentStatusUpdateRequest request);

    PaymentResponse refundPayment(Long paymentId, String reason, Long authUserId, boolean isAdmin);
}
