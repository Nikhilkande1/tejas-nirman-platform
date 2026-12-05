package com.tejasnirman.projectcontrol;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tejasnirman.audit.AuditService;
import com.tejasnirman.document.FileEntity;
import com.tejasnirman.document.FileRepository;
import com.tejasnirman.identity.UserEntity;
import com.tejasnirman.identity.UserRepository;
import com.tejasnirman.notification.NotificationService;
import com.tejasnirman.organization.OrganizationMembershipEntity;
import com.tejasnirman.organization.OrganizationMembershipRepository;
import com.tejasnirman.shared.DomainException;
import com.tejasnirman.shared.ErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProjectControlService {
    private final ProjectControlAuthSupport authSupport;
    private final ProjectControlSeedService seedService;
    private final ImplProjectRepository projectRepository;
    private final ImplPhaseRepository phaseRepository;
    private final ImplModuleRepository moduleRepository;
    private final ImplTaskRepository taskRepository;
    private final ImplTaskDependencyRepository dependencyRepository;
    private final ImplTaskAssigneeRepository assigneeRepository;
    private final ImplTaskCommentRepository commentRepository;
    private final ImplTaskAttachmentRepository attachmentRepository;
    private final ImplTaskChecklistRepository checklistRepository;
    private final ImplMilestoneRepository milestoneRepository;
    private final ImplBlockerRepository blockerRepository;
    private final ImplRiskRepository riskRepository;
    private final ImplActivityEventRepository activityRepository;
    private final ImplSprintRepository sprintRepository;
    private final ImplSprintTaskRepository sprintTaskRepository;
    private final ImplTestResultRepository testResultRepository;
    private final ImplReleaseGateRepository releaseGateRepository;
    private final OrganizationMembershipRepository membershipRepository;
    private final UserRepository userRepository;
    private final FileRepository fileRepository;
    private final NotificationService notificationService;
    private final AuditService auditService;
    private final ObjectMapper objectMapper;

    public ProjectControlService(
            ProjectControlAuthSupport authSupport,
            ProjectControlSeedService seedService,
            ImplProjectRepository projectRepository,
            ImplPhaseRepository phaseRepository,
            ImplModuleRepository moduleRepository,
            ImplTaskRepository taskRepository,
            ImplTaskDependencyRepository dependencyRepository,
            ImplTaskAssigneeRepository assigneeRepository,
            ImplTaskCommentRepository commentRepository,
            ImplTaskAttachmentRepository attachmentRepository,
            ImplTaskChecklistRepository checklistRepository,
            ImplMilestoneRepository milestoneRepository,
            ImplBlockerRepository blockerRepository,
            ImplRiskRepository riskRepository,
            ImplActivityEventRepository activityRepository,
            ImplSprintRepository sprintRepository,
            ImplSprintTaskRepository sprintTaskRepository,
            ImplTestResultRepository testResultRepository,
            ImplReleaseGateRepository releaseGateRepository,
            OrganizationMembershipRepository membershipRepository,
            UserRepository userRepository,
            FileRepository fileRepository,
            NotificationService notificationService,
            AuditService auditService,
            ObjectMapper objectMapper
    ) {
        this.authSupport = authSupport;
        this.seedService = seedService;
        this.projectRepository = projectRepository;
        this.phaseRepository = phaseRepository;
        this.moduleRepository = moduleRepository;
        this.taskRepository = taskRepository;
        this.dependencyRepository = dependencyRepository;
        this.assigneeRepository = assigneeRepository;
        this.commentRepository = commentRepository;
        this.attachmentRepository = attachmentRepository;
        this.checklistRepository = checklistRepository;
        this.milestoneRepository = milestoneRepository;
        this.blockerRepository = blockerRepository;
        this.riskRepository = riskRepository;
        this.activityRepository = activityRepository;
        this.sprintRepository = sprintRepository;
        this.sprintTaskRepository = sprintTaskRepository;
        this.testResultRepository = testResultRepository;
        this.releaseGateRepository = releaseGateRepository;
        this.membershipRepository = membershipRepository;
        this.userRepository = userRepository;
        this.fileRepository = fileRepository;
        this.notificationService = notificationService;
        this.auditService = auditService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public ProjectControlDtos.ProjectControlDashboardView getDashboard(UUID actorUserId, String actorEmail, UUID orgId) {
        authSupport.requireReadAccess(actorUserId, orgId);
        ImplProjectEntity project = seedService.ensureProvisioned(orgId, actorUserId, actorEmail);

        List<ImplPhaseEntity> phases = phaseRepository.findByImplementationProjectIdOrderBySortOrderAsc(project.getId());
        List<ImplModuleEntity> modules = moduleRepository.findByImplementationProjectIdOrderByCodeAsc(project.getId());
        List<ImplTaskEntity> tasks = taskRepository.findByImplementationProjectIdOrderByTaskCodeAsc(project.getId());
        List<ImplMilestoneEntity> milestones = milestoneRepository.findByImplementationProjectIdOrderByDueDateAsc(project.getId());
        List<ImplBlockerEntity> blockers = blockerRepository.findByImplementationProjectIdOrderByCreatedAtDesc(project.getId());
        List<ImplRiskEntity> risks = riskRepository.findByImplementationProjectIdOrderByCreatedAtDesc(project.getId());
        List<ImplSprintEntity> sprints = sprintRepository.findByImplementationProjectIdOrderByStartDateAsc(project.getId());
        List<ImplTestResultEntity> testResults = testResultRepository.findByImplementationProjectIdOrderByExecutedAtDesc(project.getId());
        List<ImplReleaseGateEntity> gates = releaseGateRepository.findByImplementationProjectIdOrderByGateCodeAsc(project.getId());
        List<ImplActivityEventEntity> activities = activityRepository.findTop100ByImplementationProjectIdOrderByCreatedAtDesc(project.getId());

        Map<UUID, UserEntity> userMap = loadOrgUsersMap(orgId);
        List<OrganizationMembershipEntity> memberships = membershipRepository.findByOrganizationIdAndStatusOrderByJoinedAtAsc(orgId, "ACTIVE");
        List<ProjectControlDtos.UserRefView> assignableMembers = memberships.stream()
                .map(m -> userMap.get(m.getUserId()))
                .filter(Objects::nonNull)
                .map(u -> new ProjectControlDtos.UserRefView(u.getId(), u.getFullName(), u.getEmail()))
                .toList();

        int total = tasks.size();
        int completed = 0;
        int inProgress = 0;
        int notStarted = 0;
        int blocked = 0;
        int inReview = 0;
        int overdue = 0;
        int critical = 0;
        LocalDate today = LocalDate.now();

        Map<UUID, List<ImplTaskEntity>> tasksByPhase = new HashMap<>();
        for (ImplTaskEntity t : tasks) {
            tasksByPhase.computeIfAbsent(t.getPhaseId(), k -> new ArrayList<>()).add(t);
            switch (t.getStatus()) {
                case "COMPLETED" -> completed++;
                case "IN_PROGRESS" -> inProgress++;
                case "BLOCKED" -> blocked++;
                case "IN_REVIEW" -> inReview++;
                default -> notStarted++;
            }
            if (t.getDueDate() != null && t.getDueDate().isBefore(today) && !"COMPLETED".equals(t.getStatus())) {
                overdue++;
            }
            if ("CRITICAL".equals(t.getPriority()) && !"COMPLETED".equals(t.getStatus())) {
                critical++;
            }
        }

        int overallPercent = total == 0 ? 0 : (int) Math.round((completed * 100.0) / total);
        Map<String, Integer> statusDist = new LinkedHashMap<>();
        statusDist.put("NOT_STARTED", notStarted);
        statusDist.put("IN_PROGRESS", inProgress);
        statusDist.put("BLOCKED", blocked);
        statusDist.put("IN_REVIEW", inReview);
        statusDist.put("COMPLETED", completed);

        List<ProjectControlDtos.PhaseSummaryView> phaseViews = new ArrayList<>();
        String currentPhaseName = phases.isEmpty() ? "Phase 0" : phases.get(phases.size() - 1).getName();
        boolean foundCurrent = false;
        Map<UUID, ImplPhaseEntity> phaseMap = new HashMap<>();

        for (ImplPhaseEntity p : phases) {
            phaseMap.put(p.getId(), p);
            List<ImplTaskEntity> pt = tasksByPhase.getOrDefault(p.getId(), List.of());
            int pTotal = pt.size();
            int pDone = (int) pt.stream().filter(t -> "COMPLETED".equals(t.getStatus())).count();
            int pBlocked = (int) pt.stream().filter(t -> "BLOCKED".equals(t.getStatus())).count();
            int pCrit = (int) pt.stream().filter(t -> "CRITICAL".equals(t.getPriority()) && !"COMPLETED".equals(t.getStatus())).count();
            int pPct = pTotal == 0 ? 0 : (int) Math.round((pDone * 100.0) / pTotal);
            if (!foundCurrent && pPct < 100) {
                currentPhaseName = p.getName();
                foundCurrent = true;
            }
            UserEntity owner = p.getOwnerUserId() != null ? userMap.get(p.getOwnerUserId()) : null;
            phaseViews.add(new ProjectControlDtos.PhaseSummaryView(
                    p.getId(), p.getPhaseNumber(), p.getCode(), p.getName(), p.getDescription(),
                    p.getOwnerUserId(), owner != null ? owner.getFullName() : "Project Owner",
                    p.getTargetDate(), pTotal, pDone, pBlocked, pCrit, pPct
            ));
        }

        List<ProjectControlDtos.MilestoneView> milestoneViews = milestones.stream()
                .map(m -> toMilestoneView(m, phaseMap, userMap))
                .toList();
        ProjectControlDtos.MilestoneView nextMilestone = milestoneViews.stream()
                .filter(m -> !"ACHIEVED".equals(m.status()))
                .findFirst()
                .orElse(milestoneViews.isEmpty() ? null : milestoneViews.get(milestoneViews.size() - 1));

        Map<UUID, ImplTaskEntity> taskMap = tasks.stream().collect(Collectors.toMap(ImplTaskEntity::getId, t -> t));
        int openBlockersCount = (int) blockers.stream().filter(b -> !"RESOLVED".equals(b.getStatus())).count();
        List<ProjectControlDtos.BlockerView> blockerViews = blockers.stream()
                .map(b -> toBlockerView(b, taskMap, userMap))
                .toList();

        List<ProjectControlDtos.RiskView> riskViews = risks.stream()
                .map(r -> toRiskView(r, phaseMap, userMap))
                .toList();

        List<UUID> sprintIds = sprints.stream().map(ImplSprintEntity::getId).toList();
        Map<UUID, List<UUID>> taskIdsBySprint = new HashMap<>();
        if (!sprintIds.isEmpty()) {
            for (ImplSprintTaskEntity st : sprintTaskRepository.findBySprintIdIn(sprintIds)) {
                taskIdsBySprint.computeIfAbsent(st.getSprintId(), k -> new ArrayList<>()).add(st.getTaskId());
            }
        }
        List<ProjectControlDtos.SprintView> sprintViews = sprints.stream()
                .map(s -> new ProjectControlDtos.SprintView(
                        s.getId(), s.getName(), s.getGoal(), s.getStartDate(), s.getEndDate(),
                        s.getStatus(), taskIdsBySprint.getOrDefault(s.getId(), List.of())
                ))
                .toList();

        List<ProjectControlDtos.TestResultView> testViews = testResults.stream()
                .map(tr -> new ProjectControlDtos.TestResultView(
                        tr.getId(), tr.getPhaseId(),
                        tr.getPhaseId() != null && phaseMap.containsKey(tr.getPhaseId()) ? phaseMap.get(tr.getPhaseId()).getName() : "Platform-Wide",
                        tr.getSuiteName(), tr.getTestCategory(), tr.getTotalCases(), tr.getPassedCases(),
                        tr.getFailedCases(), tr.getPendingCases(), tr.getCoveragePercent(),
                        tr.getStatus(), tr.getExecutedAt(), tr.getNotes()
                ))
                .toList();

        List<ProjectControlDtos.ReleaseGateView> gateViews = gates.stream()
                .map(g -> {
                    UserEntity appr = g.getApprovedBy() != null ? userMap.get(g.getApprovedBy()) : null;
                    return new ProjectControlDtos.ReleaseGateView(
                            g.getId(), g.getGateCode(), g.getTitle(), g.getCategory(), g.getStatus(),
                            g.getApprovedBy(), appr != null ? appr.getFullName() : null,
                            g.getApprovedAt(), g.getNotes(), g.getUpdatedAt()
                    );
                })
                .toList();

        List<ProjectControlDtos.ActivityEventView> actViews = activities.stream()
                .map(a -> new ProjectControlDtos.ActivityEventView(
                        a.getId(), a.getTaskId(), a.getActorUserId(), a.getActorEmail(),
                        a.getAction(), a.getSummary(), a.getCreatedAt()
                ))
                .toList();

        UserEntity projOwner = userMap.get(project.getOwnerUserId());
        ProjectControlDtos.ProjectSummaryView projView = new ProjectControlDtos.ProjectSummaryView(
                project.getId(), project.getCode(), project.getTitle(), project.getDescription(),
                project.getStatus(), project.getTargetReleaseDate(), project.getOwnerUserId(),
                projOwner != null ? projOwner.getFullName() : "Owner"
        );

        return new ProjectControlDtos.ProjectControlDashboardView(
                projView, overallPercent, total, completed, inProgress, notStarted, blocked, inReview,
                overdue, critical, openBlockersCount, currentPhaseName, nextMilestone, statusDist,
                phaseViews,
                modules.stream().map(m -> new ProjectControlDtos.ModuleView(m.getId(), m.getCode(), m.getName(), m.getDescription())).toList(),
                assignableMembers, milestoneViews, blockerViews, riskViews, sprintViews, testViews, gateViews, actViews
        );
    }

    @Transactional
    public List<ProjectControlDtos.TaskSummaryView> listTasks(UUID actorUserId, String actorEmail, UUID orgId) {
        authSupport.requireReadAccess(actorUserId, orgId);
        ImplProjectEntity project = seedService.ensureProvisioned(orgId, actorUserId, actorEmail);

        List<ImplTaskEntity> tasks = taskRepository.findByImplementationProjectIdOrderByTaskCodeAsc(project.getId());
        if (tasks.isEmpty()) return List.of();

        Map<UUID, ImplPhaseEntity> phaseMap = phaseRepository.findByImplementationProjectIdOrderBySortOrderAsc(project.getId())
                .stream().collect(Collectors.toMap(ImplPhaseEntity::getId, p -> p));
        Map<UUID, ImplModuleEntity> moduleMap = moduleRepository.findByImplementationProjectIdOrderByCodeAsc(project.getId())
                .stream().collect(Collectors.toMap(ImplModuleEntity::getId, m -> m));
        Map<UUID, ImplTaskEntity> taskMap = tasks.stream().collect(Collectors.toMap(ImplTaskEntity::getId, t -> t));
        Map<UUID, UserEntity> userMap = loadOrgUsersMap(orgId);

        List<UUID> taskIds = tasks.stream().map(ImplTaskEntity::getId).toList();
        Map<UUID, List<ImplTaskAssigneeEntity>> assigneesByTask = new HashMap<>();
        for (ImplTaskAssigneeEntity a : assigneeRepository.findByTaskIdIn(taskIds)) {
            assigneesByTask.computeIfAbsent(a.getTaskId(), k -> new ArrayList<>()).add(a);
        }

        Map<UUID, List<ImplTaskDependencyEntity>> depsByTask = new HashMap<>();
        for (ImplTaskDependencyEntity d : dependencyRepository.findByTaskIdIn(taskIds)) {
            depsByTask.computeIfAbsent(d.getTaskId(), k -> new ArrayList<>()).add(d);
        }

        Map<UUID, List<ImplTaskChecklistEntity>> criteriaByTask = new HashMap<>();
        for (ImplTaskChecklistEntity c : checklistRepository.findByTaskIdIn(taskIds)) {
            criteriaByTask.computeIfAbsent(c.getTaskId(), k -> new ArrayList<>()).add(c);
        }

        Map<UUID, List<UUID>> sprintsByTask = new HashMap<>();
        List<ImplSprintEntity> sprints = sprintRepository.findByImplementationProjectIdOrderByStartDateAsc(project.getId());
        if (!sprints.isEmpty()) {
            for (ImplSprintTaskEntity st : sprintTaskRepository.findBySprintIdIn(sprints.stream().map(ImplSprintEntity::getId).toList())) {
                sprintsByTask.computeIfAbsent(st.getTaskId(), k -> new ArrayList<>()).add(st.getSprintId());
            }
        }

        LocalDate today = LocalDate.now();
        return tasks.stream()
                .map(t -> toTaskSummary(
                        t, phaseMap, moduleMap, taskMap, userMap,
                        assigneesByTask.getOrDefault(t.getId(), List.of()),
                        depsByTask.getOrDefault(t.getId(), List.of()),
                        criteriaByTask.getOrDefault(t.getId(), List.of()),
                        (int) attachmentRepository.countByTaskId(t.getId()),
                        sprintsByTask.getOrDefault(t.getId(), List.of()),
                        today
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public ProjectControlDtos.TaskDetailView getTaskDetail(UUID actorUserId, UUID orgId, UUID taskId) {
        authSupport.requireReadAccess(actorUserId, orgId);
        ImplTaskEntity task = taskRepository.findByIdAndOrganizationId(taskId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Checklist task not found"));
        return loadTaskDetail(orgId, task);
    }

    @Transactional
    public ProjectControlDtos.TaskDetailView createTask(
            UUID actorUserId, String actorEmail, UUID orgId,
            ProjectControlDtos.CreateTaskRequest req, String ipAddress
    ) {
        authSupport.requireManageAccess(actorUserId, orgId);
        ImplProjectEntity project = seedService.ensureProvisioned(orgId, actorUserId, actorEmail);

        ImplPhaseEntity phase = phaseRepository.findById(req.phaseId())
                .filter(p -> p.getImplementationProjectId().equals(project.getId()))
                .orElseThrow(() -> new DomainException(ErrorCode.VALIDATION_FAILED, "Invalid implementation phase"));
        ImplModuleEntity mod = moduleRepository.findById(req.moduleId())
                .filter(m -> m.getImplementationProjectId().equals(project.getId()))
                .orElseThrow(() -> new DomainException(ErrorCode.VALIDATION_FAILED, "Invalid implementation module"));

        long seq = taskRepository.countByImplementationProjectId(project.getId()) + 1;
        OffsetDateTime now = OffsetDateTime.now();

        ImplTaskEntity task = new ImplTaskEntity();
        task.setId(UUID.randomUUID());
        task.setImplementationProjectId(project.getId());
        task.setOrganizationId(orgId);
        task.setPhaseId(phase.getId());
        task.setModuleId(mod.getId());
        task.setTaskCode(String.format("TN-P%d-%03d", phase.getPhaseNumber(), seq));
        task.setTitle(req.title().trim());
        task.setDescription(req.description().trim());
        task.setPriority(req.priority());
        task.setStatus("NOT_STARTED");
        task.setStartDate(req.startDate() != null ? req.startDate() : LocalDate.now());
        task.setDueDate(req.dueDate() != null ? req.dueDate() : LocalDate.now().plusDays(7));
        task.setEstimatedHours(req.estimatedHours() != null ? req.estimatedHours() : new BigDecimal("4.00"));
        task.setActualHours(BigDecimal.ZERO);
        task.setEvidenceRequired(Boolean.TRUE.equals(req.evidenceRequired()));
        task.setCreatedBy(actorUserId);
        task.setUpdatedBy(actorUserId);
        task.setCreatedAt(now);
        task.setUpdatedAt(now);
        taskRepository.save(task);

        if (req.assigneeUserIds() != null && !req.assigneeUserIds().isEmpty()) {
            applyAssignees(orgId, task, req.assigneeUserIds(), actorUserId, now);
        }
        if (req.dependsOnTaskIds() != null) {
            for (UUID depId : req.dependsOnTaskIds()) {
                addDependencyInternal(orgId, task, depId, actorUserId, now);
            }
        }
        if (req.acceptanceCriteria() != null && !req.acceptanceCriteria().isEmpty()) {
            int order = 1;
            for (String label : req.acceptanceCriteria()) {
                if (label != null && !label.isBlank()) {
                    ImplTaskChecklistEntity c = new ImplTaskChecklistEntity();
                    c.setId(UUID.randomUUID());
                    c.setTaskId(task.getId());
                    c.setLabel(label.trim());
                    c.setCompleted(false);
                    c.setSortOrder(order++);
                    checklistRepository.save(c);
                }
            }
        }

        recalculateMilestoneReadiness(project.getId(), phase.getId(), actorUserId, now);
        recordActivity(orgId, project.getId(), task.getId(), actorUserId, actorEmail,
                "IMPL_TASK_CREATED", "Created task " + task.getTaskCode() + ": " + task.getTitle(),
                Map.of("taskCode", task.getTaskCode(), "priority", task.getPriority()), ipAddress);

        return loadTaskDetail(orgId, task);
    }

    @Transactional
    public ProjectControlDtos.TaskDetailView updateTask(
            UUID actorUserId, String actorEmail, UUID orgId, UUID taskId,
            ProjectControlDtos.UpdateTaskRequest req, String ipAddress
    ) {
        authSupport.requireManageAccess(actorUserId, orgId);
        ImplTaskEntity task = taskRepository.findByIdAndOrganizationId(taskId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Checklist task not found"));

        OffsetDateTime now = OffsetDateTime.now();
        String previousStatus = task.getStatus();
        UUID previousPhaseId = task.getPhaseId();

        if (req.title() != null) task.setTitle(req.title().trim());
        if (req.description() != null) task.setDescription(req.description().trim());
        if (req.phaseId() != null) task.setPhaseId(req.phaseId());
        if (req.moduleId() != null) task.setModuleId(req.moduleId());
        if (req.priority() != null) task.setPriority(req.priority());
        if (req.startDate() != null) task.setStartDate(req.startDate());
        if (req.dueDate() != null) task.setDueDate(req.dueDate());
        if (req.estimatedHours() != null) task.setEstimatedHours(req.estimatedHours());
        if (req.actualHours() != null) task.setActualHours(req.actualHours());
        if (req.evidenceRequired() != null) task.setEvidenceRequired(req.evidenceRequired());
        if (req.completionNotes() != null) task.setCompletionNotes(req.completionNotes().trim());

        if (req.assigneeUserIds() != null) {
            applyAssignees(orgId, task, req.assigneeUserIds(), actorUserId, now);
        }

        if (req.status() != null && !req.status().equals(previousStatus)) {
            if ("COMPLETED".equals(req.status())) {
                enforceCompletionGate(actorUserId, orgId, task, req.overrideReason());
                task.setCompletedAt(now);
                task.setCompletedBy(actorUserId);
                if (req.overrideReason() != null && !req.overrideReason().isBlank()) {
                    task.setOverrideReason(req.overrideReason().trim());
                }
            } else {
                task.setCompletedAt(null);
                task.setCompletedBy(null);
                task.setOverrideReason(null);
            }
            task.setStatus(req.status());

            if ("BLOCKED".equals(req.status()) && "CRITICAL".equals(task.getPriority())) {
                notifyOwnerCriticalBlock(orgId, task);
            }
        }

        task.setUpdatedBy(actorUserId);
        task.setUpdatedAt(now);
        taskRepository.saveAndFlush(task);

        recalculateMilestoneReadiness(task.getImplementationProjectId(), previousPhaseId, actorUserId, now);
        recalculateMilestoneReadiness(task.getImplementationProjectId(), task.getPhaseId(), actorUserId, now);

        recordActivity(orgId, task.getImplementationProjectId(), task.getId(), actorUserId, actorEmail,
                "IMPL_TASK_UPDATED",
                "Updated " + task.getTaskCode() + " (" + previousStatus + " -> " + task.getStatus() + ")",
                Map.of("taskCode", task.getTaskCode(), "previousStatus", previousStatus, "status", task.getStatus()),
                ipAddress);

        return loadTaskDetail(orgId, task);
    }

    @Transactional
    public List<ProjectControlDtos.TaskSummaryView> bulkUpdateTasks(
            UUID actorUserId, String actorEmail, UUID orgId,
            ProjectControlDtos.BulkTaskActionRequest req, String ipAddress
    ) {
        authSupport.requireManageAccess(actorUserId, orgId);
        List<ImplTaskEntity> targets = taskRepository.findByIdInAndOrganizationId(req.taskIds(), orgId);
        if (targets.size() != new HashSet<>(req.taskIds()).size()) {
            throw new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "One or more tasks were not found in organization");
        }
        OffsetDateTime now = OffsetDateTime.now();
        Set<UUID> touchedPhases = new HashSet<>();
        UUID projectId = targets.get(0).getImplementationProjectId();

        for (ImplTaskEntity task : targets) {
            if (req.priority() != null) task.setPriority(req.priority());
            if (req.assignUserId() != null) {
                applyAssignees(orgId, task, List.of(req.assignUserId()), actorUserId, now);
            }
            if (req.status() != null && !req.status().equals(task.getStatus())) {
                if ("COMPLETED".equals(req.status())) {
                    enforceCompletionGate(actorUserId, orgId, task, req.overrideReason());
                    task.setCompletedAt(now);
                    task.setCompletedBy(actorUserId);
                    if (req.overrideReason() != null && !req.overrideReason().isBlank()) {
                        task.setOverrideReason(req.overrideReason().trim());
                    }
                } else {
                    task.setCompletedAt(null);
                    task.setCompletedBy(null);
                }
                task.setStatus(req.status());
            }
            task.setUpdatedBy(actorUserId);
            task.setUpdatedAt(now);
            touchedPhases.add(task.getPhaseId());
        }
        taskRepository.saveAll(targets);

        for (UUID pId : touchedPhases) {
            recalculateMilestoneReadiness(projectId, pId, actorUserId, now);
        }
        recordActivity(orgId, projectId, null, actorUserId, actorEmail,
                "IMPL_TASKS_BULK_UPDATED", "Bulk updated " + targets.size() + " checklist tasks",
                Map.of("count", targets.size(), "status", String.valueOf(req.status())), ipAddress);

        return listTasks(actorUserId, actorEmail, orgId);
    }

    @Transactional
    public ProjectControlDtos.TaskDetailView addComment(
            UUID actorUserId, String actorEmail, UUID orgId, UUID taskId,
            ProjectControlDtos.AddCommentRequest req, String ipAddress
    ) {
        authSupport.requireManageAccess(actorUserId, orgId);
        ImplTaskEntity task = taskRepository.findByIdAndOrganizationId(taskId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Task not found"));

        ImplTaskCommentEntity c = new ImplTaskCommentEntity();
        c.setId(UUID.randomUUID());
        c.setTaskId(task.getId());
        c.setAuthorUserId(actorUserId);
        c.setBody(req.body().trim());
        c.setCreatedAt(OffsetDateTime.now());
        commentRepository.save(c);

        recordActivity(orgId, task.getImplementationProjectId(), task.getId(), actorUserId, actorEmail,
                "IMPL_TASK_COMMENTED", "Commented on " + task.getTaskCode(),
                Map.of("taskCode", task.getTaskCode()), ipAddress);
        return loadTaskDetail(orgId, task);
    }

    @Transactional
    public ProjectControlDtos.TaskDetailView addDependency(
            UUID actorUserId, String actorEmail, UUID orgId, UUID taskId,
            ProjectControlDtos.AddDependencyRequest req, String ipAddress
    ) {
        authSupport.requireManageAccess(actorUserId, orgId);
        ImplTaskEntity task = taskRepository.findByIdAndOrganizationId(taskId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Task not found"));
        addDependencyInternal(orgId, task, req.dependsOnTaskId(), actorUserId, OffsetDateTime.now());
        recordActivity(orgId, task.getImplementationProjectId(), task.getId(), actorUserId, actorEmail,
                "IMPL_TASK_DEPENDENCY_ADDED", "Added dependency to " + task.getTaskCode(),
                Map.of("dependsOnTaskId", req.dependsOnTaskId().toString()), ipAddress);
        return loadTaskDetail(orgId, task);
    }

    @Transactional
    public ProjectControlDtos.TaskDetailView removeDependency(
            UUID actorUserId, UUID orgId, UUID taskId, UUID dependsOnTaskId
    ) {
        authSupport.requireManageAccess(actorUserId, orgId);
        ImplTaskEntity task = taskRepository.findByIdAndOrganizationId(taskId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Task not found"));
        dependencyRepository.deleteByTaskIdAndDependsOnTaskId(task.getId(), dependsOnTaskId);
        return loadTaskDetail(orgId, task);
    }

    @Transactional
    public ProjectControlDtos.TaskDetailView addAttachment(
            UUID actorUserId, String actorEmail, UUID orgId, UUID taskId,
            ProjectControlDtos.AddAttachmentRequest req, String ipAddress
    ) {
        authSupport.requireManageAccess(actorUserId, orgId);
        ImplTaskEntity task = taskRepository.findByIdAndOrganizationId(taskId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Task not found"));

        FileEntity file = fileRepository.findById(req.fileId())
                .filter(f -> orgId.equals(f.getOrganizationId()))
                .orElseThrow(() -> new DomainException(ErrorCode.TENANT_ACCESS_DENIED, "Evidence document not found in organization"));

        ImplTaskAttachmentEntity att = new ImplTaskAttachmentEntity();
        att.setId(UUID.randomUUID());
        att.setTaskId(task.getId());
        att.setFileId(file.getId());
        att.setUploadedBy(actorUserId);
        att.setCaption(req.caption() != null ? req.caption().trim() : file.getOriginalFilename());
        att.setCreatedAt(OffsetDateTime.now());
        attachmentRepository.save(att);

        recordActivity(orgId, task.getImplementationProjectId(), task.getId(), actorUserId, actorEmail,
                "IMPL_TASK_EVIDENCE_ATTACHED", "Attached evidence " + file.getOriginalFilename() + " to " + task.getTaskCode(),
                Map.of("fileId", file.getId().toString()), ipAddress);
        return loadTaskDetail(orgId, task);
    }

    @Transactional
    public ProjectControlDtos.TaskDetailView addChecklistCriterion(
            UUID actorUserId, UUID orgId, UUID taskId, ProjectControlDtos.AddChecklistCriterionRequest req
    ) {
        authSupport.requireManageAccess(actorUserId, orgId);
        ImplTaskEntity task = taskRepository.findByIdAndOrganizationId(taskId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Task not found"));
        List<ImplTaskChecklistEntity> existing = checklistRepository.findByTaskIdOrderBySortOrderAsc(task.getId());
        ImplTaskChecklistEntity item = new ImplTaskChecklistEntity();
        item.setId(UUID.randomUUID());
        item.setTaskId(task.getId());
        item.setLabel(req.label().trim());
        item.setCompleted(false);
        item.setSortOrder(existing.size() + 1);
        checklistRepository.save(item);
        return loadTaskDetail(orgId, task);
    }

    @Transactional
    public ProjectControlDtos.TaskDetailView toggleChecklistCriterion(
            UUID actorUserId, UUID orgId, UUID taskId, UUID criterionId,
            ProjectControlDtos.ToggleChecklistCriterionRequest req
    ) {
        authSupport.requireManageAccess(actorUserId, orgId);
        ImplTaskEntity task = taskRepository.findByIdAndOrganizationId(taskId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Task not found"));
        ImplTaskChecklistEntity item = checklistRepository.findByIdAndTaskId(criterionId, task.getId())
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Acceptance criterion not found"));
        item.setCompleted(req.completed());
        item.setCompletedBy(req.completed() ? actorUserId : null);
        item.setCompletedAt(req.completed() ? OffsetDateTime.now() : null);
        checklistRepository.save(item);
        return loadTaskDetail(orgId, task);
    }

    private void enforceCompletionGate(UUID actorUserId, UUID orgId, ImplTaskEntity task, String overrideReason) {
        boolean hasOverride = overrideReason != null && !overrideReason.isBlank();
        List<ImplTaskDependencyEntity> deps = dependencyRepository.findByTaskId(task.getId());
        List<String> incompleteDepCodes = new ArrayList<>();
        for (ImplTaskDependencyEntity dep : deps) {
            ImplTaskEntity upstream = taskRepository.findById(dep.getDependsOnTaskId()).orElse(null);
            if (upstream != null && !"COMPLETED".equals(upstream.getStatus())) {
                incompleteDepCodes.add(upstream.getTaskCode());
            }
        }
        List<ImplTaskChecklistEntity> criteria = checklistRepository.findByTaskIdOrderBySortOrderAsc(task.getId());
        long incompleteCriteria = criteria.stream().filter(c -> !c.isCompleted()).count();
        boolean missingEvidence = task.isEvidenceRequired()
                && attachmentRepository.countByTaskId(task.getId()) == 0
                && (task.getCompletionNotes() == null || task.getCompletionNotes().isBlank());

        if (!incompleteDepCodes.isEmpty() || incompleteCriteria > 0 || missingEvidence) {
            if (!hasOverride) {
                if (!incompleteDepCodes.isEmpty()) {
                    throw new DomainException(
                            ErrorCode.INVALID_WORKFLOW_STATE,
                            "Cannot mark task COMPLETED while dependencies remain incomplete: " + String.join(", ", incompleteDepCodes)
                    );
                }
                if (incompleteCriteria > 0) {
                    throw new DomainException(
                            ErrorCode.INVALID_WORKFLOW_STATE,
                            "Cannot mark task COMPLETED until all " + incompleteCriteria + " acceptance criteria are verified"
                    );
                }
                throw new DomainException(
                        ErrorCode.VALIDATION_FAILED,
                        "Task requires evidence attachment or completion notes before completing"
                );
            }
            if (!authSupport.canOverrideCompletionGate(actorUserId, orgId)) {
                throw new DomainException(
                        ErrorCode.PERMISSION_DENIED,
                        "Only a Project Owner, Project Director, or Platform Admin can record a completion override"
                );
            }
        }
    }

    private void applyAssignees(UUID orgId, ImplTaskEntity task, List<UUID> newAssigneeIds, UUID actorUserId, OffsetDateTime now) {
        Set<UUID> existingIds = assigneeRepository.findByTaskId(task.getId()).stream()
                .map(ImplTaskAssigneeEntity::getUserId).collect(Collectors.toSet());
        assigneeRepository.deleteByTaskId(task.getId());
        assigneeRepository.flush();

        int idx = 0;
        for (UUID uid : new LinkedHashSet<>(newAssigneeIds)) {
            if (!membershipRepository.existsByOrganizationIdAndUserIdAndStatus(orgId, uid, "ACTIVE")) {
                throw new DomainException(ErrorCode.VALIDATION_FAILED, "Assignee must be an active organization member");
            }
            ImplTaskAssigneeEntity a = new ImplTaskAssigneeEntity();
            a.setId(UUID.randomUUID());
            a.setTaskId(task.getId());
            a.setUserId(uid);
            a.setPrimary(idx++ == 0);
            a.setAssignedBy(actorUserId);
            a.setAssignedAt(now);
            assigneeRepository.save(a);

            if (!existingIds.contains(uid)) {
                notificationService.notifyInApp(
                        uid, orgId,
                        "Task Assigned: " + task.getTaskCode(),
                        task.getTitle() + (task.getDueDate() != null ? " (Due: " + task.getDueDate() + ")" : ""),
                        "/app/project-control"
                );
            }
        }
    }

    private void notifyOwnerCriticalBlock(UUID orgId, ImplTaskEntity task) {
        projectRepository.findById(task.getImplementationProjectId()).ifPresent(proj ->
                notificationService.notifyInApp(
                        proj.getOwnerUserId(), orgId,
                        "Critical Task Blocked: " + task.getTaskCode(),
                        task.getTitle() + " was flagged BLOCKED.",
                        "/app/project-control"
                )
        );
    }

    private void addDependencyInternal(UUID orgId, ImplTaskEntity task, UUID dependsOnId, UUID actorId, OffsetDateTime now) {
        if (task.getId().equals(dependsOnId)) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "A task cannot depend on itself");
        }
        ImplTaskEntity upstream = taskRepository.findByIdAndOrganizationId(dependsOnId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Dependency task not found"));
        boolean exists = dependencyRepository.findByTaskId(task.getId()).stream()
                .anyMatch(d -> d.getDependsOnTaskId().equals(upstream.getId()));
        if (!exists) {
            ImplTaskDependencyEntity d = new ImplTaskDependencyEntity();
            d.setId(UUID.randomUUID());
            d.setTaskId(task.getId());
            d.setDependsOnTaskId(upstream.getId());
            d.setCreatedBy(actorId);
            d.setCreatedAt(now);
            dependencyRepository.save(d);
        }
    }

    public void recalculateMilestoneReadiness(UUID projectId, UUID phaseId, UUID actorUserId, OffsetDateTime now) {
        List<ImplTaskEntity> phaseTasks = taskRepository.findByImplementationProjectIdOrderByTaskCodeAsc(projectId).stream()
                .filter(t -> t.getPhaseId().equals(phaseId))
                .toList();
        if (phaseTasks.isEmpty()) return;

        boolean allCompleted = phaseTasks.stream().allMatch(t -> "COMPLETED".equals(t.getStatus()));
        boolean anyBlocked = phaseTasks.stream().anyMatch(t -> "BLOCKED".equals(t.getStatus()));
        boolean anyStarted = phaseTasks.stream().anyMatch(t -> !"NOT_STARTED".equals(t.getStatus()));

        String derived = allCompleted ? "READY" : anyBlocked ? "AT_RISK" : anyStarted ? "IN_PROGRESS" : "PLANNED";
        for (ImplMilestoneEntity m : milestoneRepository.findByImplementationProjectIdOrderByDueDateAsc(projectId)) {
            if (m.getPhaseId().equals(phaseId) && !"ACHIEVED".equals(m.getStatus())) {
                m.setStatus(derived);
                m.setUpdatedBy(actorUserId);
                m.setUpdatedAt(now);
                milestoneRepository.save(m);
            }
        }
    }

    public void recordActivity(
            UUID orgId, UUID projectId, UUID taskId, UUID actorUserId, String actorEmail,
            String action, String summary, Map<String, Object> details, String ipAddress
    ) {
        ImplActivityEventEntity evt = new ImplActivityEventEntity();
        evt.setId(UUID.randomUUID());
        evt.setImplementationProjectId(projectId);
        evt.setTaskId(taskId);
        evt.setActorUserId(actorUserId);
        evt.setActorEmail(actorEmail);
        evt.setAction(action);
        evt.setSummary(summary);
        try {
            evt.setDetailsJson(objectMapper.writeValueAsString(details));
        } catch (JsonProcessingException ignored) {
            evt.setDetailsJson("{}");
        }
        evt.setCreatedAt(OffsetDateTime.now());
        activityRepository.save(evt);

        auditService.record(
                orgId, actorUserId, actorEmail, action,
                taskId != null ? "IMPL_TASK" : "IMPL_PROJECT",
                taskId != null ? taskId.toString() : projectId.toString(),
                ipAddress, details
        );
    }

    private ProjectControlDtos.TaskDetailView loadTaskDetail(UUID orgId, ImplTaskEntity task) {
        Map<UUID, ImplPhaseEntity> phaseMap = phaseRepository.findByImplementationProjectIdOrderBySortOrderAsc(task.getImplementationProjectId())
                .stream().collect(Collectors.toMap(ImplPhaseEntity::getId, p -> p));
        Map<UUID, ImplModuleEntity> moduleMap = moduleRepository.findByImplementationProjectIdOrderByCodeAsc(task.getImplementationProjectId())
                .stream().collect(Collectors.toMap(ImplModuleEntity::getId, m -> m));
        Map<UUID, ImplTaskEntity> taskMap = taskRepository.findByImplementationProjectIdOrderByTaskCodeAsc(task.getImplementationProjectId())
                .stream().collect(Collectors.toMap(ImplTaskEntity::getId, t -> t));
        Map<UUID, UserEntity> userMap = loadOrgUsersMap(orgId);

        List<ImplTaskAssigneeEntity> assignees = assigneeRepository.findByTaskId(task.getId());
        List<ImplTaskDependencyEntity> deps = dependencyRepository.findByTaskId(task.getId());
        List<ImplTaskChecklistEntity> criteria = checklistRepository.findByTaskIdOrderBySortOrderAsc(task.getId());
        List<ImplTaskAttachmentEntity> attachments = attachmentRepository.findByTaskIdOrderByCreatedAtDesc(task.getId());
        List<ImplTaskCommentEntity> comments = commentRepository.findByTaskIdOrderByCreatedAtDesc(task.getId());

        List<UUID> sprintIds = sprintRepository.findByImplementationProjectIdOrderByStartDateAsc(task.getImplementationProjectId())
                .stream().map(ImplSprintEntity::getId).toList();
        List<UUID> linkedSprints = sprintIds.isEmpty() ? List.of()
                : sprintTaskRepository.findBySprintIdIn(sprintIds).stream()
                .filter(st -> st.getTaskId().equals(task.getId()))
                .map(ImplSprintTaskEntity::getSprintId)
                .toList();

        ProjectControlDtos.TaskSummaryView summary = toTaskSummary(
                task, phaseMap, moduleMap, taskMap, userMap,
                assignees, deps, criteria, attachments.size(), linkedSprints, LocalDate.now()
        );

        List<ProjectControlDtos.ChecklistCriterionView> critViews = criteria.stream()
                .map(c -> new ProjectControlDtos.ChecklistCriterionView(
                        c.getId(), c.getLabel(), c.isCompleted(), c.getCompletedBy(), c.getCompletedAt(), c.getSortOrder()
                ))
                .toList();

        List<ProjectControlDtos.DependencyRefView> depViews = deps.stream()
                .map(d -> {
                    ImplTaskEntity u = taskMap.get(d.getDependsOnTaskId());
                    return new ProjectControlDtos.DependencyRefView(
                            d.getId(), d.getDependsOnTaskId(),
                            u != null ? u.getTaskCode() : "?",
                            u != null ? u.getTitle() : "Deleted task",
                            u != null ? u.getStatus() : "UNKNOWN"
                    );
                })
                .toList();

        List<ProjectControlDtos.TaskCommentView> commentViews = comments.stream()
                .map(c -> {
                    UserEntity author = userMap.get(c.getAuthorUserId());
                    return new ProjectControlDtos.TaskCommentView(
                            c.getId(), c.getAuthorUserId(),
                            author != null ? author.getFullName() : "Member",
                            author != null ? author.getEmail() : "",
                            c.getBody(), c.getCreatedAt()
                    );
                })
                .toList();

        Map<UUID, FileEntity> fileMap = attachments.isEmpty() ? Map.of()
                : fileRepository.findAllById(attachments.stream().map(ImplTaskAttachmentEntity::getFileId).toList())
                .stream().collect(Collectors.toMap(FileEntity::getId, f -> f));
        List<ProjectControlDtos.TaskAttachmentView> attViews = attachments.stream()
                .map(a -> {
                    FileEntity f = fileMap.get(a.getFileId());
                    return new ProjectControlDtos.TaskAttachmentView(
                            a.getId(), a.getFileId(),
                            f != null ? f.getOriginalFilename() : "evidence.bin",
                            f != null ? f.getContentType() : "application/octet-stream",
                            f != null ? f.getByteSize() : 0L,
                            a.getCaption(), a.getUploadedBy(), a.getCreatedAt()
                    );
                })
                .toList();

        return new ProjectControlDtos.TaskDetailView(summary, critViews, depViews, commentViews, attViews);
    }

    private ProjectControlDtos.TaskSummaryView toTaskSummary(
            ImplTaskEntity t,
            Map<UUID, ImplPhaseEntity> phaseMap,
            Map<UUID, ImplModuleEntity> moduleMap,
            Map<UUID, ImplTaskEntity> taskMap,
            Map<UUID, UserEntity> userMap,
            List<ImplTaskAssigneeEntity> assignees,
            List<ImplTaskDependencyEntity> deps,
            List<ImplTaskChecklistEntity> criteria,
            int attachmentCount,
            List<UUID> sprintIds,
            LocalDate today
    ) {
        ImplPhaseEntity p = phaseMap.get(t.getPhaseId());
        ImplModuleEntity m = moduleMap.get(t.getModuleId());
        boolean overdue = t.getDueDate() != null && t.getDueDate().isBefore(today) && !"COMPLETED".equals(t.getStatus());
        boolean incompleteDeps = deps.stream().anyMatch(d -> {
            ImplTaskEntity up = taskMap.get(d.getDependsOnTaskId());
            return up != null && !"COMPLETED".equals(up.getStatus());
        });
        int critDone = (int) criteria.stream().filter(ImplTaskChecklistEntity::isCompleted).count();
        List<ProjectControlDtos.UserRefView> userRefs = assignees.stream()
                .map(a -> userMap.get(a.getUserId()))
                .filter(Objects::nonNull)
                .map(u -> new ProjectControlDtos.UserRefView(u.getId(), u.getFullName(), u.getEmail()))
                .toList();

        return new ProjectControlDtos.TaskSummaryView(
                t.getId(), t.getPhaseId(),
                p != null ? p.getPhaseNumber() : 0,
                p != null ? p.getName() : "Phase",
                t.getModuleId(),
                m != null ? m.getCode() : "MOD",
                m != null ? m.getName() : "Module",
                t.getTaskCode(), t.getTitle(), t.getDescription(), t.getPriority(), t.getStatus(),
                t.getStartDate(), t.getDueDate(), t.getEstimatedHours(), t.getActualHours(),
                t.isEvidenceRequired(), overdue, incompleteDeps,
                criteria.size(), critDone, attachmentCount,
                t.getCompletionNotes(), t.getOverrideReason(), t.getCompletedAt(),
                t.getCreatedBy(), t.getUpdatedBy(), t.getUpdatedAt(),
                userRefs,
                deps.stream().map(ImplTaskDependencyEntity::getDependsOnTaskId).toList(),
                sprintIds
        );
    }

    private ProjectControlDtos.MilestoneView toMilestoneView(ImplMilestoneEntity m, Map<UUID, ImplPhaseEntity> phaseMap, Map<UUID, UserEntity> userMap) {
        ImplPhaseEntity p = phaseMap.get(m.getPhaseId());
        UserEntity owner = m.getOwnerUserId() != null ? userMap.get(m.getOwnerUserId()) : null;
        return new ProjectControlDtos.MilestoneView(
                m.getId(), m.getPhaseId(),
                p != null ? p.getPhaseNumber() : 0,
                p != null ? p.getName() : "Phase",
                m.getTitle(), m.getDescription(), m.getDueDate(), m.getStatus(),
                m.getOwnerUserId(), owner != null ? owner.getFullName() : "Owner",
                m.getAchievedAt()
        );
    }

    private ProjectControlDtos.BlockerView toBlockerView(ImplBlockerEntity b, Map<UUID, ImplTaskEntity> taskMap, Map<UUID, UserEntity> userMap) {
        ImplTaskEntity t = b.getTaskId() != null ? taskMap.get(b.getTaskId()) : null;
        UserEntity owner = b.getOwnerUserId() != null ? userMap.get(b.getOwnerUserId()) : null;
        return new ProjectControlDtos.BlockerView(
                b.getId(), b.getTaskId(),
                t != null ? t.getTaskCode() : null,
                t != null ? t.getTitle() : null,
                b.getTitle(), b.getDescription(), b.getSeverity(), b.getStatus(),
                b.getOwnerUserId(), owner != null ? owner.getFullName() : "Owner",
                b.getResolvedAt(), b.getCreatedAt()
        );
    }

    private ProjectControlDtos.RiskView toRiskView(ImplRiskEntity r, Map<UUID, ImplPhaseEntity> phaseMap, Map<UUID, UserEntity> userMap) {
        ImplPhaseEntity p = r.getPhaseId() != null ? phaseMap.get(r.getPhaseId()) : null;
        UserEntity owner = r.getOwnerUserId() != null ? userMap.get(r.getOwnerUserId()) : null;
        return new ProjectControlDtos.RiskView(
                r.getId(), r.getPhaseId(), p != null ? p.getName() : "Cross-Phase",
                r.getTitle(), r.getDescription(), r.getLikelihood(), r.getImpact(),
                r.getMitigationPlan(), r.getStatus(), r.getOwnerUserId(),
                owner != null ? owner.getFullName() : "Owner", r.getCreatedAt()
        );
    }

    public Map<UUID, UserEntity> loadOrgUsersMap(UUID orgId) {
        List<UUID> memberIds = membershipRepository.findByOrganizationIdAndStatusOrderByJoinedAtAsc(orgId, "ACTIVE")
                .stream().map(OrganizationMembershipEntity::getUserId).toList();
        Map<UUID, UserEntity> map = new HashMap<>();
        for (UserEntity u : userRepository.findAllById(memberIds)) {
            map.put(u.getId(), u);
        }
        return map;
    }
}
