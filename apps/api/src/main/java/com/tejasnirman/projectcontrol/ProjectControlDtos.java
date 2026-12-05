package com.tejasnirman.projectcontrol;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class ProjectControlDtos {
    private ProjectControlDtos() {}

    public record UserRefView(UUID id, String fullName, String email) {}

    public record PhaseSummaryView(
            UUID id,
            int phaseNumber,
            String code,
            String name,
            String description,
            UUID ownerUserId,
            String ownerName,
            LocalDate targetDate,
            int totalTasks,
            int completedTasks,
            int blockedTasks,
            int criticalTasks,
            int completionPercent
    ) {}

    public record ModuleView(UUID id, String code, String name, String description) {}

    public record ChecklistCriterionView(
            UUID id,
            String label,
            boolean completed,
            UUID completedBy,
            OffsetDateTime completedAt,
            int sortOrder
    ) {}

    public record DependencyRefView(UUID id, UUID dependsOnTaskId, String taskCode, String title, String status) {}

    public record TaskCommentView(UUID id, UUID authorUserId, String authorName, String authorEmail, String body, OffsetDateTime createdAt) {}

    public record TaskAttachmentView(UUID id, UUID fileId, String filename, String contentType, long byteSize, String caption, UUID uploadedBy, OffsetDateTime createdAt) {}

    public record TaskSummaryView(
            UUID id,
            UUID phaseId,
            int phaseNumber,
            String phaseName,
            UUID moduleId,
            String moduleCode,
            String moduleName,
            String taskCode,
            String title,
            String description,
            String priority,
            String status,
            LocalDate startDate,
            LocalDate dueDate,
            BigDecimal estimatedHours,
            BigDecimal actualHours,
            boolean evidenceRequired,
            boolean overdue,
            boolean hasIncompleteDependencies,
            int criteriaTotal,
            int criteriaCompleted,
            int attachmentCount,
            String completionNotes,
            String overrideReason,
            OffsetDateTime completedAt,
            UUID createdBy,
            UUID updatedBy,
            OffsetDateTime updatedAt,
            List<UserRefView> assignees,
            List<UUID> dependsOnTaskIds,
            List<UUID> sprintIds
    ) {}

    public record TaskDetailView(
            TaskSummaryView task,
            List<ChecklistCriterionView> checklistItems,
            List<DependencyRefView> dependencies,
            List<TaskCommentView> comments,
            List<TaskAttachmentView> attachments
    ) {}

    public record MilestoneView(
            UUID id,
            UUID phaseId,
            int phaseNumber,
            String phaseName,
            String title,
            String description,
            LocalDate dueDate,
            String status,
            UUID ownerUserId,
            String ownerName,
            OffsetDateTime achievedAt
    ) {}

    public record BlockerView(
            UUID id,
            UUID taskId,
            String taskCode,
            String taskTitle,
            String title,
            String description,
            String severity,
            String status,
            UUID ownerUserId,
            String ownerName,
            OffsetDateTime resolvedAt,
            OffsetDateTime createdAt
    ) {}

    public record RiskView(
            UUID id,
            UUID phaseId,
            String phaseName,
            String title,
            String description,
            String likelihood,
            String impact,
            String mitigationPlan,
            String status,
            UUID ownerUserId,
            String ownerName,
            OffsetDateTime createdAt
    ) {}

    public record SprintView(
            UUID id,
            String name,
            String goal,
            LocalDate startDate,
            LocalDate endDate,
            String status,
            List<UUID> taskIds
    ) {}

    public record TestResultView(
            UUID id,
            UUID phaseId,
            String phaseName,
            String suiteName,
            String testCategory,
            int totalCases,
            int passedCases,
            int failedCases,
            int pendingCases,
            BigDecimal coveragePercent,
            String status,
            OffsetDateTime executedAt,
            String notes
    ) {}

    public record ReleaseGateView(
            UUID id,
            String gateCode,
            String title,
            String category,
            String status,
            UUID approvedBy,
            String approvedByName,
            OffsetDateTime approvedAt,
            String notes,
            OffsetDateTime updatedAt
    ) {}

    public record ActivityEventView(
            UUID id,
            UUID taskId,
            UUID actorUserId,
            String actorEmail,
            String action,
            String summary,
            OffsetDateTime createdAt
    ) {}

    public record ProjectSummaryView(
            UUID id,
            String code,
            String title,
            String description,
            String status,
            LocalDate targetReleaseDate,
            UUID ownerUserId,
            String ownerName
    ) {}

    public record ProjectControlDashboardView(
            ProjectSummaryView project,
            int overallCompletionPercent,
            int totalTasks,
            int completedTasks,
            int inProgressTasks,
            int notStartedTasks,
            int blockedTasks,
            int inReviewTasks,
            int overdueTasks,
            int criticalTasks,
            int openBlockersCount,
            String currentPhaseName,
            MilestoneView nextMilestone,
            Map<String, Integer> statusDistribution,
            List<PhaseSummaryView> phases,
            List<ModuleView> modules,
            List<UserRefView> assignableMembers,
            List<MilestoneView> milestones,
            List<BlockerView> blockers,
            List<RiskView> risks,
            List<SprintView> sprints,
            List<TestResultView> testResults,
            List<ReleaseGateView> releaseGates,
            List<ActivityEventView> recentActivity
    ) {}

    public record CreateTaskRequest(
            @NotNull UUID phaseId,
            @NotNull UUID moduleId,
            @NotBlank @Size(min = 2, max = 200) String title,
            @NotBlank @Size(min = 3, max = 3000) String description,
            @NotBlank @Pattern(regexp = "^(CRITICAL|HIGH|MEDIUM|LOW)$") String priority,
            LocalDate startDate,
            LocalDate dueDate,
            @DecimalMin("0.25") @DecimalMax("500.0") BigDecimal estimatedHours,
            Boolean evidenceRequired,
            List<UUID> assigneeUserIds,
            List<UUID> dependsOnTaskIds,
            List<String> acceptanceCriteria
    ) {}

    public record UpdateTaskRequest(
            @Size(min = 2, max = 200) String title,
            @Size(min = 3, max = 3000) String description,
            UUID phaseId,
            UUID moduleId,
            @Pattern(regexp = "^(CRITICAL|HIGH|MEDIUM|LOW)$") String priority,
            @Pattern(regexp = "^(NOT_STARTED|IN_PROGRESS|BLOCKED|IN_REVIEW|COMPLETED)$") String status,
            LocalDate startDate,
            LocalDate dueDate,
            @DecimalMin("0.25") @DecimalMax("500.0") BigDecimal estimatedHours,
            @DecimalMin("0.00") @DecimalMax("1000.0") BigDecimal actualHours,
            Boolean evidenceRequired,
            @Size(max = 3000) String completionNotes,
            @Size(max = 1000) String overrideReason,
            List<UUID> assigneeUserIds
    ) {}

    public record BulkTaskActionRequest(
            @NotEmpty List<UUID> taskIds,
            @Pattern(regexp = "^(NOT_STARTED|IN_PROGRESS|BLOCKED|IN_REVIEW|COMPLETED)$") String status,
            @Pattern(regexp = "^(CRITICAL|HIGH|MEDIUM|LOW)$") String priority,
            UUID assignUserId,
            String overrideReason
    ) {}

    public record AddCommentRequest(@NotBlank @Size(min = 1, max = 2000) String body) {}
    public record AddDependencyRequest(@NotNull UUID dependsOnTaskId) {}
    public record AddAttachmentRequest(@NotNull UUID fileId, @Size(max = 240) String caption) {}
    public record AddChecklistCriterionRequest(@NotBlank @Size(min = 2, max = 300) String label) {}
    public record ToggleChecklistCriterionRequest(boolean completed) {}

    public record CreateMilestoneRequest(
            @NotNull UUID phaseId,
            @NotBlank @Size(min = 2, max = 180) String title,
            @Size(max = 2000) String description,
            @NotNull LocalDate dueDate,
            UUID ownerUserId
    ) {}

    public record CreateBlockerRequest(
            UUID taskId,
            @NotBlank @Size(min = 2, max = 180) String title,
            @NotBlank @Size(min = 3, max = 2000) String description,
            @NotBlank @Pattern(regexp = "^(CRITICAL|HIGH|MEDIUM|LOW)$") String severity,
            UUID ownerUserId
    ) {}

    public record UpdateBlockerStatusRequest(
            @NotBlank @Pattern(regexp = "^(OPEN|MITIGATED|RESOLVED)$") String status
    ) {}

    public record CreateRiskRequest(
            UUID phaseId,
            @NotBlank @Size(min = 2, max = 180) String title,
            @NotBlank @Size(min = 3, max = 2000) String description,
            @NotBlank @Pattern(regexp = "^(HIGH|MEDIUM|LOW)$") String likelihood,
            @NotBlank @Pattern(regexp = "^(CRITICAL|HIGH|MEDIUM|LOW)$") String impact,
            @NotBlank @Size(min = 3, max = 2000) String mitigationPlan,
            UUID ownerUserId
    ) {}

    public record CreateSprintRequest(
            @NotBlank @Size(min = 2, max = 120) String name,
            @Size(max = 300) String goal,
            @NotNull LocalDate startDate,
            @NotNull LocalDate endDate,
            List<UUID> taskIds
    ) {}

    public record RecordTestResultRequest(
            UUID phaseId,
            @NotBlank @Size(min = 2, max = 160) String suiteName,
            @NotBlank @Pattern(regexp = "^(UNIT|INTEGRATION|SECURITY|UI|E2E|PERFORMANCE)$") String testCategory,
            @Min(0) int totalCases,
            @Min(0) int passedCases,
            @Min(0) int failedCases,
            @Min(0) int pendingCases,
            @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal coveragePercent,
            @NotBlank @Pattern(regexp = "^(PASSED|FAILED|PENDING)$") String status,
            @Size(max = 1000) String notes
    ) {}

    public record UpdateReleaseGateRequest(
            @NotBlank @Pattern(regexp = "^(PENDING|APPROVED|REJECTED)$") String status,
            @Size(max = 1000) String notes
    ) {}

    public record UpdateProjectSettingsRequest(
            @NotBlank @Size(min = 2, max = 180) String title,
            @Size(max = 2000) String description,
            @NotBlank @Pattern(regexp = "^(PLANNING|ACTIVE|ON_HOLD|COMPLETED)$") String status,
            LocalDate targetReleaseDate,
            @NotNull UUID ownerUserId
    ) {}
}
