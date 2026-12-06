package com.tejasnirman.projectcontrol;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.*;

public final class ProjectControlCatalog {
    private ProjectControlCatalog() {}

    public record PhaseSeed(int phaseNumber, String code, String name, String description, int dueDaysOffset) {}
    public record ModuleSeed(String code, String name, String description) {}
    public record TaskSeed(
            int phaseNumber,
            String moduleCode,
            String taskCode,
            String title,
            String description,
            String priority,
            String status,
            int dueDaysOffset,
            boolean evidenceRequired,
            String completionNotes
    ) {}

    public static List<ModuleSeed> modules() {
        return List.of(
                new ModuleSeed("FOUNDATION", "Repository & Infra", "Monorepo, Docker Compose, Postgres, Flyway, CI"),
                new ModuleSeed("IDENTITY", "Identity & Tenancy", "Auth, sessions, organizations, teams, RBAC, audit"),
                new ModuleSeed("SUPPLIER", "Supplier Onboarding", "Manual review workflow, documents, KYC verification"),
                new ModuleSeed("CATALOG", "Catalog & Inventory", "Categories, products, variants, UOMs, price lists, stock"),
                new ModuleSeed("PROCUREMENT", "B2B Procurement", "Projects, BOQ, RFQ, quotes, PO approvals, deliveries, invoices"),
                new ModuleSeed("CONSTRUCTION", "Construction Execution", "Site diary, phases, tasks, budgets, daily logs"),
                new ModuleSeed("DESIGN_3D", "3D Parametric Studio", "Three.js/R3F viewport, 2D plan, layers, versions, constraints"),
                new ModuleSeed("BOQ_SYNC", "3D-to-BOQ Takeoff", "Quantities, unit/wastage rules, catalog/BOQ mapping, RFQ push"),
                new ModuleSeed("B2C_PROPERTY", "Property & Leasing", "Listings, verification, tenant apps, leases, finance partners"),
                new ModuleSeed("QA_SECURITY", "QA, Security & Pilot", "Security audit, load tests, backups, runbooks, Hyderabad pilot"),
                new ModuleSeed("LAND_ENGINEERING", "Land & Engineering", "Plot discovery, surveys, soil tests, CAD/MEP drawing revisions, municipal permits"),
                new ModuleSeed("LUXURY_SERVICES", "Home Customisation & Vastu", "24-category, 528-service Vastu catalogue, BOM templates, Core vs Luxury split"),
                new ModuleSeed("LOGISTICS", "Supply Chain & Logistics", "Dispatches, shipment tracking, POD, returns, credit notes, delivery disputes"),
                new ModuleSeed("WORKFORCE", "Workforce & Site Safety", "Worker trades, labour attendance, wages, equipment rental, PPE, safety incidents"),
                new ModuleSeed("FINANCE", "Banking, Loans & Insurance", "Home/construction loans, affordability, bank project reports, tranches, insurance"),
                new ModuleSeed("LEGAL_CRM", "Legal, Contracts & CRM", "Contracts vault, e-sign hooks, in-app chat, tickets, consultations, WhatsApp/SMS"),
                new ModuleSeed("QUALITY", "Quality, Warranty & AMC", "Site QA checklists, NCR/snag lists, handover pack, warranties, AMC contracts"),
                new ModuleSeed("ANALYTICS_COMM", "BI Analytics & Community", "Founder/Builder/Supplier/Owner dashboards, GST reports & gated community")
        );
    }

    public static List<PhaseSeed> phases() {
        return List.of(
                new PhaseSeed(0, "PHASE-0", "Phase 0 — Repository and Foundation", "Audit legacy housing-platform code and establish clean monorepo, PostgreSQL, Flyway, and CI.", -14),
                new PhaseSeed(1, "PHASE-1", "Phase 1 — Identity and Enterprise Foundation", "Secure cookie auth, organizations, RBAC permissions, tenant isolation, and audit trails.", -10),
                new PhaseSeed(2, "PHASE-2", "Phase 2 — Manual Supplier Onboarding", "Manual KYC document upload, admin review checklist, corrections, and unapproved supplier gates.", -7),
                new PhaseSeed(3, "PHASE-3", "Phase 3 — Catalog and Procurement", "Product catalog, price lists, warehouses, projects, versioned BOQ, RFQ, PO approvals, and invoices.", -4),
                new PhaseSeed(4, "PHASE-4", "Phase 4 — Construction Management", "Site execution management, milestones, tasks, daily site diary photos, and budget variance.", 14),
                new PhaseSeed(5, "PHASE-5", "Phase 5 — 3D Parametric Builder Foundation", "Canonical millimetre engine, 5-zone R3F studio, 2D floor plan, undo/redo, and version restore.", -2),
                new PhaseSeed(6, "PHASE-6", "Phase 6 — Advanced 3D Builder", "Structural columns/beams, stairs, interior/kitchen/bath, MEP fixtures, landscaping, section & exploded views.", 7),
                new PhaseSeed(7, "PHASE-7", "Phase 7 — 3D to BOQ Integration", "Takeoff quantities, configurable wastage/units, catalog/BOQ mappings, BOQ sync, and RFQ push.", 0),
                new PhaseSeed(8, "PHASE-8", "Phase 8 — B2C Property and Leasing", "Owner/agent onboarding, multi-stage property verification, rentals, leases, and finance referrals.", 28),
                new PhaseSeed(9, "PHASE-9", "Phase 9 — Production and Hyderabad Pilot", "Security hardening, vulnerability scans, performance drills, runbooks, and Hyderabad launch.", 35)
        );
    }

    public static List<TaskSeed> tasks() {
        List<TaskSeed> all = new ArrayList<>();

        // PHASE 0 — REPOSITORY AND FOUNDATION (21)
        addPhaseTasks(all, 0, "FOUNDATION", "HIGH", "COMPLETED", -14, "Phase 0 completed and verified in REPOSITORY_ASSESSMENT.md", List.of(
                "Inspect existing housing-platform repository",
                "Review existing application structure",
                "Review package dependencies",
                "Review existing frontend and backend",
                "Review existing database and migrations",
                "Review current authentication",
                "Review existing APIs",
                "Review existing deployment configuration",
                "Record existing defects and technical debt",
                "Create rebuild branch",
                "Preserve existing Git history",
                "Establish new application architecture",
                "Create monorepo structure",
                "Create environment configuration templates",
                "Configure Docker Compose",
                "Configure PostgreSQL",
                "Configure Redis",
                "Configure Flyway",
                "Create health endpoints",
                "Configure GitHub Actions",
                "Create architecture documentation"
        ));

        // PHASE 1 — IDENTITY AND ENTERPRISE FOUNDATION (20)
        addPhaseTasks(all, 1, "IDENTITY", "CRITICAL", "COMPLETED", -10, "Verified by TenantIsolationAndEnterpriseWorkflowIntegrationTest", List.of(
                "User registration",
                "User login",
                "Logout and session revocation",
                "Password recovery",
                "User profile management",
                "Organization creation",
                "Organization onboarding",
                "Organization switching",
                "Organization branches",
                "Organization teams",
                "Member invitations",
                "Role management",
                "Permission management",
                "Project-specific permissions",
                "Admin access management",
                "Tenant isolation",
                "Audit logging",
                "Secure document storage",
                "Notification preferences",
                "Authentication integration tests"
        ));

        // PHASE 2 — MANUAL SUPPLIER ONBOARDING (18)
        List<String> p2Titles = List.of(
                "Supplier application form",
                "Supplier company profile",
                "Supplier contact management",
                "Business document upload",
                "Application submission",
                "Admin review dashboard",
                "Document verification checklist",
                "Reviewer notes",
                "Request corrections",
                "Approve supplier",
                "Reject supplier",
                "Supplier activation",
                "Supplier suspension",
                "Supplier service areas",
                "Supplier categories",
                "Supplier approval notifications",
                "Supplier audit history",
                "Verify unapproved supplier restrictions"
        );
        for (int i = 0; i < p2Titles.size(); i++) {
            String title = p2Titles.get(i);
            String st = (title.equals("Supplier suspension") || title.equals("Supplier service areas")) ? "IN_PROGRESS" : "COMPLETED";
            all.add(new TaskSeed(2, "SUPPLIER", code(2, i + 1), title,
                    "Implement and verify " + title.toLowerCase() + " with manual admin review controls.",
                    i >= 16 ? "CRITICAL" : "HIGH", st, -7, true,
                    st.equals("COMPLETED") ? "Verified in SupplierAndProcurementWorkflowIntegrationTest." : null));
        }

        // PHASE 3 — CATALOG AND PROCUREMENT (33)
        List<String> p3Titles = List.of(
                "Product category management",
                "Product catalog",
                "Product variants",
                "Units of measurement",
                "Unit conversions",
                "Product images",
                "Supplier price lists",
                "Price validity",
                "Warehouse management",
                "Inventory management",
                "Stock movement tracking",
                "Construction project creation",
                "Project site management",
                "Project team management",
                "BOQ creation",
                "BOQ sections",
                "BOQ line items",
                "BOQ revision history",
                "RFQ creation",
                "Supplier invitations",
                "Supplier quotation submission",
                "Quotation validation",
                "Quotation comparison",
                "Approval workflow",
                "Purchase order generation",
                "Purchase order revision",
                "Delivery management",
                "Partial delivery",
                "Goods inspection",
                "Rejected quantity tracking",
                "Supplier invoice management",
                "Invoice reconciliation",
                "Procurement audit trail"
        );
        for (int i = 0; i < p3Titles.size(); i++) {
            String title = p3Titles.get(i);
            String mod = i < 11 ? "CATALOG" : "PROCUREMENT";
            String st = (title.equals("Product images") || title.equals("Stock movement tracking")) ? "NOT_STARTED" : "COMPLETED";
            all.add(new TaskSeed(3, mod, code(3, i + 1), title,
                    "Deliver " + title.toLowerCase() + " backed by PostgreSQL decimals and authorization checks.",
                    (title.contains("Approval") || title.contains("reconciliation")) ? "CRITICAL" : "HIGH",
                    st, st.equals("COMPLETED") ? -4 : 10, false,
                    st.equals("COMPLETED") ? "Verified end-to-end in SupplierAndProcurementWorkflowIntegrationTest." : null));
        }

        // PHASE 4 — CONSTRUCTION MANAGEMENT (18)
        List<String> p4Titles = List.of(
                "Project dashboard",
                "Site management",
                "Project phases",
                "Project milestones",
                "Task creation",
                "Task assignment",
                "Task status tracking",
                "Site diary",
                "Site photos",
                "Progress reporting",
                "Project budget",
                "Actual expenditure",
                "Budget variance",
                "Project documents",
                "Project team permissions",
                "Construction reports",
                "Delayed task alerts",
                "Delivery status integration"
        );
        for (int i = 0; i < p4Titles.size(); i++) {
            String title = p4Titles.get(i);
            String st = i < 3 ? "IN_PROGRESS" : "NOT_STARTED";
            int due = i == 0 ? -2 : (7 + i); // Make 1 overdue task out of the box!
            all.add(new TaskSeed(4, "CONSTRUCTION", code(4, i + 1), title,
                    "Build enterprise construction module capability: " + title.toLowerCase() + ".",
                    i < 6 ? "HIGH" : "MEDIUM", st, due, false, null));
        }

        // PHASE 5 — 3D PARAMETRIC BUILDER FOUNDATION (29)
        addPhaseTasks(all, 5, "DESIGN_3D", "HIGH", "COMPLETED", -2, "Verified in DesignStudioWorkflowIntegrationTest & Vitest studio.test.tsx.", List.of(
                "3D Studio dashboard",
                "Create design project",
                "Plot boundary editor",
                "Grid and snapping",
                "Terrain foundation",
                "Floor management",
                "Floor elevation settings",
                "Room creation",
                "Parametric wall creation",
                "Internal partitions",
                "Slab components",
                "Door placement",
                "Window placement",
                "Component selection",
                "Component movement",
                "Component rotation",
                "Component resizing",
                "Component inspector",
                "Layer hierarchy",
                "Layer visibility",
                "Layer locking",
                "Undo and redo",
                "Autosave",
                "Manual save",
                "Version history",
                "Restore previous version",
                "2D floor plan",
                "3D preview",
                "Save and reopen acceptance test"
        ));

        // PHASE 6 — ADVANCED 3D BUILDER (30)
        Set<String> completedP6 = Set.of(
                "Columns and beams", "Roof customization", "Wall materials", "Floor materials",
                "Door and window materials", "Electrical components", "Plumbing components",
                "Solar installation", "Section view", "Exploded view", "Camera presets",
                "3D export", "Low-performance rendering mode"
        );
        List<String> p6Titles = List.of(
                "Foundation customization",
                "Columns and beams",
                "Staircases",
                "Elevator shaft",
                "Roof customization",
                "Terrace customization",
                "Exterior facade",
                "Wall materials",
                "Floor materials",
                "Door and window materials",
                "Interior customization",
                "Kitchen design",
                "Bathroom design",
                "Furniture placement",
                "Electrical components",
                "Plumbing components",
                "Lighting",
                "Compound wall",
                "Entrance gate",
                "Garden design",
                "Swimming pool",
                "Parking",
                "Driveway",
                "Solar installation",
                "Landscaping",
                "Section view",
                "Exploded view",
                "Camera presets",
                "3D export",
                "Low-performance rendering mode"
        );
        for (int i = 0; i < p6Titles.size(); i++) {
            String title = p6Titles.get(i);
            String st = completedP6.contains(title) ? "COMPLETED" : "NOT_STARTED";
            all.add(new TaskSeed(6, "DESIGN_3D", code(6, i + 1), title,
                    "Parametric 3D architectural assembly & viewport support for " + title.toLowerCase() + ".",
                    "MEDIUM", st, st.equals("COMPLETED") ? -1 : 12, false,
                    st.equals("COMPLETED") ? "Implemented in StudioViewport3D and @tejas-nirman/design-engine." : null));
        }

        // PHASE 7 — 3D TO BOQ INTEGRATION (19)
        addPhaseTasks(all, 7, "BOQ_SYNC", "CRITICAL", "COMPLETED", 0, "Verified in DesignToBoqWorkflowIntegrationTest & Vitest suite.", List.of(
                "Wall quantity calculation",
                "Slab quantity calculation",
                "Flooring area calculation",
                "Paint quantity calculation",
                "Door and window counts",
                "Concrete volume estimates",
                "Tile estimates",
                "Electrical fixture estimates",
                "Plumbing fixture estimates",
                "Wastage configuration",
                "Unit validation",
                "Model-to-product mapping",
                "Model-to-BOQ mapping",
                "BOQ preview",
                "BOQ export",
                "RFQ generation from BOQ",
                "Quantity revision tracking",
                "Estimate disclaimers",
                "Quantity calculation tests"
        ));

        // PHASE 8 — B2C PROPERTY AND LEASING (19)
        List<String> p8Titles = List.of(
                "Property owner onboarding",
                "Real estate agent onboarding",
                "Property creation",
                "Property unit management",
                "Property media upload",
                "Property listing",
                "Listing moderation",
                "Property search",
                "Property filters",
                "Property details",
                "Property verification workflow",
                "Customer enquiries",
                "Property visit scheduling",
                "Rental listings",
                "Lease management",
                "Tenant applications",
                "Lease documents",
                "Finance partner directory",
                "Finance referral tracking"
        );
        for (int i = 0; i < p8Titles.size(); i++) {
            String title = p8Titles.get(i);
            String st = title.equals("Customer enquiries") ? "COMPLETED" : "NOT_STARTED";
            all.add(new TaskSeed(8, "B2C_PROPERTY", code(8, i + 1), title,
                    "Implement B2C expansion capability: " + title.toLowerCase() + ".",
                    "MEDIUM", st, 25, false,
                    st.equals("COMPLETED") ? "Delivered EnquiryController, V9 table, and /contact + /app/enquiries." : null));
        }

        // PHASE 9 — PRODUCTION AND HYDERABAD PILOT (23)
        List<String> p9Titles = List.of(
                "Security review",
                "Tenant isolation security tests",
                "API authorization tests",
                "Dependency vulnerability scan",
                "Performance testing",
                "Load testing",
                "Accessibility testing",
                "Browser compatibility testing",
                "Backup configuration",
                "Restore drill",
                "Error monitoring",
                "Structured logging",
                "Production environment configuration",
                "Database migration verification",
                "User acceptance testing",
                "Supplier onboarding pilot",
                "Buyer onboarding pilot",
                "Procurement workflow pilot",
                "Support process",
                "Incident response runbook",
                "Release approval",
                "Production deployment",
                "Post-launch monitoring"
        );
        Set<String> completedP9 = Set.of("Tenant isolation security tests", "API authorization tests", "Structured logging", "Database migration verification");
        for (int i = 0; i < p9Titles.size(); i++) {
            String title = p9Titles.get(i);
            String st = completedP9.contains(title)
                    ? "COMPLETED"
                    : (title.equals("Load testing") || title.equals("Dependency vulnerability scan"))
                        ? "BLOCKED"
                        : (i < 6 ? "IN_PROGRESS" : "NOT_STARTED");
            all.add(new TaskSeed(9, "QA_SECURITY", code(9, i + 1), title,
                    "Production hardening & Hyderabad pilot readiness activity: " + title.toLowerCase() + ".",
                    (title.contains("Security") || title.contains("Release") || title.contains("Production deployment")) ? "CRITICAL" : "HIGH",
                    st, 30 + i, title.contains("approval") || title.contains("drill"),
                    st.equals("COMPLETED") ? "Verified in CI/Maven suite." : null));
        }

        // MASTER SPEC EXPANSION BACKLOG (Phase 2..9) — synced cleanly into existing Phases 2..9
        // Phase 2 expansion: Supplier Marketplace & Catalog Specs
        addSeedTask(all, 2, "CATALOG", 19, "Material brand, grade, manufacturer & datasheet attributes", "HIGH", "COMPLETED", 0, "Added brandName, manufacturerName, datasheetUrl, gradeSpec, sizeSpec & warrantyMonths in V16 + CatalogService.");
        addSeedTask(all, 2, "CATALOG", 20, "26-category marketplace hardware (fasteners, hinges, tools, safety gear)", "HIGH", "COMPLETED", 0, "Seeded full 26+ category taxonomy including Fasteners, Hinges, Adhesives, Tools, PPE, Solar, Elevators & HVAC in V16.");
        addSeedTask(all, 2, "SUPPLIER", 21, "Supplier returns, credit-notes & delivery dispute console", "MEDIUM", "NOT_STARTED", 18, null);
        addSeedTask(all, 2, "ANALYTICS_COMM", 22, "Supplier BI analytics dashboard (sales, enquiries, fill-rate)", "MEDIUM", "NOT_STARTED", 24, null);

        // Phase 3 expansion: 37-Stage BOQ, Regional Pricing & Logistics
        addSeedTask(all, 3, "PROCUREMENT", 34, "37-stage lifecycle BOQ calculation rules (PCC, DPC, MEP, contingency)", "CRITICAL", "NOT_STARTED", 14, null);
        addSeedTask(all, 3, "CATALOG", 35, "State/City/Locality regional pricing & transport tariff matrix", "CRITICAL", "COMPLETED", 0, "Delivered regional price_lists extensions + GET /api/v1/catalog/regional-pricing + Supplier regional rate UI.");
        addSeedTask(all, 3, "PROCUREMENT", 36, "Weighted multi-supplier RFQ comparison (stock, reliability, delivery SLA)", "CRITICAL", "COMPLETED", 0, "QuotationService scores stock, SLA reliability, lead time & landed cost; /app/procurement/rfqs multi-supplier picker.");
        addSeedTask(all, 3, "PROCUREMENT", 37, "BOQ calculator Save-to-BOQ & multi-line BOQ draft editor UI", "HIGH", "COMPLETED", 0, "Added POST/DELETE /boqs/{id}/items, Save-to-BOQ bridge & editable excavation/multi-row BBS in /app/boq-calculator.");
        addSeedTask(all, 3, "PROCUREMENT", 38, "Threshold-based approval_workflows rules & outbox_events notifications", "HIGH", "COMPLETED", 0, "Wired ApprovalWorkflowRepository multi-step PO rules & OutboxEventRepository event persistence in NotificationService.");
        addSeedTask(all, 3, "LOGISTICS", 39, "Outbound shipment state machine (Pending through Inspected & Accepted)", "HIGH", "NOT_STARTED", 20, null);
        addSeedTask(all, 3, "LOGISTICS", 40, "Proof-of-delivery photo capture, damaged goods & excess material returns", "HIGH", "NOT_STARTED", 22, null);
        addSeedTask(all, 3, "LOGISTICS", 41, "Warehouse reorder thresholds & automatic PO stock reservation", "MEDIUM", "NOT_STARTED", 22, null);
        addSeedTask(all, 3, "FINANCE", 42, "GST CGST/SGST/IGST breakdown, credit notes & accounting export", "HIGH", "NOT_STARTED", 24, null);

        // Phase 4 expansion: Land, Engineering, Construction Execution, Workforce, Legal & Quality
        addSeedTask(all, 4, "LAND_ENGINEERING", 19, "Land discovery, plot registration & ownership verification workflow", "HIGH", "COMPLETED", 0, "Delivered project_land_records table, /execution/land-records & /verify endpoints + Land tab UI.");
        addSeedTask(all, 4, "LAND_ENGINEERING", 20, "Site feasibility, borewell, water/power/road/drainage & flood check", "HIGH", "COMPLETED", 0, "Delivered borewell depth, water/power/drainage, road width & flood risk registry in V17.");
        addSeedTask(all, 4, "LAND_ENGINEERING", 21, "Vastu consultation, zoning/FSI & statutory setback verification", "HIGH", "COMPLETED", 0, "Delivered zoning, FSI, front/side setbacks, Vastu notes & GHMC/HMDA permit status in V17.");
        addSeedTask(all, 4, "LAND_ENGINEERING", 22, "Soil testing records & topographic survey upload register", "HIGH", "COMPLETED", 0, "Delivered soil_type & bearing_capacity_kpa feasibility register in ExecutionService & UI.");
        addSeedTask(all, 4, "LAND_ENGINEERING", 23, "Architectural/structural/MEP/HVAC/fire drawing register & revisions", "CRITICAL", "COMPLETED", 0, "Delivered engineering_drawings multi-discipline revision register (R0/R1/R2) in V17.");
        addSeedTask(all, 4, "LAND_ENGINEERING", 24, "Engineering drawing approval workflow (Draft to Approved) & permits", "CRITICAL", "COMPLETED", 0, "Delivered GFC sign-off state machine & outbox event emission in ExecutionService.");
        addSeedTask(all, 4, "CONSTRUCTION", 25, "Construction WBS hierarchy, Gantt timeline & Kanban site execution board", "CRITICAL", "IN_PROGRESS", 20, "Delivered construction_wbs_tasks timeline/progress %/delay APIs & WBS UI; visual Gantt drag pending.");
        addSeedTask(all, 4, "CONSTRUCTION", 26, "Material consumption logs, contractor delay tracking & change orders", "HIGH", "IN_PROGRESS", 22, "Delivered site_daily_logs consumption & delay hours tracking; formal variation change orders next.");
        addSeedTask(all, 4, "ANALYTICS_COMM", 27, "Customer site progress reports & builder cost-variance BI dashboard", "HIGH", "IN_PROGRESS", 24, "Delivered CostVarianceSummary API & KPI strip + /app/customer view; printable PDF report next.");
        addSeedTask(all, 4, "WORKFORCE", 28, "Workforce trade profiles, daily labour attendance & wage rate cards", "HIGH", "COMPLETED", 0, "Delivered workforce_logs trade muster & shift wage cost calculation in V17 + UI.");
        addSeedTask(all, 4, "WORKFORCE", 29, "Equipment inventory, machinery rental & site safety/PPE checklists", "MEDIUM", "IN_PROGRESS", 26, "Delivered site_safety_records PPE & equipment inspection logs; dedicated rental fleet ledger next.");
        addSeedTask(all, 4, "WORKFORCE", 30, "Safety training records, incident reporting & emergency contacts", "HIGH", "COMPLETED", 0, "Delivered site_safety_records toolbox talks, incident severity & emergency contacts in V17.");
        addSeedTask(all, 4, "QUALITY", 31, "Site quality checklists, inspection photos & NCR/defect snag lists", "HIGH", "COMPLETED", 0, "Delivered quality_inspections checklists, cube tests & snag rectification FSM in V17.");
        addSeedTask(all, 4, "QUALITY", 32, "Formal home handover pack & completion documentation workflow", "HIGH", "IN_PROGRESS", 28, "FINAL_HANDOVER inspection type seeded; downloadable handover certificate pack next.");
        addSeedTask(all, 4, "LEGAL_CRM", 33, "Legal contracts vault (builder/contractor/supplier) & expiry alerts", "HIGH", "COMPLETED", 0, "Delivered project_contracts vault with credit days, EXPIRING_SOON detection & UI in V17.");
        addSeedTask(all, 4, "LEGAL_CRM", 34, "E-signature provider adapter & authorized legal document checklists", "MEDIUM", "IN_PROGRESS", 28, "esign_status tracking added on project_contracts; external Aadhaar/Leegality webhook pending.");

        // Phase 6 expansion: 24-Category Customization, Safety & Advanced 3D Builder
        addSeedTask(all, 6, "LUXURY_SERVICES", 31, "24-category, 528-service Vastu & Luxury Catalogue (/services)", "CRITICAL", "COMPLETED", 0, "Delivered via V15 migration, ServiceCatalogController, and /services/** UI.");
        addSeedTask(all, 6, "LUXURY_SERVICES", 32, "Customise Your Home workflow (Core vs Luxury cost split & BOQ sync)", "CRITICAL", "COMPLETED", 0, "Delivered via /customise-home and ProjectServiceSelection APIs.");
        addSeedTask(all, 6, "LUXURY_SERVICES", 33, "Full /admin/services edit, BOM template & review moderation CRUD UI", "MEDIUM", "IN_PROGRESS", 12, "Create service API & page live; edit/BOM/moderation UI pending.");
        addSeedTask(all, 6, "DESIGN_3D", 34, "Missing COMPONENT_LIBRARY presets (BEAM, STAIR, FURNITURE, POOL, WALL, GATE)", "HIGH", "NOT_STARTED", 16, null);
        addSeedTask(all, 6, "DESIGN_3D", 35, "Boolean door/window cutouts, extruded rooms & roof/stair 3D geometry", "HIGH", "NOT_STARTED", 18, null);
        addSeedTask(all, 6, "LUXURY_SERVICES", 36, "Safety & accessibility customization (ramps, handrails, anti-skid, lightning)", "MEDIUM", "NOT_STARTED", 20, null);
        addSeedTask(all, 6, "DESIGN_3D", 37, "Interactive 2D floor plan drag-and-drop & 3D walkthrough camera", "MEDIUM", "NOT_STARTED", 22, null);
        addSeedTask(all, 6, "DESIGN_3D", 38, "Expand Home Design gallery to all 28 residential & commercial building types", "MEDIUM", "IN_PROGRESS", 20, "20 styles seeded in V11; commercial/office/retail/warehouse/industrial pending.");
        addSeedTask(all, 6, "DESIGN_3D", 39, "Wire /build-your-home configurator selections into starter DesignModel", "HIGH", "COMPLETED", 0, "Delivered createConfiguredDesignModel in @tejas-nirman/design-engine and wired /build-your-home + ?next= login flow.");
        addSeedTask(all, 6, "DESIGN_3D", 40, "Shareable read-only 3D design links & certified drawing disclaimers", "MEDIUM", "NOT_STARTED", 22, null);

        // Phase 7 expansion: Bidirectional Customisation & Finance Estimate Dossier
        addSeedTask(all, 7, "BOQ_SYNC", 20, "Bidirectional /customise-home to 3D Studio component spawn sync", "HIGH", "NOT_STARTED", 18, null);
        addSeedTask(all, 7, "BOQ_SYNC", 21, "Engineering BOQ Formula Engine (V14) & Calculation API", "CRITICAL", "COMPLETED", 0, "Verified by ConstructionCalculationEngineTest & BoqCalculationApiIntegrationTest.");
        addSeedTask(all, 7, "FINANCE", 22, "Bank-ready project estimate dossier (Plot + 3D + BOQ + Quotes + Schedule)", "HIGH", "NOT_STARTED", 22, null);
        addSeedTask(all, 7, "FINANCE", 23, "Affordability calculator UI scenarios & home/construction insurance referrals", "HIGH", "NOT_STARTED", 24, null);
        addSeedTask(all, 7, "FINANCE", 24, "Construction-stage loan disbursement tranches & lender document requests", "HIGH", "NOT_STARTED", 26, null);

        // Phase 8 expansion: Live Marketplace, Leasing, Maintenance, CRM & Community
        addSeedTask(all, 8, "B2C_PROPERTY", 20, "Wire Homepage (/) showcases & hot deals to live /marketplace/* APIs", "HIGH", "COMPLETED", 0, "HomePageClient fetches live /marketplace/styles, /properties, /businesses & /catalog/categories.");
        addSeedTask(all, 8, "B2C_PROPERTY", 21, "Homeowner favorites shortlist, comparisons & verified review ratings", "MEDIUM", "NOT_STARTED", 22, null);
        addSeedTask(all, 8, "B2C_PROPERTY", 22, "Rental security deposits, recurring rent schedules & rent collection ledger", "HIGH", "NOT_STARTED", 26, null);
        addSeedTask(all, 8, "B2C_PROPERTY", 23, "Move-in / move-out property inspections & lease renewal alerts", "MEDIUM", "NOT_STARTED", 28, null);
        addSeedTask(all, 8, "ANALYTICS_COMM", 24, "Property owner & agent BI portfolio dashboards (occupancy, yield, renewals)", "MEDIUM", "NOT_STARTED", 28, null);
        addSeedTask(all, 8, "B2C_PROPERTY", 25, "Short-stay / holiday rental & senior-living / old-age-home discovery", "LOW", "NOT_STARTED", 32, null);
        addSeedTask(all, 8, "B2C_PROPERTY", 26, "Old-home renovation & resale property discovery workflow", "LOW", "NOT_STARTED", 32, null);
        addSeedTask(all, 8, "QUALITY", 27, "Renovation, maintenance & emergency repair booking + provider dispatch", "MEDIUM", "NOT_STARTED", 28, null);
        addSeedTask(all, 8, "QUALITY", 28, "Warranty certificate vault, expiry reminders & Annual Maintenance Contracts", "MEDIUM", "NOT_STARTED", 28, null);
        addSeedTask(all, 8, "LEGAL_CRM", 29, "Unified customer CRM interaction timeline across all enquiry channels", "HIGH", "NOT_STARTED", 26, null);
        addSeedTask(all, 8, "LEGAL_CRM", 30, "Org-isolated in-app messaging threads, support tickets & appointment booking", "HIGH", "NOT_STARTED", 28, null);
        addSeedTask(all, 8, "LEGAL_CRM", 31, "Email (SMTP/SES), SMS & authorized WhatsApp notification adapters", "HIGH", "NOT_STARTED", 30, null);
        addSeedTask(all, 8, "ANALYTICS_COMM", 32, "Gated community residents, announcements & clubhouse bookings (Feature Flag)", "LOW", "NOT_STARTED", 40, null);

        // Phase 9 expansion: Security Patching, Compliance, BI & External Adapters
        addSeedTask(all, 9, "QA_SECURITY", 24, "Fix SEC-01..SEC-04 tenant spoofing, enquiry PII & BOQ/invoice integrity", "CRITICAL", "COMPLETED", 0, "Verified cross-tenant/IDOR/idempotency fixes in stabilization regression suite.");
        addSeedTask(all, 9, "QA_SECURITY", 25, "Enforce active-user check on refresh & verified-email loan lookup gate (SEC-06/07)", "HIGH", "IN_PROGRESS", 12, "SEC-06 active user session/refresh enforcement completed; SEC-07 email verification flow pending SMTP integration.");
        addSeedTask(all, 9, "QA_SECURITY", 26, "Purge duplicated plaintext PII in loan_enquiries & rate-limit tracker (SEC-08)", "HIGH", "NOT_STARTED", 24, null);
        addSeedTask(all, 9, "QA_SECURITY", 27, "CSRF token verification & upload magic-byte MIME inspection (SEC-09/12)", "HIGH", "NOT_STARTED", 26, null);
        addSeedTask(all, 9, "QA_SECURITY", 28, "Upgrade Next.js 15.3.3 to patched 15.x release (CVE-2025-66478)", "CRITICAL", "NOT_STARTED", 14, null);
        addSeedTask(all, 9, "ANALYTICS_COMM", 29, "Founder BI platform dashboard (revenue, active orgs, GMV, risks, disputes)", "HIGH", "NOT_STARTED", 28, null);
        addSeedTask(all, 9, "QA_SECURITY", 30, "Review moderation, fraud reports, dispute resolution & refund ledger", "HIGH", "NOT_STARTED", 28, null);
        addSeedTask(all, 9, "QA_SECURITY", 31, "DPDP privacy controls, self-service data export & erasure/retention jobs", "HIGH", "NOT_STARTED", 30, null);
        addSeedTask(all, 9, "QA_SECURITY", 32, "RERA registration numbers, GSTN checksums & compliance audit workflows", "HIGH", "NOT_STARTED", 30, null);
        addSeedTask(all, 9, "QA_SECURITY", 33, "S3/GCS storage, Redis distributed rate limiter & Razorpay SDK adapters", "CRITICAL", "NOT_STARTED", 32, null);
        addSeedTask(all, 9, "QA_SECURITY", 34, "Live Playwright browser E2E suite covering full 14-stage customer journey", "CRITICAL", "NOT_STARTED", 34, null);

        // DAY-ONE MASTER ARCHITECTURE ADDITIONS (Project-scoped RBAC, 7-qty BOQ, MB/RA Bills, Accounting, MFA, SaaS)
        addSeedTask(all, 1, "IDENTITY", 21, "Project-specific member roles (project_members), org departments & CIN", "CRITICAL", "IN_PROGRESS", 8, "V16 project_members RBAC & /projects/{id}/members API + organizations.cin completed; org department tier UI pending.");
        addSeedTask(all, 3, "PROCUREMENT", 43, "7-state BOQ quantity ledger, escalation rules & substitution approvals", "CRITICAL", "IN_PROGRESS", 10, "GET /projects/{id}/quantity-ledger API & 7-state table live in /app/procurement/boqs; escalation & substitution rules next.");
        addSeedTask(all, 3, "PROCUREMENT", 44, "Supplier rate contracts, credit terms & conditional GST e-invoice rules", "HIGH", "NOT_STARTED", 16, null);
        addSeedTask(all, 4, "CONSTRUCTION", 35, "Contractor Measurement Book (MB) & Running Account (RA) billing workflow", "CRITICAL", "COMPLETED", 0, "Delivered contractor_ra_bills Retention/TDS math, QS certification -> Approval -> Paid FSM & UI.");
        addSeedTask(all, 4, "LAND_ENGINEERING", 36, "Pluggable BIS NBC & Hyderabad GHMC/HMDA permit/NOC rules engine", "HIGH", "NOT_STARTED", 24, null);
        addSeedTask(all, 4, "FINANCE", 37, "Double-entry financial accounting ledger, AP/AR, advances & project P&L", "HIGH", "NOT_STARTED", 26, null);
        addSeedTask(all, 4, "CONSTRUCTION", 38, "Offline site-engineer mobile PWA, QR scan & Telugu/Hindi localization", "MEDIUM", "NOT_STARTED", 30, null);
        addSeedTask(all, 6, "BOQ_SYNC", 41, "3D design version diff comparison (quantity/cost delta) & IFC/BIM export", "HIGH", "NOT_STARTED", 20, null);
        addSeedTask(all, 8, "FINANCE", 33, "Bank technical valuation, legal verification, sanction letter & LTC/LTV", "HIGH", "NOT_STARTED", 26, null);
        addSeedTask(all, 9, "QA_SECURITY", 35, "TOTP MFA for privileged roles (users.mfa_enabled) & expiring signed URLs", "CRITICAL", "NOT_STARTED", 26, null);
        addSeedTask(all, 9, "ANALYTICS_COMM", 36, "B2B SaaS subscription plans, tenant billing & usage metering", "MEDIUM", "NOT_STARTED", 36, null);

        return all;
    }

    private static void addSeedTask(
            List<TaskSeed> out,
            int phaseNum,
            String modCode,
            int seq,
            String title,
            String priority,
            String status,
            int dueOffset,
            String notes
    ) {
        out.add(new TaskSeed(
                phaseNum, modCode, code(phaseNum, seq), title,
                "Master Spec backlog requirement: " + title + ".",
                priority, status, dueOffset,
                "CRITICAL".equals(priority),
                notes
        ));
    }

    private static void addPhaseTasks(
            List<TaskSeed> out,
            int phaseNum,
            String modCode,
            String priority,
            String status,
            int dueOffset,
            String notes,
            List<String> titles
    ) {
        for (int i = 0; i < titles.size(); i++) {
            String title = titles.get(i);
            out.add(new TaskSeed(
                    phaseNum, modCode, code(phaseNum, i + 1), title,
                    "Deliver and verify: " + title.toLowerCase() + ".",
                    priority, status, dueOffset, false, notes
            ));
        }
    }

    private static String code(int phaseNum, int seq) {
        return String.format("TN-P%d-%02d", phaseNum, seq);
    }

    public static ImplProjectEntity buildDefaultProject(UUID orgId, UUID ownerUserId, OffsetDateTime now) {
        ImplProjectEntity proj = new ImplProjectEntity();
        proj.setId(UUID.randomUUID());
        proj.setOrganizationId(orgId);
        proj.setCode("TN-REBUILD-V1");
        proj.setTitle("Tejas Nirman Greenfield Rebuild & Hyderabad Pilot");
        proj.setDescription("Founder/Admin live implementation checklist, QA verification, risk/blocker register, and release gates for Tejas Nirman.");
        proj.setStatus("ACTIVE");
        proj.setTargetReleaseDate(LocalDate.now().plusDays(35));
        proj.setOwnerUserId(ownerUserId);
        proj.setCreatedBy(ownerUserId);
        proj.setUpdatedBy(ownerUserId);
        proj.setCreatedAt(now);
        proj.setUpdatedAt(now);
        return proj;
    }

    public static BigDecimal defaultEstimatedHours(String priority) {
        return switch (priority) {
            case "CRITICAL" -> new BigDecimal("8.00");
            case "HIGH" -> new BigDecimal("6.00");
            default -> new BigDecimal("4.00");
        };
    }
}
