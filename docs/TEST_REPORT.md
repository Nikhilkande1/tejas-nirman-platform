# Test Report — Tejas Nirman

**Last Updated:** 2026-12-04 (Phases 2 & 3)

## 1. Backend Test & Build Results (`apps/api`)
- **Command:** `.\mvnw.cmd -B verify` (`JAVA_HOME=C:\Program Files\Java\jdk-23`, compiler `--release 21`)
- **Database Engine:** PostgreSQL `14.15` (EmbeddedPostgres fallback while Docker Desktop Linux Engine is stopped; Testcontainers `postgres:16-alpine` activates automatically when Docker is available).
- **Flyway Migrations Applied & Validated (`ddl-auto=validate`):** `V1` through `V6`.
- **Tests Passed:** **6 / 6** (0 failures, 0 errors, 0 skipped):
  - `JwtTokenServiceTest` (2/2)
  - `TenantIsolationAndEnterpriseWorkflowIntegrationTest` (3/3): Auth lifecycle, password reset, strict two-org tenant isolation, RBAC permission gates, optimistic locking, branch creation, sole-owner protection, profile updates.
  - `SupplierAndProcurementWorkflowIntegrationTest` (1/1):
    - Restricted document upload & download authorization (`403 TENANT_ACCESS_DENIED` for unauthorized buyer, `200` for `SUPPLIER_REVIEWER` & owning org).
    - Manual supplier onboarding (`DRAFT` → `SUBMITTED` → `UNDER_REVIEW` → `CORRECTIONS_REQUIRED` → resubmitted → `APPROVED` with checklist & audit/notifications).
    - Unapproved supplier blocked from catalog product creation (`403 SUPPLIER_NOT_APPROVED`), RFQ invitations (`403 SUPPLIER_NOT_APPROVED`), and quotation submission (`403 SUPPLIER_NOT_APPROVED`).
    - Approved supplier product creation/publication, price list, warehouse, and inventory balance updates.
    - Project → BOQ v1 → auditable BOQ item edit (`BOQ_ITEM_UPDATED`) → BOQ lock → RFQ → Quotation → Quote comparison → PO draft → unapproved PO issue blocked (`409 PO_APPROVAL_REQUIRED`) → Approval → PO issued → PO Revision (`rev 2`) resets approval (`409 PO_APPROVAL_REQUIRED`) → Re-approval & re-issue → Partial delivery + partial rejection inspection → Final delivery + passed inspection (`COMPLETED`) → Supplier invoice → 3-way reconciliation (`APPROVED_FOR_PAYMENT`).
- **Production JAR Built:** `apps/api/target/tejas-nirman-api-1.0.0-SNAPSHOT.jar`.

## 2. Frontend & Shared Packages Test & Build Results
- **Lint (`npm run lint`):** Passed (0 errors).
- **Typecheck (`npm run typecheck`):** Passed across `@tejas-nirman/contracts`, `@tejas-nirman/ui`, `@tejas-nirman/web`.
- **Vitest (`npm run test:web`):** **11 / 11 passed**:
  - `@tejas-nirman/contracts`: 3/3 passed
  - `@tejas-nirman/ui`: 3/3 passed
  - `@tejas-nirman/web`: 5/5 passed (`auth-and-workspace.test.tsx` 3/3, `supplier-and-procurement.test.tsx` 2/2)
- **Production Build (`npm run build:web`):** `next build` succeeded cleanly across all 28 App Router routes.

## 3. Critical Acceptance Tests Status
1. Organization A cannot read Organization B data — **VERIFIED PASSING**
2. Unapproved suppliers cannot submit quotations (or publish products / be invited to RFQs) — **VERIFIED PASSING**
3. A buyer cannot issue a PO without required approval — **VERIFIED PASSING**
4. Repeated payment webhooks do not create duplicate transactions — *Pending (Payments phase)*
5. A design can be saved and reopened without losing components — *Pending (3D phase)*
6. Invalid geometry cannot be persisted — *Pending (3D phase)*
7. BOQ quantity changes are auditable — **VERIFIED PASSING**
8. A user without permission cannot access restricted documents — **VERIFIED PASSING**
