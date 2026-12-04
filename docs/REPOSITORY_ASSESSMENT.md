# Repository Assessment — `Nikhilkande1/housing-platform`

**Assessment Date:** 2026-12-04  
**Source Branch / Commit:** `main` @ `ca44b31` (`feat: add direct support contact details on enquiry page`)  
**Baseline Preservation Tag:** `legacy/v0-baseline`  
**Target Rebuild Branch:** `rebuild/tejas-nirman-v1`

---

## 1. Executive Summary

The existing `Nikhilkande1/housing-platform` repository is a single-developer MVP prototype combining a Next.js frontend (`frontend/`) and a Spring Boot REST API (`backend/api/`) backed by PostgreSQL/H2 (`docker-compose.yml`). While it establishes early branding for **Tejas Nirman**, it is **not suitable for an enterprise B2B construction procurement and parametric 3D platform** due to severe security gaps, client-side mock authentication fallbacks, auto-completed fake payments, missing multi-tenancy, missing database migrations, zero automated tests, and missing core B2B/3D modules.

Per product direction, the old architecture is **not** preserved as the runtime foundation. Instead, the original Git history is preserved intact on `main` and tagged at `legacy/v0-baseline`, while the new **Tejas Nirman** enterprise platform is built cleanly on `rebuild/tejas-nirman-v1`.

---

## 2. Existing Directory Structure & Entry Points

| Path | Role | Entry Point / Key Manifest |
| :--- | :--- | :--- |
| `frontend/` | Next.js 16.2.2 + React 19.2.4 + Tailwind CSS v4 + Framer Motion | `frontend/package.json`, `frontend/app/layout.tsx`, `frontend/app/page.tsx` |
| `backend/api/` | Spring Boot 3.2.4 + Java 17 + JPA + H2/PostgreSQL + `jjwt` 0.11.5 | `backend/api/pom.xml`, `backend/api/src/main/java/com/tejasnirman/api/ApiApplication.java` |
| `docker-compose.yml` | Single `postgres:15-alpine` container (`tejas_nirman_db`) | `docker-compose.yml` |
| `README.md` | 1-line placeholder (`# housing-platform`) | `README.md` |

### 2.1 Existing Frontend Routes (`frontend/app/`)
- Public / marketing: `/`, `/marketplace`, `/lease`, `/finance`, `/payment`, `/auth/login`, `/auth/register`
- Dashboards: `/dashboard/user`, `/dashboard/owner`, `/dashboard/vendor`, `/dashboard/bank`, `/dashboard/enquiry`
- Broken links observed: `frontend/app/page.tsx` links to `/build` ("Get Started" / "Explore Configurator"), which has no route file in `frontend/app/`.

### 2.2 Existing Backend Controllers (`com.tejasnirman.api.controller`)
- `AuthController` (`/api/auth`)
- `BankController` (`/api/banks`)
- `BookingController` (`/api/bookings`)
- `DashboardController` (`/api/dashboard`)
- `EnquiryController` (`/api/enquiries`)
- `LeaseController` (`/api/leases`)
- `LoanController` (`/api/loans`)
- `MaterialController` (`/api/materials`)
- `PaymentController` (`/api/payments`)
- `ProjectController` (`/api/projects`)
- `PropertyController` (`/api/properties`)
- `UserController` (`/api/users`)
- `VendorController` (`/api/vendors`)

---

## 3. Existing Build, Runtime & Test Status

### 3.1 Observed Host Tooling
- **Node.js:** `v24.14.1` (installed)
- **npm:** `11.11.0` (installed; `pnpm` not globally installed; `corepack 0.34.6` available)
- **Java:** `23.0.1` (`C:\Program Files\Java\jdk-23`) — target rebuild uses Java 21 LTS bytecode (`--release 21`) and pins Eclipse Temurin 21 LTS in Docker/CI.
- **Maven / Gradle:** Neither `mvn` nor `gradle` is installed globally; no Maven Wrapper (`mvnw`) existed in `backend/api/`.
- **Docker:** CLI `29.1.3` installed; Docker Desktop Linux Engine daemon was **not running** during discovery (`//./pipe/dockerDesktopLinuxEngine` unavailable).

### 3.2 Existing Build & Test Findings
- **Frontend (`frontend/`):** Running `npm run lint` and `npm run build` fails out-of-the-box without prior `npm ci` (`'eslint'` and `'next'` not recognized because `node_modules/` is absent in clean clone). No unit, component, or E2E test runner is configured.
- **Backend (`backend/api/`):** Zero test files exist under `src/test/`. No Maven wrapper is present to execute builds deterministically.
- **CI/CD:** `.github/workflows/` does not exist in the legacy repository.

---

## 4. Critical Gaps & Security Risks in Legacy Codebase

1. **Fake Auth Fallback & Client-Side Role Trust (`frontend/lib/auth.tsx`):**
   - `login()` and `register()` catch backend errors and silently create mock tokens (`demo-token-...`) and `AuthUser` records stored in `localStorage` (`tn_token`, `tn_user`).
   - JWT payload is decoded client-side via `atob()`.
2. **Self-Assigned Privileged Roles (`AuthController.java`):**
   - `POST /api/auth/register` directly accepts `signUpRequest.getRole()` from the client request body, allowing arbitrary role selection.
3. **Broken Authorization & Missing Tenant Isolation:**
   - `ProjectController`: `GET /api/projects/{id}` and `PUT /api/projects/{id}` do not verify that the caller owns the project or belongs to an owning organization.
   - `PropertyController`: `PUT /api/properties/{id}/verify` allows `ROLE_USER` or `ROLE_OWNER` to mark any property as verified (`@PreAuthorize("hasRole('ROLE_OWNER') or hasRole('ROLE_USER')")`).
   - `LoanController`: `GET /api/loans/bank/{bankId}` and `PUT /api/loans/{id}/status` do not verify that the authenticated user belongs to that bank.
   - Zero organization/tenant entity model exists anywhere in the schema.
4. **Fake Payment Processing (`PaymentService.java`, `frontend/app/payment/page.tsx`):**
   - `PaymentService.createPayment()` immediately sets `PaymentStatus.SUCCESS` ("Auto-complete for mock checkout") with no payment gateway order/webhook verification.
   - `payment/page.tsx` ships hardcoded `FALLBACK_TRANSACTIONS` and read-only dummy card details (`4242 4242 4242 4242`).
5. **Hardcoded Secrets & Unsafe JPA Schema Management:**
   - `application.properties` and `application-dev.properties` hardcode `jwt.secret`, database passwords (`password123`), and `spring.jpa.hibernate.ddl-auto=update`.
   - No Flyway or Liquibase migrations exist.
6. **No B2B Construction / Procurement / Parametric 3D Capabilities:**
   - No BOQ, RFQ, quotation comparison, multi-step PO approval, delivery/inspection, invoice matching, manual supplier review workflow, or parametric 3D modeler exists.
7. **Theme & UX Mismatch:**
   - Legacy UI uses a dark `bg-black` + champagne gold (`#C5A880`) theme with `cursor: none` (`globals.css`), conflicting with the required **premium pastel-light** design system (`#F8FAFC`, Manrope + Inter, accessible focus states).

---

## 5. Recovery Strategy

1. **`main` branch** remains untouched at commit `ca44b31`.
2. **Annotated Git Tag `legacy/v0-baseline`** permanently pins the legacy snapshot.
3. **All rebuild work** occurs exclusively on `rebuild/tejas-nirman-v1`.
4. **No force-pushes** are permitted. Any legacy file removed from the active workspace on `rebuild/tejas-nirman-v1` remains 100% recoverable via:
   - `git checkout main`
   - `git show legacy/v0-baseline:<path>`
   - `git restore --source=legacy/v0-baseline -- <path>`
