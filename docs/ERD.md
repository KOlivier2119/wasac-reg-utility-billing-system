# Utility Billing System — Entity Relationship Diagram

## Overview

This ERD describes the relational database schema for the WASAC/REG Utility Billing System.

## Diagram

```mermaid
erDiagram
    users ||--o| customers : "linked_when_ROLE_CUSTOMER"
    customers ||--o{ meters : has
    meters ||--o{ meter_readings : records
    tariff_plans ||--o{ tariff_tiers : contains
    customers ||--o{ bills : receives
    bills ||--o{ bill_line_items : contains
    bills ||--o{ payments : paid_by
    customers ||--o{ notifications : receives
    meters ||--o{ bill_line_items : billed_on

    users {
        bigint id PK
        varchar first_name
        varchar last_name
        varchar email UK
        varchar phone_number
        varchar password
        varchar role
        varchar status
        timestamp created_at
    }
    customers {
        bigint id PK
        varchar full_names
        varchar national_id UK
        varchar email UK
        varchar phone_number
        varchar address
        varchar status
        bigint user_id FK
    }
    meters {
        bigint id PK
        varchar meter_number UK
        varchar meter_type
        date installation_date
        varchar status
        bigint customer_id FK
    }
    meter_readings {
        bigint id PK
        bigint meter_id FK
        decimal previous_reading
        decimal current_reading
        date reading_date
        int billing_month
        int billing_year
    }
    tariff_plans {
        bigint id PK
        varchar name
        varchar meter_type
        varchar tariff_type
        int version
        date effective_from
        date effective_to
        decimal flat_rate
        decimal fixed_charge
        decimal vat_rate
        decimal penalty_rate
        int penalty_grace_days
    }
    tariff_tiers {
        bigint id PK
        bigint tariff_plan_id FK
        decimal min_units
        decimal max_units
        decimal price_per_unit
    }
    bills {
        bigint id PK
        bigint customer_id FK
        int billing_month
        int billing_year
        varchar status
        decimal total_amount
        decimal amount_paid
        decimal outstanding_balance
        timestamp approved_at
        bigint approved_by FK
    }
    bill_line_items {
        bigint id PK
        bigint bill_id FK
        bigint meter_id FK
        decimal consumption
        decimal line_amount
    }
    payments {
        bigint id PK
        bigint bill_id FK
        decimal amount_paid
        varchar payment_method
        date payment_date
        bigint recorded_by FK
    }
    notifications {
        bigint id PK
        bigint customer_id FK
        bigint bill_id FK
        text message
        varchar notification_type
        timestamp created_at
    }
```

## Key Constraints

| Table | Constraint | Purpose |
|-------|-----------|---------|
| `customers` | `UNIQUE(national_id)` | Prevent duplicate customer registration |
| `meters` | `UNIQUE(meter_number)` | Ensure meter number uniqueness |
| `meter_readings` | `UNIQUE(meter_id, billing_month, billing_year)` | One reading per meter per period |
| `bills` | `UNIQUE(customer_id, billing_month, billing_year)` | One bill per customer per period |
| `tariff_plans` | `UNIQUE(meter_type, version)` | Tariff versioning |

## Design Notes

- **Users** and **Customers** are separate entities; a `ROLE_CUSTOMER` user links via `customers.user_id`.
- **Tariff versioning** uses `version`, `effective_from`, and `effective_to`; new tariffs apply only to future billing cycles.
- **Bill status** lifecycle: `DRAFT` → `APPROVED` → `PAID` (partial payments while `APPROVED`).
- **Notifications** are inserted by PostgreSQL triggers on bill generation and full payment.
