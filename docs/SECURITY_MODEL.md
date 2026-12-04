# Security & Privacy Model — Tejas Nirman

## 1. Security Tenets

1. **Zero Client-Side Authorization Trust:** `localStorage` is never used as an authorization source of truth. Authentication uses `HttpOnly; Secure; SameSite=Lax` cookies carrying short-lived access tokens + rotating refresh sessions stored hashed in `user_sessions`, verified server-side on every request.
2. **Default-Deny Authorization:** Spring Security enforces authenticated access by default (`anyRequest().authenticated()`), with explicit allowlists only for public health, OpenAPI (dev), login/register/password-recovery, and verified public catalog/directory endpoints.
3. **Mandatory Multi-Tenant Isolation:** Every organization-owned record contains `organization_id`. Every service method enforces both:
   - Active membership of the authenticated principal in `organization_id`
   - Required organization-level or project-level permission (`@RequireOrgPermission(...)` / `@RequireProjectPermission(...)`)
4. **No Self-Assigned Privileged Roles:** Public registration only provisions standard user accounts. Platform admin roles, supplier approvals, and org admin assignments are controlled via server-side workflows and invitations.
5. **Zero Secrets in Source Control:** All signing keys, DB credentials, Redis passwords, storage keys, and payment webhook secrets are injected exclusively via environment variables / secret managers.

---

## 2. Authentication & Session Lifecycle

- **Password Hashing:** Argon2id (`Argon2PasswordEncoder`) or BCrypt strength 12.
- **Session Tokens:**
  - Access JWT (15 min TTL, HS256/RS256 with >= 256-bit key from env `TN_JWT_SECRET`, never committed).
  - Refresh Token (opaque 256-bit CSPRNG token stored as SHA-256 hash in `user_sessions`, 7-day TTL, rotated on refresh with reuse detection).
- **Password Recovery:** Single-use time-limited (30 min) SHA-256-hashed token in `password_reset_tokens`; invalidates all existing sessions upon reset.
- **MFA-Ready Design:** `users.mfa_enabled` and `users.mfa_secret_encrypted` reserved in V1 schema with TOTP verification hook in the login challenge pipeline.

---

## 3. RBAC & Tenant Permission Matrix

### Scopes
- **PLATFORM:** `PLATFORM_SUPER_ADMIN`, `SUPPLIER_REVIEWER`, `SUPPORT_OPERATOR`
- **ORGANIZATION:** `ORG_OWNER`, `ORG_ADMIN`, `PROCUREMENT_MANAGER`, `QUANTITY_SURVEYOR`, `FINANCE_APPROVER`, `PROJECT_DIRECTOR`, `VIEWER`, `SUPPLIER_ADMIN`, `SUPPLIER_SALES`
- **PROJECT:** `PROJECT_MANAGER`, `SITE_ENGINEER`, `ARCHITECT_DESIGNER`, `PROJECT_VIEWER`

### Critical Invariants (Verified by Integration Tests)
1. **Cross-Tenant Block:** Member of Org A attempting `GET/PUT/PATCH/DELETE` on Org B resources receives `403 TENANT_ACCESS_DENIED` (or `404` where existence leakage must be avoided).
2. **Unapproved Supplier Block:** Supplier in `DRAFT`, `SUBMITTED`, `UNDER_REVIEW`, `CORRECTIONS_REQUIRED`, or `REJECTED` cannot create/publish catalog products or submit RFQ quotations (`403 SUPPLIER_NOT_APPROVED`).
3. **PO Approval Gate:** A Purchase Order cannot transition to `ISSUED` unless its linked `approval_request` has status `APPROVED` (`409 PO_APPROVAL_REQUIRED`).
4. **Document Access Control:** Files are never served directly by guessable static paths; `GET /api/v1/documents/{fileId}/download` checks file visibility + org/project/admin authorization before streaming or issuing short-lived pre-signed URLs.

---

## 4. Abuse Prevention, Validation & Auditability

- **Rate Limiting:** Redis-backed token bucket on `/api/v1/auth/**`, password reset, file uploads, and webhook endpoints.
- **Input Validation:** Bean Validation (`@Valid`) on all Java request DTOs + Zod validation on frontend forms + strict MIME/extension/size allowlist on document uploads.
- **Audit Trail:** All sensitive mutations (login failures, role changes, supplier review decisions, BOQ edits, PO approvals/revisions, invoice reconciliation, document access, payment webhooks) emit immutable `audit_events` with actor, org, resource, before/after snapshot, IP, and trace ID.
- **Webhook Security:** Constant-time HMAC signature validation against raw request body + unique constraint `(provider, event_id)` in `webhook_events` to guarantee idempotency.
