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
                new ModuleSeed("QA_SECURITY", "QA, Security & Pilot", "Security audit, load tests, backups, runbooks, Hyderabad pilot")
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

        return all;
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
