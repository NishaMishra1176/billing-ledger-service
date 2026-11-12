package com.incomeprotection.billing_ledger_service.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Map;

@Component
public class PolicyServiceClient {

    private static final Logger log = LoggerFactory.getLogger(PolicyServiceClient.class);

    private final RestTemplate restTemplate;

    @Autowired(required = false)
    private LoadBalancerClient loadBalancerClient;

    @Value("${services.user-policy.url:http://localhost:8081}")
    private String userPolicyServiceUrl;

    @Value("${services.user-policy.service-name:user-policy-service}")
    private String userPolicyServiceName;

    public PolicyServiceClient() {
        this.restTemplate = new RestTemplate();
    }

    private String resolveUserPolicyUrl() {
        if (loadBalancerClient != null) {
            try {
                var instance = loadBalancerClient.choose(userPolicyServiceName);
                if (instance != null) {
                    return instance.getUri().toString();
                }
            } catch (Exception e) {
                log.debug("LoadBalancer lookup failed for '{}', falling back to direct URL: {}", userPolicyServiceName, e.getMessage());
            }
        }
        return userPolicyServiceUrl;
    }

    @SuppressWarnings("unchecked")
    public PolicyInfo getPolicyDetails(Long policyId) {
        try {
            String url = resolveUserPolicyUrl() + "/api/v1/policies/" + policyId;
            log.info("Fetching policy details from: {}", url);
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> body = response.getBody();
                Map<String, Object> data = body.containsKey("data") && body.get("data") instanceof Map
                        ? (Map<String, Object>) body.get("data")
                        : body;

                String name = data.get("name") != null ? data.get("name").toString() : "Policy #" + policyId;
                BigDecimal premium = null;
                if (data.get("basePremium") != null) {
                    premium = new BigDecimal(data.get("basePremium").toString());
                } else if (data.get("monthlyPremium") != null) {
                    premium = new BigDecimal(data.get("monthlyPremium").toString());
                } else if (data.get("premium") != null) {
                    premium = new BigDecimal(data.get("premium").toString());
                }

                BigDecimal coverage = null;
                if (data.get("coverageAmount") != null) {
                    coverage = new BigDecimal(data.get("coverageAmount").toString());
                }

                return new PolicyInfo(policyId, name, premium, coverage);
            }
        } catch (Exception e) {
            log.warn("Could not retrieve policy {} from user-policy-service: {}. Using fallback defaults.", policyId, e.getMessage());
        }
        return new PolicyInfo(policyId, "Policy #" + policyId, new BigDecimal("299.00"), new BigDecimal("30000.00"));
    }

    public static class PolicyInfo {
        private final Long policyId;
        private final String policyName;
        private final BigDecimal monthlyPremium;
        private final BigDecimal coverageAmount;

        public PolicyInfo(Long policyId, String policyName, BigDecimal monthlyPremium, BigDecimal coverageAmount) {
            this.policyId = policyId;
            this.policyName = policyName;
            this.monthlyPremium = monthlyPremium != null ? monthlyPremium : new BigDecimal("299.00");
            this.coverageAmount = coverageAmount != null ? coverageAmount : new BigDecimal("30000.00");
        }

        public Long getPolicyId() {
            return policyId;
        }

        public String getPolicyName() {
            return policyName;
        }

        public BigDecimal getMonthlyPremium() {
            return monthlyPremium;
        }

        public BigDecimal getCoverageAmount() {
            return coverageAmount;
        }
    }
}
