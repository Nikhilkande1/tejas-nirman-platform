# 02. Solution Architecture — Tejas Nirman

**Document Status:** FROZEN BASELINE `v1.0`  
**Pattern:** Modular Monolith (`apps/api` Spring Boot `3.4.5` + Java `21`/`23`) + Multi-Workspace Next.js `15` Monorepo (`apps/web`, `packages/{contracts,design-engine,ui}`) backed by PostgreSQL `14+` & Flyway (`V1`–`V15`).

---

## 1. Layered System Boundary Map

```
+-------------------------------------------------------------------------+
| EXPERIENCE LAYER (Next.js 15 App Router — 49 Routes)                    |
|  - B2C Portal: /, /explore-homes, /build-your-home, /services,          |
|    /customise-home, /properties, /materials, /home-loans, /contact      |
|  - 3D Studio:  /studio/[designId] (R3F + Three.js + 2D SVG + Zustand)   |
|  - B2B & Admin: /app/** (Dashboard, BOQ Calc, Procurement, Control),    |
|    /supplier/**, /portal/finance, /admin/{suppliers,businesses,services}|
+-----------------------------------+-------------------------------------+
                                    | JSON over HTTPS (HttpOnly Cookies)
+-----------------------------------v-------------------------------------+
| EDGE SECURITY & CROSS-CUTTING FILTER CHAIN                              |
|  - TraceIdFilter -> AuthRateLimitFilter -> CookieJwtAuthenticationFilter|
|  - CORS, Security Headers (nosniff, DENY, Referrer/Permissions Policy)  |
|  - SpringDoc OpenAPI (/v3/api-docs gated by tn.security.swagger-enabled)|
+-----------------------------------+-------------------------------------+
| MODULAR MONOLITH DOMAINS (24 Java Packages, 27 REST Controllers)        |
|                                                                         |
|  Core & Governance:                                                     |
|   identity | authorization | organization | audit | notification |      |
|   document | projectcontrol | shared                                    |
|                                                                         |
|  B2C Discovery & Customization:                                         |
|   marketplace | services | enquiry                                      |
|                                                                         |
|  Design, Calculation & Construction:                                    |
|   design | calculation | construction                                   |
|   [Target Extensions: engineering | siteexecution | workforce | quality]|
|                                                                         |
|  B2B Catalog & Procurement:                                             |
|   supplier | catalog | inventory | procurement | quotation |            |
|   purchaseorder | fulfilment                                            |
|   [Target Extensions: logistics]                                        |
|                                                                         |
|  Finance & Property Operations:                                         |
|   finance | payment                                                     |
|   [Target Extensions: accounting | leasing | legal | crm | analytics |  |
|    subscriptions | community]                                           |
+-----------------------------------+-------------------------------------+
| INFRASTRUCTURE & ADAPTER BOUNDARIES                                     |
|  - PostgreSQL + Flyway (Live / EmbeddedPostgres for Integration Tests)  |
|  - Local Temp Document Store -> [Target: S3/GCS Presigned Adapter]      |
|  - Logging Password Reset    -> [Target: SMTP / SES Mail Adapter]       |
|  - In-Memory Rate Limit Map  -> [Target: Redis Distributed Bucket]      |
|  - UNCONFIGURED/HMAC Payments-> [Target: Razorpay Live Orders SDK]      |
|  - Manual Bank/KYC Workflows -> [Target: NBFC / GSTN / E-Sign / Maps]   |
+-------------------------------------------------------------------------+
```

---

## 2. Anti-Duplication & Service Boundary Rules
1. **No Shared-DB Bypass Across Modules:** Modules communicate via Spring bean service interfaces (e.g., `TenantAuthorizationService`, `PlatformAuthorizationService`, `AuditService`, `NotificationService`, `ProcurementService`) or repository contracts inside domain boundaries.
2. **Existing Infrastructure Activation First:** Wire `outbox_events` (`V2`) and `approval_workflows` (`V6`) before introducing new tables.
3. **Strict Microservice Deferral:** Maintain modular monolith deployment until operational load on a bounded domain (e.g., CAD conversion, media transcoding, BI ETL) requires independent scaling.
4. **Canonical Asset Storage:** All binary attachments (KYC docs, site photos, engineering drawings, PODs, invoices, contracts) write to `files` (`document` module) with ownership & org validation.
