package com.incomeprotection.billing_ledger_service.service;

import com.incomeprotection.billing_ledger_service.dto.request.PaymentRequest;
import com.incomeprotection.billing_ledger_service.dto.request.PaymentStatusUpdateRequest;
import com.incomeprotection.billing_ledger_service.dto.response.PaymentResponse;

import java.util.List;

public interface BillingPaymentService {

    PaymentResponse processPayment(PaymentRequest request);

    PaymentResponse getPaymentById(Long paymentId);

    List<PaymentResponse> getPaymentsByUserId(Long userId);

    PaymentResponse updatePaymentStatus(Long paymentId, PaymentStatusUpdateRequest request);
}
