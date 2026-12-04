# Test Report — Tejas Nirman

**Last Updated:** 2026-12-04 (Phase 1)

## 1. Backend Test & Build Results (`apps/api`)
- **Command:** `.\mvnw.cmd -B package` (`JAVA_HOME=C:\Program Files\Java\jdk-23`, compiler `--release 21`)
- **Database Engine:** PostgreSQL `14.15` (via Zonky EmbeddedPostgres fallback because Docker Desktop Linux Engine was not running locally; Testcontainers `postgres:16-alpine` configured automatically when Docker is available).
- **Flyway Migrations Applied & Validated (`ddl-auto=validate`):**
  - `V1__identity_tenancy_rbac.sql`
  - `V2__platform_infrastructure.sql`
  - `V3__seed_reference_data.sql`
- **Tests Passed:** **5 / 5** (0 failures, 0 errors, 0 skipped)
  - `JwtTokenServiceTest`: 2/2 passed (secret length enforcement, token issue & parse)
  - `TenantIsolationAndEnterpriseWorkflowIntegrationTest`: 3/3 passed:
    1. `fullAuthSessionLifecycleAndPasswordRecovery` — registration with `HttpOnly` cookies, `/auth/me`, logout session revocation in PostgreSQL, forgot-password + reset-password token flow, old password rejection, new password login.
    2. `enforcesStrictTenantIsolationBetweenTwoOrganizations` — creates Organization Alpha & Organization Beta, proves Beta owner receives `403 TENANT_ACCESS_DENIED` on every read/update/create/delete/switch endpoint for Alpha, verifies invitation acceptance, `VIEWER` permission enforcement (`403 PERMISSION_DENIED`), and `audit_events` persistence.
    3. `optimisticLockingBranchesProfileAndLastOwnerProtection` — verifies `@Version` optimistic lock (`409 CONFLICT_OPTIMISTIC_LOCK`), branch creation, sole-owner removal guard (`409 RESOURCE_CONFLICT`), and profile preference updates.
- **Production Build:** `tejas-nirman-api-1.0.0-SNAPSHOT.jar` built cleanly.

## 2. Frontend & Shared Packages Test & Build Results
- **Lint (`npm run lint`):** Passed (0 errors, 0 warnings).
- **Typecheck (`npm run typecheck`):** Passed across `@tejas-nirman/contracts`, `@tejas-nirman/ui`, and `@tejas-nirman/web`.
- **Unit & Component Tests (`npm run test:web`):** **9 / 9 passed**:
  - `@tejas-nirman/contracts`: 3/3 passed (`src/index.test.ts`)
  - `@tejas-nirman/ui`: 3/3 passed (`src/components.test.tsx`)
  - `@tejas-nirman/web`: 3/3 passed (`src/app/__tests__/auth-and-workspace.test.tsx`)
- **Production Build (`npm run build:web`):** `next build` succeeded, prerendering all 17 static App Router pages.

## 3. Critical Acceptance Tests Status
1. Organization A cannot read Organization B data — **VERIFIED PASSING** (`TenantIsolationAndEnterpriseWorkflowIntegrationTest`)
2. Unapproved suppliers cannot submit quotations — *Pending (Supplier & Procurement phase)*
3. A buyer cannot issue a PO without required approval — *Pending (Procurement phase)*
4. Repeated payment webhooks do not create duplicate transactions — *Pending (Payments phase)*
5. A design can be saved and reopened without losing components — *Pending (3D phase)*
6. Invalid geometry cannot be persisted — *Pending (3D phase)*
7. BOQ quantity changes are auditable — *Pending (Procurement / 3D-BOQ phase)*
8. A user without permission cannot access restricted documents — *Pending (Document / Supplier phase)*
