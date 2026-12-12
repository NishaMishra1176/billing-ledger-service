-- =============================================================================
-- Schema DDL for Billing & Ledger Service (Double-Entry Ledger)
-- Database: billing_ledger_db
-- =============================================================================

CREATE TABLE IF NOT EXISTS premium_plans (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    plan_code VARCHAR(50) NOT NULL,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    base_premium DECIMAL(10, 2) NOT NULL,
    coverage_amount DECIMAL(12, 2) NOT NULL,
    duration_days INT NOT NULL,
    min_income DECIMAL(10, 2) NOT NULL,
    max_income DECIMAL(10, 2) NOT NULL,
    daily_benefit_amount DECIMAL(10, 2),
    waiting_period_days INT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME,
    CONSTRAINT uk_premium_plans_plan_code UNIQUE (plan_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_id VARCHAR(64) NOT NULL,
    user_id BIGINT NOT NULL,
    subscription_id BIGINT,
    policy_id BIGINT,
    plan_id BIGINT,
    amount DECIMAL(10, 2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'INR',
    payment_method VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL,
    razorpay_order_id VARCHAR(64),
    razorpay_payment_id VARCHAR(64),
    razorpay_signature VARCHAR(255),
    idempotency_key VARCHAR(64),
    failure_reason VARCHAR(255),
    description VARCHAR(255),
    ledger_recorded BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME,
    CONSTRAINT uk_payments_transaction_id UNIQUE (transaction_id),
    KEY idx_payments_user_id (user_id),
    KEY idx_payments_razorpay_order_id (razorpay_order_id),
    KEY idx_payments_subscription_id (subscription_id),
    KEY idx_payments_idempotency_key (idempotency_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS ledger_accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_code VARCHAR(64) NOT NULL,
    account_name VARCHAR(150) NOT NULL,
    account_type VARCHAR(20) NOT NULL,
    normal_balance VARCHAR(10) NOT NULL,
    user_id BIGINT,
    currency VARCHAR(10) NOT NULL DEFAULT 'INR',
    balance DECIMAL(14, 2) NOT NULL DEFAULT 0.00,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    description VARCHAR(255),
    created_at DATETIME NOT NULL,
    updated_at DATETIME,
    CONSTRAINT uk_ledger_account_code UNIQUE (account_code),
    KEY idx_ledger_account_type (account_type),
    KEY idx_ledger_account_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS journal_entries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    journal_number VARCHAR(64) NOT NULL,
    transaction_id VARCHAR(64) NOT NULL,
    reference_type VARCHAR(30) NOT NULL,
    payment_id BIGINT,
    subscription_id BIGINT,
    user_id BIGINT,
    total_debit DECIMAL(14, 2) NOT NULL,
    total_credit DECIMAL(14, 2) NOT NULL,
    balanced BOOLEAN NOT NULL DEFAULT TRUE,
    currency VARCHAR(10) NOT NULL DEFAULT 'INR',
    status VARCHAR(20) NOT NULL DEFAULT 'POSTED',
    description VARCHAR(255) NOT NULL,
    created_at DATETIME NOT NULL,
    CONSTRAINT uk_journal_number UNIQUE (journal_number),
    CONSTRAINT uk_journal_transaction_id UNIQUE (transaction_id),
    KEY idx_journal_user_id (user_id),
    KEY idx_journal_payment_id (payment_id),
    KEY idx_journal_reference_type (reference_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS ledger_entries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    entry_id VARCHAR(64) NOT NULL,
    journal_id BIGINT,
    journal_number VARCHAR(64),
    transaction_id VARCHAR(64) NOT NULL,
    account_code VARCHAR(64),
    account_name VARCHAR(150),
    account_type VARCHAR(20),
    reference_type VARCHAR(30),
    payment_id BIGINT,
    subscription_id BIGINT,
    user_id BIGINT,
    entry_type VARCHAR(20) NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'INR',
    balance_after DECIMAL(12, 2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    description VARCHAR(255) NOT NULL,
    created_at DATETIME NOT NULL,
    CONSTRAINT uk_ledger_entry_id UNIQUE (entry_id),
    KEY idx_ledger_transaction_id (transaction_id),
    KEY idx_ledger_journal_id (journal_id),
    KEY idx_ledger_account_code (account_code),
    KEY idx_ledger_user_id (user_id),
    KEY idx_ledger_payment_id (payment_id),
    KEY idx_ledger_subscription_id (subscription_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
