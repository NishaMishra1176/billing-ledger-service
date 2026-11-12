package com.incomeprotection.billing_ledger_service.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request payload to cryptographically verify Razorpay payment and capture ledger record")
public class VerifyPaymentRequest {

    @Schema(description = "Razorpay Order ID returned from create-order", example = "order_OqX9z5LdGk1234", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Razorpay Order ID is required")
    private String razorpayOrderId;

    @Schema(description = "Razorpay Payment ID returned from Razorpay modal/SDK", example = "pay_OqXA56T123456", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Razorpay Payment ID is required")
    private String razorpayPaymentId;

    @Schema(description = "Cryptographic HMAC-SHA256 signature calculated by Razorpay", example = "9b64...528a", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Razorpay Signature is required")
    private String razorpaySignature;

    public VerifyPaymentRequest() {
    }

    public VerifyPaymentRequest(String razorpayOrderId, String razorpayPaymentId, String razorpaySignature) {
        this.razorpayOrderId = razorpayOrderId;
        this.razorpayPaymentId = razorpayPaymentId;
        this.razorpaySignature = razorpaySignature;
    }

    public String getRazorpayOrderId() {
        return razorpayOrderId;
    }

    public void setRazorpayOrderId(String razorpayOrderId) {
        this.razorpayOrderId = razorpayOrderId;
    }

    public String getRazorpayPaymentId() {
        return razorpayPaymentId;
    }

    public void setRazorpayPaymentId(String razorpayPaymentId) {
        this.razorpayPaymentId = razorpayPaymentId;
    }

    public String getRazorpaySignature() {
        return razorpaySignature;
    }

    public void setRazorpaySignature(String razorpaySignature) {
        this.razorpaySignature = razorpaySignature;
    }
}
