package com.incomeprotection.billing_ledger_service.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Response payload after creating a Razorpay order")
public class CreateOrderResponse {

    @Schema(description = "Razorpay generated Order ID", example = "order_OqX9z5LdGk1234")
    private String razorpayOrderId;

    @Schema(description = "Payment amount in rupees", example = "499.00")
    private BigDecimal amount;

    @Schema(description = "Amount in paise (required by Razorpay frontend SDK)", example = "49900")
    private Long amountInPaise;

    @Schema(description = "Currency code", example = "INR")
    private String currency;

    @Schema(description = "Public Razorpay Key ID for frontend checkout modal", example = "rzp_test_51ZdummyKeyId")
    private String razorpayKeyId;

    @Schema(description = "Internal payment database ID", example = "10")
    private Long paymentId;

    @Schema(description = "Internal transaction tracking ID", example = "TXN-1731000000-A1B2C3D4")
    private String transactionId;

    @Schema(description = "Associated subscription ID if available", example = "1")
    private Long subscriptionId;

    public CreateOrderResponse() {
    }

    public CreateOrderResponse(String razorpayOrderId, BigDecimal amount, Long amountInPaise,
                               String currency, String razorpayKeyId, Long paymentId,
                               String transactionId, Long subscriptionId) {
        this.razorpayOrderId = razorpayOrderId;
        this.amount = amount;
        this.amountInPaise = amountInPaise;
        this.currency = currency;
        this.razorpayKeyId = razorpayKeyId;
        this.paymentId = paymentId;
        this.transactionId = transactionId;
        this.subscriptionId = subscriptionId;
    }

    public String getRazorpayOrderId() {
        return razorpayOrderId;
    }

    public void setRazorpayOrderId(String razorpayOrderId) {
        this.razorpayOrderId = razorpayOrderId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Long getAmountInPaise() {
        return amountInPaise;
    }

    public void setAmountInPaise(Long amountInPaise) {
        this.amountInPaise = amountInPaise;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getRazorpayKeyId() {
        return razorpayKeyId;
    }

    public void setRazorpayKeyId(String razorpayKeyId) {
        this.razorpayKeyId = razorpayKeyId;
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(Long paymentId) {
        this.paymentId = paymentId;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public Long getSubscriptionId() {
        return subscriptionId;
    }

    public void setSubscriptionId(Long subscriptionId) {
        this.subscriptionId = subscriptionId;
    }
}
