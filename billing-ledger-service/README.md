# Billing & Ledger Service (Microservice)

A production-ready Spring Boot microservice (`port 8082`) for **Income Protection & Micro-Insurance** providing:
- **Premium Plans & Tiered Micro-Insurance Calculation**
- **Policy Subscriptions & Billing Cycles**
- **Razorpay (Test Mode) & Direct Simulated Payment Processing with Refunds**
- **True Double-Entry Financial Ledger** (Chart of Accounts, Balanced Journals, Running Account Balances, and Trial Balance)

---

## 🏛 Architecture & Package Structure

```text
com.incomeprotection.billing_ledger_service
├── client
│   ├── NotificationServiceClient.java       # Async notifications (subscription, payment success/failure)
│   └── PolicyServiceClient.java             # Fetches policy details from user-policy-service
├── config
│   ├── CorsConfig.java                      # CORS configuration
│   ├── DataInitializer.java                 # Seeds default plans, demo subscriptions & Chart of Accounts
│   ├── OpenApiConfig.java                   # Swagger / OpenAPI 3 with JWT bearerAuth
│   ├── RazorpayConfig.java                  # Razorpay SDK client & test-mode sandbox fallback
│   └── SecurityConfig.java                  # Stateless JWT filter & method security
├── controller
│   ├── BillingController.java               # /api/v1/billing (plans, quotes, payments, ledger)
│   ├── LedgerController.java                # /api/v1/ledger (double-entry journals, accounts, trial balance)
│   ├── PaymentController.java               # /api/v1/payments (Razorpay orders, verify, fail, refund)
│   └── SubscriptionController.java          # /api/v1/subscriptions (create, list, cancel)
├── dto
│   ├── request/                             # CreateOrderRequest, VerifyPaymentRequest, CreateJournalRequest, etc.
│   └── response/                            # ApiResponse, PaymentResponse, JournalEntryResponse, TrialBalanceResponse, etc.
├── entity
│   ├── AccountType.java                     # ASSET, LIABILITY, EQUITY, REVENUE, EXPENSE
│   ├── JournalEntry.java                    # Balanced journal header (totalDebit == totalCredit)
│   ├── LedgerAccount.java                   # Chart of Accounts & running balances
│   ├── LedgerEntry.java                     # Immutable DEBIT / CREDIT ledger line items
│   ├── LedgerEntryType.java                 # DEBIT, CREDIT
│   ├── LedgerReferenceType.java             # PAYMENT, REFUND, CLAIM_PAYOUT, REVERSAL, ADJUSTMENT, SUBSCRIPTION
│   ├── LedgerStatus.java                    # POSTED, SETTLED, REVERSED
│   ├── NormalBalance.java                   # DEBIT, CREDIT
│   ├── Payment.java                         # Payment transactions & Razorpay metadata
│   ├── PaymentStatus.java                   # CREATED, PENDING, SUCCESS, FAILED, REFUNDED
│   ├── PremiumPlan.java                     # Micro-insurance plans
│   ├── Subscription.java                    # Policyholder subscriptions & billing dates
│   └── SubscriptionStatus.java              # PENDING, ACTIVE, PAYMENT_FAILED, CANCELLED, EXPIRED
├── exception/                               # GlobalExceptionHandler & domain exceptions
├── mapper/                                  # Entity <-> DTO mappers
├── repository/                              # Spring Data JPA repositories
├── security/                                # JwtTokenProvider, JwtAuthenticationFilter, UserPrincipal
└── service/                                 # Interfaces & transactional implementations
```

---

## 📒 Double-Entry Ledger Design

Every financial transaction is recorded atomically as a **balanced `JournalEntry`** (`totalDebit == totalCredit`) containing two or more immutable **`LedgerEntry`** lines against named accounts in **`ledger_accounts`**:

### 1. Chart of Accounts (`ledger_accounts`)

| Account Code | Account Name | Account Type | Normal Balance | Purpose |
|---|---|---|---|---|
| `1001` | Payment Gateway & Cash Clearing | `ASSET` | `DEBIT` | Cash / Razorpay clearing asset |
| `2001` | GST Tax Payable (18%) | `LIABILITY` | `CREDIT` | Statutory 18% GST collected on premiums |
| `2002` | Claims Payable | `LIABILITY` | `CREDIT` | Approved claims owed to policyholders |
| `4001` | Micro-Insurance Premium Revenue | `REVENUE` | `CREDIT` | Earned net premium revenue |
| `5001` | Claims Benefit Expense | `EXPENSE` | `DEBIT` | Income protection claim payouts |
| `5002` | Premium Refunds & Reversals | `EXPENSE` | `DEBIT` | Refunded or reversed premiums |
| `USER_{userId}` | Policyholder Account #{userId} | `LIABILITY` | `CREDIT` | Per-user policyholder sub-ledger (auto-created) |

### 2. Double-Entry Posting Rules

- **Premium Payment (`PAYMENT`)**:
  - **DEBIT** `1001` (`Payment Gateway & Cash Clearing`) — increases platform cash asset.
  - **CREDIT** `USER_{userId}` (`Policyholder Account #{userId}`) — increases policyholder ledger balance.
  - Idempotency enforced by unique `journal_entries.transaction_id`.
- **Payment Refund / Reversal (`REFUND`)**:
  - **DEBIT** `USER_{userId}` (`Policyholder Account #{userId}`) — decreases policyholder balance.
  - **CREDIT** `1001` (`Payment Gateway & Cash Clearing`) — decreases platform cash asset.
  - Triggered via `POST /api/v1/payments/{paymentId}/refund` or `PATCH` status to `REFUNDED`.
- **Manual / Adjustment Journals (`POST /api/v1/ledger/journals`)**:
  - Admin-only endpoint accepting 2+ lines (`DEBIT` / `CREDIT`).
  - Strictly validates `SUM(DEBIT) == SUM(CREDIT)` and positive line amounts before committing.
- **Trial Balance (`GET /api/v1/ledger/trial-balance`)**:
  - Aggregates `totalDebits`, `totalCredits`, and `netBalance` per account and verifies `totalDebits == totalCredits` (`balanced: true`).

---

## 💳 Billing, Premium Calculation & Payments

1. **Tiered Micro-Insurance Premium Calculation (`POST /api/v1/billing/premium/calculate`)**:
   - **Low Income (< ₹15,000)**: `0.85x` subsidized concession (15% off)
   - **Moderate Income (₹15,000 – ₹30,000)**: `1.00x` baseline
   - **Mid Income (₹30,001 – ₹60,000)**: `1.15x` tier
   - **High Income (> ₹60,000)**: `1.30x` tier
   - **Tenure Discounts**: 3 months (`5%`), 6 months (`10%`), 12 months (`15%`)
   - **Statutory Tax**: Itemized `18%` GST breakdown
2. **Subscriptions (`PENDING` -> `ACTIVE` / `PAYMENT_FAILED` / `CANCELLED` / `EXPIRED`)**:
   - Creating a subscription schedules `nextBillingDate` (+1 month).
   - Successful payment verification activates `PENDING` subscriptions and advances `nextBillingDate`.
3. **Payment Safety & Razorpay Test Mode**:
   - Blocks requests containing raw `cardNumber`, `cvv`, or `pin`.
   - Supports idempotency via `idempotencyKey`.
   - Verifies Razorpay HMAC-SHA256 signatures before posting `PAYMENT` double-entry journals.

---

## 📡 Complete REST API Reference

### Double-Entry Ledger (`/api/v1/ledger`)

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/api/v1/ledger/user/{userId}` | Owner / Admin | User's ledger entries with running `balanceAfter` |
| `GET` | `/api/v1/ledger/user/{userId}/summary` | Owner / Admin | User's balance summary (`currentBalance`, `totalCredits`, `totalDebits`, entries) |
| `GET` | `/api/v1/ledger/{transactionId}` | Owner / Admin | Primary ledger entry by transaction ID |
| `GET` | `/api/v1/ledger/entry/{entryId}` | Owner / Admin | Specific ledger line by `entryId` (`LED-...`) |
| `GET` | `/api/v1/ledger/journal/transaction/{transactionId}` | Owner / Admin | Full balanced double-entry journal (all DEBIT/CREDIT legs) |
| `GET` | `/api/v1/ledger/journals/{journalNumber}` | Owner / Admin | Full double-entry journal by `journalNumber` (`JRN-...`) |
| `POST` | `/api/v1/ledger/journals` | Admin | Post a balanced multi-leg double-entry journal |
| `GET` | `/api/v1/ledger/journals` | Admin | List all double-entry journals |
| `GET` | `/api/v1/ledger/accounts` | Admin | List Chart of Accounts and live balances |
| `GET` | `/api/v1/ledger/accounts/{accountCode}/statement` | Admin | Account statement (all DEBIT/CREDIT lines for an account) |
| `GET` | `/api/v1/ledger/trial-balance` | Admin | Platform-wide trial balance (`totalDebits == totalCredits`) |
| `GET` | `/api/v1/ledger/all` | Admin | All platform ledger entries |

### Payments (`/api/v1/payments`)

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/v1/payments/create-order` | Create Razorpay order (Test Mode / Sandbox) |
| `POST` | `/api/v1/payments/verify` | Verify HMAC-SHA256 signature, activate subscription, post double-entry journal |
| `POST` | `/api/v1/payments/fail/{orderId}` | Record payment failure |
| `POST` | `/api/v1/payments` | Direct simulated payment with double-entry ledger posting on `SUCCESS` |
| `PATCH` | `/api/v1/payments/{paymentId}/status` | Update payment status (`SUCCESS`, `FAILED`, `REFUNDED`) |
| `POST` | `/api/v1/payments/{paymentId}/refund` | Refund a `SUCCESS` payment and post double-entry reversal journal |
| `GET` | `/api/v1/payments/{paymentId}` | Get payment by ID |
| `GET` | `/api/v1/payments/order/{orderId}` | Get payment by Razorpay Order ID |
| `GET` | `/api/v1/payments/user/{userId}` | Get payment history for user |
| `GET` | `/api/v1/payments/demo/signature` | Compute test HMAC-SHA256 signature |

### Billing & Subscriptions (`/api/v1/billing`, `/api/v1/subscriptions`)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/v1/billing/health` | Service health check |
| `GET` | `/api/v1/billing/plans` | List active micro-insurance premium plans |
| `POST` | `/api/v1/billing/plans` | Create a new premium plan |
| `POST` | `/api/v1/billing/premium/calculate` | Calculate income-bracket & tenure-adjusted premium + 18% GST |
| `GET` | `/api/v1/billing/ledger/user/{userId}` | User ledger entries |
| `GET` | `/api/v1/billing/ledger/{transactionId}` | Ledger entry by transaction ID |
| `GET` | `/api/v1/billing/ledger/journal/{transactionId}` | Balanced double-entry journal by transaction ID |
| `GET` | `/api/v1/billing/ledger/trial-balance` | Platform-wide double-entry trial balance |
| `POST` | `/api/v1/subscriptions` | Create subscription |
| `GET` | `/api/v1/subscriptions/{id}` | Get subscription by ID |
| `GET` | `/api/v1/subscriptions/user/{userId}` | List user subscriptions (optional `?status=`) |
| `GET` | `/api/v1/subscriptions/user/{userId}/active` | List active subscriptions |
| `GET` | `/api/v1/subscriptions/user/{userId}/expired` | List expired subscriptions |
| `POST` | `/api/v1/subscriptions/{id}/cancel` | Cancel subscription |

---

## 🗄 Database Schema (`billing_ledger_db`)

Defined in `src/main/resources/schema.sql`:
- `premium_plans`: Plan definitions, income bounds, daily benefit, waiting period
- `subscriptions`: Policyholder subscriptions, billing cycle, next billing date
- `payments`: Payment records, Razorpay order/payment/signature, idempotency key
- `ledger_accounts`: Chart of Accounts (`account_code`, `account_type`, `normal_balance`, `balance`)
- `journal_entries`: Balanced journal headers (`journal_number`, `transaction_id`, `total_debit`, `total_credit`, `balanced`)
- `ledger_entries`: Immutable `DEBIT` / `CREDIT` line items linked to `journal_id` and `account_code`

---

## 🚀 Running & Testing

- **Swagger UI**: `http://localhost:8082/swagger-ui.html`
- **API Gateway Route**: `http://localhost:8080` (`services.billing-ledger.url=http://localhost:8082`)
- **Run Service**:
  ```powershell
  cd billing-ledger-service
  .\mvnw.cmd spring-boot:run
  ```
- **Run Tests** (uses H2 in-memory DB in MySQL mode):
  ```powershell
  cd billing-ledger-service
  .\mvnw.cmd test
  ```
