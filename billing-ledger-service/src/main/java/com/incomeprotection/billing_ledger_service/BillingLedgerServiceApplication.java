package com.incomeprotection.billing_ledger_service;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

import java.io.File;

@SpringBootApplication
@EnableDiscoveryClient
public class BillingLedgerServiceApplication {

    public static void main(String[] args) {
        loadEnvironmentVariables();
        SpringApplication.run(BillingLedgerServiceApplication.class, args);
    }

    private static void loadEnvironmentVariables() {
        try {
            // Check current directory first, then parent directories
            String directory = new File(".env").exists() ? "./" 
                    : (new File("../.env").exists() ? "../" 
                    : (new File("../../.env").exists() ? "../../" : "./"));
            
            Dotenv dotenv = Dotenv.configure()
                    .directory(directory)
                    .ignoreIfMissing()
                    .load();

            dotenv.entries().forEach(entry -> {
                if (System.getProperty(entry.getKey()) == null && System.getenv(entry.getKey()) == null) {
                    System.setProperty(entry.getKey(), entry.getValue());
                }
            });
        } catch (Exception ignored) {
            // Fallback gracefully to system environment variables or defaults
        }
    }
}
