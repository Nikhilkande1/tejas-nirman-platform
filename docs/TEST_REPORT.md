# Test Report — Tejas Nirman

**Last Updated:** 2026-12-05 (Project Control Center & Master Implementation Checklist)

## 1. Backend Test & Build Results (`apps/api`)
- **Command:** `.\mvnw.cmd -B verify` (`JAVA_HOME=C:\Program Files\Java\jdk-23`, compiler `--release 21`)
- **Database Engine:** PostgreSQL `14.15` (EmbeddedPostgres fallback while Docker Desktop Linux Engine is stopped; Testcontainers `postgres:16-alpine` activates automatically when Docker is available).
- **Flyway Migrations Applied & Validated (`ddl-auto=validate`):** `V1` through `V10`.
- **Tests Passed:** **10 / 10** (0 failures, 0 errors, 0 skipped):
  - `JwtTokenServiceTest` (2/2)
  - `TenantIsolationAndEnterpriseWorkflowIntegrationTest` (3/3): Auth lifecycle, password reset, strict two-org tenant isolation, RBAC permission gates, optimistic locking, branch creation, sole-owner protection, profile updates.
  - `SupplierAndProcurementWorkflowIntegrationTest` (1/1): Restricted documents, manual supplier onboarding, unapproved supplier block, catalog/inventory, full B2B procurement & 3-way reconciliation.
  - `DesignStudioWorkflowIntegrationTest` (1/1): Starter parametric design creation, cross-tenant block, server-side geometry validation, save/reopen persistence, snapshot create/restore, audit logging.
  - `DesignToBoqWorkflowIntegrationTest` (1/1): Component mapping & material change audits, 3D-to-BOQ v1 -> BOQ lock -> RFQ -> Quote -> PO issue, 3D modification re-sync creating BOQ v2 without corrupting BOQ v1 or issued PO.
  - `EnquiryAndSeedWorkflowIntegrationTest` (1/1): Public requirements enquiry creation (`POST /api/v1/public/enquiries`), auth guard on org enquiries inbox, seeded demo account real BCrypt login (`builder@deccanhomes.in`), seeded projects/designs retrieval, and status update workflow.
  - `ProjectControlWorkflowIntegrationTest` (1/1): Cross-tenant isolation (`403`), `VIEWER` role restriction (`403`), automatic seeding of 10 phases and 230 controls, dependency & acceptance criteria completion gating (`409`), evidence upload via `/api/v1/documents` & cross-tenant document attachment block, explicit owner override, critical blocker notifications, release gate sign-off, and `PLATFORM_ADMIN` governance access.
- **Production JAR Built:** `apps/api/target/tejas-nirman-api-1.0.0-SNAPSHOT.jar`.

## 2. Frontend & Shared Packages Test & Build Results
- **Lint (`npm run lint`):** Passed (0 errors, 0 warnings).
- **Typecheck (`npm run typecheck`):** Passed across `@tejas-nirman/contracts`, `@tejas-nirman/design-engine`, `@tejas-nirman/ui`, `@tejas-nirman/web`.
- **Vitest (`npm run test:web`):** **26 / 26 passed**:
  - `@tejas-nirman/contracts`: 3/3 passed
  - `@tejas-nirman/design-engine`: 8/8 passed (added test verifying configured fixtures, configurable `SQFT`/`SQM` units, category wastage overrides, and catalog/BOQ mappings)
  - `@tejas-nirman/ui`: 3/3 passed
  - `@tejas-nirman/web`: 12/12 passed (`auth-and-workspace.test.tsx` 3/3, `supplier-and-procurement.test.tsx` 2/2, `studio.test.tsx` 4/4, `enquiries.test.tsx` 1/1, `project-control.test.tsx` 2/2)
- **Production Build (`npm run build:web`):** `next build` succeeded cleanly across all 32 App Router routes (including `/app/project-control`).

## 3. Critical Acceptance Tests Status
1. Organization A cannot read Organization B data — **VERIFIED PASSING** (including Design Studio & BOQ sync endpoints)
2. Unapproved suppliers cannot submit quotations (or publish products / be invited to RFQs) — **VERIFIED PASSING**
3. A buyer cannot issue a PO without required approval — **VERIFIED PASSING**
4. Repeated payment webhooks do not create duplicate transactions — *Pending (Payments phase)*
5. A design can be saved and reopened without losing components — **VERIFIED PASSING**
6. Invalid geometry cannot be persisted — **VERIFIED PASSING**
7. BOQ quantity changes are auditable (and 3D modifications create new BOQ versions without corrupting approved BOQs/POs) — **VERIFIED PASSING**
8. A user without permission cannot access restricted documents — **VERIFIED PASSING**
