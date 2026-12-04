# Test Report — Tejas Nirman

**Last Updated:** 2026-12-04 (3D-to-BOQ Workflow)

## 1. Backend Test & Build Results (`apps/api`)
- **Command:** `.\mvnw.cmd -B verify` (`JAVA_HOME=C:\Program Files\Java\jdk-23`, compiler `--release 21`)
- **Database Engine:** PostgreSQL `14.15` (EmbeddedPostgres fallback while Docker Desktop Linux Engine is stopped; Testcontainers `postgres:16-alpine` activates automatically when Docker is available).
- **Flyway Migrations Applied & Validated (`ddl-auto=validate`):** `V1` through `V8`.
- **Tests Passed:** **8 / 8** (0 failures, 0 errors, 0 skipped):
  - `JwtTokenServiceTest` (2/2)
  - `TenantIsolationAndEnterpriseWorkflowIntegrationTest` (3/3): Auth lifecycle, password reset, strict two-org tenant isolation, RBAC permission gates, optimistic locking, branch creation, sole-owner protection, profile updates.
  - `SupplierAndProcurementWorkflowIntegrationTest` (1/1): Restricted documents, manual supplier onboarding, unapproved supplier block, catalog/inventory, full B2B procurement & 3-way reconciliation.
  - `DesignStudioWorkflowIntegrationTest` (1/1): Starter parametric design creation, cross-tenant block, server-side geometry validation, save/reopen persistence, snapshot create/restore, audit logging.
  - `DesignToBoqWorkflowIntegrationTest` (1/1):
    - Component material & catalog product / BOQ item mapping changes recorded in PostgreSQL audit log (`DESIGN_COMPONENT_MATERIAL_CHANGED`, `DESIGN_COMPONENT_MAPPING_CHANGED`).
    - 3D-to-BOQ sync generates BOQ v1 linked to Design v1 (`sourceDesignId`, `sourceDesignVersionNumber`, `mappedProductId`, `isEstimate = true`, `"Indicative estimate only"` labeling).
    - BOQ v1 locked (`LOCKED`), RFQ 1 issued from selected line, quoted, approved & PO 1 issued.
    - Modifying north wall width & material in Design v2 and re-syncing automatically creates BOQ v2 (`versionNumber = 2`) with updated estimated quantity (`37.5`) while leaving BOQ v1 (`LOCKED`, qty `25.0`), RFQ 1, and PO 1 (`ISSUED`, total unchanged) completely untouched.
    - `design_boq_sync_logs` records all design version & recalculation triggers (`INITIAL_TAKEOFF` → `RECALCULATION`).
- **Production JAR Built:** `apps/api/target/tejas-nirman-api-1.0.0-SNAPSHOT.jar`.

## 2. Frontend & Shared Packages Test & Build Results
- **Lint (`npm run lint`):** Passed (0 errors, 0 warnings).
- **Typecheck (`npm run typecheck`):** Passed across `@tejas-nirman/contracts`, `@tejas-nirman/design-engine`, `@tejas-nirman/ui`, `@tejas-nirman/web`.
- **Vitest (`npm run test:web`):** **23 / 23 passed**:
  - `@tejas-nirman/contracts`: 3/3 passed
  - `@tejas-nirman/design-engine`: 8/8 passed (added test verifying configured fixtures, configurable `SQFT`/`SQM` units, category wastage overrides, and catalog/BOQ mappings)
  - `@tejas-nirman/ui`: 3/3 passed
  - `@tejas-nirman/web`: 9/9 passed (`auth-and-workspace.test.tsx` 3/3, `supplier-and-procurement.test.tsx` 2/2, `studio.test.tsx` 4/4 verifying Studio store, inspector unit conversion & product/BOQ mapping, 2D floor plan, indicative BOQ preview/disclaimer, BOQ sync trigger, and creating RFQ from selected BOQ lines)
- **Production Build (`npm run build:web`):** `next build` succeeded cleanly across all 29 App Router routes.

## 3. Critical Acceptance Tests Status
1. Organization A cannot read Organization B data — **VERIFIED PASSING** (including Design Studio & BOQ sync endpoints)
2. Unapproved suppliers cannot submit quotations (or publish products / be invited to RFQs) — **VERIFIED PASSING**
3. A buyer cannot issue a PO without required approval — **VERIFIED PASSING**
4. Repeated payment webhooks do not create duplicate transactions — *Pending (Payments phase)*
5. A design can be saved and reopened without losing components — **VERIFIED PASSING**
6. Invalid geometry cannot be persisted — **VERIFIED PASSING**
7. BOQ quantity changes are auditable (and 3D modifications create new BOQ versions without corrupting approved BOQs/POs) — **VERIFIED PASSING**
8. A user without permission cannot access restricted documents — **VERIFIED PASSING**
