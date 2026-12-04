# Product Requirements Document (PRD) — Tejas Nirman

**Version:** 4.0 (Rebuild v1)  
**Pilot Market:** Hyderabad, Telangana, India  
**Expansion Target:** Pan-India multi-city architecture  
**Strategy:** B2B-first enterprise platform with architected B2C expansion

---

## 1. Product Vision & Strategy

**Tejas Nirman** is an integrated construction procurement, project execution, supplier verification, and parametric 3D house design platform.

- **Phase Focus (B2B First):** Builders, contractors, developers, civil engineering firms, and verified building-material suppliers operating in Hyderabad (expanding across Telangana and India).
- **Phase Expansion (B2C Ready):** Individual home builders, property buyers, leasing hosts, and RBI-regulated bank/NBFC loan referral integrations—architected cleanly in the domain and route structure without compromising B2B release quality or compliance.

---

## 2. Target Personas

1. **Buyer Organization Admin / Project Director:** Manages organization branches, teams, roles, project budgets, approval thresholds, and procurement governance.
2. **Procurement Manager / Quantity Surveyor (QS):** Builds versioned BOQs, issues RFQs to approved suppliers, compares quotes by landed cost & lead time, manages PO revisions, and reconciles invoices.
3. **Site Engineer / Project Manager:** Manages project phases, milestones, tasks, daily site logs, photo evidence, delivery inspections, and rejected quantities.
4. **Architectural Designer / 3D Studio User:** Uses the parametric 3D house builder (in canonical millimetres) to design multi-floor residences, manage layers/rooms/openings, export models, and map components to indicative BOQ estimates.
5. **Supplier (Manual Onboarding):** Applies with business & GST/PAN/trade documents, completes corrections if requested, and once manually approved by Platform Admin, publishes catalog SKUs, pricing, inventory, and RFQ quotations.
6. **Platform Reviewer / Super Admin:** Reviews supplier applications against an auditable checklist, manages cities/categories/platform config, monitors audit logs, and handles escalations/disputes.
7. **Future B2C User (Homeowner / Property Seeker / Finance Referral Applicant):** Uses public discovery, 3D Studio, verified property listings, leasing workflows, and bank/NBFC loan referral discovery.

---

## 3. Core Functional Domains

### 3.1 Multi-Tenant Identity, Organizations & RBAC
- User registration, secure session lifecycle, password recovery, MFA-ready schema.
- Organizations, branches, city scopes (Hyderabad pilot seeded), invitations, memberships.
- Fine-grained permission model at both organization level and project level.
- Strict cross-tenant isolation enforced on every server endpoint and persistence query.

### 3.2 Manual Supplier Onboarding & Governance
- Multi-step supplier application draft → document upload → submission.
- Admin review queue with structured verification checklist (entity identity, GSTIN/PAN, trade license, address, bank details).
- Reviewer actions: **Request Corrections**, **Approve**, or **Reject** with immutable decision history, reviewer ID, and timestamp.
- Hard gate: Unapproved suppliers **cannot** publish catalog items or submit RFQ quotations.

### 3.3 Catalog, Inventory & End-to-End B2B Procurement
- Categories, products, variants, UOMs (Bag, Ton, Sq.ft, Sq.m, Cubic.m, Unit, Sheet, Litre), price lists, warehouses/inventory.
- Full procurement chain: `Project → Versioned BOQ (Sections + Line Items) → RFQ + Supplier Invitations → Supplier Quotations → Landed-Cost & Lead-Time Quote Comparison → Multi-Threshold Approval (with Delegation) → Purchase Order (with Revisions) → Partial/Full Delivery + Site Inspection + Rejected Quantities → Supplier Invoice → 3-Way Reconciliation`.
- Hard gate: A Purchase Order **cannot** be issued without required approvals.

### 3.4 Construction Project Execution
- Projects, sites, teams, project-scoped roles, phases, milestones, tasks & assignments.
- Site diary / daily logs, progress updates, site photos/documents, budget vs. actual expenditure tracking, procurement status rollups, and exportable reports.

### 3.5 Parametric 3D House Builder & 3D-to-BOQ
- Real interactive Three.js / React Three Fiber / Drei editor + synchronized 2D floor-plan mode.
- Canonical **millimetre (mm)** internal coordinate & dimension model; explicit display conversion (mm / cm / m / ft-in).
- 30+ structured architectural/MEP/landscape layers.
- Constraint validation (no invalid dimensions, no dangling opening-to-wall or floor relationships), undo/redo command history, autosave, immutable version snapshots & restore.
- Indicative 3D-to-BOQ quantity takeoff (wall area/volume, slab area/volume, floor finish, paint area, door/window counts, concrete, tiles, fixtures, configurable wastage) mapped to catalog items and versioned BOQ lines.
- Mandatory disclaimer: Outputs are **indicative estimates only**, never certified architectural or structural engineering deliverables.

### 3.6 B2C & Regulated Guardrails (Architected for Phase 8)
- **Payments:** Authorized payment gateway integration only, server-side webhook signature verification, idempotent webhook processing, status reconciliation.
- **Property:** Clear separation between identity check, document review, and independent legal due diligence.
- **Finance:** Technology discovery & referral platform only; banks/NBFCs independently underwrite; never promises eligibility/approval or acts as an unlicensed lender/escrow.

---

## 4. Non-Functional Requirements

- **Security:** Zero secrets in code; HTTP-only / secure server-validated sessions or strict token flow without `localStorage` authorization truth; rate limiting; audit trail on all sensitive mutations; optimistic locking; idempotency keys.
- **Data Precision:** `DECIMAL(19,4)` / `NUMERIC` (`BigDecimal` in Java) for all monetary amounts, tax rates, and BOQ/3D quantities.
- **UI/UX:** Premium pastel-light theme (`#F8FAFC` background, `#FFFFFF` surface, `#5278D8` primary, `#8668D5` secondary, Manrope headings, Inter body), WCAG AA contrast, full keyboard navigation, `prefers-reduced-motion` support, low-performance 3D mode.
- **Observability & Quality:** Structured JSON logs, OpenAPI 3.1 docs, Flyway migrations, JUnit 5 + Mockito + Testcontainers (API), Vitest + RTL + Playwright (Web).
