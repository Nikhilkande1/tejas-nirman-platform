package com.tejasnirman.construction;

import com.tejasnirman.authorization.AuthenticatedUser;
import com.tejasnirman.shared.ApiResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/my/projects")
public class CustomerProjectController {
    private final ProjectService projectService;

    public CustomerProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public ApiResponse<List<ProjectService.CustomerProjectProgressView>> listMyProjects(
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return ApiResponse.ok(projectService.listCustomerProjects(user.userId()));
    }
}
