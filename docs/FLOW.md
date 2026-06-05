# Utility Billing System — Spring Boot Flow Diagram

## Request Lifecycle

```mermaid
flowchart TB
    subgraph auth [Authentication Layer]
        Register[POST /api/auth/register]
        Login[POST /api/auth/login]
        JWT[JwtAuthenticationFilter]
    end
    subgraph roles [Role-Gated Controllers]
        AdminCtrl[Admin Controllers]
        OperatorCtrl[OperatorController]
        FinanceCtrl[FinanceController]
        CustomerCtrl[CustomerPortalController]
    end
    subgraph services [Service Layer]
        CustomerSvc[CustomerService]
        MeterSvc[MeterService]
        ReadingSvc[MeterReadingService]
        TariffSvc[TariffService]
        BillSvc[BillingService]
        PaymentSvc[PaymentService]
    end
    subgraph db [PostgreSQL]
        Tables[(Tables)]
        Triggers[Triggers and Procedures]
    end
    Register --> Login --> JWT
    JWT --> AdminCtrl & OperatorCtrl & FinanceCtrl & CustomerCtrl
    OperatorCtrl --> ReadingSvc
    AdminCtrl --> TariffSvc & CustomerSvc & BillSvc
    FinanceCtrl --> BillSvc & PaymentSvc
    CustomerCtrl --> BillSvc & PaymentSvc
    ReadingSvc & TariffSvc --> BillSvc
    BillSvc --> Tables
    PaymentSvc --> Tables
    Tables --> Triggers
    Triggers --> NotificationsTable[(notifications)]
```

## Role-Based API Access

| Role | Endpoints | Responsibilities |
|------|-----------|------------------|
| **Public** | `/api/auth/**` | Signup, login, OTP verification |
| **ADMIN** | `/api/admin/**` | Manage users, customers, meters, tariffs; generate and approve bills |
| **OPERATOR** | `/api/operator/**` | Capture meter readings |
| **FINANCE** | `/api/finance/**` | Approve bills, record payments |
| **CUSTOMER** | `/api/customer/**` | View own bills, payments, notifications |

## Customer onboarding behavior

- `POST /api/auth/register` creates a `User` with role `CUSTOMER` in `INACTIVE` status and sends OTP.
- `POST /api/auth/otp/verify` with `purpose=EMAIL_VERIFICATION` activates that user and auto-provisions a linked `Customer` profile.
- Auto-provisioned customer defaults:
  - `address = "Address to be updated"`
  - `phoneNumber = +250000000000` only when phone is missing on the user record
- This removes the need for admins to manually duplicate the same person in `/api/admin/customers` after self-registration.

## Bill Processing Flow

```mermaid
sequenceDiagram
    participant Op as Operator
    participant Admin as Admin
    participant Fin as Finance
    participant Sys as BillingService
    participant DB as PostgreSQL

    Op->>Sys: Capture meter readings
    Admin->>Sys: Generate monthly bill
    Sys->>DB: INSERT bill
    DB->>DB: Trigger: insert notification
    Admin->>Sys: Approve bill
    Fin->>Sys: Record partial payment
    Fin->>Sys: Record full payment
    Sys->>DB: UPDATE bill amount_paid
    DB->>DB: Trigger: set PAID + notification
```

## Business Rules Enforcement

| Rule | Enforced In |
|------|-------------|
| Current reading > previous | `MeterReadingService` |
| One reading per meter/month/year | `MeterReadingService` + DB unique constraint |
| Active meter only | `MeterReadingService` |
| No bills for inactive customers | `BillingService` |
| No duplicate customers | `CustomerService` + DB unique constraint |
| Tariff versioning / future-only | `TariffService` |
| Partial/full payments | `PaymentService` |
| Bill notifications | PostgreSQL trigger on `bills` INSERT |
| Payment notifications | PostgreSQL trigger on `bills` UPDATE |
