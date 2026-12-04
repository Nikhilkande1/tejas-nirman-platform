# Execution Backlog — Tejas Nirman Rebuild

| Phase | Scope | Key Deliverables | Exit Criteria | Status |
| :--- | :--- | :--- | :--- | :--- |
| **Phase 0** | Repository Discovery & Clean Workspace | Branch `rebuild/tejas-nirman-v1`, tag `legacy/v0-baseline`, `docs/` architecture & specs, monorepo directory scaffold | Docs complete, branch/tag verified, clean workspace structure ready | In Progress |
| **Phase 1** | Architecture, Design System & CI | Root npm workspaces, `packages/ui`, `packages/contracts`, `apps/web` pastel-light shell + public routes, `apps/api` Spring Boot 3.4 + Java 21 + Flyway + Docker Compose + GitHub Actions CI | Web lint/typecheck/test/build pass; API compiles & Flyway runs; CI green | Pending |
| **Phase 2** | Identity, Organizations & Authorization | Auth cookies/sessions, password recovery, orgs, branches, members, invitations, RBAC matrix, tenant isolation tests, audit log | Cross-tenant isolation tests pass; full login/org onboarding works | Pending |
| **Phase 3** | Manual Supplier Onboarding | Supplier draft/submit/document upload, Admin review checklist queue, corrections/approve/reject, audit trail, unapproved block | Unapproved supplier blocked from catalog/RFQ; approved supplier activated | Pending |
| **Phase 4** | Catalog & Procurement | Categories/products/variants/price lists/inventory, BOQ versions, RFQ, quote comparison, multi-step approval, PO revisions, delivery/inspection, 3-way invoice reconciliation | End-to-end procurement test + unapproved PO block test pass | Pending |
| **Phase 5** | Construction Management | Projects, sites, teams, phases, milestones, tasks, daily site logs with photos, budget vs. actual dashboard & reports | Project execution workflows tested & persisted | Pending |
| **Phase 6** | 3D Parametric MVP | `packages/design-engine` mm model + constraints + undo/redo; R3F 5-zone studio, 32 layers, 2D floor plan mode, save/reopen/version restore | Invalid geometry rejected; save/reopen & restore tests pass | Pending |
| **Phase 7** | 3D-to-BOQ Integration | Parametric quantity takeoff, catalog mapping, incremental recalc, BOQ version sync, estimate disclaimers | BOQ quantity & auditability tests pass | Pending |
| **Phase 8** | B2C Property & Leasing | Property listings with separate identity/doc/legal stages, leasing portal, bank/NBFC referral discovery, idempotent webhook payments | Duplicate webhook idempotency test passes; compliance disclaimers verified | Pending |
| **Phase 9** | Security, Performance & Hyderabad Pilot | Security hardening, rate-limit verification, Playwright E2E suite, large-scene 3D perf benchmarks, Hyderabad pilot seed & runbooks | All 8 critical acceptance tests + E2E + production build pass | Pending |
