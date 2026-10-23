# Billing & Ledger Service (Microservice)

A production-ready microservice built with **Spring Boot**, **Spring Data JPA**, **MySQL**, and **Springdoc OpenAPI (Swagger UI)** for premium plan management, tiered micro-insurance premium calculation, transactional simulated payment processing, and immutable financial ledger auditing.

---

## 🏛 Architecture & Layered Design

The service follows clean architecture principles with strict separation of concerns:

```
com.incomeprotection.billing_ledger_service
├── config
│   ├── DataInitializer.java              # Auto-seeds default micro-insurance plans on startup
│   └── OpenApiConfig.java                # OpenAPI / Swagger UI metadata configuration
├── controller
│   └── BillingController.java            # /api/v1/billing (Plans, Calculations, Payments, Ledger)
├── dto
│   ├── request
│   │   ├── PaymentRequest.java           # Payment creation DTO with safety interceptors
│   │   ├── PaymentStatusUpdateRequest.java # Payment status transition DTO
│   │   ├── PremiumCalculationRequest.java# Plan & income bracket calculation input
│   │   └── PremiumPlanRequest.java       # Plan creation input with validation
│   └── response
│       ├── ApiResponse.java              # Standard unified REST envelope
│       ├── ErrorResponse.java            # Standard structured error response
│       ├── LedgerEntryResponse.java      # Ledger audit record representation
│       ├── PaymentResponse.java          # Payment transaction representation
│       ├── PremiumCalculationResponse.java # Detailed calculation breakdown & summary
│       └── PremiumPlanResponse.java      # Plan details representation
├── entity
│   ├── LedgerEntry.java                  # JPA entity for ledger_entries table
│   ├── LedgerEntryType.java              # Enum: CREDIT, DEBIT
│   ├── LedgerStatus.java                 # Enum: POSTED, SETTLED
│   ├── Payment.java                      # JPA entity for payments table
│   ├── PaymentStatus.java                # Enum: PENDING, SUCCESS, FAILED
│   └── PremiumPlan.java                  # JPA entity for premium_plans table
├── exception
│   ├── BadRequestException.java          # 400 Bad Request
│   ├── DuplicateTransactionException.java# 409 Conflict (idempotency & unique constraints)
│   ├── GlobalExceptionHandler.java       # Centralized @RestControllerAdvice exception handler
│   └── ResourceNotFoundException.java   # 404 Not Found
├── mapper
│   ├── LedgerEntryMapper.java            # Entity <-> DTO mapper
│   ├── PaymentMapper.java                # Entity <-> DTO mapper
│   └── PremiumPlanMapper.java            # Entity <-> DTO mapper
├── repository
│   ├── LedgerEntryRepository.java        # Spring Data JPA repository with running balance calculation
│   ├── PaymentRepository.java            # Spring Data JPA repository
│   └── PremiumPlanRepository.java        # Spring Data JPA repository
└── service
    ├── BillingPaymentService.java        # Payment workflow & safety rules interface
    ├── LedgerService.java                # Double-entry ledger recording interface
    ├── PremiumPlanService.java           # Premium plans & bracket calculations interface
    └── impl
        ├── BillingPaymentServiceImpl.java
        ├── LedgerServiceImpl.java
        └── PremiumPlanServiceImpl.java
```

---

## 🔑 Key Features

1. **Tiered Micro-Insurance Premium Calculation**:
   - Built specifically for gig economy workers (delivery riders, drivers, freelance contractors).
   - Dynamically evaluates monthly income brackets:
     - **Low Income (< ₹15,000)**: 15% subsidized micro-insurance concession (`0.85x` multiplier).
     - **Moderate Income (₹15,000 - ₹30,000)**: Baseline standard rate (`1.00x` multiplier).
     - **Mid Income (₹30,001 - ₹60,000)**: Enhanced capacity tier (`1.15x` multiplier).
     - **High Income (> ₹60,000)**: High-bracket risk adjustment (`1.30x` multiplier).
   - Multi-month tenure discounts: 3 months (5%), 6 months (10%), 12 months (15%).
   - Itemized 18% statutory GST tax breakdown.

2. **Payment Safety & Simulated Transactions**:
   - Zero storage of real credit card numbers, CVVs, or PINs. Built-in validator blocks requests containing sensitive credentials.
   - Distinct statuses: `PENDING`, `SUCCESS`, `FAILED`.
   - Full idempotency support via `idempotencyKey`.

3. **Transactional Immutable Financial Ledger**:
   - Payments marked as `SUCCESS` atomically post a `CREDIT` entry to the `ledger_entries` table.
   - Unique constraints on `ledger_entries(transaction_id)` prevent duplicate ledger entries.
   - Automatically maintains a running balance for every policyholder.

4. **API Gateway & Microservice Ecosystem Integration**:
   - Pre-routed in the Spring Cloud Gateway on port `8080` at `/api/v1/billing/**`.
   - Spring Boot Actuator health endpoint `/actuator/health` integration.

---

## 📡 REST API Endpoints

Base path: `/api/v1/billing`

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/v1/billing/plans` | Retrieve all available micro-insurance plans |
| `POST` | `/api/v1/billing/plans` | Create a new premium protection plan |
| `POST` | `/api/v1/billing/premium/calculate` | Calculate customized premium by income bracket & tenure |
| `POST` | `/api/v1/billing/payments` | Process simulated payment and post to ledger |
| `GET` | `/api/v1/billing/payments/user/{userId}` | Retrieve user payment transaction history |
| `GET` | `/api/v1/billing/payments/{paymentId}` | Retrieve payment details by payment ID |
| `PATCH` | `/api/v1/billing/payments/{paymentId}/status` | Transition payment status (e.g., PENDING -> SUCCESS) |
| `GET` | `/api/v1/billing/ledger/user/{userId}` | Retrieve ledger entries and balance for a user |
| `GET` | `/api/v1/billing/ledger/{transactionId}` | Retrieve exact ledger entry by transaction ID |
| `GET` | `/api/v1/billing/health` | Health check endpoint |

---

## 📖 Swagger / OpenAPI Documentation

- **Swagger UI Interactive Interface**: [http://localhost:8082/swagger-ui.html](http://localhost:8082/swagger-ui.html)
- **OpenAPI JSON Specification**: [http://localhost:8082/v3/api-docs](http://localhost:8082/v3/api-docs)

---

## 🚀 How to Run

1. Configure `.env` with MySQL credentials:
   ```properties
   DB_HOST=localhost
   DB_PORT=3306
   DB_NAME=income_protection_db
   DB_USERNAME=root
   DB_PASSWORD=your_password
   PORT=8082
   ```
2. Start the service:
   ```powershell
   cd billing-ledger-service
   .\mvnw.cmd spring-boot:run
   ```
3. Run tests:
   ```powershell
   cd billing-ledger-service
   .\mvnw.cmd test
   ```
