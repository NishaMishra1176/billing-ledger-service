# Billing & Ledger Service (Microservice)

A production-ready Spring Boot microservice (`port 8082`) for **Income Protection & Micro-Insurance** providing:
- **Premium Plans & Tiered Micro-Insurance Calculation**
- **Policy Subscriptions & Billing Cycles**
- **Razorpay (Test Mode) & Direct Simulated Payment Processing with Refunds**
- **True Double-Entry Financial Ledger** (Chart of Accounts, Balanced Journals, Running Account Balances, and Trial Balance)

> See [billing-ledger-service/README.md](billing-ledger-service/README.md) for the full architecture, Chart of Accounts, double-entry posting rules, database schema, and complete REST API reference.

## 🚀 Quick Start

```powershell
cd billing-ledger-service
.\mvnw.cmd spring-boot:run
```

Run tests:
```powershell
cd billing-ledger-service
.\mvnw.cmd test
```
