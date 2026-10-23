package com.incomeprotection.billing_ledger_service.config;

import com.incomeprotection.billing_ledger_service.entity.PremiumPlan;
import com.incomeprotection.billing_ledger_service.repository.PremiumPlanRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final PremiumPlanRepository premiumPlanRepository;

    public DataInitializer(PremiumPlanRepository premiumPlanRepository) {
        this.premiumPlanRepository = premiumPlanRepository;
    }

    @Override
    public void run(String... args) {
        if (premiumPlanRepository.count() == 0) {
            log.info("No premium plans found. Initializing default income protection plans...");

            PremiumPlan gigStarter = new PremiumPlan(
                    "GIG_STARTER",
                    "Gig Worker Starter Shield",
                    "Entry-level income protection designed for quick-commerce and food delivery riders. Covers sudden temporary illness and minor work accidents.",
                    new BigDecimal("150.00"),
                    new BigDecimal("15000.00"),
                    30,
                    new BigDecimal("5000.00"),
                    new BigDecimal("25000.00"),
                    new BigDecimal("500.00"),
                    3,
                    true
            );

            PremiumPlan standardAssurance = new PremiumPlan(
                    "STANDARD_ASSURANCE",
                    "Standard Income Assurance",
                    "Comprehensive coverage safeguarding up to 60% of monthly average earnings during prolonged medical leave or hospitalization.",
                    new BigDecimal("350.00"),
                    new BigDecimal("35000.00"),
                    30,
                    new BigDecimal("15000.00"),
                    new BigDecimal("50000.00"),
                    new BigDecimal("1200.00"),
                    2,
                    true
            );

            PremiumPlan premiumGuardian = new PremiumPlan(
                    "PREMIUM_GUARDIAN",
                    "Premium Gig Guardian Plus",
                    "High-tier micro-insurance package for experienced fleet contractors and freelance professionals with maximum daily income replacement.",
                    new BigDecimal("650.00"),
                    new BigDecimal("75000.00"),
                    30,
                    new BigDecimal("30000.00"),
                    new BigDecimal("120000.00"),
                    new BigDecimal("25000.00"),
                    1,
                    true
            );

            premiumPlanRepository.saveAll(List.of(gigStarter, standardAssurance, premiumGuardian));
            log.info("Initialized 3 default micro-insurance premium plans successfully.");
        } else {
            log.info("Existing premium plans detected ({} found). Skipping plan seeding.", premiumPlanRepository.count());
        }
    }
}
