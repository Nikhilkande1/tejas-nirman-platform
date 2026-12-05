# Tejas Nirman — Stabilization & Rebuild Audit Report (Stage A)

**Branch:** `stabilization/phase-1-foundation`  
**Audit Date:** 2026-12-05  
**Base Commit:** `1b48ab9`  

---

## 1. Repository Architecture Summary

Tejas Nirman is a full-stack TypeScript + Spring Boot monorepo:
- **Frontend Web (`apps/web`):** Next.js `15.3.3` (App Router), React 19, TypeScript, Tailwind CSS, TanStack React Query, React Hook Form + Zod, Three.js (`@react-three/fiber`, `@react-three/drei`). Rewrites `/api/v1/*` server-side to Spring Boot (`TN_API_INTERNAL_URL`, default `http://127.0.0.1:8080`).
- **Workspace Packages:**
  - `packages/ui`: Shared frosted-glass UI components (`Card`, `Button`, `Alert`, `Badge`, `Input`, `Select`, `Skeleton`, `EmptyState`, etc.).
  - `packages/contracts`: Shared TypeScript interfaces and Zod validation schemas.
  - `packages/design-engine`: Pure TypeScript parametric 3D/2D home floor-plan & room/BOQ takeoff engine.
- **Backend API (`apps/api`):** Java 21 LTS (`maven.compiler.release=21`), Spring Boot `3.4.5`, Spring Security 6 (stateless HTTP-only cookie + Bearer JWT), Spring Data JPA + Hibernate (`ddl-auto: validate`), Flyway (`V1`–`V12`), springdoc OpenAPI `2.8.6`.
- **Database:** PostgreSQL 16 (production / Testcontainers CI) with EmbeddedPostgres `14.15` automatic fallback in tests when Docker daemon is unavailable.

---

## 2. Screen & Route Inventory (`apps/web/src/app`) — 41 Routes

### Public & Marketplace Routes (10)
| Route | File | Purpose |
|---|---|---|
| `/` | `apps/web/src/app/page.tsx` | Home showcase, search, construction services, hot-cake properties carousel, styles, trust metrics, public enquiry form |
| `/explore-homes` | `apps/web/src/app/explore-homes/page.tsx` | Residential design styles gallery |
| `/explore-homes/[slug]` | `apps/web/src/app/explore-homes/[slug]/page.tsx` | Architectural style detail & estimates |
| `/build-your-home` | `apps/web/src/app/build-your-home/page.tsx` | Homeowner build journey & cost estimator entry |
| `/properties` | `apps/web/src/app/properties/page.tsx` | RERA property directory & visit enquiry |
| `/properties/[slug]` | `apps/web/src/app/properties/[slug]/page.tsx` | Property detail & schedule-visit enquiry |
| `/construction-services` | `apps/web/src/app/construction-services/page.tsx` | Civil/turnkey services & project consultation |
| `/materials` | `apps/web/src/app/materials/page.tsx` | Verified supplier catalog showcase |
| `/home-loans` | `apps/web/src/app/home-loans/page.tsx` | Indicative EMI calculator & consented loan referral intake |
| `/business-network` | `apps/web/src/app/business-network/page.tsx` | Verified B2B directory & business profile registration |
| `/contact` | `apps/web/src/app/contact/page.tsx` | Public enquiry form & Hyderabad office details |

### Auth & Invitation Routes (4)
| Route | File | Purpose |
|---|---|---|
| `/login` | `apps/web/src/app/login/page.tsx` | Email/password login + explicitly labeled demo account quick-fill |
| `/register` | `apps/web/src/app/register/page.tsx` | Public customer registration |
| `/forgot-password` | `apps/web/src/app/forgot-password/page.tsx` | Password reset token request & completion |
| `/accept-invitation` | `apps/web/src/app/accept-invitation/page.tsx` | Organization invite token acceptance |

### Workspace, Procurement, Studio & Control Routes (18)
- `/app` -> Redirect router (`onboarding` if `organizations.length === 0`, else `/app/dashboard`). **Defect noted:** Customers without an org cannot access a dedicated homeowner portal.
- `/app/dashboard`, `/app/project-control`, `/app/projects`, `/app/enquiries`, `/app/members`, `/app/teams`, `/app/roles`, `/app/settings`, `/app/onboarding`, `/app/activity`, `/app/profile`.
- `/app/procurement/boqs`, `/app/procurement/rfqs`, `/app/procurement/approvals`, `/app/procurement/purchase-orders`, `/app/procurement/invoices`. (**Missing:** `/app/payments` payment ledger & gateway status screen.)
- `/studio`, `/studio/[designId]`.

### Supplier, Finance Partner & Admin Portals (9)
- `/supplier/onboarding`, `/supplier/catalog`, `/supplier/rfqs`, `/supplier/orders`.
- `/portal/finance`.
- `/admin/suppliers`, `/admin/businesses`.

---

## 3. Backend API Inventory (`apps/api/src/main/java/com/tejasnirman`)

| Module | Controller | Base Path | Auth Model |
|---|---|---|---|
| Identity | `AuthController`, `ProfileController` | `/api/v1/auth/**`, `/api/v1/profile/**` | Public auth endpoints (rate-limited); authenticated session endpoints |
| Organizations & Roles | `OrganizationController`, `InvitationController`, `RoleController`, `ReferenceController` | `/api/v1/orgs/**`, `/api/v1/invitations/**`, `/api/v1/reference/cities` | Tenant RBAC (`tenantAuth.requirePermission`) |
| Projects | `ProjectController` | `/api/v1/orgs/{orgId}/projects` | `project:read`, `project:manage` |
| Procurement | `ProcurementController`, `QuotationController`, `PurchaseOrderController`, `FulfilmentController` | `/api/v1/orgs/{orgId}/boqs`, `/rfqs`, `/purchase-orders`, `/deliveries`, `/invoices`, `/api/v1/supplier/**` | `procurement:read/manage`, `po:approve`, `supplierService.requireApprovedSupplierForOrg` |
| Catalog & Inventory | `CatalogController`, `InventoryController` | `/api/v1/catalog/**`, `/api/v1/supplier/**` | Public catalog read (`PUBLISHED` + `APPROVED` suppliers); supplier mutations |
| Supplier Onboarding | `SupplierOnboardingController`, `AdminSupplierReviewController` | `/api/v1/supplier/**`, `/api/v1/admin/suppliers/**` | Org update/read; `PLATFORM_ADMIN` / `SUPPLIER_REVIEWER` |
| Documents | `DocumentController` | `/api/v1/documents/**` | Org membership, uploader, or admin reviewer |
| Design Studio | `DesignController` | `/api/v1/orgs/{orgId}/designs/**` | `design:read`, `design:manage` |
| Project Control | `ProjectControlController` | `/api/v1/project-control/**` | `ProjectControlAuthSupport` (`project_control:read/manage`, `PLATFORM_ADMIN`) |
| Enquiries | `EnquiryController` | `/api/v1/public/enquiries`, `/api/v1/orgs/{orgId}/enquiries/**` | Public POST; org-scoped GET/PATCH (**vulnerable pre-fix!**) |
| Marketplace & Finance | `MarketplaceController`, `FinanceController` | `/api/v1/marketplace/**` | Public GET + lead POSTs; `/my/**` authenticated; `/admin/**` `PLATFORM_ADMIN`; `/finance/partner/**` verified partner/admin |
| Notifications & Audit | `NotificationController`, `AuditController` | `/api/v1/notifications/**`, `/api/v1/orgs/{orgId}/audit-events` | User-scoped / `audit:read` |

---

## 4. Database Schema Inventory (`V1`–`V12`)

- **V1:** `users`, `user_profiles`, `user_sessions`, `password_reset_tokens`, `cities`, `organizations`, `organization_branches`, `roles`, `permissions`, `role_permissions`, `organization_memberships`, `organization_invitations`, `organization_teams`, `team_memberships`.
- **V2:** `audit_events`, `notifications`, `files`.
- **V3:** Cities, default roles & permissions seed.
- **V4:** `user_platform_roles`.
- **V5:** `supplier_profiles`, `supplier_applications`, `supplier_documents`, `supplier_reviews`, `categories`, `units_of_measure`, `products`, `product_variants`, `price_lists`, `price_list_items`, `warehouses`, `inventory_balances`.
- **V6:** `projects`, `boqs`, `boq_sections`, `boq_items`, `rfqs`, `rfq_items`, `rfq_invitations`, `quotations`, `quotation_items`, `approval_requests`, `approval_steps`, `purchase_orders`, `purchase_order_items`, `deliveries`, `delivery_items`, `inspections`, `supplier_invoices`.
- **V7:** `design_projects`, `design_floors`, `design_layers`, `design_components`, `design_rooms`, `design_versions`.
- **V8:** `design_boq_syncs`.
- **V9:** `customer_enquiries`, Hyderabad pilot seed accounts, suppliers, designs, BOQ, RFQs.
- **V10:** `impl_projects`, `impl_phases`, `impl_modules`, `impl_sprints`, `impl_tasks`, `impl_sprint_tasks`, `impl_task_assignees`, `impl_task_dependencies`, `impl_task_checklists`, `impl_task_comments`, `impl_task_attachments`, `impl_milestones`, `impl_risks`, `impl_blockers`, `impl_release_gates`, `impl_test_results`, `impl_activity_events` (230 seeded execution tasks).
- **V11:** `home_design_styles`, `home_designs`, `properties`, `property_enquiries`, `business_categories`, `business_profiles`, `business_verification_documents`, `construction_service_offerings`, `finance_partners`, `finance_products`, `loan_calculator_scenarios`, `loan_enquiries`, `customer_consents`, `finance_partner_assignments`, `loan_enquiry_status_history`.
- **V12:** `loan_enquiries.encrypted_sensitive_payload`.

---

## 5. Prioritized Findings Backlog (Stage A)

| ID | Severity | File Path | Defect & Business/Security Impact | Recommended Fix & Verification Test |
|---|---|---|---|---|
| **P0-1** | **CRITICAL** | `apps/api/src/main/java/com/tejasnirman/finance/SensitiveDataCipher.java:23` | Hardcoded literal secret fallback (`tejas-nirman-dev-local-fallback-key`) in source code AND coupling of PII AES-256-GCM encryption key to the JWT signing secret (`tn.security.jwt.secret`). | Inject dedicated `@Value("${tn.security.data-encryption.key}")`, validate minimum 32 bytes at startup without a hardcoded source fallback, configure `TN_DATA_ENCRYPTION_KEY` in dev/test/env-example. Add unit test checking startup validation and decrypt/encrypt isolation. |
| **P0-2** | **CRITICAL** | `apps/api/src/main/java/com/tejasnirman/enquiry/EnquiryService.java:68-97` | Cross-tenant PII leak & IDOR mutation: `listEnquiries` runs `findAllByOrderByCreatedAtDesc()` globally for any org member with `org:read`; `updateEnquiryStatus` lets any org mutate another org's enquiries by UUID. | Add `V13` columns `requester_user_id`, `assigned_organization_id`, `linked_project_id`. Scope `listEnquiries(orgId)` to enquiries assigned to `orgId` or unassigned open leads; enforce `assignedOrganizationId == orgId` on mutations; add `GET /api/v1/my/enquiries`. Test cross-org isolation in integration tests. |
| **P0-3** | **HIGH** | `apps/api/src/main/java/com/tejasnirman/authorization/SecurityConfig.java:83-85` | `/v3/api-docs/**` & `/swagger-ui/**` are unconditionally `permitAll()` in all profiles, and explicit security response headers (`X-Content-Type-Options`, `Frame-Options`, `Referrer-Policy`, `Permissions-Policy`) are absent. | Gate Swagger/OpenAPI public access via `tn.security.swagger-enabled` (`false` in `application.yml`, `true` in `dev`), and add Spring Security response headers. Verify headers & prod Swagger block via MockMvc test. |
| **P0-4** | **HIGH** | `apps/api/src/main/java/com/tejasnirman/shared/AuthRateLimitFilter.java:32-72` | Public intake endpoints (`/api/v1/public/enquiries`, `/api/v1/marketplace/properties/*/enquiries`, `/api/v1/marketplace/loan-enquiries`) have no rate limit; `X-Forwarded-For` is trusted unconditionally (header spoofing); `ConcurrentHashMap` never evicts stale keys. | Extend rate limiting to public form submissions, gate `X-Forwarded-For` behind `tn.security.trust-proxy-headers: false`, and evict stale window entries deterministically. Add MockMvc rate-limit test. |
| **P0-5** | **HIGH** | `apps/api/src/main/java/com/tejasnirman/document/DocumentController.java:62` | Unsanitized `originalFilename` interpolated directly into `Content-Disposition` response header. | Use Spring `ContentDisposition.attachment().filename(safeName, StandardCharsets.UTF_8).build().toString()` and sanitize control/quote characters. |
| **P0-6** | **HIGH** | `apps/web/package.json:24` & `.github/workflows/ci.yml:4-7` | `next@15.3.3` carries tracked advisory CVE-2025-66478; CI workflow only runs on `main` and `rebuild/**`, skipping `stabilization/**`. | Add `stabilization/**` to `.github/workflows/ci.yml`; inspect safe Next.js 15 patch upgrade (`15.3.6+` if lockfile/API allows) or track mitigation explicitly. |
| **P1-1** | **HIGH** | `apps/web/src/app/app/page.tsx`, `AppShell.tsx`, `ProjectEntity.java`, `EnquiryService.java` | Broken Customer-to-Builder E2E link: homeowner customers without an org are forced to `/app/onboarding`; `projects` has no `customer_user_id` or `source_enquiry_id`; builder cannot accept an enquiry directly into a project and customer cannot view construction progress & cost. | Add `customer_user_id` + `source_enquiry_id` on `projects` (`V13`), add builder `POST /api/v1/orgs/{orgId}/enquiries/{id}/accept-project`, add `/api/v1/my/projects` + `/app/customer` portal & link from `/app`. Test complete E2E workflow Steps 1–11. |
| **P1-2** | **HIGH** | Missing module (`payment_orders`, `payment_transactions`, `/app/payments`) | Stage E & F gap: invoice reconciliation reaches `APPROVED_FOR_PAYMENT`, but no server-side payment order ledger, gateway-unconfigured / signed-test-webhook handler, idempotency, or payment history screen exists. | Implement `payment` domain (`V13`: `payment_orders`, `payment_transactions`) with gateway mode disclosure (`UNCONFIGURED` / `HMAC_SANDBOX`), HMAC-SHA256 webhook signature verification, idempotency keys, fail/refund states, and `/app/payments` UI. |
| **P2-1** | **MEDIUM** | `apps/web` frontend UX & empty/error states | Need consistent `/app/customer` & `/app/payments` navigation, builder "Accept & Create Project" action in `/app/enquiries`, verified-only supplier status indicators, and Vitest + Playwright UI coverage. | Update navigation, `/app/enquiries`, `/app/procurement/invoices`, add `/app/customer` & `/app/payments`, expand automated Vitest suites. |
