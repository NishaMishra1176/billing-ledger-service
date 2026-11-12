package com.incomeprotection.billing_ledger_service.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Request payload to cancel an active policy subscription")
public class CancelSubscriptionRequest {

    @Schema(description = "Reason for cancelling subscription", example = "No longer needed / employment status changed")
    private String reason;

    public CancelSubscriptionRequest() {
    }

    public CancelSubscriptionRequest(String reason) {
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
