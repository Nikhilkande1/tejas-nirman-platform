# Screen Inventory & Route Map — Tejas Nirman

All routes live in `apps/web/app/` under the Next.js App Router using the pastel-light design system.

---

## 1. Public Routes (`(public)`)

| Route | Screen | Phase |
| :--- | :--- | :--- |
| `/` | Home (Architectural hero, B2B workflow showcase, 3D Studio preview, Hyderabad pilot) | Phase 1 |
| `/platform` | Platform overview & modular capabilities | Phase 1 |
| `/solutions` | B2B builders, contractors, architects & B2C roadmap | Phase 1 |
| `/materials` | Public material catalog showcase (approved suppliers only) | Phase 4 |
| `/suppliers` | Public verified supplier directory (Hyderabad & pan-India) | Phase 3 |
| `/projects` | Featured enterprise & pilot build case studies | Phase 5 |
| `/home-designer` | Interactive 3D Studio marketing & launch page | Phase 6 |
| `/pricing` | Enterprise & supplier tier pricing | Phase 1 |
| `/about` | Tejas Nirman mission, governance & compliance posture | Phase 1 |
| `/contact` | Enterprise onboarding & Hyderabad pilot enquiry | Phase 1 |
| `/login` | Secure email/password login (plus MFA step when enabled) | Phase 2 |
| `/register` | User / Organization registration | Phase 2 |
| `/forgot-password` | Password recovery request & reset token flow | Phase 2 |

---

## 2. Enterprise Workspace Routes (`/app/org/[orgSlug]/...`)

| Route | Screen | Phase |
| :--- | :--- | :--- |
| `/app` | Organization switcher & workspace redirector | Phase 2 |
| `/app/onboarding` | Organization creation & branch/city setup | Phase 2 |
| `/app/dashboard` | Enterprise KPI overview (active projects, open RFQs, POs awaiting approval) | Phase 2 / 4 / 5 |
| `/app/settings` | Organization profile, GSTIN/PAN, approval thresholds | Phase 2 |
| `/app/branches` | Branches & service cities | Phase 2 |
| `/app/teams` | Project & functional teams | Phase 2 |
| `/app/members` | Members & pending invitations | Phase 2 |
| `/app/roles` | Organization & project RBAC matrix | Phase 2 |
| `/app/activity` | Tenant audit log explorer | Phase 2 |
| `/app/projects` | Project portfolio list & creation | Phase 5 |
| `/app/projects/[projectId]` | Project dashboard | Phase 5 |
| `/app/projects/[projectId]/sites` | Sites & plot coordinates | Phase 5 |
| `/app/projects/[projectId]/phases` | Phases & milestones | Phase 5 |
| `/app/projects/[projectId]/tasks` | Task board & assignments | Phase 5 |
| `/app/projects/[projectId]/budget` | Budget vs. committed vs. actual | Phase 5 |
| `/app/projects/[projectId]/documents` | Project documents (tenant-authorized) | Phase 5 |
| `/app/projects/[projectId]/daily-logs` | Site diary & photo logs | Phase 5 |
| `/app/procurement/boqs` | BOQ list & versioned BOQ editor | Phase 4 |
| `/app/procurement/rfqs` | RFQ builder & supplier invitation tracker | Phase 4 |
| `/app/procurement/quotations` | Received supplier quotations | Phase 4 |
| `/app/procurement/compare` | Landed-cost & lead-time quote comparison matrix | Phase 4 |
| `/app/procurement/approvals` | Approval queue & delegation | Phase 4 |
| `/app/procurement/purchase-orders` | PO list, revision history & PDF/print view | Phase 4 |
| `/app/procurement/deliveries` | Partial/full delivery recording | Phase 4 |
| `/app/procurement/inspections` | Quality inspection & rejected quantity logging | Phase 4 |
| `/app/procurement/invoices` | Supplier invoices & 3-way reconciliation | Phase 4 |
| `/app/reports` | Procurement & project cost reports | Phase 5 |

---

## 3. Supplier Portal Routes (`/supplier/...`)

| Route | Screen | Phase |
| :--- | :--- | :--- |
| `/supplier/apply` | Multi-step manual onboarding application draft & document upload | Phase 3 |
| `/supplier/status` | Application review status, reviewer comments & correction resubmission | Phase 3 |
| `/supplier/dashboard` | Supplier overview (gated until `APPROVED`) | Phase 3 |
| `/supplier/profile` | Company & city coverage profile | Phase 3 |
| `/supplier/documents` | Compliance & KYC document vault | Phase 3 |
| `/supplier/catalog` | Supplier product catalog list | Phase 4 |
| `/supplier/catalog/new` & `[productId]` | Product & variant editor | Phase 4 |
| `/supplier/pricing` | City/volume price lists | Phase 4 |
| `/supplier/inventory` | Warehouses & stock balances | Phase 4 |
| `/supplier/rfqs` | Invited RFQs | Phase 4 |
| `/supplier/quotations` | Draft & submitted quotations | Phase 4 |
| `/supplier/orders` | Approved Purchase Orders | Phase 4 |
| `/supplier/deliveries` | Dispatch & delivery notes | Phase 4 |
| `/supplier/invoices` | Invoice submission & reconciliation status | Phase 4 |
| `/supplier/support` | Support tickets & onboarding help | Phase 3 |

---

## 4. Platform Admin Routes (`/admin/...`)

| Route | Screen | Phase |
| :--- | :--- | :--- |
| `/admin` | Platform Operations Dashboard | Phase 3 |
| `/admin/organizations` | Organization directory & status | Phase 2 |
| `/admin/suppliers` | All suppliers directory | Phase 3 |
| `/admin/suppliers/review` & `[id]` | Manual review queue, checklist & Approve/Corrections/Reject actions | Phase 3 |
| `/admin/users` | Platform user management | Phase 2 |
| `/admin/roles` | System roles & permissions | Phase 2 |
| `/admin/catalog` | Categories, UOMs & catalog oversight | Phase 4 |
| `/admin/orders` | Cross-platform PO oversight | Phase 4 |
| `/admin/projects` | Enterprise project oversight | Phase 5 |
| `/admin/properties` | Property verification stages (B2C) | Phase 8 |
| `/admin/verification` | Identity & document review queue | Phase 8 |
| `/admin/payments` | Gateway transactions & webhook reconciliation | Phase 8 |
| `/admin/disputes` | Delivery/invoice dispute resolution | Phase 9 |
| `/admin/audit` | Platform-wide immutable audit log viewer | Phase 2 |
| `/admin/config` | Cities, wastage defaults, feature flags | Phase 9 |
| `/admin/analytics` | Pilot telemetry & conversion metrics | Phase 9 |

---

## 5. 3D Studio Routes (`/studio/...`)

| Route | Screen | Phase |
| :--- | :--- | :--- |
| `/studio` | Design projects dashboard | Phase 6 |
| `/studio/new` | New parametric plot & floor template wizard | Phase 6 |
| `/studio/[designId]` | Main 3D Parametric Editor (Toolbar, Layer Tree, Viewport, Inspector, Bottom Bar) | Phase 6 |
| `/studio/[designId]/floor-plan` | Dedicated 2D CAD-like Floor Plan view | Phase 6 |
| `/studio/[designId]/floors` | Floor elevations & structural slab settings | Phase 6 |
| `/studio/[designId]/rooms` | Room schedule & finish assignments | Phase 6 |
| `/studio/[designId]/exterior` | Facade, compound wall, gate, elevation styling | Phase 6 |
| `/studio/[designId]/landscape` | Garden, pool, parking, driveway, solar, lighting | Phase 6 |
| `/studio/[designId]/materials` | Material library & catalog preview | Phase 6 |
| `/studio/[designId]/boq` | 3D-to-BOQ indicative quantity takeoff & catalog mapping | Phase 7 |
| `/studio/[designId]/versions` | Immutable snapshot history & restore | Phase 6 |
| `/studio/[designId]/share` | Controlled organization/link sharing | Phase 6 |
| `/studio/[designId]/export` | glTF / JSON / BOQ CSV export | Phase 6 / 7 |

---

## 6. B2C Expansion Routes (Architected Early, Activated in Phase 8)
- `/discover/properties` — Verified property marketplace (distinguishing identity, doc review, legal due diligence)
- `/discover/lease` — Rental & commercial leasing portal
- `/discover/finance` — Bank/NBFC referral discovery (non-lending, no eligibility promises)
- `/payments/checkout` — Gateway-verified payment checkout & receipt history
