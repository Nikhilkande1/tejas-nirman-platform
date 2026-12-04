# Execution Backlog — Tejas Nirman Rebuild

| Phase | Scope | Key Deliverables | Exit Criteria | Status |
| :--- | :--- | :--- | :--- | :--- |
| **Phase 0** | Repository Discovery & Clean Workspace | Branch `rebuild/tejas-nirman-v1`, tag `legacy/v0-baseline`, `docs/` architecture & specs, monorepo directory scaffold | Docs complete, branch/tag verified | **Complete** |
| **Phase 1** | Foundation, Identity, Organizations, RBAC & Tenant Isolation | Pastel-light design system, CI, Flyway `V1`–`V3`, auth sessions, password recovery, orgs, branches, teams, members, invites, custom roles, audit log | Web & API tests + builds pass | **Complete** |
| **Phase 2** | Manual Supplier Onboarding, Catalog & Inventory | Supplier onboarding, secure documents, admin checklist review, categories, UOMs, products, variants, price lists, warehouses, inventory | Unapproved supplier blocked; admin review & doc access tests pass | **Complete** |
| **Phase 3** | End-to-End B2B Procurement | Projects, BOQ versions, RFQ, invitations, quotations, quote comparison, PO approval/delegation, PO issue gate & revisions, deliveries, inspections, 3-way invoice reconciliation | All procurement acceptance tests & builds pass | **Complete** |
| **Phase 4** | Extended Construction Management | Project sites, teams, phases, milestones, tasks, daily site logs with photos, budget vs. actual reporting | Construction workflows tested & persisted | Pending |
| **Phase 5** | Parametric 3D Studio MVP | `packages/design-engine` mm model + constraints + undo/redo; Flyway `V7`; R3F 5-zone studio (`/studio`, `/studio/[designId]`), 31 layers, 2D floor plan mode, save/reopen/version restore | Invalid geometry rejected; save/reopen & restore tests pass | **Complete** |
| **Phase 6 (Next)** | 3D-to-BOQ Integration | Push parametric takeoff lines into project procurement BOQ versions, catalog mapping, incremental recalc sync | BOQ quantity & auditability tests pass | Pending |
| **Phase 7** | B2C Property, Leasing, Finance & Payments | Property listings with separate identity/doc/legal stages, leasing portal, bank/NBFC referral discovery, idempotent webhook payments | Duplicate webhook idempotency test passes | Pending |
| **Phase 8** | Security, Performance & Hyderabad Pilot | Security hardening, Next.js CVE patch, Playwright E2E suite, large-scene 3D perf benchmarks, Hyderabad pilot seed & runbooks | All 8 critical acceptance tests + E2E + production build pass | Pending |
