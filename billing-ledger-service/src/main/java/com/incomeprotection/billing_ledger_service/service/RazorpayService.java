package com.incomeprotection.billing_ledger_service.service;

import com.razorpay.Order;

import java.math.BigDecimal;
import java.util.Map;

public interface RazorpayService {

    Order createOrder(BigDecimal amount, String currency, String receipt, Map<String, String> notes);

    boolean verifySignature(String orderId, String paymentId, String signature);

    String calculateSignature(String orderId, String paymentId);

    String getKeyId();
}
