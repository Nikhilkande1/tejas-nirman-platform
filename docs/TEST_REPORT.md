# Test Report — Tejas Nirman

**Last Updated:** 2026-12-04 (Design Studio MVP & Parametric Geometry Core)

## 1. Backend Test & Build Results (`apps/api`)
- **Command:** `.\mvnw.cmd -B verify` (`JAVA_HOME=C:\Program Files\Java\jdk-23`, compiler `--release 21`)
- **Database Engine:** PostgreSQL `14.15` (EmbeddedPostgres fallback while Docker Desktop Linux Engine is stopped; Testcontainers `postgres:16-alpine` activates automatically when Docker is available).
- **Flyway Migrations Applied & Validated (`ddl-auto=validate`):** `V1` through `V7`.
- **Tests Passed:** **7 / 7** (0 failures, 0 errors, 0 skipped):
  - `JwtTokenServiceTest` (2/2)
  - `TenantIsolationAndEnterpriseWorkflowIntegrationTest` (3/3): Auth lifecycle, password reset, strict two-org tenant isolation, RBAC permission gates, optimistic locking, branch creation, sole-owner protection, profile updates.
  - `SupplierAndProcurementWorkflowIntegrationTest` (1/1): Restricted documents, manual supplier onboarding, unapproved supplier block, catalog/inventory, full B2B procurement & 3-way reconciliation.
  - `DesignStudioWorkflowIntegrationTest` (1/1):
    - Starter parametric design creation (`POST /api/v1/orgs/{orgId}/designs`) with floors, layers, components, rooms & baseline version v1.
    - Cross-tenant block (`403 TENANT_ACCESS_DENIED` on Org B read/save attempts).
    - Server-side `DesignGeometryValidator` rejection (`400 VALIDATION_FAILED`) for `width <= 0`, overlapping floor elevations, and doors exceeding host wall width.
    - Valid save & reopen preserving updated dimensions and components.
    - Named snapshot creation (`POST .../versions`), model mutation, and snapshot restore (`POST .../versions/{versionId}/restore`) with restored geometry + `DESIGN_CREATED`, `DESIGN_SAVED`, `DESIGN_VERSION_CREATED`, and `DESIGN_VERSION_RESTORED` audit events.
- **Production JAR Built:** `apps/api/target/tejas-nirman-api-1.0.0-SNAPSHOT.jar`.

## 2. Frontend & Shared Packages Test & Build Results
- **Lint (`npm run lint`):** Passed (0 errors, 0 warnings).
- **Typecheck (`npm run typecheck`):** Passed across `@tejas-nirman/contracts`, `@tejas-nirman/design-engine`, `@tejas-nirman/ui`, `@tejas-nirman/web`.
- **Vitest (`npm run test:web`):** **21 / 21 passed**:
  - `@tejas-nirman/contracts`: 3/3 passed
  - `@tejas-nirman/design-engine`: 7/7 passed (starter factory, mm/ft conversions, validation rules, floor constraint checks, wall/opening transforms, indicative BOQ disclaimer & opening deduction, undo/redo)
  - `@tejas-nirman/ui`: 3/3 passed
  - `@tejas-nirman/web`: 8/8 passed (`auth-and-workspace.test.tsx` 3/3, `supplier-and-procurement.test.tsx` 2/2, `studio.test.tsx` 3/3 covering store grid snapping/locks/undo-redo, unit-switched Inspector validation, 2D floor plan, indicative BOQ disclaimer & version restore button)
- **Production Build (`npm run build:web`):** `next build` succeeded cleanly across all 29 App Router routes (including `/studio` and `/studio/[designId]`).

## 3. Critical Acceptance Tests Status
1. Organization A cannot read Organization B data — **VERIFIED PASSING** (including Design Studio models)
2. Unapproved suppliers cannot submit quotations (or publish products / be invited to RFQs) — **VERIFIED PASSING**
3. A buyer cannot issue a PO without required approval — **VERIFIED PASSING**
4. Repeated payment webhooks do not create duplicate transactions — *Pending (Payments phase)*
5. A design can be saved and reopened without losing components — **VERIFIED PASSING**
6. Invalid geometry cannot be persisted — **VERIFIED PASSING**
7. BOQ quantity changes are auditable — **VERIFIED PASSING**
8. A user without permission cannot access restricted documents — **VERIFIED PASSING**
