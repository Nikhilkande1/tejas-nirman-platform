package com.tejasnirman.projectcontrol;

import com.tejasnirman.identity.UserEntity;
import com.tejasnirman.notification.NotificationService;
import com.tejasnirman.shared.DomainException;
import com.tejasnirman.shared.ErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.*;

@Service
public class ProjectControlPlanningService {
    private final ProjectControlAuthSupport authSupport;
    private final ProjectControlSeedService seedService;
    private final ProjectControlService coreService;
    private final ImplProjectRepository projectRepository;
    private final ImplPhaseRepository phaseRepository;
    private final ImplTaskRepository taskRepository;
    private final ImplMilestoneRepository milestoneRepository;
    private final ImplBlockerRepository blockerRepository;
    private final ImplRiskRepository riskRepository;
    private final ImplSprintRepository sprintRepository;
    private final ImplSprintTaskRepository sprintTaskRepository;
    private final ImplTestResultRepository testResultRepository;
    private final ImplReleaseGateRepository releaseGateRepository;
    private final NotificationService notificationService;

    public ProjectControlPlanningService(
            ProjectControlAuthSupport authSupport,
            ProjectControlSeedService seedService,
            ProjectControlService coreService,
            ImplProjectRepository projectRepository,
            ImplPhaseRepository phaseRepository,
            ImplTaskRepository taskRepository,
            ImplMilestoneRepository milestoneRepository,
            ImplBlockerRepository blockerRepository,
            ImplRiskRepository riskRepository,
            ImplSprintRepository sprintRepository,
            ImplSprintTaskRepository sprintTaskRepository,
            ImplTestResultRepository testResultRepository,
            ImplReleaseGateRepository releaseGateRepository,
            NotificationService notificationService
    ) {
        this.authSupport = authSupport;
        this.seedService = seedService;
        this.coreService = coreService;
        this.projectRepository = projectRepository;
        this.phaseRepository = phaseRepository;
        this.taskRepository = taskRepository;
        this.milestoneRepository = milestoneRepository;
        this.blockerRepository = blockerRepository;
        this.riskRepository = riskRepository;
        this.sprintRepository = sprintRepository;
        this.sprintTaskRepository = sprintTaskRepository;
        this.testResultRepository = testResultRepository;
        this.releaseGateRepository = releaseGateRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public ProjectControlDtos.MilestoneView createMilestone(
            UUID actorUserId, String actorEmail, UUID orgId,
            ProjectControlDtos.CreateMilestoneRequest req, String ipAddress
    ) {
        authSupport.requireManageAccess(actorUserId, orgId);
        ImplProjectEntity project = seedService.ensureProvisioned(orgId, actorUserId, actorEmail);
        ImplPhaseEntity phase = phaseRepository.findById(req.phaseId())
                .filter(p -> p.getImplementationProjectId().equals(project.getId()))
                .orElseThrow(() -> new DomainException(ErrorCode.VALIDATION_FAILED, "Invalid implementation phase"));

        OffsetDateTime now = OffsetDateTime.now();
        ImplMilestoneEntity m = new ImplMilestoneEntity();
        m.setId(UUID.randomUUID());
        m.setImplementationProjectId(project.getId());
        m.setPhaseId(phase.getId());
        m.setTitle(req.title().trim());
        m.setDescription(req.description() != null ? req.description().trim() : null);
        m.setDueDate(req.dueDate());
        m.setStatus("PLANNED");
        m.setOwnerUserId(req.ownerUserId() != null ? req.ownerUserId() : actorUserId);
        m.setCreatedBy(actorUserId);
        m.setUpdatedBy(actorUserId);
        m.setCreatedAt(now);
        m.setUpdatedAt(now);
        milestoneRepository.save(m);

        coreService.recalculateMilestoneReadiness(project.getId(), phase.getId(), actorUserId, now);
        coreService.recordActivity(orgId, project.getId(), null, actorUserId, actorEmail,
                "IMPL_MILESTONE_CREATED", "Created milestone: " + m.getTitle(),
                Map.of("milestoneId", m.getId().toString()), ipAddress);

        Map<UUID, UserEntity> userMap = coreService.loadOrgUsersMap(orgId);
        UserEntity owner = m.getOwnerUserId() != null ? userMap.get(m.getOwnerUserId()) : null;
        return new ProjectControlDtos.MilestoneView(
                m.getId(), phase.getId(), phase.getPhaseNumber(), phase.getName(),
                m.getTitle(), m.getDescription(), m.getDueDate(), m.getStatus(),
                m.getOwnerUserId(), owner != null ? owner.getFullName() : "Owner", m.getAchievedAt()
        );
    }

    @Transactional
    public ProjectControlDtos.MilestoneView markMilestoneAchieved(
            UUID actorUserId, String actorEmail, UUID orgId, UUID milestoneId, String ipAddress
    ) {
        authSupport.requireManageAccess(actorUserId, orgId);
        ImplProjectEntity project = seedService.ensureProvisioned(orgId, actorUserId, actorEmail);
        ImplMilestoneEntity m = milestoneRepository.findByIdAndImplementationProjectId(milestoneId, project.getId())
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Milestone not found"));

        OffsetDateTime now = OffsetDateTime.now();
        m.setStatus("ACHIEVED");
        m.setAchievedAt(now);
        m.setUpdatedBy(actorUserId);
        m.setUpdatedAt(now);
        milestoneRepository.save(m);

        coreService.recordActivity(orgId, project.getId(), null, actorUserId, actorEmail,
                "IMPL_MILESTONE_ACHIEVED", "Achieved milestone: " + m.getTitle(),
                Map.of("milestoneId", m.getId().toString()), ipAddress);

        ImplPhaseEntity phase = phaseRepository.findById(m.getPhaseId()).orElse(null);
        return new ProjectControlDtos.MilestoneView(
                m.getId(), m.getPhaseId(), phase != null ? phase.getPhaseNumber() : 0,
                phase != null ? phase.getName() : "Phase",
                m.getTitle(), m.getDescription(), m.getDueDate(), m.getStatus(),
                m.getOwnerUserId(), "Owner", m.getAchievedAt()
        );
    }

    @Transactional
    public ProjectControlDtos.BlockerView createBlocker(
            UUID actorUserId, String actorEmail, UUID orgId,
            ProjectControlDtos.CreateBlockerRequest req, String ipAddress
    ) {
        authSupport.requireManageAccess(actorUserId, orgId);
        ImplProjectEntity project = seedService.ensureProvisioned(orgId, actorUserId, actorEmail);

        ImplTaskEntity linkedTask = null;
        if (req.taskId() != null) {
            linkedTask = taskRepository.findByIdAndOrganizationId(req.taskId(), orgId)
                    .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Linked task not found"));
        }

        OffsetDateTime now = OffsetDateTime.now();
        ImplBlockerEntity b = new ImplBlockerEntity();
        b.setId(UUID.randomUUID());
        b.setImplementationProjectId(project.getId());
        b.setTaskId(linkedTask != null ? linkedTask.getId() : null);
        b.setTitle(req.title().trim());
        b.setDescription(req.description().trim());
        b.setSeverity(req.severity());
        b.setStatus("OPEN");
        b.setOwnerUserId(req.ownerUserId() != null ? req.ownerUserId() : project.getOwnerUserId());
        b.setReportedBy(actorUserId);
        b.setCreatedAt(now);
        b.setUpdatedAt(now);
        blockerRepository.save(b);

        if ("CRITICAL".equals(b.getSeverity())) {
            notificationService.notifyInApp(
                    project.getOwnerUserId(), orgId,
                    "Critical Blocker Flagged: " + b.getTitle(),
                    b.getDescription(),
                    "/app/project-control"
            );
        }

        coreService.recordActivity(orgId, project.getId(), b.getTaskId(), actorUserId, actorEmail,
                "IMPL_BLOCKER_REPORTED", "Flagged " + b.getSeverity() + " blocker: " + b.getTitle(),
                Map.of("blockerId", b.getId().toString(), "severity", b.getSeverity()), ipAddress);

        return new ProjectControlDtos.BlockerView(
                b.getId(), b.getTaskId(),
                linkedTask != null ? linkedTask.getTaskCode() : null,
                linkedTask != null ? linkedTask.getTitle() : null,
                b.getTitle(), b.getDescription(), b.getSeverity(), b.getStatus(),
                b.getOwnerUserId(), "Owner", b.getResolvedAt(), b.getCreatedAt()
        );
    }

    @Transactional
    public ProjectControlDtos.BlockerView updateBlockerStatus(
            UUID actorUserId, String actorEmail, UUID orgId, UUID blockerId,
            ProjectControlDtos.UpdateBlockerStatusRequest req, String ipAddress
    ) {
        authSupport.requireManageAccess(actorUserId, orgId);
        ImplProjectEntity project = seedService.ensureProvisioned(orgId, actorUserId, actorEmail);
        ImplBlockerEntity b = blockerRepository.findByIdAndImplementationProjectId(blockerId, project.getId())
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Blocker not found"));

        OffsetDateTime now = OffsetDateTime.now();
        b.setStatus(req.status());
        b.setResolvedAt("RESOLVED".equals(req.status()) ? now : null);
        b.setUpdatedAt(now);
        blockerRepository.save(b);

        coreService.recordActivity(orgId, project.getId(), b.getTaskId(), actorUserId, actorEmail,
                "IMPL_BLOCKER_UPDATED", "Blocker \"" + b.getTitle() + "\" marked " + b.getStatus(),
                Map.of("blockerId", b.getId().toString(), "status", b.getStatus()), ipAddress);

        ImplTaskEntity t = b.getTaskId() != null ? taskRepository.findById(b.getTaskId()).orElse(null) : null;
        return new ProjectControlDtos.BlockerView(
                b.getId(), b.getTaskId(), t != null ? t.getTaskCode() : null, t != null ? t.getTitle() : null,
                b.getTitle(), b.getDescription(), b.getSeverity(), b.getStatus(),
                b.getOwnerUserId(), "Owner", b.getResolvedAt(), b.getCreatedAt()
        );
    }

    @Transactional
    public ProjectControlDtos.RiskView createRisk(
            UUID actorUserId, String actorEmail, UUID orgId,
            ProjectControlDtos.CreateRiskRequest req, String ipAddress
    ) {
        authSupport.requireManageAccess(actorUserId, orgId);
        ImplProjectEntity project = seedService.ensureProvisioned(orgId, actorUserId, actorEmail);
        OffsetDateTime now = OffsetDateTime.now();
        ImplRiskEntity r = new ImplRiskEntity();
        r.setId(UUID.randomUUID());
        r.setImplementationProjectId(project.getId());
        r.setPhaseId(req.phaseId());
        r.setTitle(req.title().trim());
        r.setDescription(req.description().trim());
        r.setLikelihood(req.likelihood());
        r.setImpact(req.impact());
        r.setMitigationPlan(req.mitigationPlan().trim());
        r.setStatus("IDENTIFIED");
        r.setOwnerUserId(req.ownerUserId() != null ? req.ownerUserId() : project.getOwnerUserId());
        r.setCreatedBy(actorUserId);
        r.setCreatedAt(now);
        r.setUpdatedAt(now);
        riskRepository.save(r);

        coreService.recordActivity(orgId, project.getId(), null, actorUserId, actorEmail,
                "IMPL_RISK_CREATED", "Logged risk: " + r.getTitle(),
                Map.of("riskId", r.getId().toString()), ipAddress);

        return new ProjectControlDtos.RiskView(
                r.getId(), r.getPhaseId(), "Cross-Phase", r.getTitle(), r.getDescription(),
                r.getLikelihood(), r.getImpact(), r.getMitigationPlan(), r.getStatus(),
                r.getOwnerUserId(), "Owner", r.getCreatedAt()
        );
    }

    @Transactional
    public ProjectControlDtos.SprintView createSprint(
            UUID actorUserId, String actorEmail, UUID orgId,
            ProjectControlDtos.CreateSprintRequest req, String ipAddress
    ) {
        authSupport.requireManageAccess(actorUserId, orgId);
        ImplProjectEntity project = seedService.ensureProvisioned(orgId, actorUserId, actorEmail);
        ImplSprintEntity s = new ImplSprintEntity();
        s.setId(UUID.randomUUID());
        s.setImplementationProjectId(project.getId());
        s.setName(req.name().trim());
        s.setGoal(req.goal() != null ? req.goal().trim() : null);
        s.setStartDate(req.startDate());
        s.setEndDate(req.endDate());
        s.setStatus("PLANNED");
        s.setCreatedBy(actorUserId);
        s.setCreatedAt(OffsetDateTime.now());
        sprintRepository.save(s);

        List<UUID> attached = new ArrayList<>();
        if (req.taskIds() != null && !req.taskIds().isEmpty()) {
            for (ImplTaskEntity t : taskRepository.findByIdInAndOrganizationId(req.taskIds(), orgId)) {
                ImplSprintTaskEntity st = new ImplSprintTaskEntity();
                st.setSprintId(s.getId());
                st.setTaskId(t.getId());
                sprintTaskRepository.save(st);
                attached.add(t.getId());
            }
        }
        coreService.recordActivity(orgId, project.getId(), null, actorUserId, actorEmail,
                "IMPL_SPRINT_CREATED", "Created sprint: " + s.getName(),
                Map.of("sprintId", s.getId().toString()), ipAddress);

        return new ProjectControlDtos.SprintView(s.getId(), s.getName(), s.getGoal(), s.getStartDate(), s.getEndDate(), s.getStatus(), attached);
    }

    @Transactional
    public ProjectControlDtos.TestResultView recordTestResult(
            UUID actorUserId, String actorEmail, UUID orgId,
            ProjectControlDtos.RecordTestResultRequest req, String ipAddress
    ) {
        authSupport.requireManageAccess(actorUserId, orgId);
        ImplProjectEntity project = seedService.ensureProvisioned(orgId, actorUserId, actorEmail);
        ImplTestResultEntity tr = new ImplTestResultEntity();
        tr.setId(UUID.randomUUID());
        tr.setImplementationProjectId(project.getId());
        tr.setPhaseId(req.phaseId());
        tr.setSuiteName(req.suiteName().trim());
        tr.setTestCategory(req.testCategory());
        tr.setTotalCases(req.totalCases());
        tr.setPassedCases(req.passedCases());
        tr.setFailedCases(req.failedCases());
        tr.setPendingCases(req.pendingCases());
        tr.setCoveragePercent(req.coveragePercent());
        tr.setStatus(req.status());
        tr.setExecutedBy(actorUserId);
        tr.setExecutedAt(OffsetDateTime.now());
        tr.setNotes(req.notes() != null ? req.notes().trim() : null);
        testResultRepository.save(tr);

        coreService.recordActivity(orgId, project.getId(), null, actorUserId, actorEmail,
                "IMPL_QA_RESULT_RECORDED", "Recorded QA run: " + tr.getSuiteName() + " (" + tr.getStatus() + ")",
                Map.of("testResultId", tr.getId().toString(), "status", tr.getStatus()), ipAddress);

        return new ProjectControlDtos.TestResultView(
                tr.getId(), tr.getPhaseId(), "Platform-Wide", tr.getSuiteName(), tr.getTestCategory(),
                tr.getTotalCases(), tr.getPassedCases(), tr.getFailedCases(), tr.getPendingCases(),
                tr.getCoveragePercent(), tr.getStatus(), tr.getExecutedAt(), tr.getNotes()
        );
    }

    @Transactional
    public ProjectControlDtos.ReleaseGateView updateReleaseGate(
            UUID actorUserId, String actorEmail, UUID orgId, UUID gateId,
            ProjectControlDtos.UpdateReleaseGateRequest req, String ipAddress
    ) {
        if (!authSupport.canOverrideCompletionGate(actorUserId, orgId)) {
            throw new DomainException(ErrorCode.PERMISSION_DENIED, "Only Project Owner, Project Director, or Platform Admin can decide release gates");
        }
        ImplProjectEntity project = seedService.ensureProvisioned(orgId, actorUserId, actorEmail);
        ImplReleaseGateEntity gate = releaseGateRepository.findByIdAndImplementationProjectId(gateId, project.getId())
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Release gate not found"));

        OffsetDateTime now = OffsetDateTime.now();
        gate.setStatus(req.status());
        gate.setApprovedBy("APPROVED".equals(req.status()) ? actorUserId : null);
        gate.setApprovedAt("APPROVED".equals(req.status()) ? now : null);
        if (req.notes() != null) gate.setNotes(req.notes().trim());
        gate.setUpdatedAt(now);
        releaseGateRepository.save(gate);

        coreService.recordActivity(orgId, project.getId(), null, actorUserId, actorEmail,
                "IMPL_RELEASE_GATE_UPDATED", "Release gate " + gate.getGateCode() + " marked " + gate.getStatus(),
                Map.of("gateCode", gate.getGateCode(), "status", gate.getStatus()), ipAddress);

        return new ProjectControlDtos.ReleaseGateView(
                gate.getId(), gate.getGateCode(), gate.getTitle(), gate.getCategory(), gate.getStatus(),
                gate.getApprovedBy(), actorEmail, gate.getApprovedAt(), gate.getNotes(), gate.getUpdatedAt()
        );
    }

    @Transactional
    public ProjectControlDtos.ProjectSummaryView updateSettings(
            UUID actorUserId, String actorEmail, UUID orgId,
            ProjectControlDtos.UpdateProjectSettingsRequest req, String ipAddress
    ) {
        authSupport.requireManageAccess(actorUserId, orgId);
        ImplProjectEntity project = seedService.ensureProvisioned(orgId, actorUserId, actorEmail);
        project.setTitle(req.title().trim());
        project.setDescription(req.description() != null ? req.description().trim() : null);
        project.setStatus(req.status());
        project.setTargetReleaseDate(req.targetReleaseDate());
        project.setOwnerUserId(req.ownerUserId());
        project.setUpdatedBy(actorUserId);
        project.setUpdatedAt(OffsetDateTime.now());
        projectRepository.save(project);

        coreService.recordActivity(orgId, project.getId(), null, actorUserId, actorEmail,
                "IMPL_SETTINGS_UPDATED", "Updated Project Control Center settings",
                Map.of("status", project.getStatus()), ipAddress);

        return new ProjectControlDtos.ProjectSummaryView(
                project.getId(), project.getCode(), project.getTitle(), project.getDescription(),
                project.getStatus(), project.getTargetReleaseDate(), project.getOwnerUserId(), "Owner"
        );
    }
}
