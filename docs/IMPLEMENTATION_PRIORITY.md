# Tejas Nirman — Phased Implementation Priority & Project Control Backlog

This execution plan sequences work strictly according to business dependency, architectural safety, and the **Hyderabad Pilot** target—connecting `DISCOVER -> DESIGN -> ESTIMATE -> FINANCE -> PROCURE -> BUILD -> INSPECT -> HAND OVER -> LIVE -> MAINTAIN` in small, tested increments without duplicating existing modules.

---

## Pre-Phase Security & Control Center Sync (Immediate Prerequisite)
Before building new ecosystem modules:
1. **Patch the 4 HIGH Security/Integrity Defects (`SEC-01`..`SEC-04`)** plus **MEDIUM (`SEC-06`, `SEC-07`, `SEC-08`, `SEC-10`)** and **Project Control `GET` write side-effect (`SEC-11`)** with negative regression tests.
2. **Sync the Project Control Center (`ProjectControlCatalog` / Flyway seed extension):** Add Phase 10+ backlog tasks (`TN-EA-*` through `TN-PF-*`) into `implementation_modules` / `implementation_phases` / `implementation_tasks` so `/app/project-control` remains the single source of truth.
3. **Update Stale Test Report:** Refresh `docs/TEST_REPORT.md` to match verified V1–V15 reality.

---

## Phased Execution Roadmap (Phases A–F)

### Phase A — Core Commercial Platform & Connected Estimate → Procurement *(Critical Foundation)*
*Closes gaps in existing working modules so builders and homeowners complete Discover → Estimate → RFQ → PO → Invoice cleanly.*
1. **BOQ Calculator & Editor Completion:** Interactive excavation dimensions & multi-row Steel BBS in `/app/boq-calculator`; `Save/Append to Project BOQ` (`POST/DELETE /orgs/{id}/boqs/{boqId}/items`); multi-line BOQ editor on `/app/procurement/boqs`.
2. **Regional Pricing & Weighted Supplier Comparison:** Add State/City/Locality/Brand/Grade to `price_lists`/`product_variants`; transport rate cards; weighted RFQ comparison scoring (price + stock availability + delivery lead time + SLA score); multi-supplier RFQ checkbox selection & partial BOQ item picking on `/app/procurement/rfqs`.
3. **Workflow & Procurement UX Completion:** Wire unused `approval_workflows` thresholds (`V6`) into PO approvals; expose `leadTimeDays` & editable `price-lists` on `/supplier/catalog`; fix `/supplier/orders` per-PO invoice state & receipt inspection notes input; activate `outbox_events` (`V2`) dispatcher for durable notifications.
4. **Live Marketplace & Cross-Page Handoffs:** Replace static arrays in `/` (`HomePageClient.tsx`) with live DB calls; add query handoffs (`/materials` -> RFQ, `/business-network` -> direct enquiry); expose all 13 `OrgTypes` in onboarding/settings + `MANUFACTURER`/`DISTRIBUTOR` workspace nav.

### Phase B — Construction Engineering, Project Execution, Contracts & Quality
*Turns Tejas Nirman from a procurement tool into a true construction execution platform.*
1. **Construction Engineering & Approvals (`ENGINEERING`):** `project_sites`, soil/survey records, multi-discipline drawing register (Arch/Struct/MEP/HVAC/Section/Elevation), revision history, engineer assignments, `Draft -> Submitted -> Under Review -> Correction Required -> Approved -> Archived` workflow, municipal permits, explicit non-statutory disclaimer.
2. **Client Construction Project Execution (`CONSTRUCTION`):** Project edit/archive, WBS hierarchy, task dependencies, Gantt timeline + Kanban view, daily site diary & progress photos, material consumption tracking, delay logs, budget-adjusting change requests, customer progress reports, and formal handover pack.
3. **Workforce, Legal & Quality Baseline:** Contractor workforce & daily attendance/wage sheets, site safety checklists & incident logs; centralized Contract & Document Register (builder/contractor/supplier agreements + expiry alerts); site quality checklists, snag/defect tracker, and warranty registration.

### Phase C — Advanced 3D Home Builder & Customization Bidirectional Sync
*Connects customer home visualization directly to BOQ and 24-category lifestyle customization.*
1. **Wizard-to-Studio & Customization-to-Studio:** Wire `/build-your-home` style, floor count, rooms, exterior finish, and `?template=` into `packages/design-engine` (`createConfiguredDesignModel`) and normalize `?next=` login redirect. Add `"Place in 3D Studio"` from `/customise-home` selections.
2. **3D Engine & Library Expansion:** Add `BEAM`, `STAIR`, `FURNITURE`, `POOL`, `COMPOUND_WALL`, `GATE` component presets; upgrade R3F viewport with extruded `rooms`, architectural openings, roof slopes, stairs, and 3D walkthrough presets; enable 2D floor plan drag-and-drop & design summary export.
3. **Admin Services Console Completion:** Full edit/archive/BOM template/supplier offer/review moderation CRUD on `/admin/services`.

### Phase D — Banking, Insurance, Property & Rental Management
1. **Property Owner & Leasing Lifecycle (`PROPERTY_RENTAL`):** Owner Portfolio Dashboard (`/app/properties`), owner listing submission + admin verification doc workflow, agent assignment, site visit booking, rental leases, security deposits, recurring rent schedules/collection tracking, move-in/move-out inspections, and tenant maintenance portal.
2. **Banking & Insurance Ecosystem (`FINANCE_BANKING`):** Home & Construction-All-Risk insurance partner/referral flows; affordability calculator & saved scenarios UI (`loan_calculator_scenarios`); construction-stage loan tranche disbursement tracker synced with Phase B site milestones; finance partner document request/upload loop; purge plaintext PII columns in `loan_enquiries`.

### Phase E — Supply Chain Logistics, CRM, Renovation/AMC, BI & Community
1. **Supply Chain & Logistics (`SUPPLY_CHAIN_LOGISTICS`):** Warehouse reorder alerts, auto stock reservation on PO issue, outbound shipment state machine (`Pending -> Confirmed -> Packed -> Dispatched -> In Transit -> Delivered -> Inspected -> Accepted`), POD uploads, damaged goods returns, credit notes, delivery disputes.
2. **CRM, Messaging & Support (`CRM_COMMUNICATION`):** Unified customer interaction timeline merging enquiries/quotes/loans/visits, org-isolated in-app messaging threads, support tickets, and architect/builder consultation calendar.
3. **Renovation/AMC & Role BI Dashboards (`ANALYTICS_BI`):** Service provider time-slot booking & recurring AMC subscriptions; persisted SQL + Recharts BI dashboards for Founder, Builder (budget variance & supplier SLA), Supplier (sales & fill rate), and Property Owner (occupancy & rental yield).
4. **Community & Lifestyle *(Feature-Flagged Future Phase)*:** Gated community residents, announcements, clubhouse booking, security passes, common-area maintenance.

### Phase F — Production Readiness, External Adapters & Hyderabad Pilot
1. **Dependency & External Integrations:** Upgrade Next.js `15.3.3` (`CVE-2025-66478`); wire S3/GCS document storage, Redis distributed rate limiting, SMTP/SES transactional email, live Razorpay Orders + Webhook SDK, and opt-in WhatsApp/SMS/E-Sign/GSTN adapters cleanly behind interfaces.
2. **Governance, Compliance & Automated QA:** Review moderation, dispute/refund center, fraud reporting, DPDP consent/data-export/erasure endpoints; full Playwright browser E2E suite covering all 10 lifecycle stages; security/pen-test signoff and Hyderabad pilot launch readiness.

---

## Ready-to-Sync Project Control Center Backlog Summary (`P10+`)

| Task Code Range | Phase | Module | Priority | Key Dependencies | Acceptance & Verification Bar |
|---|---|---|---|---|---|
| `TN-SEC-01`..`08` | Pre-Phase | `QA_SECURITY` | `CRITICAL` | None | All 4 HIGH & key MEDIUM security/IDOR fixes merged + negative integration tests pass |
| `TN-PA-01`..`10` | Phase A | `BOQ_SYNC` / `PROCUREMENT` | `CRITICAL` | `TN-SEC-*` | BOQ line CRUD, multi-supplier weighted compare, regional pricing, live `/` home APIs, `approval_workflows` wired |
| `TN-PB-01`..`12` | Phase B | `ENGINEERING` / `CONSTRUCTION` | `HIGH` | `TN-PA-*` | Engineering drawing revision FSM (`Draft->Archived`), WBS/Gantt/Daily Diary/Change Requests/Snags/Contracts tested |
| `TN-PC-01`..`08` | Phase C | `DESIGN_3D` / `SERVICES` | `HIGH` | `TN-PB-*` | Configured wizard -> 3D -> BOQ -> Customise Home loop, all 15 component presets, full `/admin/services` CRUD |
| `TN-PD-01`..`08` | Phase D | `B2C_PROPERTY` / `FINANCE` | `MEDIUM` | `TN-PB-*` | Leases, rent ledger, move inspections, tranche disbursements, insurance referrals, plaintext PII purged |
| `TN-PE-01`..`10` | Phase E | `LOGISTICS` / `CRM` / `ANALYTICS` | `MEDIUM` | `TN-PD-*` | Shipment FSM, returns/credit notes, org-safe CRM threads/tickets, Founder/Builder/Supplier/Owner BI dashboards |
| `TN-PF-01`..`08` | Phase F | `QA_SECURITY` / `PILOT` | `CRITICAL` | `TN-PE-*` | Next.js patched, Playwright E2E green, S3/Redis/SMTP/Razorpay verified, RERA/GST/DPDP checklist signed |
