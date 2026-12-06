# 01. Master Software Requirements Specification (SRS) — Tejas Nirman

**Document Status:** FROZEN BASELINE `v1.0` (Reconciled against codebase `V1`–`V15`, Dec 2026)  
**Product Positioning:** *Tejas Nirman — India's Integrated Construction, Procurement, Finance & Housing Ecosystem* ("From Dream Home to Reality — Everything Under One Roof.")  
**Launch Strategy:** B2B-first enterprise infrastructure powering B2C home discovery & customization | Initial Pilot: **Hyderabad, Telangana** | Target Scale: **Pan-India**

---

## 1. Strategic Architecture Decisions (Frozen)
1. **Modular Monolith on PostgreSQL + Flyway:** Next.js `15` (React + TypeScript + Tailwind + R3F/Three.js + TanStack Query + Zustand) paired with Java 21 / Spring Boot 3 REST API (`24` domain packages) and PostgreSQL (`V1`–`V15`).
2. **Connected 14-Stage Lifecycle Spine:** Every workflow anchors to `users`, `organizations`, `projects`, `properties`, `boqs`, `files`, and `audit_events`:
   `DISCOVER -> BUY LAND -> DESIGN -> CUSTOMIZE -> ESTIMATE -> FINANCE -> PROCURE -> BUILD -> TRACK -> INSPECT -> HAND OVER -> OWN -> RENT -> MAINTAIN`
3. **Brand System:** Tejas Nirman Forest Green (`#174C3C`), Deep Green (`#10372D`), Royal Gold (`#C49A50`), Warm Ivory (`#F8F7F2`), White (`#FFFFFF`) — pastel editorial consumer marketplace backed by operational B2B consoles.

---

## 2. Three Non-Negotiable Release Gates (Mandatory Before Every Release)
1. **No Fake Auth, Fake Payments, or Simulated Bank Approvals:** No mock login/registration bypass; `UNCONFIGURED` / `HMAC_SANDBOX` gateways must never simulate real settlement; lender approvals, KYC, and underwriting remain strictly with regulated banks/NBFCs with explicit customer consent records (`customer_consents`).
2. **No Unverified Supplier, Contractor, or Business Trusted Status:** Manual KYC verification (`PENDING -> UNDER_REVIEW -> CORRECTION_REQUIRED -> APPROVED|REJECTED|SUSPENDED`) gates supplier catalog publishing and RFQ quotation submission (`SUPPLIER_NOT_APPROVED`); demo records carry explicit `DEMO` / `is_sample_data` badges.
3. **No Purchase, Financial, or Engineering Approval Without Authorization & Audit Record:** All state transitions check tenant membership + RBAC permission + ownership/workflow state on the backend and write immutable `audit_events`.

---

## 3. Core Functional Business Rules by Domain

### A. Multi-Tenant Identity, Organization & Project Access (`SEC-01`..`SEC-12` Hardened Baseline)
- **Rules:** `HttpOnly` JWT cookies backed by active DB session rows (`user_sessions`); cross-organization tenant isolation strictly enforced via `TenantAuthorizationService`.
- **Target Baseline Extension:** Separate org memberships (`organization_memberships`) from project-specific consultant/engineer memberships (`project_members`) + `organization_departments` (`TN-P1-21`), and activate `users.mfa_enabled` TOTP step-up verification for `PLATFORM_ADMIN`, `FINANCE_APPROVER`, and `ORG_OWNER` (`TN-P9-35`).

### B. Construction Engineering, Land Feasibility & BIS NBC Compliance
- **Rules:** Platform CAD/3D outputs and user-uploaded drawings must display a non-certified engineering disclaimer until signed off by a licensed architect/engineer or verified authority permit.
- **Target Extension:** Land discovery, plot dimensions/boundaries, soil surveys, borewell/water/power/drainage checks (`TN-P4-19..22`), drawing revision register (`DRAFT -> SUBMITTED -> UNDER_REVIEW -> CORRECTION_REQUIRED -> APPROVED -> ARCHIVED`) (`TN-P4-23..24`), and pluggable BIS NBC + Hyderabad GHMC/HMDA authority rules (`TN-P4-36`).

### C. Construction BOQ Engine, Regional Pricing & 7-State Quantity Tracking
- **Rules:** All financial calculations strictly use fixed-decimal `BigDecimal` / PostgreSQL `NUMERIC` (zero floating-point storage); server-side calculation rules (`V14`) require explicit unit validation (`units_of_measure`).
- **Target Extension:** Expand `V14` to all `37` construction stages (`TN-P3-34`), State/City/Locality/Brand/Grade pricing (`TN-P3-35`), Save-to-BOQ UI (`TN-P3-37`), and strict separation of 7 quantities (`Estimated`, `Approved`, `Ordered`, `Delivered`, `Consumed`, `Wasted`, `Remaining`) plus escalations & approved substitutions (`TN-P3-43`).

### D. Supplier Onboarding, B2B Procurement & Supply Chain Logistics
- **Rules:** Unapproved suppliers blocked; BOQ locked before RFQ; PO issued only after approval; 3-way match reconciles `PO <-> Accepted Delivery <-> Supplier Invoice` once (protected against duplicate reconciliation by `SEC-04` fix).
- **Target Extension:** Weighted comparison (stock, reliability SLA, delivery time, landed cost) (`TN-P3-36`), threshold `approval_workflows` (`TN-P3-38`), 26 material categories incl. **Fasteners/Hinges/Tools/Safety** (`TN-P2-20`), supplier rate contracts (`TN-P3-44`), shipment state machine (`Pending -> Accepted`), POD/returns/credit notes (`TN-P3-39..41`).

### E. Project Execution, Workforce, Measurement Book (MB), RA Bills & Accounting
- **Rules:** Separate client construction execution (`project_*`) cleanly from Founder/Admin SDLC (`implementation_*`).
- **Target Extension:** Client WBS, Gantt timeline, daily site diary & photos, Measurement Book & Running Account (RA) bills (`TN-P4-35`), labour attendance & wage ledgers, PPE & safety incidents (`TN-P4-25..30`), double-entry accounting ledger (`TN-P4-37`), legal contracts vault (`TN-P4-33..34`), site quality & handover packs (`TN-P4-31..32`).

### F. Parametric 3D Builder & 24-Category Home Customization (`V15`)
- **Rules:** Canonical millimetre (`mm`) data model stored separately from viewport render geometry; indicative BOQ sync preserves locked BOQs/POs.
- **Implemented:** 24 categories, 528 Vastu-aligned services (`V15`), `/services/**`, `/customise-home` Core vs Luxury split.
- **Target Extension:** Wizard/customization bidirectional 3D placement (`TN-P6-39`, `TN-P7-20`), complete all 15 `COMPONENT_LIBRARY` presets (`TN-P6-34`), 2-version geometry/BOQ cost diff comparison (`TN-P6-41`), 28 residential/commercial building styles (`TN-P6-38`).

### G. Property, Leasing, Finance, CRM, Quality, BI & Compliance
- **Rules:** Privacy-preserving consent ledgers (`customer_consents`) + DPDP data controls; conditional GST e-invoice applicability (`TN-P3-44`); RERA tracking (`TN-P9-32`); org-isolated CRM messaging (`SEC-02` enforced).
- **Target Extension:** Owner portfolio, leases/deposits/rent schedules, short-stay/senior-living discovery, tranche disbursements, insurance referrals, unified CRM/tickets, Founder/Builder/Supplier/Owner BI dashboards, and opt-in Gated Community module.
