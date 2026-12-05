# Tejas Nirman — Stabilization Change Log (Phase 1 Foundation)

**Branch:** `stabilization/phase-1-foundation`  
**Base Commit:** `1b48ab9`  
**Date:** 2026-12-05

## Summary of Changes

### Stage A — Audit & Documentation
- Added `docs/STABILIZATION_AUDIT_REPORT.md` containing full repository architecture, 41 frontend routes, backend API surface, Flyway database schema (`V1`–`V12`), and prioritized P0–P2 defect backlog with file paths, impacts, and fixes.

### Stage B & C — Security Hardening & Tenant Isolation
- **`SensitiveDataCipher.java`**: Removed hardcoded literal fallback key (`tejas-nirman-dev-local-fallback-key`) and decoupled AES-256-GCM PII encryption from `tn.security.jwt.secret` to a dedicated required `tn.security.data-encryption.key` (`TN_DATA_ENCRYPTION_KEY`, >= 32 bytes fail-fast).
- **`SecurityConfig.java`**: Gated Swagger/OpenAPI endpoints (`/v3/api-docs/**`, `/swagger-ui/**`, `/swagger-ui.html`) behind `tn.security.swagger-enabled` (default `false` outside dev), added HTTP security headers (`X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `Referrer-Policy`, `Permissions-Policy`), and permitted signature-verified payment webhook callbacks (`POST /api/v1/payments/webhook/**`).
- **`AuthRateLimitFilter.java`**: Extended bounded per-IP minute rate limiting to public lead-intake endpoints (`/api/v1/public/enquiries`, `/api/v1/marketplace/properties/*/enquiries`, `/api/v1/marketplace/loan-enquiries`), stopped trusting `X-Forwarded-For` unless `tn.security.trust-proxy-headers=true`, and added stale minute-window eviction.
- **`DocumentController.java`**: Replaced raw string header formatting with `ContentDisposition.attachment().filename(..., UTF_8)` for safe file downloads.
- **`EnquiryEntity.java`, `EnquiryRepository.java`, `EnquiryService.java`, `EnquiryController.java`**: Closed cross-tenant enquiry PII leak by scoping org reads/mutations via `assigned_organization_id`, adding `requester_user_id` ownership, enforcing `TENANT_ACCESS_DENIED` on cross-org access/mutations, and exposing `GET/POST /api/v1/my/enquiries` and `POST /api/v1/orgs/{orgId}/enquiries/{id}/accept-project`.
- **`.github/workflows/ci.yml`**: Added `stabilization/**` to CI push and pull request triggers.

### Stage D & E — Customer Workflow Linking & Payments Foundation
- **`V13__stabilization_tenancy_projects_payments.sql`**: Added `customer_enquiries` tenant/owner/project columns, `projects.customer_user_id` + `projects.source_enquiry_id`, and `payment_orders` + `payment_transactions` tables.
- **`ProjectEntity.java`, `ProjectRepository.java`, `ProjectService.java`, `CustomerProjectController.java`**: Linked projects to homeowner customers and accepted enquiries; added `GET /api/v1/my/projects` with live builder org, budget, committed PO spend, verified spend, and delivery count.
- **`com.tejasnirman.payment.*`**: Added server-side Payment Order ledger & HMAC-SHA256 webhook verification with explicit `UNCONFIGURED` / `HMAC_SANDBOX` / `RAZORPAY` gateway status reporting (never fabricating settlement when unconfigured), idempotency key deduplication, webhook event deduplication, failed/refunded states, and invoice reconciliation gating.

### Stage F — Frontend Customer & Payments Experience
- **`apps/web/src/app/app/page.tsx` & `apps/web/src/components/AppShell.tsx`**: Routed zero-org homeowner customers cleanly to `/app/customer` instead of forcing enterprise onboarding, and added `Payments Ledger` navigation (`/app/payments`).
- **`apps/web/src/app/app/customer/page.tsx`**: Built Homeowner Customer Portal for submitting residential construction requirements and tracking builder-linked projects, spend, deliveries, and payments.
- **`apps/web/src/app/app/payments/page.tsx`**: Built Payment Orders & Escrow Settlement Ledger UI displaying live gateway configuration notice, server payment order creation, and verified transaction logs.
- **`apps/web/src/app/app/enquiries/page.tsx` & `apps/web/src/app/app/procurement/invoices/page.tsx`**: Added builder **Accept & Create Project** workflow on customer enquiries and deep-link to Payments Ledger on approved invoices.

### Stage G — Automated Tests
- Added `SensitiveDataCipherTest` (2 unit tests), `StabilizationSecurityPaymentsAndE2EWorkflowIntegrationTest` (3 integration tests including P0 security checks, unconfigured gateway safety, and full 11-step E2E residential construction workflow), and `customer-and-payments.test.tsx` (2 frontend Vitest component tests).
