package com.incomeprotection.billing_ledger_service.config;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RazorpayConfig {

    private static final Logger log = LoggerFactory.getLogger(RazorpayConfig.class);

    @Value("${razorpay.key-id:rzp_test_51ZdummyKeyId}")
    private String keyId;

    @Value("${razorpay.key-secret:dummySecretKey1234567890}")
    private String keySecret;

    @Value("${razorpay.currency:INR}")
    private String currency;

    @Value("${razorpay.company-name:Income Protection & Micro-Insurance Platform}")
    private String companyName;

    @Bean
    public RazorpayClient razorpayClient() {
        if (keyId == null || keyId.isBlank() || keyId.contains("dummy")) {
            log.info("Razorpay credentials not provided or using dummy values. Test Mode sandbox active.");
            return null;
        }

        try {
            RazorpayClient client = new RazorpayClient(keyId, keySecret);
            log.info("RazorpayClient initialized successfully with Key ID: {}", keyId);
            return client;
        } catch (RazorpayException e) {
            log.warn("Could not initialize RazorpayClient with provided credentials: {}. Fallback sandbox active.", e.getMessage());
            return null;
        }
    }

    public String getKeyId() {
        return keyId;
    }

    public void setKeyId(String keyId) {
        this.keyId = keyId;
    }

    public String getKeySecret() {
        return keySecret;
    }

    public void setKeySecret(String keySecret) {
        this.keySecret = keySecret;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }
}
