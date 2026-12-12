package com.incomeprotection.billing_ledger_service.config;

import com.incomeprotection.billing_ledger_service.entity.PremiumPlan;
import com.incomeprotection.billing_ledger_service.entity.Subscription;
import com.incomeprotection.billing_ledger_service.entity.SubscriptionStatus;
import com.incomeprotection.billing_ledger_service.repository.PremiumPlanRepository;
import com.incomeprotection.billing_ledger_service.repository.SubscriptionRepository;
import com.incomeprotection.billing_ledger_service.service.LedgerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final PremiumPlanRepository premiumPlanRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final LedgerService ledgerService;

    public DataInitializer(PremiumPlanRepository premiumPlanRepository,
                           SubscriptionRepository subscriptionRepository,
                           LedgerService ledgerService) {
        this.premiumPlanRepository = premiumPlanRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.ledgerService = ledgerService;
    }

    @Override
    public void run(String... args) {
        ledgerService.ensureDefaultAccounts();
        log.info("Verified default double-entry chart of accounts.");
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
                    new BigDecimal("60000.00"),
                    new BigDecimal("1166.00"),
                    5,
                    true
            );

            PremiumPlan premiumPlus = new PremiumPlan(
                    "PREMIUM_PLUS",
                    "Premium Family Income Guard",
                    "High-tier micro-insurance plan with immediate accident coverage, ICU allowance, and family sustenance guarantee for high-activity platform workers.",
                    new BigDecimal("750.00"),
                    new BigDecimal("75000.00"),
                    30,
                    new BigDecimal("30000.00"),
                    new BigDecimal("150000.00"),
                    new BigDecimal("2500.00"),
                    2,
                    true
            );

            premiumPlanRepository.saveAll(List.of(gigStarter, standardAssurance, premiumPlus));
            log.info("Initialized 3 default micro-insurance premium plans successfully.");
        }

        if (subscriptionRepository.count() == 0) {
            log.info("Initializing demo subscription records...");
            Subscription demoSub1 = new Subscription(
                    "SUB-DEMO-001",
                    1L,
                    1L,
                    "Gig Worker Starter Shield",
                    new BigDecimal("150.00"),
                    new BigDecimal("15000.00"),
                    LocalDate.now().minusDays(15),
                    LocalDate.now().plusDays(15),
                    LocalDate.now().plusMonths(12),
                    SubscriptionStatus.ACTIVE
            );

            Subscription demoSub2 = new Subscription(
                    "SUB-DEMO-002",
                    2L,
                    2L,
                    "Standard Income Assurance",
                    new BigDecimal("350.00"),
                    new BigDecimal("35000.00"),
                    LocalDate.now(),
                    LocalDate.now().plusMonths(1),
                    LocalDate.now().plusMonths(12),
                    SubscriptionStatus.PENDING
            );

            subscriptionRepository.saveAll(List.of(demoSub1, demoSub2));
            log.info("Initialized default demo subscriptions.");
        }
    }
}
