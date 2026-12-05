# Tejas Nirman — Application Overview, Capabilities & Remaining Work

**Last Updated:** 2026-12-05  
**Branch:** `rebuild/tejas-nirman-v1`  
**Latest Verified Build:** `npm run build` (`44` static/app routes, `3` dynamic routes), `31/31` Vitest unit/component specs, `8` Spring Boot integration/unit test classes  

---

## 1. Executive Summary & Tech Stack

**Tejas Nirman** ("From Dream Home to Reality — Everything Under One Roof") is an integrated B2C Home & Property Marketplace + B2B Construction Network + Parametric 3D Design Studio + Home Loan Facilitation Platform.

| Layer | Technologies & Structure |
| :--- | :--- |
| **Frontend Monorepo** | Next.js `15.3.3` (`App Router`), React `19.1.0`, TypeScript `5.8.3`, Tailwind CSS `4.1.0`, Zustand `5.1.0`, TanStack React Query `5.74.4`, React Hook Form + Zod `3.24.2` |
| **Workspace Packages** | `@tejas-nirman/contracts`, `@tejas-nirman/design-engine`, `@tejas-nirman/ui`, `@tejas-nirman/web` |
| **3D Engine** | Three.js `0.187.0`, `@react-three/fiber 9.8.2`, `@react-three/drei 10.7.9` |
| **Backend API (`apps/api`)** | Java / Spring Boot modular monolith, `23` REST controllers, Spring Security (JWT + HttpOnly cookies), Swagger/OpenAPI (`/swagger-ui.html`) |
| **Database & Migrations** | PostgreSQL (`14.15` verified locally) with **12 Flyway SQL migrations** (`V1`–`V12`) and AES-256-GCM sensitive field encryption (`V12`) |
| **Brand & Design System** | Official Tejas Nirman logo (`apps/web/public/images/brand/tejas-nirman-logo.jpg`), frosted ice-glassmorphism (`backdrop-blur-2xl`), periwinkle-cornflower (`#7896F6` → `#5D7CE6`), and cool slate (`#1E2433`) palette |

---

## 2. Implemented Capabilities (What the Application Can Do Today)

### A. Public B2C Marketplace
- **Marketplace Home (`/`):** Multi-mode hero search (Location, Requirement, Budget), frosted glassmorphism architectural showcase with floating spatial callouts, interactive Construction Cost Estimator (`Standard`, `Premium`, `Luxury`), featured styles/properties/professionals, testimonials, partner registration banner, and embedded Requirements Enquiry & Hyderabad Contact Desk.
- **Home Styles & Architectural Catalog (`/explore-homes`, `/explore-homes/[slug]`):** Browse `20` architectural home styles and `20` ready-to-build design concepts with filterable specs and detail pages.
- **Properties Marketplace (`/properties`, `/properties/[slug]`):** Explore `15` seeded properties (villas, plots, apartments, houses for sale/rent), view property detail pages, and submit live customer enquiries stored in PostgreSQL.
- **Materials & Construction Services (`/materials`, `/construction-services`):** Browse `36` construction material listings (Cement, Steel, AAC Blocks, Tiles, Paints, Electrical) with indicative pricing units, plus renovation, interior design, and rooftop solar service categories.
- **Requirements & Contact Desk (`/contact`, `/app/enquiries`):** Public submission API (`POST /api/v1/public/enquiries`) writing into `customer_enquiries` (`V9`) and routing leads to authenticated workspace inboxes (`/app/enquiries`).

### B. Parametric 3D Design Studio & 3D-to-BOQ Engine
- **Interactive 3D Home Configurator (`/build-your-home`):** Configure plot preset (`30×40`, `40×60`, `50×80`), floors, style, room program, exterior finish, and landscape package with live 2D parametric plan preview (`@tejas-nirman/design-engine`), indicative cost calculation, and one-click project creation into the persistent 3D Studio.
- **5-Zone 3D Design Studio (`/studio`, `/studio/[designId]`):**
  - **Canonical Engine (`@tejas-nirman/design-engine`):** Millimetre geometry representation, editable component data kept separate from rendered meshes, snapping, wall/opening relationships, and floor/dimension validation rules.
  - **Workspace Panels:** Top Studio Toolbar (`Move`/`Rotate`/`Resize`, Undo/Redo, Duplicate/Delete, Grid/Snap spacing, Measure, Section Cut height, Exploded Floor View, Perspective/Orthographic camera + presets, `mm`/`cm`/`m`/`ft` unit switcher, Eco mode, JSON/BOQ CSV export), Left Hierarchical Layer & Object Tree (visibility & lock toggles), Center 3D R3F Viewport + 2D SVG Floor Plan mode, Right Property/Component/Material Inspector, and Bottom Panel (`Component Library`, `Floors`, `Rooms`, `Indicative BOQ & RFQ`, `Versions`).
  - **Persistence (`V7`):** 3-second debounced autosave, named version snapshots, and snapshot restore.
- **3D-to-BOQ Workflow (`V8`):** Calculates indicative quantities with configurable wastage for walls, slabs, flooring, painting, doors, windows, and fixtures; maps components to catalog products and BOQ lines; logs recalculations/mapping/material changes; preserves approved BOQ versions; exports BOQ CSV; and creates RFQs directly from selected BOQ lines. *(Indicative planning tool only, not a certified engineering deliverable.)*

### C. B2B Business Network, Manual Supplier Approval & Procurement
- **Multi-Type Partner Network (`/business-network`, `/admin/businesses`):** Supports Builders, Contractors, Architects, Suppliers/Dealers, and Finance Partners with company onboarding (`V11`) and admin verification queues.
- **Manual Supplier Onboarding & Review (`/supplier/onboarding`, `/admin/suppliers`):** Draft/submit onboarding, compliance document upload/download via authenticated endpoints (`DocumentController`), and Admin checklist decisioning (`APPROVE`, `REQUEST_CORRECTIONS`, `REJECT`). Unapproved suppliers are enforced as blocked on the backend from catalog updates and RFQ bidding.
- **Supplier Portal (`/supplier/catalog`, `/supplier/rfqs`, `/supplier/orders`):** Product catalog, variants, UOMs, price lists, warehouses, inventory management, RFQ response quotations, order fulfillment, and invoicing.
- **Complete Buyer Procurement Pipeline (`/app/projects`, `/app/procurement/*`):**
  `Project` → `Versioned BOQ` → `RFQ` → `Supplier Invitations` → `Quotations` → `Quote Comparison` → `Approval (with delegation)` → `Purchase Order Issuance & Revisions` → `Deliveries` → `Site Inspections` → `Invoices & 3-Way Reconciliation`.

### D. Home Loan Support & Finance Partner Portal
- **Customer Loan Estimator & Consent Submission (`/home-loans`):** Reducing-balance EMI calculator, loan eligibility estimation (Purchase / Construction / Plot+Build), clear facilitator disclaimer, and consent-gated finance enquiry submission (`FinanceController`).
- **AES-256-GCM Encrypted Finance Partner Workbench (`/portal/finance`, `V12`):** Dedicated portal for authorized lending partners (`FINANCE_PARTNER`) to view assigned leads, decrypt protected customer contact/financial fields strictly for permitted roles, update statuses, and maintain an audit status history.

### E. Multi-Tenant Identity, RBAC & Project Control Center
- **Enterprise Auth & Tenancy (`/login`, `/register`, `/forgot-password`, `/accept-invitation`, `/app/*`):** Cookie/JWT authentication, organization creation/switching, branches, teams, member invitations, custom role-permission builder (`/app/roles`), profile/session controls (`/app/profile`), and immutable audit activity logs (`/app/activity`).
- **Project Control Center (`/app/project-control`, `V10`):** Database-backed internal build execution cockpit seeded with **10 development phases / 230 structured controls** across `11` sub-navigation views (`Overview`, `Master Checklist`, `Development Phases`, `Sprint Board`, `Task Assignments`, `Blockers & Risks`, `Milestones`, `Testing & QA`, `Release Readiness`, `Activity History`, `Project Settings`) with dependency/criteria/evidence gating and Owner/Director/Admin override.

---

## 3. Remaining Work & Production Gaps (What Is Left)

| Priority | Area | Current Gap & What Remains |
| :--- | :--- | :--- |
| **High** | **Phase 4: Field Construction Site Execution** | `/app/project-control` manages platform rebuild tasks rather than physical construction site execution. Dedicated field modules—site diary / daily logs with photos, contractor attendance, work-front progress vs planned milestones/Gantt, and snag/punchlist workflows—remain pending. |
| **High** | **Playwright Full-Browser E2E & WebGL Verification** | Vitest (`31` specs) and JUnit (`8` classes) verify unit/UI/backend APIs, but headless Chromium E2E tests against live servers—especially interactive R3F `<Canvas>` pointer raycasting and drag/transform ergonomics—have not been executed. |
| **High** | **Next.js CVE Security Upgrade** | [KNOWN_LIMITATIONS.md](./KNOWN_LIMITATIONS.md) notes `next@15.3.3` should be upgraded to a patched Next.js 15.x release (`CVE-2025-66478`). |
| **Medium** | **Payment Gateway & Escrow Settlements** | No online checkout, booking/token fee collection, purchase-order escrow/milestone payout, or idempotent webhook integration (e.g., Razorpay/Stripe). |
| **Medium** | **External Communication & Storage Adapters** | `DocumentService` writes files to local disk (`tn.storage.local-dir`) instead of S3/MinIO/GCS; notifications persist in PostgreSQL (`NotificationEntity`) without live SMTP email, SMS OTP, or WhatsApp delivery gateways; password-reset tokens rely on dev token inspection flags. |
| **Medium** | **Live Bank / LOS API Integrations** | `/home-loans` acts purely as an authorized facilitator/lead router; real bank underwriting APIs, CIBIL/KYC integrations, and bi-directional LOS status webhooks are outside current scope. |
| **Low** | **Self-Service B2C Property Listing Wizard** | Public properties (`15` seeded items) and home designs (`20` styles / `20` concepts) are populated via seed/admin data rather than an owner/broker self-service listing creation & media-upload portal. |
| **Low** | **Containerized Cloud Deployment & CI Live Verification** | Dockerfiles and Compose configs exist in [docker-compose.yml](../infra/docker/docker-compose.yml), and runbooks in [DEPLOYMENT_RUNBOOK.md](./DEPLOYMENT_RUNBOOK.md), but local Docker Engine was unavailable during dev; live container build, TLS proxy, secret manager wiring, and managed Postgres cutover still need environment verification. |

---

## 4. Recommended Next Milestones

1. **Patch Next.js & Add Playwright E2E Suite:** Upgrade `next` package and run end-to-end Chromium tests covering Auth, 3D Studio drag/BOQ push, Supplier Approval, B2B PO lifecycle, and Finance Portal decryption.
2. **Implement Phase 4 Field Construction Module:** Add PostgreSQL tables, APIs, and UI for active construction sites, daily site logs with photo attachments, milestone schedules, and field issue/snag resolution.
3. **Wire Production Infrastructure Adapters:** Add S3/MinIO storage adapter in `DocumentService`, SMTP/OTP email/SMS dispatch in `NotificationService`, and idempotent Razorpay/Stripe webhooks for commercial transactions.
