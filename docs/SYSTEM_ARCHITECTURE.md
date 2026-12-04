# System Architecture — Tejas Nirman

## 1. Architectural Style: Modular Monolith + Monorepo

Tejas Nirman uses a **single deployable Spring Boot 3.4 modular monolith (`apps/api`)** paired with a **Next.js App Router frontend (`apps/web`)** and shared TypeScript packages (`packages/contracts`, `packages/design-engine`, `packages/ui`) inside a unified monorepo.

This avoids premature microservice network/consistency overhead while enforcing strict bounded-module boundaries at the Java package and database schema-ownership levels.

---

## 2. Target Monorepo Directory Structure

```text
/
├── .github/
│   └── workflows/              # CI pipelines (web, design-engine, api, e2e)
├── apps/
│   ├── web/                    # Next.js App Router (TypeScript strict, Tailwind, R3F)
│   └── api/                    # Java 21 LTS + Spring Boot modular monolith (Maven Wrapper)
├── packages/
│   ├── contracts/              # Shared TypeScript API contracts, Zod schemas, enums, error codes
│   ├── design-engine/          # Pure TS parametric 3D model, mm geometry, constraints, BOQ math
│   └── ui/                     # Shared pastel-light accessible UI primitives & design tokens
├── infra/
│   ├── docker/                 # Local PostgreSQL 16, Redis 7, MinIO/S3-compat dev services & Dockerfiles
│   └── deployment/             # Production deployment manifests, env templates, reverse-proxy config
└── docs/                       # PRD, Architecture, DB Design, Security, 3D Spec, ADRs, Runbooks
```

---

## 3. Backend Modular Monolith (`apps/api`)

Base package: `com.tejasnirman`

| Module Package | Responsibilities |
| :--- | :--- |
| `identity` | Users, credentials, password recovery, MFA-ready TOTP hooks, sessions/refresh tokens |
| `organization` | Organizations, branches, cities, memberships, invitations |
| `authorization` | Roles, permissions, tenant context resolver, project permission evaluator |
| `supplier` | Supplier onboarding applications, review checklists, corrections/approval/rejection, supplier profiles |
| `catalog` | Categories, products, variants, UOMs, price lists |
| `inventory` | Warehouses, stock balances, stock reservations/movements |
| `construction` | Projects, sites, teams, phases, milestones, tasks, site diaries, budgets |
| `procurement` | BOQs, BOQ versions/sections/items, RFQs, supplier invitations |
| `quotation` | Supplier quotations, line items, validity, lead-time & landed-cost comparison |
| `purchaseorder` | Approval workflows/thresholds/delegations, POs, PO revisions |
| `fulfilment` | Deliveries, partial deliveries, site inspections, rejected quantities, supplier invoices, reconciliation |
| `design` | Parametric design projects, floors, layers, components, rooms, openings, constraints, versions, exports |
| `property` | Property profiles, verification stages (identity/doc/legal), B2C listings |
| `leasing` | Lease offerings, tenant inquiries, lease agreements |
| `financepartner` | Partner banks/NBFCs, loan referral leads, consent tracking (no underwriting promises) |
| `payment` | Payment intents, authorized gateway adapter, idempotent webhook ingestion, reconciliation |
| `notification` | In-app notifications, email/SMS dispatch adapters via outbox |
| `document` | Object-storage abstraction, pre-signed/authorized download, MIME/size validation |
| `audit` | Immutable append-only audit log writer & query service |
| `reporting` | Spend analytics, project budget vs. actual, supplier SLA & procurement cycle rollups |
| `platformadmin` | Platform configuration, city/wastage defaults, admin oversight endpoints |
| `shared` | Response envelopes (`ApiResponse<T>`), error codes, pagination, optimistic locking, idempotency filter |

### Module Rules
1. Controllers never expose JPA `@Entity` classes; every boundary uses explicit request/response DTO records.
2. Cross-module communication uses service interfaces or transactional Spring application events / outbox events—never cross-module repository imports.
3. Every tenant-scoped service validates `TenantContext` (organization membership + required permission) before reading or mutating records.

---

## 4. Frontend Architecture (`apps/web`)

- **Framework:** Next.js App Router (Server Components by default; `"use client"` strictly isolated to interactive views, forms, Zustand stores, and R3F canvas).
- **State & Data Fetching:**
  - Server data fetching & mutation via typed API client backed by `@tejas-nirman/contracts`.
  - TanStack Query for client-side caching, pagination, optimistic updates, and loading/empty/error states.
  - React Hook Form + Zod for schema-driven validation aligned with backend Bean Validation.
  - Zustand (with temporal command history middleware) for the 3D Studio workspace.
- **Session Handling:**
  - HTTP-only `SameSite=Lax` auth cookie proxied via Next.js route handlers or direct Spring Security session/cookie endpoints—never `localStorage` as authorization truth.
- **3D Engine Boundary:**
  - All parametric state schemas, millimetre validation, snapping math, constraint solver, and BOQ quantity calculations live in `packages/design-engine` (pure TypeScript, zero DOM/React dependency) so they run identically in Vitest, browser Web Workers/Canvas, and potential server verification.

---

## 5. API Conventions (`/api/v1`)

- **Envelope:**
  ```json
  {
    "success": true,
    "data": {},
    "meta": { "page": 0, "size": 20, "totalElements": 100, "totalPages": 5 },
    "error": null,
    "traceId": "req-..."
  }
  ```
- **Error Envelope:** Standard machine-readable `error.code` (e.g., `TENANT_ACCESS_DENIED`, `VALIDATION_FAILED`, `SUPPLIER_NOT_APPROVED`, `PO_APPROVAL_REQUIRED`, `CONFLICT_OPTIMISTIC_LOCK`, `IDEMPOTENCY_CONFLICT`) + field-level details.
- **Concurrency & Reliability:**
  - `@Version` optimistic locking (`If-Match` / `version` field) on editable records (BOQs, POs, Designs, Supplier Applications).
  - `Idempotency-Key` header persisted in `idempotency_keys` table for sensitive POST operations (PO issuance, payment intent creation, invoice submission, supplier approval).
- **Documentation:** `springdoc-openapi-starter-webmvc-ui` generating OpenAPI 3.1 JSON/YAML at `/v3/api-docs` and Swagger UI in non-production environments.

---

## 6. Infrastructure & Integration Pattern

- **Database:** PostgreSQL 16 (Flyway managed, `ddl-auto=validate`).
- **Cache / Rate Limiting / Session Support:** Redis 7 (Bucket4j/Spring rate limiting & short-lived cache).
- **File Storage:** S3-compatible object storage (MinIO in local Docker, S3/GCS in cloud), accessed exclusively through authorized backend document download/presign endpoints.
- **Transactional Outbox:** `outbox_events` table written inside the same DB transaction as domain mutations, polled/published asynchronously for notifications and audit sinks.
