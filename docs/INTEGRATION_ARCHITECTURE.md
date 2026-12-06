# Tejas Nirman — Connected Ecosystem & Integration Architecture

## 1. Core Strategic Spine
Tejas Nirman's differentiator is **connected transactional state** across all 10 lifecycle stages — ensuring zero siloed pages or manual re-entry:

```
DISCOVER ──▶ DESIGN ──▶ ESTIMATE ──▶ FINANCE ──▶ PROCURE ──▶ BUILD ──▶ INSPECT ──▶ HAND OVER ──▶ LIVE ──▶ MAINTAIN
```

Every stage reads/writes canonical identifiers anchored to `organization_id`, `project_id`, and `customer_user_id`:

| Stage | Primary User Action | Source Entity | Target Downstream Entity / Link | Current Code Status |
|---|---|---|---|---|
| **1. Discover** | Browse homes, styles, properties, materials, 24-category Vastu/luxury services, business directory | `home_designs`, `properties`, `services`, `business_profiles`, `customer_enquiries` | `projects` (via `POST /orgs/{orgId}/enquiries/{id}/accept-project` using `source_enquiry_id`) or `design_projects` | **Implemented** for `customer_enquiries -> projects`; **Broken** for `/materials -> RFQ`, `/business-network -> Connect`, `/` static showcase. |
| **2. Design** | Configure plot/floors in `/build-your-home` or 3D Studio (`/studio/[designId]`) + `/customise-home` | `design_projects`, `design_components`, `design_rooms`, `design_versions`, `project_service_selections` | `boqs` via `DesignBoqSyncService` (`design_boq_sync_logs`, `boqs.source_design_id`) & `ServiceCatalogService.syncSelectionsToBoq` | **Implemented** for Studio -> BOQ and Customise Home -> BOQ; **Broken** for `/build-your-home` options -> `DesignModel`, and `/customise-home` <-> Studio 3D components. |
| **3. Estimate** | Run regional engineering takeoff (`/app/boq-calculator`) & review Core vs Luxury cost summary | `boq_formula_versions`, `material_consumption_rules`, `masonry_unit_specs`, `price_lists`, `boqs`, `boq_items` | `boqs` (locked baseline) -> `rfqs`, and `/home-loans` project cost report | **Gap:** `/app/boq-calculator` computes outputs cleanly via API but cannot directly append lines to a `DRAFT` BOQ; `/app/procurement/boqs` only creates 1 section + 1 item at a time. |
| **4. Finance** | Estimate EMI/affordability, submit consent-backed construction/home loan or insurance enquiry, pay invoices | `customer_consents`, `loan_enquiries`, `finance_partners`, `payment_orders` | Linked to `project_id` / `property_id` / `invoice_id`; tranche disbursements fund project cashflow | **Gap:** `loan_enquiries` lacks foreign link to `project_id` / `boq_id` / `property_id`; `/app/payments` lacks Razorpay client checkout initiation; no insurance referral entity. |
| **5. Procure** | Invite suppliers to RFQ, compare landed cost + reliability + stock, submit PO approval, issue PO | `rfqs`, `rfq_invitations`, `quotations`, `approval_requests`, `purchase_orders` | `purchase_orders` -> `inventory_balances` reservation -> `deliveries` & `supplier_invoices` | **Implemented** end-to-end; **Gap:** `/app/procurement/rfqs` allows only 1 supplier invite in UI; unused `approval_workflows` thresholds; `QuotationService` comparison doesn't weight stock/delivery SLA yet. |
| **6. Build** | Execute WBS tasks, schedule milestones, allocate workforce & equipment, log daily diary, manage contracts | `projects`, **Planned:** `project_tasks`, `daily_site_logs`, `engineering_drawings`, `contracts` | Material consumption decrements site inventory; milestones trigger `loan_enquiries` stage disbursements & customer notifications | **Missing** (only `projects` header exists; `implementation_*` is internal SDLC only). |
| **7. Inspect** | Inspect incoming material deliveries + site structural/MEP stages + snag lists | `deliveries`, `delivery_items`, `inspections`, `supplier_invoices` | Passed delivery inspection + 3-way match reconciles `supplier_invoices` (`APPROVED_FOR_PAYMENT`) -> `payment_orders`; site snags block handover | **Partially implemented:** Delivery inspection & 3-way reconciliation work (with idempotency fix needed); site QA & snags missing. |
| **8. Hand Over** | Issue completion drawings, municipal approvals, warranty pack, handover certificate | **Planned:** `municipal_permits`, `handover_packs`, `warranties`, `properties` | Completed custom home optionally registers into `properties` Owner Portfolio | **Missing.** |
| **9. Live** | Manage residential/rental portfolio, leases, deposits, rent collection, gated community amenities | `properties`, **Planned:** `tenancy_leases`, `rent_schedules`, `rent_payments` | Active rental assets link to property owner analytics & maintenance | **Partially implemented** (`properties` public catalog only). |
| **10. Maintain** | Raise service/repair/AMC/renovation tickets against completed home or rental unit | `services` (`CAT-18`, `CAT-19`), **Planned:** `maintenance_requests`, `amc_contracts`, `support_tickets` | Generates service booking -> vendor PO/work order -> invoice/payment | **Partially implemented** (catalogue + enquiry only). |

---

## 2. Specific Architectural Repairs to Existing Integration Points

1. **Unify `/build-your-home` -> `design-engine` -> `/studio/[designId]`**
   - Problem: `apps/web/src/app/build-your-home/page.tsx` currently ignores selected `homeStyle`, `floorCount`, `roomFocus`, `exteriorFinish`, `landscapePkg`, and `?template=` URL param when calling `POST /orgs/{orgId}/designs`, and redirects unauthenticated users with `?redirect=` instead of `?next=`.
   - Design fix: Create a deterministic parametric builder function in `packages/design-engine` (`createConfiguredDesignModel(config)`) that generates ground/upper `DesignFloor`s, extruded room zones (`BEDROOM`, `KITCHEN`, `LIVING`, `BATHROOM`), matching materials (`exteriorFinish`), and optional exterior elements (`landscapePkg`), and standardize redirect param to `?next=`.

2. **Connect `/customise-home` (`services` V15) <-> `design-engine` (`3D Studio`)**
   - Add an optional `designComponentPreset` metadata mapping on `services` / `COMPONENT_LIBRARY` so selecting an **Elevator**, **Swimming Pool**, **Solar PV**, **EV Charger**, or **Compound Wall** in `/customise-home` offers `"Place in 3D Studio"` alongside `"Sync to BOQ"`.
   - Complete the 6 missing component presets in `packages/design-engine/src/catalog.ts` (`BEAM`, `STAIR`, `FURNITURE`, `POOL`, `COMPOUND_WALL`, `GATE`).

3. **Connect `boq-calculator` <-> `procurement` (`BOQ` + `RFQ`)**
   - Expose `"Append Computed Line(s) to Project BOQ"` on `/app/boq-calculator` (invoking a new `POST /orgs/{orgId}/boqs/{boqId}/items` endpoint on `ProcurementController`).
   - Support multi-supplier selection & partial BOQ line selection in `/app/procurement/rfqs` so a buyer can split cement, steel, and luxury fixtures across specialist vendors cleanly.

4. **Activate Existing Unused Database Infrastructure (`V2` & `V6`)**
   - **`approval_workflows` (`V6`):** Wire `PurchaseOrderService.submitForApproval` to read org-configured amount thresholds (`min_amount` / `max_amount`, `required_permission`) and support multi-step `ApprovalStepEntity` routing instead of a single hardcoded approval step.
   - **`outbox_events` (`V2`):** Implement a JPA `@Entity` + transactional outbox writer & `@Scheduled` publisher so domain state changes (PO Issued, Delivery Rejected, Milestone Achieved, Loan Enquiry Updated, Contract Expiring) emit durable in-app notifications, audit summaries, and future Email/SMS/WhatsApp webhooks without blocking HTTP requests.

5. **Fix Role-Aware Navigation Consistency (`AppShell.tsx` & `MarketplaceChrome.tsx`)**
   - Reconcile `PublicHeader` (`AppShell.tsx`) with `MarketplaceHeader` (`MarketplaceChrome.tsx`) so auth pages share consistent top links and zero clipping at `1440px` desktop width.
   - Allow `SUPPLIER`, `MANUFACTURER`, `MATERIAL_DEALER`, `DISTRIBUTOR`, and `LOGISTICS_PARTNER` org types to access relevant catalog/inventory/dispatch workspace routes cleanly via permission checks rather than strict `orgType === "SUPPLIER"` string checks.
