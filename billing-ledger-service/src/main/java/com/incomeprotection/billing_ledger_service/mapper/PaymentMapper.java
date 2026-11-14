package com.incomeprotection.billing_ledger_service.mapper;

import com.incomeprotection.billing_ledger_service.dto.request.PaymentRequest;
import com.incomeprotection.billing_ledger_service.dto.response.PaymentResponse;
import com.incomeprotection.billing_ledger_service.entity.Payment;
import com.incomeprotection.billing_ledger_service.entity.PaymentStatus;
import org.springframework.stereotype.Component;

@Component
public class PaymentMapper {

    public Payment toEntity(PaymentRequest request, String transactionId, PaymentStatus status) {
        if (request == null) {
            return null;
        }

        Payment payment = new Payment();
        payment.setTransactionId(transactionId);
        payment.setUserId(request.getUserId());
        payment.setPlanId(request.getPlanId());
        payment.setPolicyId(request.getPolicyId());
        payment.setSubscriptionId(request.getSubscriptionId());
        payment.setAmount(request.getAmount());
        payment.setCurrency(request.getCurrency() != null ? request.getCurrency().toUpperCase() : "INR");
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setStatus(status);
        payment.setIdempotencyKey(request.getIdempotencyKey());
        payment.setDescription(request.getDescription());
        payment.setFailureReason(request.getFailureReason());
        payment.setLedgerRecorded(false);
        return payment;
    }

    public PaymentResponse toResponse(Payment payment) {
        return toResponse(payment, null);
    }

    public PaymentResponse toResponse(Payment payment, String ledgerEntryId) {
        if (payment == null) {
            return null;
        }

        return new PaymentResponse(
                payment.getId(),
                payment.getTransactionId(),
                payment.getUserId(),
                payment.getSubscriptionId(),
                payment.getPolicyId(),
                payment.getPlanId(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getPaymentMethod(),
                payment.getStatus() != null ? payment.getStatus().name() : null,
                payment.getRazorpayOrderId(),
                payment.getRazorpayPaymentId(),
                payment.getIdempotencyKey(),
                payment.getFailureReason(),
                payment.getDescription(),
                payment.isLedgerRecorded(),
                ledgerEntryId,
                payment.getCreatedAt(),
                payment.getUpdatedAt()
        );
    }
}
