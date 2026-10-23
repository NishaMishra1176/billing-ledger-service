package com.incomeprotection.billing_ledger_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Value("${server.port:8082}")
    private String serverPort;

    @Bean
    public OpenAPI billingLedgerOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Billing & Ledger Microservice API")
                        .version("1.0.0")
                        .description("Microservice for Income Protection and Micro-Insurance Platform managing premium plans, risk calculations, transactional simulated payments, and immutable double-entry ledger audits.")
                        .contact(new Contact()
                                .name("Income Protection Engineering Team")
                                .email("dev@incomeprotection.com")))
                .servers(List.of(
                        new Server().url("http://localhost:" + serverPort).description("Direct Microservice Instance"),
                        new Server().url("http://localhost:8080").description("API Gateway Route")
                ));
    }
}
