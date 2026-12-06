# Tejas Nirman — Complete Feature Gap Analysis (Post-V15 Codebase Audit)

**Audit Scope:** Full read-only inspection of `apps/web` (`49` App Router `page.tsx` routes), `packages/{contracts,design-engine,ui}`, `apps/api` (`24` Java packages, `27` controllers, `101` JPA entities), PostgreSQL Flyway migrations (`V1`–`V15`, `105` tables), security/tenancy controls, Project Control Center, and existing tests (`14` backend test files / `22` cases, `13` frontend/package Vitest files / `37` cases).

**Classification Key:**
- **Already implemented:** End-to-end DB schema, backend API, security, and UI exist using persisted records.
- **Partially implemented:** Real foundation exists in DB/API/UI, but key domain workflows, fields, validations, or UI controls are incomplete or rely on partial demo/static data.
- **Missing:** No DB schema, backend API, or UI exists yet in the repository.
- **Requires external integration:** Internal state/workflow exists or is planned, but live settlement, messaging, verification, or storage requires an external third-party/government/regulated provider.
- **Future phase:** Intentionally deferred beyond the Hyderabad commercial & residential construction MVP.

---

## 1. Executive Summary by Ecosystem Pillar

| Pillar | Status | Implemented Reality | Primary Gaps |
|---|---|---|---|
| **1. Public Marketplace & B2C Discovery** | Partially implemented | `/explore-homes`, `/properties`, `/services` (24 categories / 528 offerings), `/materials`, `/business-network`, `/home-loans` call live `/api/v1/marketplace/*` & `/api/v1/services/*` | Homepage `/` (`HomePageClient.tsx`) & `HotCakeDealsShowcase.tsx` still use hardcoded static showcase arrays; no favorites/shortlist persistence; `?budget` filter & cross-page handoffs drop context; 20 of 28 home/building types seeded (Commercial/Office/Retail/Warehouse/Studio/Industrial incomplete). |
| **2. Land, Site Dev, Engineering & Approvals** | Missing | Basic `files` upload (`/api/v1/documents`), city lookup, and plot dimensions on `design_projects` | Missing land discovery, plot registration, boundary/survey records, borewell, water/power/road/drainage availability, flood assessment, setbacks, zoning/FSI checks, site feasibility report, CAD/MEP/fire drawing revisions (`Draft -> Archived`), and municipal permits. |
| **3. Construction Project Execution** | Partially implemented | `projects` table (`V6`, `V13`) + internal `ProjectControlController` (`V10`, 11-tab checklist/Kanban/milestones/blockers) | `implementation_*` tables track *platform software delivery*, not *customer construction site execution*. Missing WBS, Gantt timeline, daily site diary, site photos, contractor/subcontractor assignments, material consumption, delay logs, change requests, customer progress reports, and handover. |
| **4. Advanced BOQ, 37-Stage Costing & Material Marketplace** | Partially implemented | `calculation` package (`V14`), `boqs`/`boq_sections`/`boq_items`, `rfqs`/`quotations`/`purchase_orders`/`deliveries`/`inspections`/`supplier_invoices` (`V6`) + 12 material categories (`V5`/`V11`) | `V5`/`V11` seed only 12 material categories (`missing` explicit Fasteners: nuts/bolts/screws/anchors/washers/clamps, Hinges/Handles/Brackets/Channels, Tools/Machinery, Safety Equipment, Solar/HVAC hardware); `V14` covers masonry/concrete/steel/finishing/excavation but misses full **37-stage lifecycle** (soil treatment, PCC, DPC, lintels/chajjas, staircase, sewage, carpentry, external utilities, contingency/contractor fee); `/boq-calculator` hardcodes excavation dims & doesn't save to BOQ; no editable BOQ UI after draft; duplicate invoice reconciliation bug. |
| **5. Supply Chain, Inventory & Logistics** | Partially implemented | `warehouses` & `inventory_balances` (`available_qty`, `reserved_qty`) + `deliveries`/`delivery_items`/`inspections` | Inventory reorder thresholds, dispatch planning, vehicle/transporter assignment, shipment status state machine (`Pending -> Accepted`), proof-of-delivery upload, return/refund/credit-note workflows, excess returns, and delivery disputes are missing. |
| **6. Home Customization, Safety & Lifestyle Services** | Already implemented (Backend/Catalog) / Partially implemented (3D & Safety) | `V15` 24-category, 528-service catalogue with Vastu & Vedic Archeology, BOM templates, supplier landed cost, `/services/**`, `/customise-home` (`Core` vs `Luxury` split + BOQ sync) | Missing dedicated Safety & Accessibility configuration tags (ramps, handrails, anti-skid, child-safe fittings, lightning protection, home networking) & standalone media/gaming/yoga/library/bar room presets; `/admin/services` lacks edit/delete/BOM/supplier/review-moderation UI; `/customise-home` selections don't spawn 3D Studio components. |
| **7. Property, Rental, Short-Stay & Specialist Discovery** | Partially implemented | B2C property listings (`BUY`/`RENT` on `properties`), `property_enquiries`, detail pages, verification badge (`DEMO|PENDING_VERIFICATION|VERIFIED`) | No Owner/Agent Portfolio dashboards, property registration UI, site visit scheduler, lease agreements, deposits, rent schedules/collection, tenant portal, move-in/move-out inspections, short-stay/holiday rentals, old-home renovation & resale workflows, or senior-living/old-age-home discovery. |
| **8. Banking, Finance, Insurance & Payments** | Partially implemented / Requires external integration | Consent-backed `loan_enquiries`, EMI calculator, Finance Partner Workbench (`/portal/finance`), server `payment_orders` + HMAC webhook verification (`UNCONFIGURED` / `HMAC_SANDBOX`) | No home/construction insurance referrals, no construction-stage tranche disbursement tracking, no affordability calculator UI (`LOAN_CALCULATOR_SCENARIOS` table exists without full scenario comparison UI), `loan_enquiries` stores duplicated plaintext PII; Razorpay SDK, KYC/bureau/bank APIs unintegrated. |
| **9. Legal, Contracts & Document Vault** | Partially implemented | Polymorphic binary store (`files` table + `/api/v1/documents`) | No structured contracts register (builder/contractor/supplier/lease agreements), version lineage, expiry/renewal alerts, download ACLs by contract party, legal checklist per stage, or e-signature adapter. |
| **10. CRM, Communication & Support** | Partially implemented | Public/customer/org enquiries (`customer_enquiries`, `property_enquiries`, `service_enquiries`, `loan_enquiries`) + in-app `notifications` | Enquiries are siloed across 4 separate tables + global unassigned enquiry leak (`EnquiryService`); no in-app messaging threads, support tickets, appointment/visit calendar, unified customer timeline, or Email/SMS/WhatsApp adapters. |
| **11. Quality, Warranty & After-Sales** | Partially implemented | Delivery material `inspections` (`status`, `notes`) + QA tab in internal Project Control Center | No site quality checklists, inspection photo linkage, NCRs (non-conformance reports), defect/snag lists, handover certificates, warranty registration/expiry alerts, or AMC/repair ticketing. |
| **12. Renovation & Maintenance Marketplace** | Partially implemented | Services exist inside `V15` (`CAT-01` Renovation, `CAT-18` Maintenance, `CAT-19` Deep Cleaning) + public enquiry | Missing technician/provider scheduling slots, recurring AMC subscription/billing tracking, work-order dispatch, before/after job completion confirmation, and dedicated customer repeat-service UI. |
| **13. Workforce & Safety Management** | Missing | Basic `organization_teams` & `team_memberships` for office/org staff | No contractor worker profiles, skill trade registries, daily labour attendance, wage/rate ledgers, equipment allocation, PPE logs, safety checklists/training, incident reporting, or emergency contacts. |
| **14. Analytics & BI Dashboards** | Partially implemented | `/app/dashboard` shows member/invite/team/branch counts + audit logs; `/app/project-control` computes sprint/task KPIs; `/portal/finance` computes lead counts | Missing dedicated persisted BI dashboards for Founder Revenue/Growth/Risks, Builder Budget-vs-Actual Variance & Supplier SLA, Supplier Sales/Fill-Rate/Revenue, and Property Owner Occupancy/Rental Yield. |
| **15. Advanced 3D Home Builder** | Partially implemented | Interactive R3F 3D viewport + 2D SVG plan + 31 layers + undo/redo + `design_versions` + `design_boq_sync` (`apps/web/.../studio`) | Renders box primitives only (`<boxGeometry>`); `rooms` not extruded in 3D; `BEAM`, `STAIR`, `FURNITURE`, `POOL`, `COMPOUND_WALL`, `GATE` lack presets in `COMPONENT_LIBRARY`; `/build-your-home` configurator params don't shape created `DesignModel`; no walkthrough mode or DXF/CAD export. |
| **16. Community & Lifestyle Services** | Future phase | None | Planned gated-community resident directory, announcements, clubhouse/amenity booking, visitor/security desk, common-area maintenance, and vendor pass management. |
| **17. Trust, Compliance & Platform Governance** | Partially implemented | Manual KYC queues (`/admin/suppliers`, `/admin/businesses`), `audit_events`, AES-256-GCM cipher (`SensitiveDataCipher`), `customer_consents` | Missing review moderation UI, fraud reporting, formal dispute/refund resolution workflows, DPDP privacy/data-export/erasure endpoints, automated RERA/GSTN/PAN/bank API checks (manual format check only), and 4 HIGH tenant/integrity vulnerabilities (see `SECURITY_AND_COMPLIANCE_GAPS.md`). |
| **18. Project Control Center (Founder/Admin)** | Already implemented (for Software SDLC) / Missing Expansion Tasks | `V10` (`17` tables, `230` seeded tasks across Phases `0`–`9`), 11-tab UI, dependency & evidence completion gates | Needs Phases A–F expansion tasks (`P10+`) added so the Founder/Admin Control Center remains the single source of truth for all new ecosystem modules. |

---

## 2. Granular Matrix: Existing vs. Missing Functionality

### Section 4 — Construction Engineering & Approvals
| Capability | Status | Existing Implementation | Gap / Enhancement Needed |
|---|---|---|---|
| Plot & site dimensions | Partially implemented | `projects.site_address`, `design_projects.plot_width_mm/depth_mm` | Add plot survey coords, facing (`N/E/S/W/NE...`), setback rules, FAR/FSI, road width on a canonical `project_sites` entity. |
| Site survey & soil testing records | Missing | None | Add `engineering_surveys` (SBC bearing capacity, water table, soil classification, lab PDF via `files`). |
| Multi-discipline drawings & versions | Partially implemented | Generic `/api/v1/documents` (`files` table) | Add typed drawing register (`ARCH_PLAN`, `STRUCTURAL`, `ELECTRICAL`, `PLUMBING`, `HVAC`, `ELEVATION`, `SECTION`), revision numbers (`R0, R1...`), sheet numbers, superseded markers. |
| Engineer/architect assignment & approval workflow | Missing | No workflow engine for `Draft -> Submitted -> Under Review -> Correction Required -> Approved -> Archived` | Add `engineering_documents` + `engineering_document_revisions` + `municipal_permits` with explicit disclaimer separating platform review from legal statutory approval. |

### Section 5 — Construction Project Management
| Capability | Status | Existing Implementation | Gap / Enhancement Needed |
|---|---|---|---|
| Project master record | Already implemented | `projects` (`code`, `name`, `city_id`, `total_budget`, `actual_spend`, `customer_user_id`, `source_enquiry_id`) | Add UI edit/archive actions (`/app/projects` is create/list only), planned start/end dates, project manager assignment. |
| Client WBS, schedules & Gantt | Missing | Internal SDLC `implementation_*` only | Add customer-project WBS (`project_wbs_nodes`, `project_tasks`, dependencies, start/end dates, Gantt timeline component, Kanban reuse). Do NOT duplicate `implementation_tasks` patterns without clear domain separation (`project_*` vs `implementation_*`). |
| Daily site diary & photo logs | Missing | None | Add `daily_site_logs` (weather, work done, hindrances, manpower summary, linked `files` site photos, visible progress summary for homeowners). |
| Material consumption, delays, change requests, handover | Missing | None | Add `material_issue_logs`, `project_change_requests` (budget/schedule delta + customer approval), customer progress reports, and formal handover pack. |

### Section 6 — Advanced BOQ, Cost Estimation & Procurement
| Capability | Status | Existing Implementation | Gap / Enhancement Needed |
|---|---|---|---|
| Structural & material calculators (Cement, Steel BBS, Sand, Aggregate, Brick/Block, Plaster, Paint, Flooring, Excavation) | Already implemented (API) / Partially implemented (UI) | `ConstructionCalculationEngine` + `/api/v1/calculations/*` + `V14` formula tables | Add doors/windows, MEP lump/itemized rules, waterproofing, equipment, contractor margin, contingency; fix `/app/boq-calculator` hardcoded excavation & single-row steel BBS; add "Push to Project BOQ". |
| BOQ lifecycle (`DRAFT -> LOCKED`) & 3D sync | Already implemented | `ProcurementService`, `DesignBoqSyncService`, `boqs`/`boq_sections`/`boq_items` | Fix intra-tenant `updateBoqItem` IDOR; add UI for multi-line BOQ builder & editing `DRAFT` BOQs directly at `/app/procurement/boqs`. |
| Regional pricing (State -> City -> Locality -> Brand/Grade/Unit) | Partially implemented | `price_lists` (`city_id`), `product_variants` | Add `state_code`, `locality` / `pincode_zone`, `brand`, `grade`, transport tariff slab, and effective date rules so calculators query live regional supplier rates. |
| Multi-supplier comparison & weighted scoring | Partially implemented | `QuotationService.compareRfqQuotations` compares unit price, lead time, landed cost (`unit_price * qty + tax + shipping`) | Add explicit supplier rating/SLA reliability score, live warehouse stock check, multi-supplier selection checklist on `/app/procurement/rfqs`, and versioned estimate-vs-quoted-vs-approved-vs-actual variance ledger. |
| Purchase Orders, Approvals, 3-Way Match Invoices | Already implemented (Backend) / Partially implemented (UI) | `PurchaseOrderService`, `FulfilmentService` | Fix `reconcileInvoice` idempotency guard (`APPROVED_FOR_PAYMENT` double-spend bug); wire unused `approval_workflows` thresholds; fix `/supplier/orders` shared invoice form state bug. |

### Section 7 — Supply Chain & Logistics
| Capability | Status | Existing Implementation | Gap / Enhancement Needed |
|---|---|---|---|
| Warehouses & stock (`available_qty`, `reserved_qty`) | Already implemented | `InventoryService`, `/supplier/catalog` warehouse & stock forms | Expose `reorder_threshold`, auto-reservation on PO acceptance (`ISSUE`), and stock release on cancellation/return. |
| Dispatch, Shipment Tracking & Proof of Delivery | Partially implemented | `deliveries`, `delivery_items`, `inspections` (records receipt at buyer site) | Extend with `shipments` state machine (`Pending -> Confirmed -> Packed -> Dispatched -> In Transit -> Delivered -> Inspected -> Accepted`), vehicle/driver/transporter details, POD photo upload, damaged goods & credit-note/return requests, and delivery dispute workflow. |

### Section 8 & 17 — Home Customization & 3D Home Builder
| Capability | Status | Existing Implementation | Gap / Enhancement Needed |
|---|---|---|---|
| 24-category construction, luxury & Vastu services | Already implemented | `V15`, `ServiceCatalogService`, `/services/**`, `/customise-home` | Complete `/admin/services` edit/BOM/supplier/review moderation UI. |
| Parametric 3D Builder (`studio/[designId]`) | Partially implemented | `design_projects`, `design-engine`, R3F 3D + SVG 2D + `design_versions` + `design_boq_sync` | Add presets for `BEAM`, `STAIR`, `FURNITURE`, `POOL`, `COMPOUND_WALL`, `GATE`; upgrade R3F meshes (openings, roofs, stairs, extruded rooms); wire `/build-your-home` wizard choices into starter `DesignModel`; link `/customise-home` selections to 3D studio components; add walkthrough camera & export summaries. |

### Section 9 — Property & Rental Management
| Capability | Status | Existing Implementation | Gap / Enhancement Needed |
|---|---|---|---|
| Public Buy/Rent listings & enquiries | Already implemented | `properties`, `property_enquiries`, `/properties/**` | Add owner registration UI & verification document flow (reuse `files` + `PLATFORM_ADMIN` review queue). |
| Leasing, Deposits, Rent Schedule & Inspections | Missing | None | Add `tenancy_leases`, `rent_schedules`, `rent_payments`, `property_maintenance_requests`, `move_inspections`, and `/app/properties` Owner Portfolio Dashboard. |

### Section 10 — Banking, Finance & Insurance Ecosystem
| Capability | Status | Existing Implementation | Gap / Enhancement Needed |
|---|---|---|---|
| Loan products, EMI calculator, Consent leads, Partner Workbench | Already implemented (Referral Workflow) | `FinanceService`, `/home-loans`, `/portal/finance` | Add construction-stage disbursement milestones (`disbursement_tranches`), loan doc request/upload checklist workflow, affordability calculator tab, and insurance referral categories (`HOME_INSURANCE`, `CONSTRUCTION_ALL_RISK`). |
| Live Bank KYC / Underwriting / Bureau / Razorpay Settlement | Requires external integration | Explicit `UNCONFIGURED` / `HMAC_SANDBOX` / local referral disclaimer | Keep underwriting strictly with regulated lenders; never fabricate bank approvals or live gateway settlement; fix duplicated plaintext PII in `loan_enquiries`. |

### Sections 11, 12, 13, 14, 15, 16, 18, 19 — Missing / Cross-Cutting Modules
- **Legal & Contracts (Sec 11):** Missing contract entities/checklists/expiry reminders; E-Sign (`Requires external integration`). Reuse `files` table for binary blobs.
- **CRM & Support (Sec 12):** Enquiries split across 4 tables; unify behind `crm_threads`/`crm_messages`/`support_tickets`/`appointments` without leaking cross-org enquiries (`EnquiryService` fix required). Email/SMS/WhatsApp (`Requires external integration`).
- **Quality, Warranty & Handover (Sec 13):** Material `inspections` exist; missing site checklists, snag/defect tracker, warranty vault, and handover certificate.
- **Renovation & Maintenance (Sec 14):** Catalogued in `V15` (`CAT-01`, `CAT-18`, `CAT-19`), missing slot booking, AMC plans, and dispatch flow.
- **Workforce & Safety (Sec 15):** Missing worker registry, daily attendance, wage sheets, PPE, safety incidents.
- **BI Dashboards (Sec 16):** Only org member summary exists (`/app/dashboard`); build role-specific persisted SQL aggregations for Founder, Builder, Supplier, and Property Owner.
- **Community & Lifestyle (Sec 18):** Mark strictly **Future phase** (feature-flagged module `community` for gated communities after Hyderabad pilot).
- **Governance & Compliance (Sec 19):** Supplier & Business KYC queues exist; missing review moderation UI, fraud/dispute/refund entities, DPDP consent withdrawal/data export APIs, automated GSTN/RERA lookup (`Requires external integration`).

---

## 3. Existing Mock Data, Hardcoded Fallbacks & Stubbed Workflows

| Location | Mock / Hardcoded / Stub Behavior | Risk / Classification | Remediation |
|---|---|---|---|
| `apps/web/src/components/public/HomePageClient.tsx` & `HotCakeDealsShowcase.tsx` | Hardcoded arrays (`FEATURED_STYLES` 6, `FEATURED_PROPERTIES` 3, `FEATURED_PROFESSIONALS` 3, `MATERIAL_CATEGORIES` 6, `HOT_CAKE_DEALS` 3) & static cost estimator formula | **Demo presentation** — disconnects homepage from live `/marketplace/*` DB catalog | Fetch featured items from `/marketplace/*` APIs with explicit `DEMO` badges when seeded. |
| `apps/web/src/app/build-your-home/page.tsx` | Formula `dimsMm.sqft * floorCount * 0.65 * 2450` and ignored configurator fields when creating `DesignModel` | **Incomplete logic** | Route through `/api/v1/calculations/*` or parametric room generator and pass style/floors/rooms into starter `DesignModel`. |
| `apps/web/src/app/app/boq-calculator/page.tsx` | Hardcoded `excavation` pit values (`1.5x1.5x1.8m`, 12 pits) & single bar mark `BM-01` | **Partial UI** | Bind form inputs for excavation dimensions and repeatable steel BBS bar schedule array. |
| `apps/web/src/app/app/procurement/purchase-orders/page.tsx` | Hardcoded inspection `notes` and `rejectionReason` strings on submit | **Partial UI** | Add modal/inline inputs before invoking `/deliveries/{id}/inspect`. |
| `apps/web/src/app/supplier/rfqs/page.tsx` & `supplier/catalog/page.tsx` | Default price `400`, hardcoded `18%` GST, `<Input type="hidden">` on `leadTimeDays` | **Partial UI** | Expose editable GST, variant select, remarks, and lead-time inputs. |
| `apps/api/.../marketplace/MarketplaceDemoSeedService.java` | `@Profile({"dev","test","seed"})` seeds 20 designs, 15 properties, 30 businesses, 30 `DM-*` products, 1 `DEMO` finance partner, `LNQ-DEMO01`, 3 Kokapet/Narsingi/Kompally demo projects | **Valid demo seeding** | Ensure production profile disables `seed` and keeps `is_demo` / `DEMO` badges visible everywhere. |
| `apps/api/.../payment/PaymentService.java` | `UNCONFIGURED` mode returns `GATEWAY_UNAVAILABLE`; `RAZORPAY` mode has no Razorpay HTTP client and falls back to local `gw_*` + `X-TN-Webhook-Signature` | **Requires external integration** | Keep `UNCONFIGURED` safe default; implement real Razorpay Orders API + signature SDK before enabling `RAZORPAY` mode. |
| `apps/api/.../identity/LoggingPasswordResetNotifier.java` & `application-dev.yml` | Only logs reset link via SLF4J (`expose-dev-tokens: true` in dev returns tokens in API payload) | **Requires external integration** | Wire SMTP/SES adapter for `prod`; ensure `expose-dev-tokens` stays `false` outside dev/test. |
| `apps/api/.../document/DocumentService.java` | Local filesystem temp-dir storage (`${java.io.tmpdir}/tejas-nirman-files`) | **Requires external integration** | Abstract `StorageProvider` interface for S3/GCS presigned object storage in production. |
| `apps/api/.../shared/AuthRateLimitFilter.java` | In-memory `ConcurrentHashMap` (max `5000` keys) | **Single-node only** | Replace with Redis rate-limiter bucket when scaling horizontally. |


---

## 4. Duplicate Modules & Overlap Risks Identified

| Potential Overlap Area | Existing Duplication / Fragmentation Observed | Architectural Consolidation Rule |
|---|---|---|
| **Services (`/construction-services` vs `/services`)** | `V11` (`construction_service_offerings`, 11 demo cards) and `/construction-services` coexist alongside `V15` (`services`, 24 categories / 528 offerings). `PublicHeader` (`AppShell.tsx`) still points to `/construction-services` while `MarketplaceHeader` points to `/services`. | Keep `/services` (`V15`) as the canonical catalog and make `/construction-services` a curated landing bridge/view backed cleanly by `V15` rather than adding separate renovation/maintenance catalog tables. |
| **Customer / Project / Property / Service / Loan Enquiries** | 5 separate enquiry pipelines (`customer_enquiries`, `property_enquiries`, `service_enquiries`, `loan_enquiries`, `/public/enquiries` vs `/my/enquiries`) exist across 4 controllers with inconsistent auth/visibility logic. | Retain domain-specific intake columns (`loan_enquiries` consent + encrypted financial payload; `service_enquiries` service link), **do not add another enquiry table**, and index them into one unified CRM timeline view (`crm_threads` + interaction aggregator). |
| **3D Home Costs (`/build-your-home` vs `studio` vs `/app/boq-calculator`)** | `/build-your-home` uses a flat client sqft formula (`* 0.65 * 2450`), `design-engine` runs `computeIndicativeBoq`, and `/app/boq-calculator` runs server `ConstructionCalculationEngine` (`V14`). | Consolidate all engineering costing rules inside `ConstructionCalculationEngine` (`V14`) and route `/build-your-home`, `3D Studio`, and `/customise-home` into the same `boqs` / `boq_items` persistence pipeline with explicit `"Indicative Estimate"` banners. |
| **Internal Project Control (`implementation_*`) vs Customer Construction (`projects`)** | `V10` (`17` tables) tracks *Tejas Nirman software platform delivery* (`TN-REBUILD-V1`). | Never mix customer villa/apartment build tasks into `implementation_*`. Keep `implementation_*` strictly as the Founder/Admin SDLC Control Center (`Phases 0–9`), and introduce `project_*` WBS/site execution tables scoped by `project_id`. |
| **Unused Core Workflow Tables (`outbox_events`, `idempotency_keys`, `approval_workflows`)** | Seeded in `V2`/`V6` but bypassed by `NotificationService`, `PaymentService`, and `PurchaseOrderService`. | Wire existing `outbox_events` and `approval_workflows` instead of introducing parallel queue or approval-rule tables. |

---

## 5. Master Spec Phase 0–9 & 14-Stage Journey Alignment

**Full 14-Stage Target Journey (`Section 31`):**
`DISCOVER` -> `BUY LAND` *(Missing)* -> `DESIGN` *(Implemented/Enhance)* -> `CUSTOMIZE` *(Implemented)* -> `ESTIMATE` *(Implemented/Enhance)* -> `FINANCE` *(Referral Implemented / Tranches Missing)* -> `PROCURE` *(Implemented/Enhance)* -> `BUILD` *(Missing)* -> `TRACK` *(Missing)* -> `INSPECT` *(Delivery Only / Site Missing)* -> `HAND OVER` *(Missing)* -> `OWN` *(Partial)* -> `RENT` *(Listings Only / Leases Missing)* -> `MAINTAIN` *(Services Catalog Only / AMC Missing)*

**Master Spec Phases 0–9 (`Section 29`) Cross-Map:**
- **Phases 0–3** (Audit/Foundation, Identity/B2C Brand, Manual Supplier Onboarding & 26-category Marketplace, 37-stage BOQ/Regional Pricing/RFQ/PO/Logistics) -> Already reflected in `ProjectControlCatalog` Phases `0`–`3` + new expansion tasks `TN-P2-19..22` and `TN-P3-34..42` (incl. **Fasteners/Nuts/Bolts/Hinges/Tools** catalog expansion & **37-stage BOQ rules**).
- **Phase 4** (Construction Project Management, Land/Engineering Drawings, Workforce/Safety, Logistics) -> `ProjectControlCatalog` Phase `4` expanded with `TN-P4-19..34`.
- **Phases 5–6** (Parametric 3D Builder, Safety/Accessibility & Customization, 28 Home/Commercial Building Types, Design-to-BOQ Sync) -> `ProjectControlCatalog` Phases `5`–`7` (`TN-P6-31..40`, `TN-P7-20..24`).
- **Phases 7–8** (Banking/Insurance/Tranches, Property Marketplace, Leasing, Short-Stay, Senior Living, Old-Home Renovation, AMC & Gated Community) -> `ProjectControlCatalog` Phase `8` (`TN-P8-20..34`).
- **Phase 9** (Analytics BI Dashboards, Security `SEC-01..SEC-12`, DPDP/RERA/GST Compliance & Hyderabad Pilot) -> `ProjectControlCatalog` Phase `9` (`TN-P9-24..34`).


---

## 6. Reconciliation with Day-One Master Architecture Audit (Dec 4–6 Consolidation)

Cross-checking the historical **Day-One Master Architecture** specification against verified repository code resolves both under-counted existing work and net-new architectural gaps not previously tracked:

### A. Where Codebase Is Further Ahead Than the Historical Summary Assumed
- **Backend Foundation (`V1`–`V15`):** Already runs `105` PostgreSQL tables, `101` JPA entities, `27` Spring Boot controllers, cookie JWT + DB session revocation, AES-256-GCM cipher (`V12`), server-side payment order idempotency & HMAC webhooks (`V13`), engineering BOQ calculation formulas (`V14`), and the 24-category / 528-service Vastu catalogue (`V15`).
- **3D Studio & Procurement Spine:** Interactive R3F 3D + 2D SVG studio, 31 layers, design version snapshots, Design-to-BOQ sync, RFQ -> Quotation -> PO -> Approval -> Delivery -> 3-way Invoice Reconciliation, and Project Control Center (`V10`) are already implemented and integration-tested.

### B. Net-New Architectural Gaps Identified by the Day-One Comparison (Added to Backlog)
| Area | Missing Architectural Specification | Existing Partial Hook in DB | Target Phase |
|---|---|---|---|
| **Project-Scoped RBAC (`4.A`)** | Separate `project_members` permissions from org-wide `organization_memberships` so external architects/consultants work per-project across orgs; add `CIN` + `Department` tier (`Company -> Branch -> Dept -> Team -> Project`). | `organization_memberships`, `organization_teams` (`V1`) | Phase 1 (`TN-P1-21`) |
| **7-State BOQ Quantity Ledger (`4.D`)** | Track `Estimated`, `Approved`, `Ordered`, `Delivered`, `Consumed`, `Wasted`, and `Remaining` separately + material escalation & approved substitutions. | `boq_items.estimated_qty`, `purchase_order_items.ordered_qty/received_qty/rejected_qty` (`V6`) | Phase 3 (`TN-P3-43`) |
| **Supplier Rate Contracts & GST Rules (`4.E`/`5.A`)** | Formal supplier rate agreements, credit terms, delivery zone bounds, and conditional GST e-invoice / e-way bill applicability rules (not forced universally). | `price_lists`, `categories.default_hsn_code` (`V5`) | Phase 3 (`TN-P3-44`) |
| **Measurement Book & RA Bills (`4.I`)** | Construction **Measurement Book (MB)** entries and contractor **Running Account (RA) Bills** distinct from material POs. | `purchase_orders` handles materials only (`V6`) | Phase 4 (`TN-P4-35`) |
| **BIS NBC & Pluggable Authority Rules (`4.C`)** | Jurisdiction-configurable building code/approval engine (Hyderabad GHMC/HMDA setbacks, FSI, NOCs, commencement, plinth, occupancy certificates). | None | Phase 4 (`TN-P4-36`) |
| **Double-Entry Financial Accounting (`5.B`)** | Chart of accounts, double-entry journal ledger, AP/AR, advances, project P&L profitability, and bank statement reconciliation. | `payment_orders` / `payment_transactions` only (`V13`) | Phase 4 (`TN-P4-37`) |
| **Field Ops & Telugu/Hindi i18n (`5.D`)** | Offline-first site engineer PWA sync, consented GPS attendance, QR/barcode material scan, and `te-IN` / `hi-IN` localization UI. | `user_profiles.preferred_locale` column exists (`V1`) | Phase 4 (`TN-P4-38`) |
| **3D Version Delta & BIM/IFC (`4.G`)** | Side-by-side comparison of two `design_versions` highlighting exact geometry, BOQ quantity & INR delta + IFC/BIM export/import. | `design_versions` JSON snapshots (`V7`) | Phase 6/7 (`TN-P6-41`) |
| **Banking Valuation, Legal Title & LTC/LTV (`4.F`)** | Technical valuation, legal title check tracking, sanction letter log, LTC/LTV ratios, and permitted lender referral commission reconciliation. | `loan_enquiries`, `finance_partner_assignments` (`V11`) | Phase 7/8 (`TN-P8-33`) |
| **Privileged TOTP MFA & Expiring URLs (`5.C`)** | Wire TOTP enrollment/challenge against `users.mfa_enabled` + expiring signed document links (`S3` / token download). | `users.mfa_enabled`, `mfa_secret_encrypted` exist unused (`V1`) | Phase 9 (`TN-P9-35`) |
| **SaaS Subscriptions & Usage Metering (`7`)** | Tenant subscription plans, billing cycles, feature entitlements, and usage records for B2B monetization. | None | Phase 9 (`TN-P9-36`) |
