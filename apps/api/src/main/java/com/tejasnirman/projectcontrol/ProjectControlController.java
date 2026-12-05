package com.tejasnirman.projectcontrol;

import com.tejasnirman.authorization.AuthenticatedUser;
import com.tejasnirman.shared.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orgs/{orgId}/project-control")
public class ProjectControlController {
    private final ProjectControlService service;
    private final ProjectControlPlanningService planningService;

    public ProjectControlController(ProjectControlService service, ProjectControlPlanningService planningService) {
        this.service = service;
        this.planningService = planningService;
    }

    @GetMapping("/overview")
    public ApiResponse<ProjectControlDtos.ProjectControlDashboardView> overview(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId
    ) {
        return ApiResponse.ok(service.getDashboard(user.userId(), user.email(), orgId));
    }

    @GetMapping("/tasks")
    public ApiResponse<List<ProjectControlDtos.TaskSummaryView>> listTasks(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId
    ) {
        return ApiResponse.ok(service.listTasks(user.userId(), user.email(), orgId));
    }

    @GetMapping("/tasks/{taskId}")
    public ApiResponse<ProjectControlDtos.TaskDetailView> getTask(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID taskId
    ) {
        return ApiResponse.ok(service.getTaskDetail(user.userId(), orgId, taskId));
    }

    @PostMapping("/tasks")
    public ResponseEntity<ApiResponse<ProjectControlDtos.TaskDetailView>> createTask(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @Valid @RequestBody ProjectControlDtos.CreateTaskRequest req,
            HttpServletRequest httpReq
    ) {
        var created = service.createTask(user.userId(), user.email(), orgId, req, httpReq.getRemoteAddr());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @PatchMapping("/tasks/{taskId}")
    public ApiResponse<ProjectControlDtos.TaskDetailView> updateTask(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID taskId,
            @Valid @RequestBody ProjectControlDtos.UpdateTaskRequest req,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(service.updateTask(user.userId(), user.email(), orgId, taskId, req, httpReq.getRemoteAddr()));
    }

    @PostMapping("/tasks/bulk")
    public ApiResponse<List<ProjectControlDtos.TaskSummaryView>> bulkUpdateTasks(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @Valid @RequestBody ProjectControlDtos.BulkTaskActionRequest req,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(service.bulkUpdateTasks(user.userId(), user.email(), orgId, req, httpReq.getRemoteAddr()));
    }

    @PostMapping("/tasks/{taskId}/comments")
    public ApiResponse<ProjectControlDtos.TaskDetailView> addComment(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID taskId,
            @Valid @RequestBody ProjectControlDtos.AddCommentRequest req,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(service.addComment(user.userId(), user.email(), orgId, taskId, req, httpReq.getRemoteAddr()));
    }

    @PostMapping("/tasks/{taskId}/dependencies")
    public ApiResponse<ProjectControlDtos.TaskDetailView> addDependency(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID taskId,
            @Valid @RequestBody ProjectControlDtos.AddDependencyRequest req,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(service.addDependency(user.userId(), user.email(), orgId, taskId, req, httpReq.getRemoteAddr()));
    }

    @DeleteMapping("/tasks/{taskId}/dependencies/{dependsOnTaskId}")
    public ApiResponse<ProjectControlDtos.TaskDetailView> removeDependency(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID taskId,
            @PathVariable UUID dependsOnTaskId
    ) {
        return ApiResponse.ok(service.removeDependency(user.userId(), orgId, taskId, dependsOnTaskId));
    }

    @PostMapping("/tasks/{taskId}/attachments")
    public ApiResponse<ProjectControlDtos.TaskDetailView> addAttachment(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID taskId,
            @Valid @RequestBody ProjectControlDtos.AddAttachmentRequest req,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(service.addAttachment(user.userId(), user.email(), orgId, taskId, req, httpReq.getRemoteAddr()));
    }

    @PostMapping("/tasks/{taskId}/checklist")
    public ApiResponse<ProjectControlDtos.TaskDetailView> addChecklistCriterion(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID taskId,
            @Valid @RequestBody ProjectControlDtos.AddChecklistCriterionRequest req
    ) {
        return ApiResponse.ok(service.addChecklistCriterion(user.userId(), orgId, taskId, req));
    }

    @PatchMapping("/tasks/{taskId}/checklist/{criterionId}")
    public ApiResponse<ProjectControlDtos.TaskDetailView> toggleChecklistCriterion(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID taskId,
            @PathVariable UUID criterionId,
            @Valid @RequestBody ProjectControlDtos.ToggleChecklistCriterionRequest req
    ) {
        return ApiResponse.ok(service.toggleChecklistCriterion(user.userId(), orgId, taskId, criterionId, req));
    }

    @PostMapping("/milestones")
    public ResponseEntity<ApiResponse<ProjectControlDtos.MilestoneView>> createMilestone(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @Valid @RequestBody ProjectControlDtos.CreateMilestoneRequest req,
            HttpServletRequest httpReq
    ) {
        var created = planningService.createMilestone(user.userId(), user.email(), orgId, req, httpReq.getRemoteAddr());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @PostMapping("/milestones/{milestoneId}/achieve")
    public ApiResponse<ProjectControlDtos.MilestoneView> achieveMilestone(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID milestoneId,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(planningService.markMilestoneAchieved(user.userId(), user.email(), orgId, milestoneId, httpReq.getRemoteAddr()));
    }

    @PostMapping("/blockers")
    public ResponseEntity<ApiResponse<ProjectControlDtos.BlockerView>> createBlocker(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @Valid @RequestBody ProjectControlDtos.CreateBlockerRequest req,
            HttpServletRequest httpReq
    ) {
        var created = planningService.createBlocker(user.userId(), user.email(), orgId, req, httpReq.getRemoteAddr());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @PatchMapping("/blockers/{blockerId}")
    public ApiResponse<ProjectControlDtos.BlockerView> updateBlocker(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID blockerId,
            @Valid @RequestBody ProjectControlDtos.UpdateBlockerStatusRequest req,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(planningService.updateBlockerStatus(user.userId(), user.email(), orgId, blockerId, req, httpReq.getRemoteAddr()));
    }

    @PostMapping("/risks")
    public ResponseEntity<ApiResponse<ProjectControlDtos.RiskView>> createRisk(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @Valid @RequestBody ProjectControlDtos.CreateRiskRequest req,
            HttpServletRequest httpReq
    ) {
        var created = planningService.createRisk(user.userId(), user.email(), orgId, req, httpReq.getRemoteAddr());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @PostMapping("/sprints")
    public ResponseEntity<ApiResponse<ProjectControlDtos.SprintView>> createSprint(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @Valid @RequestBody ProjectControlDtos.CreateSprintRequest req,
            HttpServletRequest httpReq
    ) {
        var created = planningService.createSprint(user.userId(), user.email(), orgId, req, httpReq.getRemoteAddr());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @PostMapping("/test-results")
    public ResponseEntity<ApiResponse<ProjectControlDtos.TestResultView>> recordTestResult(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @Valid @RequestBody ProjectControlDtos.RecordTestResultRequest req,
            HttpServletRequest httpReq
    ) {
        var created = planningService.recordTestResult(user.userId(), user.email(), orgId, req, httpReq.getRemoteAddr());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @PatchMapping("/release-gates/{gateId}")
    public ApiResponse<ProjectControlDtos.ReleaseGateView> updateReleaseGate(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID gateId,
            @Valid @RequestBody ProjectControlDtos.UpdateReleaseGateRequest req,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(planningService.updateReleaseGate(user.userId(), user.email(), orgId, gateId, req, httpReq.getRemoteAddr()));
    }

    @PutMapping("/settings")
    public ApiResponse<ProjectControlDtos.ProjectSummaryView> updateSettings(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @Valid @RequestBody ProjectControlDtos.UpdateProjectSettingsRequest req,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(planningService.updateSettings(user.userId(), user.email(), orgId, req, httpReq.getRemoteAddr()));
    }
}
