# WASAC/REG Utility Billing System

Spring Boot 4 backend for the WASAC and REG utility billing exam project. Manages customers, meters, meter readings, tariff configuration, bill generation, payments, and automated notifications with JWT-based role security.

## Prerequisites

- Java 17+
- PostgreSQL
- SMTP credentials (optional for local dev — OTP/links print to console)

## Quick start

1. Create a PostgreSQL database:

```sql
CREATE DATABASE utility_billing;
```

2. Configure secrets locally (do **not** commit real credentials):

   - Copy `src/main/resources/application-local.properties.example` to `application-local.properties` (gitignored), **or**
   - Copy `.env.example` to `.env` (gitignored) and export the variables, **or**
   - Set environment variables in your IDE / shell.

| Variable | Description |
|----------|-------------|
| `DB_URL` | JDBC URL (default `jdbc:postgresql://localhost:5432/billing_db`) |
| `DB_USERNAME` | Database user |
| `DB_PASSWORD` | Database password |
| `JWT_SECRET` | Base64 key, min 256 bits (`openssl rand -base64 32`) |
| `MAIL_USERNAME` / `MAIL_PASSWORD` | Optional SMTP; leave password empty for console/log delivery |

3. Run the application:

```bash
./mvnw spring-boot:run
```

4. Open Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

## Seeded accounts (first startup)

| Role | Email | Password |
|------|-------|----------|
| ADMIN | admin@wasac.local | admin12345 |
| OPERATOR | operator@wasac.local | operator123 |
| FINANCE | finance@wasac.local | finance123 |
| CUSTOMER | customer@wasac.local | customer123 |

## API overview

### Public — `/api/auth`

Signup, login, OTP verification, password reset.

For self-registered customer users:
- `POST /api/auth/register` creates an `INACTIVE` customer-role account.
- `POST /api/auth/otp/verify` with `EMAIL_VERIFICATION` now auto-creates the linked billing `Customer` profile.
- Default placeholders are used for incomplete billing data at first verification:
  - `address`: `Address to be updated`
  - `phoneNumber`: `+250000000000` (only if missing on user)

### Password policy

Passwords must be **8-72 characters** and include at least:
- 1 uppercase letter
- 1 lowercase letter
- 1 digit
- 1 special character

This policy is enforced on:
- `POST /api/auth/register`
- `POST /api/auth/reset-password`
- `POST /api/admin/users`

### Protected (Bearer JWT)

| Prefix | Role | Purpose |
|--------|------|---------|
| `/api/admin/**` | ADMIN | Users, customers, meters, tariffs, bills |
| `/api/operator/**` | OPERATOR | Meter readings |
| `/api/finance/**` | FINANCE | Bill approval, payments |
| `/api/customer/**` | CUSTOMER | Own bills, payments, notifications |

## Documentation

- [ERD](docs/ERD.md) — Entity Relationship Diagram
- [Flow Diagram](docs/FLOW.md) — Spring Boot request lifecycle

## Business rules

- Duplicate customers (national ID) and meters (meter number) are rejected
- Inactive customers cannot receive bills
- Meter readings: current > previous, one per meter/month/year, active meters only
- Tariffs are versioned; new tariffs apply only to future billing cycles
- Partial and full payments update outstanding balance; bill marked PAID at zero
- PostgreSQL triggers insert notifications on bill generation and full payment

## Database migrations

Flyway migrations in `src/main/resources/db/migration/`:

- `V1`–`V2`: Authentication schema
- `V3`: Users extension, customers, meters
- `V4`: Readings, tariffs, bills
- `V5`: Payments, notifications, PostgreSQL triggers
