-- =============================================================================
-- Schema DDL for Billing & Ledger Service
-- Database: income_protection_db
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
    plan_id BIGINT,
    amount DECIMAL(10, 2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'INR',
    payment_method VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL,
    idempotency_key VARCHAR(64),
    failure_reason VARCHAR(255),
    description VARCHAR(255),
    ledger_recorded BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME,
    CONSTRAINT uk_payments_transaction_id UNIQUE (transaction_id),
    KEY idx_payments_user_id (user_id),
    KEY idx_payments_idempotency_key (idempotency_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS ledger_entries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    entry_id VARCHAR(64) NOT NULL,
    transaction_id VARCHAR(64) NOT NULL,
    payment_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    entry_type VARCHAR(20) NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'INR',
    balance_after DECIMAL(12, 2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    description VARCHAR(255) NOT NULL,
    created_at DATETIME NOT NULL,
    CONSTRAINT uk_ledger_entry_id UNIQUE (entry_id),
    CONSTRAINT uk_ledger_transaction_id UNIQUE (transaction_id),
    KEY idx_ledger_user_id (user_id),
    KEY idx_ledger_payment_id (payment_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
