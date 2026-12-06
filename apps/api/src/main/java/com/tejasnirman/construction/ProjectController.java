package com.tejasnirman.construction;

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
@RequestMapping("/api/v1/orgs/{orgId}/projects")
public class ProjectController {
    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public ApiResponse<List<ProjectService.ProjectView>> listProjects(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId
    ) {
        return ApiResponse.ok(projectService.listProjects(user.userId(), orgId));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProjectService.ProjectView>> createProject(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @Valid @RequestBody ProjectService.CreateProjectRequest req,
            HttpServletRequest httpReq
    ) {
        var created = projectService.createProject(user.userId(), user.email(), orgId, req, httpReq.getRemoteAddr());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @GetMapping("/{projectId}/members")
    public ApiResponse<List<ProjectService.ProjectMemberView>> listMembers(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID projectId
    ) {
        return ApiResponse.ok(projectService.listProjectMembers(user.userId(), orgId, projectId));
    }

    @PostMapping("/{projectId}/members")
    public ResponseEntity<ApiResponse<ProjectService.ProjectMemberView>> assignMember(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID projectId,
            @Valid @RequestBody ProjectService.AssignProjectMemberRequest req,
            HttpServletRequest httpReq
    ) {
        var created = projectService.assignProjectMember(user.userId(), user.email(), orgId, projectId, req, httpReq.getRemoteAddr());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @DeleteMapping("/{projectId}/members/{memberId}")
    public ApiResponse<Void> removeMember(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID projectId,
            @PathVariable UUID memberId,
            HttpServletRequest httpReq
    ) {
        projectService.removeProjectMember(user.userId(), user.email(), orgId, projectId, memberId, httpReq.getRemoteAddr());
        return ApiResponse.ok(null);
    }
}
