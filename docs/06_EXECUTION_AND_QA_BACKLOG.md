# 06. Execution & QA Backlog — Tejas Nirman

**Document Status:** FROZEN BASELINE `v1.0`  
**Single Source of Truth in Live App:** `/app/project-control` (`ProjectControlCatalog.java`: **18 Modules**, **10 Phases (0–9)**, **309 Tracked Tasks**)

---

## 1. Verified Test Baseline (Run After Latest Edits)
- **Backend (`./mvnw.cmd -B test` with EmbeddedPostgreSQL + Flyway `V1`–`V15`):** **`23 / 23` passed (`0` failures, `0` errors, `0` skipped)** across unit & Spring Boot integration suites (`ProjectControlWorkflowIntegrationTest`, `StabilizationSecurityPaymentsAndE2EWorkflowIntegrationTest`, `ServicesCatalogueAndCustomisationIntegrationTest`, `BoqCalculationApiIntegrationTest`, `DesignToBoqWorkflowIntegrationTest`, `DesignStudioWorkflowIntegrationTest`, `SupplierAndProcurementWorkflowIntegrationTest`, `MarketplaceAndFinanceWorkflowIntegrationTest`, `EnquiryAndSeedWorkflowIntegrationTest`, `TenantIsolationAndEnterpriseWorkflowIntegrationTest`, plus unit suites).
- **Frontend (`npm run lint`, `npm run typecheck`, `npm run test:web`):** **`0` ESLint errors, `0` TypeScript errors**, **`37 / 37` Vitest tests passed** (`3` `@tejas-nirman/contracts`, `9` `@tejas-nirman/design-engine`, `3` `@tejas-nirman/ui`, `22` `@tejas-nirman/web` across `10` files).
- **Security Hardening Verified in Baseline:** `SEC-01` (`MarketplaceService` org membership check), `SEC-02` (`EnquiryService` unassigned PII restriction), `SEC-03` (`ProcurementService` BOQ-section match guard), `SEC-04` (`FulfilmentService` double-reconcile block), and `SEC-11` (`login` open-redirect guard & review email masking).

---

## 2. Complete 30-Point Missing-Points Register & Control Center Traceability

### Highest Priority (`1–20`)
| # | Requirement Area | Verified Code Status | Control Center Task(s) & Execution Phase |
|---|---|---|---|
| 1 | Organization hierarchy & multi-org memberships | **Partial:** Company/Branch/Team + multi-org switching done; Dept tier, CIN & `project_members` pending | `TN-P1-06..12`, **`TN-P1-21`** (Phase 1/3) |
| 2 | Tenant isolation & project-level access control | **Done (Org) / Pending (`project_members`):** SEC-01/02/03 patched & tested | `TN-P1-14,16`, **`TN-P1-21`**, **`TN-P9-24`** |
| 3 | Full audit trail & maker-checker approvals | **Partial:** `audit_events` live everywhere; PO approval thresholds (`approval_workflows`) unused | `TN-P1-17`, **`TN-P3-38`** (Phase 3) |
| 4 | Document verification & legal ownership records | **Partial:** Supplier/Business doc upload + manual admin review done; plot/property ownership legal vault missing | `TN-P2-04..10`, **`TN-P4-19,33`** (Phase 4) |
| 5 | Land feasibility & regulatory approval workflows | **Missing** | **`TN-P4-19,20,21,36`** (Phase 4) |
| 6 | Engineering sign-offs & drawing revision management | **Missing** | **`TN-P4-22,23,24`** (Phase 4) |
| 7 | Formula library & configurable BOQ calculation engine | **Done (`V14` core) / Partial (`37`-stage):** Masonry/Concrete/BBS/Finishing/Excavation API live; full 37-stage + Save-to-BOQ pending | **`TN-P7-21`** (`COMPLETED`), **`TN-P3-34,37`** |
| 8 | Versioned estimates & approved budget baselines | **Partial:** Versioned BOQs & lock done; cost variance snapshots & 7-state qty ledger pending | `TN-P3-15..18`, **`TN-P3-43`** |
| 9 | Actual material consumption & project cost reconciliation | **Partial:** Invoice reconciliation updates `project.actualSpend` (guarded `SEC-04`); daily site consumption logs missing | **`TN-P4-26,27`**, **`TN-P3-43`** |
| 10 | Purchase requisition & three-way invoice matching | **Partial:** 3-way match PO<->GRN<->Invoice live; weighted RFQ compare, pre-RFQ PR flow & PR->RFQ UX upgrades pending | `TN-P3-19..32`, **`TN-P3-36`** |
| 11 | Inventory, warehouse & logistics management | **Partial:** Warehouses & stock live; shipment FSM (`Pending->Accepted`), POD, reorder alerts, returns & credit notes missing | `TN-P3-09..11`, **`TN-P3-39..41`** |
| 12 | Contractor billing, Measurement Book & RA bills | **Missing** | **`TN-P4-35`** (Phase 4) |
| 13 | Workforce attendance, wages & safety management | **Missing** | **`TN-P4-28,29,30`** (Phase 4) |
| 14 | Construction scheduling & dependency management | **Partial:** Internal Project Control has dependencies; client construction WBS & Gantt timeline missing | `TN-P4-03..07`, **`TN-P4-25`** (Phase 4) |
| 15 | Quality control, defects & completion certificates | **Partial:** Delivery goods inspection only; site checklists, snag lists & handover certificate missing | `TN-P3-29`, **`TN-P4-31,32`** (Phase 4) |
| 16 | Complete accounting & financial ledger | **Partial:** `payment_orders` + `payment_transactions` ledger only; COA, double-entry AP/AR & project P&L missing | **`TN-P4-37`**, **`TN-P3-42`** |
| 17 | Consent-driven bank application & loan disbursement | **Partial:** Consent ledger + `/home-loans` + Finance Workbench done; tranches, technical valuation, doc exchange & PII purge pending | `TN-P8-18,19`, **`TN-P7-22..24`**, **`TN-P8-33`** |
| 18 | 3D model version comparison & engineering validation | **Partial:** Geometry validator + version restore done; 2-version visual/BOQ delta comparison missing | `TN-P5-*`, **`TN-P6-41`** (Phase 6) |
| 19 | BIM interoperability & model-to-BOQ synchronization | **Done (`DesignBoqSyncService` `V8`) / Partial (`IFC/BIM` + 6 missing 3D presets):** Core sync done; IFC export & remaining assemblies pending | `TN-P7-01..19`, **`TN-P6-34,35,41`** |
| 20 | Property legal documentation & leasing workflows | **Partial:** Listings (`BUY`/`RENT`) + enquiries done; owner onboarding, lease agreements, rent schedules & move inspections missing | `TN-P8-01..17`, **`TN-P8-22..24`** (Phase 8) |

### Next Priority (`21–30`)
| # | Requirement Area | Verified Code Status | Control Center Task(s) |
|---|---|---|---|
| 21 | Supplier contracts & credit management | **Missing** | **`TN-P3-44`** |
| 22 | Warranty, AMC & service-provider settlements | **Partial:** `V15` services catalogue live; warranty vault, AMC contracts & repair dispatch missing | `TN-P6-31,32`, **`TN-P8-27,28`** |
| 23 | Renovation & redevelopment lifecycle | **Partial:** Renovation listed in `V15` (`CAT-01`); scheduling, old-home resale & completion confirmation missing | **`TN-P8-26,27`** |
| 24 | Customer support, disputes & escalation | **Missing** | **`TN-P8-29,30`**, **`TN-P9-30`** |
| 25 | Multi-language & offline site functionality | **Partial DB (`user_profiles.preferred_locale`):** `te-IN`/`hi-IN` UI & offline PWA queue missing | **`TN-P4-38`** |
| 26 | Subscription & monetization engine | **Missing** | **`TN-P9-36`** |
| 27 | Supplier & contractor performance intelligence | **Missing** | **`TN-P2-22`**, **`TN-P3-36`**, **`TN-P4-27`** |
| 28 | Government approval integration architecture | **Missing (External)** | **`TN-P4-36`**, **`TN-P9-32`** |
| 29 | Advanced analytics & AI assistance | **Partial:** Org member counts & Project Control KPIs only; Founder/Builder/Supplier/Owner BI & AI helpers pending | **`TN-P2-22`**, **`TN-P4-27`**, **`TN-P8-24`**, **`TN-P9-29`** |
| 30 | Disaster recovery, security testing & production governance | **Partial:** CVE Next.js `15.3.3` patch (`SEC-05`), `SEC-06..09`, MFA (`TN-P9-35`), backups, S3/Redis/Playwright E2E pending | `TN-P9-01..35` |

---

## 3. Ordered Delivery Sequence (Strict Phase Gates)
1. **Increment Next (Phase 3 Completion):** `project_members` per-project RBAC (`TN-P1-21`), multi-line BOQ draft CRUD + Calculator Save-to-BOQ (`TN-P3-37`), Regional Pricing & Weighted RFQ Compare (`TN-P3-35,36`), `approval_workflows` & `outbox_events` (`TN-P3-38`), live `/` homepage showcase (`TN-P8-20`), `SEC-06..08`.
2. **Increment 3 (Phase 4 Core Construction & Engineering):** Land/Site/Soil + Drawing Revisions (`TN-P4-19..24`), Client WBS/Daily Diary/MB/RA Bills/Quality/Contracts (`TN-P4-25..36`).
3. **Increment 4 (Phase 5–7 3D, Customization & Finance):** Complete `COMPONENT_LIBRARY`, 2-version diff (`TN-P6-41`), Customise->3D sync (`TN-P7-20`), Insurance & Tranche Disbursements (`TN-P7-22..24`).
4. **Increment 5 (Phase 8–9 Scale, BI, External Adapters & Hyderabad Pilot):** Property Leasing, Logistics, CRM, Role BI Dashboards, MFA (`TN-P9-35`), Next.js security upgrade (`TN-P9-28`), Playwright E2E (`TN-P9-34`).
