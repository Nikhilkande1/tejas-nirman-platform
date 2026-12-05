# Implementation Status — Tejas Nirman

**Branch:** `rebuild/tejas-nirman-v1`  
**Current Milestone:** B2C Marketplace + B2B Construction Network + Banking Finance Support + Live Local Stack  
**Last Updated:** 2026-12-05

| Scope | Status | Notes |
| :--- | :--- | :--- |
| Phase 0: Repository assessment & clean workspace | **Complete** | `legacy/v0-baseline` tag on `main`; architecture, DB, security, 3D specs & ADRs committed |
| Phase 1: Identity, Orgs, RBAC, Audit & Tenant Isolation | **Complete** | Cookie auth, sessions, password recovery, org onboarding/switching, branches, teams, members, invites, custom roles, audit log |
| Phase 2: Manual Supplier Onboarding, Catalog & Inventory | **Complete** | Supplier draft/submit, secure document upload/download (`files`), Admin checklist review (`APPROVE`/`REQUEST_CORRECTIONS`/`REJECT`), categories, UOMs, products, variants, price lists, warehouses, inventory; unapproved supplier block enforced |
| Phase 3: End-to-End B2B Procurement | **Complete** | Projects → Versioned BOQ → RFQ → Supplier Invitations → Quotations → Quote Comparison → PO Approval (with delegation) → PO Issuance Gate & Revisions → Partial/Full Deliveries → Site Inspections → Supplier Invoices & 3-Way Reconciliation |
| Phase 4: Extended Construction Management | **Pending** | Sites, phases, milestones, tasks, daily site logs with photos |
| Phase 5: Parametric 3D Studio MVP & Geometry Core | **Complete** | `@tejas-nirman/design-engine` canonical mm model, constraints, undo/redo; Flyway `V7`; R3F 5-zone studio (`/studio`, `/studio/[designId]`), 31 layers, 2D floor-plan SVG mode, autosave & version restore |
| Phase 6: 3D-to-BOQ Workflow & Integration | **Complete** | Walls, slabs, flooring, painting, doors, windows & configured fixtures with configurable UOM/wastage; component-to-product & component-to-BOQ mapping; Flyway `V8` sync log & provenance; locked/approved BOQ preservation; BOQ preview/CSV export & RFQ creation from selected BOQ lines |
| Pilot Data & Enquiries Desk | **Complete** | Flyway `V9` (`customer_enquiries` + realistic Hyderabad users, orgs, branches, approved/pending suppliers, published products, inventory, projects, 3D Villa design, BOQ v1, RFQ-HYD-1001 & leads); `EnquiryController` (`POST /public/enquiries`, `/orgs/{orgId}/enquiries`); public `/contact` & landing Requirements form, Hyderabad Contact Details card, Demo Login quick-fill, and `/app/enquiries` inbox |
| Implementation Checklist & Project Control Center | **Complete** | Flyway `V10` (17 normalized `implementation_*` tables); 10 phases & 230 exact predefined controls auto-seeded; `/app/project-control` with 11 sub-navigation tabs, task drawer, dependency/criteria/evidence gating + Owner/Director/Admin override, notifications, and RBAC/tenant isolation |
| Phase 7+: B2C Marketplace, Network, Finance & Hardening | **In Progress** | Delivered B2C marketplace (`/`, `/explore-homes`, `/build-your-home`, `/properties`, `/construction-services`, `/materials`, `/home-loans`, `/business-network`), SVG brand logo & local architectural assets, reducing-balance EMI calculator, consent-backed loan enquiries, Finance Partner Workbench (`/portal/finance`), Admin Business Verification Queue (`/admin/businesses`), and development-only `MarketplaceDemoSeedService` (Flyway `V11`). Idempotent payment webhooks & Playwright E2E remain |
