package com.tejasnirman.projectcontrol;

import com.tejasnirman.organization.OrganizationMembershipRepository;
import com.tejasnirman.organization.OrganizationRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.*;

@Service
public class ProjectControlSeedService {
    private static final List<UUID> PILOT_ORG_IDS = List.of(
            UUID.fromString("91000000-0000-4000-8000-000000000001"),
            UUID.fromString("91000000-0000-4000-8000-000000000005")
    );

    private final ImplProjectRepository projectRepository;
    private final ImplPhaseRepository phaseRepository;
    private final ImplModuleRepository moduleRepository;
    private final ImplTaskRepository taskRepository;
    private final ImplTaskDependencyRepository dependencyRepository;
    private final ImplTaskAssigneeRepository assigneeRepository;
    private final ImplTaskChecklistRepository checklistRepository;
    private final ImplMilestoneRepository milestoneRepository;
    private final ImplBlockerRepository blockerRepository;
    private final ImplRiskRepository riskRepository;
    private final ImplActivityEventRepository activityRepository;
    private final ImplSprintRepository sprintRepository;
    private final ImplSprintTaskRepository sprintTaskRepository;
    private final ImplTestResultRepository testResultRepository;
    private final ImplReleaseGateRepository releaseGateRepository;
    private final OrganizationRepository organizationRepository;
    private final OrganizationMembershipRepository membershipRepository;
    private final TransactionTemplate transactionTemplate;

    public ProjectControlSeedService(
            ImplProjectRepository projectRepository,
            ImplPhaseRepository phaseRepository,
            ImplModuleRepository moduleRepository,
            ImplTaskRepository taskRepository,
            ImplTaskDependencyRepository dependencyRepository,
            ImplTaskAssigneeRepository assigneeRepository,
            ImplTaskChecklistRepository checklistRepository,
            ImplMilestoneRepository milestoneRepository,
            ImplBlockerRepository blockerRepository,
            ImplRiskRepository riskRepository,
            ImplActivityEventRepository activityRepository,
            ImplSprintRepository sprintRepository,
            ImplSprintTaskRepository sprintTaskRepository,
            ImplTestResultRepository testResultRepository,
            ImplReleaseGateRepository releaseGateRepository,
            OrganizationRepository organizationRepository,
            OrganizationMembershipRepository membershipRepository,
            TransactionTemplate transactionTemplate
    ) {
        this.projectRepository = projectRepository;
        this.phaseRepository = phaseRepository;
        this.moduleRepository = moduleRepository;
        this.taskRepository = taskRepository;
        this.dependencyRepository = dependencyRepository;
        this.assigneeRepository = assigneeRepository;
        this.checklistRepository = checklistRepository;
        this.milestoneRepository = milestoneRepository;
        this.blockerRepository = blockerRepository;
        this.riskRepository = riskRepository;
        this.activityRepository = activityRepository;
        this.sprintRepository = sprintRepository;
        this.sprintTaskRepository = sprintTaskRepository;
        this.testResultRepository = testResultRepository;
        this.releaseGateRepository = releaseGateRepository;
        this.organizationRepository = organizationRepository;
        this.membershipRepository = membershipRepository;
        this.transactionTemplate = transactionTemplate;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void seedPilotWorkspacesOnStartup() {
        transactionTemplate.executeWithoutResult(status -> {
            for (UUID orgId : PILOT_ORG_IDS) {
                if (organizationRepository.existsById(orgId)) {
                    List<ImplProjectEntity> existing = projectRepository.findByOrganizationIdOrderByCreatedAtAsc(orgId);
                    var members = membershipRepository.findByOrganizationIdAndStatusOrderByJoinedAtAsc(orgId, "ACTIVE");
                    UUID ownerUserId = !members.isEmpty() ? members.get(0).getUserId() : null;
                    if (existing.isEmpty() && ownerUserId != null) {
                        ensureProvisioned(orgId, ownerUserId, "system@tejasnirman.in");
                    } else if (!existing.isEmpty()) {
                        UUID effectiveOwner = ownerUserId != null ? ownerUserId : existing.get(0).getOwnerUserId();
                        reconcileCatalogIntoProject(existing.get(0), effectiveOwner);
                    }
                }
            }
        });
    }

    @Transactional
    public ImplProjectEntity ensureProvisioned(UUID orgId, UUID ownerUserId, String actorEmail) {
        List<ImplProjectEntity> existing = projectRepository.findByOrganizationIdOrderByCreatedAtAsc(orgId);
        if (!existing.isEmpty()) {
            ImplProjectEntity proj = existing.get(0);
            reconcileCatalogIntoProject(proj, ownerUserId != null ? ownerUserId : proj.getOwnerUserId());
            return proj;
        }

        OffsetDateTime now = OffsetDateTime.now();
        LocalDate today = LocalDate.now();

        ImplProjectEntity project = projectRepository.save(
                ProjectControlCatalog.buildDefaultProject(orgId, ownerUserId, now)
        );

        Map<Integer, ImplPhaseEntity> phaseMap = new LinkedHashMap<>();
        List<ImplPhaseEntity> phaseEntities = new ArrayList<>();
        for (ProjectControlCatalog.PhaseSeed ps : ProjectControlCatalog.phases()) {
            ImplPhaseEntity pe = new ImplPhaseEntity();
            pe.setId(UUID.randomUUID());
            pe.setImplementationProjectId(project.getId());
            pe.setPhaseNumber(ps.phaseNumber());
            pe.setCode(ps.code());
            pe.setName(ps.name());
            pe.setDescription(ps.description());
            pe.setOwnerUserId(ownerUserId);
            pe.setTargetDate(today.plusDays(ps.dueDaysOffset()));
            pe.setSortOrder(ps.phaseNumber() + 1);
            pe.setCreatedAt(now);
            pe.setUpdatedAt(now);
            phaseEntities.add(pe);
            phaseMap.put(ps.phaseNumber(), pe);
        }
        phaseRepository.saveAll(phaseEntities);

        Map<String, ImplModuleEntity> moduleMap = new LinkedHashMap<>();
        List<ImplModuleEntity> modEntities = new ArrayList<>();
        for (ProjectControlCatalog.ModuleSeed ms : ProjectControlCatalog.modules()) {
            ImplModuleEntity me = new ImplModuleEntity();
            me.setId(UUID.randomUUID());
            me.setImplementationProjectId(project.getId());
            me.setCode(ms.code());
            me.setName(ms.name());
            me.setDescription(ms.description());
            me.setCreatedAt(now);
            modEntities.add(me);
            moduleMap.put(ms.code(), me);
        }
        moduleRepository.saveAll(modEntities);

        List<ImplTaskEntity> taskEntities = new ArrayList<>();
        List<ImplTaskChecklistEntity> criteriaEntities = new ArrayList<>();
        List<ImplTaskAssigneeEntity> assigneeEntities = new ArrayList<>();
        Map<String, ImplTaskEntity> taskByCode = new HashMap<>();

        for (ProjectControlCatalog.TaskSeed ts : ProjectControlCatalog.tasks()) {
            ImplPhaseEntity phase = phaseMap.get(ts.phaseNumber());
            ImplModuleEntity mod = moduleMap.get(ts.moduleCode());
            boolean completed = "COMPLETED".equals(ts.status());

            ImplTaskEntity t = new ImplTaskEntity();
            t.setId(UUID.randomUUID());
            t.setImplementationProjectId(project.getId());
            t.setOrganizationId(orgId);
            t.setPhaseId(phase.getId());
            t.setModuleId(mod.getId());
            t.setTaskCode(ts.taskCode());
            t.setTitle(ts.title());
            t.setDescription(ts.description());
            t.setPriority(ts.priority());
            t.setStatus(ts.status());
            t.setStartDate(today.plusDays(ts.dueDaysOffset() - 5));
            t.setDueDate(today.plusDays(ts.dueDaysOffset()));
            BigDecimal est = ProjectControlCatalog.defaultEstimatedHours(ts.priority());
            t.setEstimatedHours(est);
            t.setActualHours(completed ? est : BigDecimal.ZERO);
            t.setEvidenceRequired(ts.evidenceRequired());
            t.setCompletionNotes(ts.completionNotes());
            t.setCompletedAt(completed ? now : null);
            t.setCompletedBy(completed ? ownerUserId : null);
            t.setCreatedBy(ownerUserId);
            t.setUpdatedBy(ownerUserId);
            t.setCreatedAt(now);
            t.setUpdatedAt(now);
            taskEntities.add(t);
            taskByCode.put(ts.taskCode(), t);

            ImplTaskChecklistEntity c1 = new ImplTaskChecklistEntity();
            c1.setId(UUID.randomUUID());
            c1.setTaskId(t.getId());
            c1.setLabel("Backend validation, authorization & PostgreSQL persistence verified");
            c1.setCompleted(completed);
            c1.setCompletedBy(completed ? ownerUserId : null);
            c1.setCompletedAt(completed ? now : null);
            c1.setSortOrder(1);
            criteriaEntities.add(c1);

            if (completed || "IN_PROGRESS".equals(ts.status()) || "BLOCKED".equals(ts.status())) {
                ImplTaskAssigneeEntity a = new ImplTaskAssigneeEntity();
                a.setId(UUID.randomUUID());
                a.setTaskId(t.getId());
                a.setUserId(ownerUserId);
                a.setPrimary(true);
                a.setAssignedBy(ownerUserId);
                a.setAssignedAt(now);
                assigneeEntities.add(a);
            }
        }
        taskRepository.saveAll(taskEntities);
        checklistRepository.saveAll(criteriaEntities);
        assigneeRepository.saveAll(assigneeEntities);

        // Seed realistic dependencies (e.g. Production deployment depends on Security review & Release approval)
        List<ImplTaskDependencyEntity> deps = new ArrayList<>();
        addDep(deps, taskByCode.get("TN-P9-22"), taskByCode.get("TN-P9-21"), ownerUserId, now);
        addDep(deps, taskByCode.get("TN-P9-22"), taskByCode.get("TN-P9-01"), ownerUserId, now);
        addDep(deps, taskByCode.get("TN-P4-05"), taskByCode.get("TN-P4-03"), ownerUserId, now);
        dependencyRepository.saveAll(deps);

        // Seed Milestones aligned cleanly with Phase completion
        seedMilestones(project.getId(), phaseMap, ownerUserId, today, now);
        seedBlockersAndRisks(project.getId(), phaseMap, taskByCode, ownerUserId, now);
        seedSprintsAndQa(project.getId(), phaseMap, taskByCode, ownerUserId, today, now);

        ImplActivityEventEntity initEvt = new ImplActivityEventEntity();
        initEvt.setId(UUID.randomUUID());
        initEvt.setImplementationProjectId(project.getId());
        initEvt.setActorUserId(ownerUserId);
        initEvt.setActorEmail(actorEmail != null ? actorEmail : "system@tejasnirman.in");
        initEvt.setAction("PROJECT_CONTROL_PROVISIONED");
        initEvt.setSummary("Initialized Project Control Center with 10 phases and " + taskEntities.size() + " tracked tasks.");
        initEvt.setCreatedAt(now);
        activityRepository.save(initEvt);

        return project;
    }

    private void addDep(List<ImplTaskDependencyEntity> deps, ImplTaskEntity task, ImplTaskEntity dependsOn, UUID actorId, OffsetDateTime now) {
        if (task == null || dependsOn == null) return;
        ImplTaskDependencyEntity d = new ImplTaskDependencyEntity();
        d.setId(UUID.randomUUID());
        d.setTaskId(task.getId());
        d.setDependsOnTaskId(dependsOn.getId());
        d.setCreatedBy(actorId);
        d.setCreatedAt(now);
        deps.add(d);
    }

    private void seedMilestones(UUID projectId, Map<Integer, ImplPhaseEntity> phaseMap, UUID ownerId, LocalDate today, OffsetDateTime now) {
        milestoneRepository.saveAll(List.of(
                makeMilestone(projectId, phaseMap.get(1).getId(), "M1: Multi-Tenant Identity & RBAC Baseline", "Auth, orgs, branches, teams & tenant isolation verified", today.minusDays(10), "ACHIEVED", ownerId, now),
                makeMilestone(projectId, phaseMap.get(3).getId(), "M2: Supplier Review & Procurement Release", "Manual KYC + BOQ -> RFQ -> Quote -> PO -> Invoice verified", today.minusDays(4), "ACHIEVED", ownerId, now),
                makeMilestone(projectId, phaseMap.get(7).getId(), "M3: Parametric 3D Studio & BOQ Integration", "R3F studio + 3D-to-BOQ sync preserving approved BOQs/POs", today, "ACHIEVED", ownerId, now),
                makeMilestone(projectId, phaseMap.get(4).getId(), "M4: Extended Construction Execution", "Site diaries, progress reporting & budget variance", today.plusDays(14), "IN_PROGRESS", ownerId, now),
                makeMilestone(projectId, phaseMap.get(9).getId(), "M5: Hyderabad Pilot Production Cutover", "Security scan, load tests, backups & founder approval", today.plusDays(35), "AT_RISK", ownerId, now)
        ));
    }

    private ImplMilestoneEntity makeMilestone(UUID projId, UUID phaseId, String title, String desc, LocalDate due, String status, UUID ownerId, OffsetDateTime now) {
        ImplMilestoneEntity m = new ImplMilestoneEntity();
        m.setId(UUID.randomUUID());
        m.setImplementationProjectId(projId);
        m.setPhaseId(phaseId);
        m.setTitle(title);
        m.setDescription(desc);
        m.setDueDate(due);
        m.setStatus(status);
        m.setOwnerUserId(ownerId);
        m.setAchievedAt("ACHIEVED".equals(status) ? now : null);
        m.setCreatedBy(ownerId);
        m.setUpdatedBy(ownerId);
        m.setCreatedAt(now);
        m.setUpdatedAt(now);
        return m;
    }

    private void seedBlockersAndRisks(UUID projectId, Map<Integer, ImplPhaseEntity> phaseMap, Map<String, ImplTaskEntity> taskByCode, UUID ownerId, OffsetDateTime now) {
        ImplTaskEntity loadTask = taskByCode.get("TN-P9-06");
        ImplTaskEntity vulnTask = taskByCode.get("TN-P9-04");

        ImplBlockerEntity b1 = new ImplBlockerEntity();
        b1.setId(UUID.randomUUID());
        b1.setImplementationProjectId(projectId);
        b1.setTaskId(loadTask != null ? loadTask.getId() : null);
        b1.setTitle("Docker Engine Stopped on Local Staging Host");
        b1.setDescription("Docker Desktop Linux Engine is inactive; Testcontainers postgres:16-alpine & k6 load runners require container runtime.");
        b1.setSeverity("CRITICAL");
        b1.setStatus("OPEN");
        b1.setOwnerUserId(ownerId);
        b1.setReportedBy(ownerId);
        b1.setCreatedAt(now);
        b1.setUpdatedAt(now);

        ImplBlockerEntity b2 = new ImplBlockerEntity();
        b2.setId(UUID.randomUUID());
        b2.setImplementationProjectId(projectId);
        b2.setTaskId(vulnTask != null ? vulnTask.getId() : null);
        b2.setTitle("Next.js 15.3.3 Security Patch Pending");
        b2.setDescription("Upgrade Next.js dependency to patched 15.x release before production cutover per CVE advisory.");
        b2.setSeverity("HIGH");
        b2.setStatus("OPEN");
        b2.setOwnerUserId(ownerId);
        b2.setReportedBy(ownerId);
        b2.setCreatedAt(now);
        b2.setUpdatedAt(now);
        blockerRepository.saveAll(List.of(b1, b2));

        ImplRiskEntity r1 = new ImplRiskEntity();
        r1.setId(UUID.randomUUID());
        r1.setImplementationProjectId(projectId);
        r1.setPhaseId(phaseMap.get(9).getId());
        r1.setTitle("Single-Node Local File Storage vs Multi-AZ S3");
        r1.setDescription("Uploaded supplier KYC PDFs and task evidence currently store on local filesystem in dev profile.");
        r1.setLikelihood("MEDIUM");
        r1.setImpact("HIGH");
        r1.setMitigationPlan("Enable S3/MinIO DocumentStorageAdapter prior to multi-node production deployment.");
        r1.setStatus("MITIGATING");
        r1.setOwnerUserId(ownerId);
        r1.setCreatedBy(ownerId);
        r1.setCreatedAt(now);
        r1.setUpdatedAt(now);

        ImplRiskEntity r2 = new ImplRiskEntity();
        r2.setId(UUID.randomUUID());
        r2.setImplementationProjectId(projectId);
        r2.setPhaseId(phaseMap.get(6).getId());
        r2.setTitle("Large 3D Villa Scene FPS on Integrated GPUs");
        r2.setDescription("High component count residences may drop below 30 FPS on low-spec site tablets.");
        r2.setLikelihood("MEDIUM");
        r2.setImpact("MEDIUM");
        r2.setMitigationPlan("Eco low-performance mode reduces DPR/shadows; benchmark instanced mesh batching in Phase 9.");
        r2.setStatus("IDENTIFIED");
        r2.setOwnerUserId(ownerId);
        r2.setCreatedBy(ownerId);
        r2.setCreatedAt(now);
        r2.setUpdatedAt(now);
        riskRepository.saveAll(List.of(r1, r2));
    }

    private void seedSprintsAndQa(UUID projectId, Map<Integer, ImplPhaseEntity> phaseMap, Map<String, ImplTaskEntity> taskByCode, UUID ownerId, LocalDate today, OffsetDateTime now) {
        ImplSprintEntity s1 = new ImplSprintEntity();
        s1.setId(UUID.randomUUID());
        s1.setImplementationProjectId(projectId);
        s1.setName("Sprint 6 — 3D Studio, BOQ Sync & Project Control");
        s1.setGoal("Complete parametric 3D-to-BOQ workflow, SQL pilot seed, and Project Control Center");
        s1.setStartDate(today.minusDays(7));
        s1.setEndDate(today.plusDays(7));
        s1.setStatus("ACTIVE");
        s1.setCreatedBy(ownerId);
        s1.setCreatedAt(now);

        ImplSprintEntity s2 = new ImplSprintEntity();
        s2.setId(UUID.randomUUID());
        s2.setImplementationProjectId(projectId);
        s2.setName("Sprint 7 — Construction Execution & QA Hardening");
        s2.setGoal("Deliver site diaries, progress tracking, Playwright E2E, and security gates");
        s2.setStartDate(today.plusDays(8));
        s2.setEndDate(today.plusDays(22));
        s2.setStatus("PLANNED");
        s2.setCreatedBy(ownerId);
        s2.setCreatedAt(now);
        sprintRepository.saveAll(List.of(s1, s2));

        List<ImplSprintTaskEntity> sprintTasks = new ArrayList<>();
        for (String tc : List.of("TN-P7-01", "TN-P7-12", "TN-P7-16", "TN-P9-01", "TN-P9-04", "TN-P9-06")) {
            ImplTaskEntity t = taskByCode.get(tc);
            if (t != null) {
                ImplSprintTaskEntity st = new ImplSprintTaskEntity();
                st.setSprintId(s1.getId());
                st.setTaskId(t.getId());
                sprintTasks.add(st);
            }
        }
        for (String tc : List.of("TN-P4-01", "TN-P4-08", "TN-P4-09", "TN-P9-08")) {
            ImplTaskEntity t = taskByCode.get(tc);
            if (t != null) {
                ImplSprintTaskEntity st = new ImplSprintTaskEntity();
                st.setSprintId(s2.getId());
                st.setTaskId(t.getId());
                sprintTasks.add(st);
            }
        }
        sprintTaskRepository.saveAll(sprintTasks);

        ImplTestResultEntity tr1 = makeTestResult(projectId, phaseMap.get(1).getId(), "Spring Boot Enterprise & Security Integration Suite", "INTEGRATION", 9, 9, 0, 0, new BigDecimal("86.40"), "PASSED", ownerId, now, "Verified with PostgreSQL Flyway V1-V9");
        ImplTestResultEntity tr2 = makeTestResult(projectId, phaseMap.get(7).getId(), "Design Engine + Web Vitest UI Suite", "UNIT", 24, 24, 0, 0, new BigDecimal("84.00"), "PASSED", ownerId, now, "Contracts, UI primitives, Design Engine, Studio & Enquiries");
        ImplTestResultEntity tr3 = makeTestResult(projectId, phaseMap.get(9).getId(), "Playwright End-to-End Live Browser Suite", "E2E", 12, 0, 0, 12, BigDecimal.ZERO, "PENDING", ownerId, now, "Scheduled prior to Hyderabad staging sign-off");
        ImplTestResultEntity tr4 = makeTestResult(projectId, phaseMap.get(9).getId(), "OWASP ZAP & Next.js Dependency Audit", "SECURITY", 6, 4, 0, 2, new BigDecimal("66.70"), "PENDING", ownerId, now, "Awaiting Next.js 15.x patch upgrade");
        testResultRepository.saveAll(List.of(tr1, tr2, tr3, tr4));

        releaseGateRepository.saveAll(List.of(
                makeGate(projectId, "GATE-01", "PostgreSQL Flyway Migrations & Schema Validation", "INFRASTRUCTURE", "APPROVED", ownerId, now, "All migrations validated with Hibernate ddl-auto=validate"),
                makeGate(projectId, "GATE-02", "Cross-Tenant Isolation & Auth Acceptance Suite", "SECURITY", "APPROVED", ownerId, now, "Verified across Orgs, BOQs, Designs, and Project Control"),
                makeGate(projectId, "GATE-03", "Zero Critical Blockers & Vulnerability Patch", "SECURITY", "PENDING", null, now, "2 open blockers (Docker runtime & Next.js patch)"),
                makeGate(projectId, "GATE-04", "Playwright Browser & WebGL 3D Smoke Pass", "QA", "PENDING", null, now, "Pending E2E run against staging"),
                makeGate(projectId, "GATE-05", "Founder Release Approval (Hyderabad Pilot)", "APPROVAL", "PENDING", null, now, "Requires Gate 01-04 approval")
        ));
    }

    private ImplTestResultEntity makeTestResult(UUID projId, UUID phaseId, String name, String cat, int tot, int pass, int fail, int pend, BigDecimal cov, String status, UUID actor, OffsetDateTime now, String notes) {
        ImplTestResultEntity t = new ImplTestResultEntity();
        t.setId(UUID.randomUUID());
        t.setImplementationProjectId(projId);
        t.setPhaseId(phaseId);
        t.setSuiteName(name);
        t.setTestCategory(cat);
        t.setTotalCases(tot);
        t.setPassedCases(pass);
        t.setFailedCases(fail);
        t.setPendingCases(pend);
        t.setCoveragePercent(cov);
        t.setStatus(status);
        t.setExecutedBy(actor);
        t.setExecutedAt(now);
        t.setNotes(notes);
        return t;
    }

    private ImplReleaseGateEntity makeGate(UUID projId, String code, String title, String cat, String status, UUID approver, OffsetDateTime now, String notes) {
        ImplReleaseGateEntity g = new ImplReleaseGateEntity();
        g.setId(UUID.randomUUID());
        g.setImplementationProjectId(projId);
        g.setGateCode(code);
        g.setTitle(title);
        g.setCategory(cat);
        g.setStatus(status);
        g.setApprovedBy(approver);
        g.setApprovedAt("APPROVED".equals(status) ? now : null);
        g.setNotes(notes);
        g.setUpdatedAt(now);
        return g;
    }

    @Transactional
    public void reconcileCatalogIntoProject(ImplProjectEntity project, UUID ownerUserId) {
        OffsetDateTime now = OffsetDateTime.now();
        LocalDate today = LocalDate.now();
        UUID projectId = project.getId();

        Map<Integer, ImplPhaseEntity> phaseMap = new LinkedHashMap<>();
        for (ImplPhaseEntity existingPhase : phaseRepository.findByImplementationProjectIdOrderBySortOrderAsc(projectId)) {
            phaseMap.put(existingPhase.getPhaseNumber(), existingPhase);
        }
        List<ImplPhaseEntity> newPhases = new ArrayList<>();
        for (ProjectControlCatalog.PhaseSeed ps : ProjectControlCatalog.phases()) {
            if (!phaseMap.containsKey(ps.phaseNumber())) {
                ImplPhaseEntity pe = new ImplPhaseEntity();
                pe.setId(UUID.randomUUID());
                pe.setImplementationProjectId(projectId);
                pe.setPhaseNumber(ps.phaseNumber());
                pe.setCode(ps.code());
                pe.setName(ps.name());
                pe.setDescription(ps.description());
                pe.setOwnerUserId(ownerUserId);
                pe.setTargetDate(today.plusDays(ps.dueDaysOffset()));
                pe.setSortOrder(ps.phaseNumber() + 1);
                pe.setCreatedAt(now);
                pe.setUpdatedAt(now);
                newPhases.add(pe);
                phaseMap.put(ps.phaseNumber(), pe);
            }
        }
        if (!newPhases.isEmpty()) {
            phaseRepository.saveAll(newPhases);
        }

        Map<String, ImplModuleEntity> moduleMap = new LinkedHashMap<>();
        for (ImplModuleEntity existingMod : moduleRepository.findByImplementationProjectIdOrderByCodeAsc(projectId)) {
            moduleMap.put(existingMod.getCode(), existingMod);
        }
        List<ImplModuleEntity> newModules = new ArrayList<>();
        for (ProjectControlCatalog.ModuleSeed ms : ProjectControlCatalog.modules()) {
            if (!moduleMap.containsKey(ms.code())) {
                ImplModuleEntity me = new ImplModuleEntity();
                me.setId(UUID.randomUUID());
                me.setImplementationProjectId(projectId);
                me.setCode(ms.code());
                me.setName(ms.name());
                me.setDescription(ms.description());
                me.setCreatedAt(now);
                newModules.add(me);
                moduleMap.put(ms.code(), me);
            }
        }
        if (!newModules.isEmpty()) {
            moduleRepository.saveAll(newModules);
        }

        Map<String, ImplTaskEntity> existingTasksByCode = new HashMap<>();
        for (ImplTaskEntity existingTask : taskRepository.findByImplementationProjectIdOrderByTaskCodeAsc(projectId)) {
            existingTasksByCode.put(existingTask.getTaskCode(), existingTask);
        }

        List<ImplTaskEntity> updatedTasks = new ArrayList<>();
        List<ImplTaskEntity> newTasks = new ArrayList<>();
        List<ImplTaskChecklistEntity> newCriteria = new ArrayList<>();
        for (ProjectControlCatalog.TaskSeed ts : ProjectControlCatalog.tasks()) {
            ImplTaskEntity existing = existingTasksByCode.get(ts.taskCode());
            if (existing != null) {
                if ("NOT_STARTED".equals(existing.getStatus()) && !"NOT_STARTED".equals(ts.status())) {
                    existing.setStatus(ts.status());
                    existing.setCompletionNotes(ts.completionNotes());
                    if ("COMPLETED".equals(ts.status())) {
                        existing.setCompletedAt(now);
                        existing.setCompletedBy(ownerUserId);
                        existing.setActualHours(existing.getEstimatedHours());
                    }
                    existing.setUpdatedAt(now);
                    updatedTasks.add(existing);
                }
                continue;
            }
            ImplPhaseEntity phase = phaseMap.get(ts.phaseNumber());
            ImplModuleEntity mod = moduleMap.get(ts.moduleCode());
            if (phase == null || mod == null) {
                continue;
            }
            boolean completed = "COMPLETED".equals(ts.status());
            ImplTaskEntity t = new ImplTaskEntity();
            t.setId(UUID.randomUUID());
            t.setImplementationProjectId(projectId);
            t.setOrganizationId(project.getOrganizationId());
            t.setPhaseId(phase.getId());
            t.setModuleId(mod.getId());
            t.setTaskCode(ts.taskCode());
            t.setTitle(ts.title());
            t.setDescription(ts.description());
            t.setPriority(ts.priority());
            t.setStatus(ts.status());
            t.setStartDate(today.plusDays(ts.dueDaysOffset() - 5));
            t.setDueDate(today.plusDays(ts.dueDaysOffset()));
            BigDecimal est = ProjectControlCatalog.defaultEstimatedHours(ts.priority());
            t.setEstimatedHours(est);
            t.setActualHours(completed ? est : BigDecimal.ZERO);
            t.setEvidenceRequired(ts.evidenceRequired());
            t.setCompletionNotes(ts.completionNotes());
            t.setCompletedAt(completed ? now : null);
            t.setCompletedBy(completed ? ownerUserId : null);
            t.setCreatedBy(ownerUserId);
            t.setUpdatedBy(ownerUserId);
            t.setCreatedAt(now);
            t.setUpdatedAt(now);
            newTasks.add(t);

            ImplTaskChecklistEntity c1 = new ImplTaskChecklistEntity();
            c1.setId(UUID.randomUUID());
            c1.setTaskId(t.getId());
            c1.setLabel("Backend validation, authorization & PostgreSQL persistence verified");
            c1.setCompleted(completed);
            c1.setCompletedBy(completed ? ownerUserId : null);
            c1.setCompletedAt(completed ? now : null);
            c1.setSortOrder(1);
            newCriteria.add(c1);
        }
        if (!updatedTasks.isEmpty()) {
            taskRepository.saveAll(updatedTasks);
        }
        if (!newTasks.isEmpty()) {
            taskRepository.saveAll(newTasks);
            checklistRepository.saveAll(newCriteria);
        }
    }
}
