# 04. Screen & Workflow Inventory — Tejas Nirman

**Document Status:** FROZEN BASELINE `v1.0`  
**Verified App Router Routes:** `49` `page.tsx` routes across `apps/web/src/app/`

---

## 1. Public Marketplace & B2C Journeys (`19` Routes Live)
| Workspace / Role | Route (`apps/web/src/app/...`) | Backing API | Current Workflow & Gap Note |
|---|---|---|---|
| **Home & Discovery** | `/` (`HomePageClient`), `/explore-homes`, `/explore-homes/[slug]` | `/marketplace/home-styles`, `/marketplace/home-designs`, `/public/enquiries` | `/` uses static preview arrays (`HomePageClient`, `HotCakeDealsShowcase`) — Phase A replaces with live API feed; `/explore-homes` filters by style/location (add budget filter). |
| **Home Builder & Customisation** | `/build-your-home`, `/customise-home`, `/services`, `/services/category/[slug]`, `/services/[slug]`, `/construction-services` | `/orgs/{id}/designs`, `/services/**`, `/projects/{id}/service-selections/**`, `/marketplace/construction-services` | `/services/**` + `/customise-home` full V15 live; `/build-your-home` wizard selections need parametric wiring into `DesignModel` + `?next=` login redirect fix. |
| **Properties & Rentals** | `/properties`, `/properties/[slug]` | `/marketplace/properties/**` | Buy/Rent browsing & site visit enquiries work live; missing Owner Listing Wizard & Tenant Lease Portal. |
| **Materials & Business Network** | `/materials`, `/business-network`, `/contact` | `/marketplace/materials`, `/catalog/categories`, `/marketplace/businesses`, `/business-network/**`, `/public/enquiries` | Live search + 3-step business registration (hardened by `SEC-01`); missing `?product`/`?targetOrganizationId` handoff into RFQs/`/contact`. |
| **Finance & Auth** | `/home-loans`, `/login`, `/register`, `/forgot-password`, `/accept-invitation` | `/marketplace/{emi-calculate,finance-partners,loan-enquiries*}`, `/auth/**`, `/invitations/accept` | Consent-backed loan calculator & tracker live (`open redirect` `//` fixed in `login/page.tsx`); missing affordability scenario UI & insurance referrals. |

---

## 2. 3D Home Studio Workspace (`2` Routes Live)
- `/studio`, `/studio/[designId]` (`StudioWorkspace`, `StudioViewport3D`, `FloorPlan2DView`, `LayerTreePanel`, `InspectorPanel`, `BottomStudioPanel`): Live R3F 3D + SVG 2D editor, `31` layers, undo/redo, autosave, version history, Design-to-BOQ sync, and RFQ push.
- **Target Upgrades:** Extruded rooms & wall openings in R3F, remaining `6` `COMPONENT_LIBRARY` presets (`BEAM`, `STAIR`, `FURNITURE`, `POOL`, `COMPOUND_WALL`, `GATE`), 2D drag-and-drop, 2-version geometry/cost diff UI, walkthrough mode.

---

## 3. Authenticated Buyer / Enterprise / Control Workspace (`20` Routes Live)
- `/app` (smart router), `/app/dashboard` (KPI summary + audit feed), `/app/customer` (Homeowner project/payment/enquiry portal without org lock-in).
- `/app/boq-calculator` (Live formula API calculators for Masonry, Concrete, Steel BBS, Finishing, Excavation; needs dynamic excavation inputs, multi-row BBS & Save-to-BOQ).
- `/app/projects` (Create/list projects; needs edit/archive & site execution workspace tabs).
- `/app/procurement/{boqs,rfqs,approvals,purchase-orders,invoices}` (Core B2B workflow; needs multi-line BOQ editor, multi-supplier RFQ picking, weighted comparison scoring, editable inspection notes).
- `/app/payments` (`UNCONFIGURED` / `HMAC_SANDBOX` order ledger; needs live gateway checkout when Razorpay SDK is wired).
- `/app/enquiries` (Org enquiry inbox + convert-to-project; unassigned pool isolated to intake desk/admin via `SEC-02`).
- `/app/project-control` (`11`-tab Founder/Admin SDLC Control Center backed by `309`-task `ProjectControlCatalog`).
- `/app/{teams,members,roles,settings,onboarding,activity,profile}` (Identity, RBAC matrix, org/session controls; expose all 13 `OrgTypes` in onboarding/settings).

---

## 4. Supplier, Finance Partner & Platform Admin Portals (`8` Routes Live)
- `/supplier/{onboarding,catalog,rfqs,orders}` (KYC, warehouses, inventory, quotes, POs, invoices; needs editable price lists, `leadTimeDays` visible, per-PO invoice state fix, returns/credit notes).
- `/portal/finance` (Finance Partner lead claim & status workbench).
- `/admin/{suppliers,businesses,services}` (Manual KYC & service catalog consoles; `/admin/services` needs edit/BOM/supplier/review moderation CRUD).

---

## 5. Net-New Target Workspaces Required (`Phases 3–9`)
1. **Land & Engineering Console (`/app/projects/[id]/engineering`):** Plot/soil survey, drawing revisions, authority permits, BIS NBC & GHMC rules check.
2. **Construction Execution, MB & Workforce (`/app/projects/[id]/{execution,workforce,quality}`):** WBS/Gantt, daily diary, Measurement Book & RA bills, labour attendance, safety incidents, snag lists, handover pack.
3. **Logistics & Supply Chain (`/supplier/shipments`, `/app/deliveries`):** Dispatch queue, shipment tracking, POD, damaged-goods return & credit note ledger.
4. **Property Owner & Tenant Portals (`/app/properties`, `/tenant/portal`):** Portfolio yield, lease execution, deposit/rent ledger, move inspections, maintenance tickets.
5. **Legal Contracts, Unified CRM & Role BI Dashboards (`/app/contracts`, `/app/messages`, `/analytics/{founder,builder,supplier,owner}`):** Contract expiry alerts, messaging/tickets, persisted Recharts BI dashboards, `TOTP MFA` settings, and Telangana/Hindi language switcher.
