package com.tejasnirman.organization;

import com.tejasnirman.authorization.AuthenticatedUser;
import com.tejasnirman.identity.AuthService;
import com.tejasnirman.identity.IdentityDtos;
import com.tejasnirman.shared.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orgs")
public class OrganizationController {
    private final OrganizationService organizationService;
    private final AuthService authService;

    public OrganizationController(OrganizationService organizationService, AuthService authService) {
        this.organizationService = organizationService;
        this.authService = authService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<OrganizationDtos.OrganizationResponse>> createOrganization(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody OrganizationDtos.CreateOrganizationRequest req,
            HttpServletRequest httpReq,
            HttpServletResponse httpRes
    ) {
        var created = organizationService.createOrganization(
                user.userId(),
                user.sessionId(),
                user.email(),
                req,
                httpReq.getRemoteAddr(),
                httpRes
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @PostMapping("/{orgId}/switch")
    public ApiResponse<IdentityDtos.AuthUserResponse> switchOrganization(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            HttpServletRequest httpReq,
            HttpServletResponse httpRes
    ) {
        return ApiResponse.ok(authService.switchActiveOrganization(
                user.userId(),
                user.sessionId(),
                orgId,
                httpReq.getRemoteAddr(),
                httpRes
        ));
    }

    @GetMapping("/{orgId}")
    public ApiResponse<OrganizationDtos.OrganizationResponse> getOrganization(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId
    ) {
        return ApiResponse.ok(organizationService.getOrganization(user.userId(), orgId));
    }

    @PatchMapping("/{orgId}")
    public ApiResponse<OrganizationDtos.OrganizationResponse> updateOrganization(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @Valid @RequestBody OrganizationDtos.UpdateOrganizationRequest req,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(organizationService.updateOrganization(
                user.userId(),
                user.email(),
                orgId,
                req,
                httpReq.getRemoteAddr()
        ));
    }

    @GetMapping("/{orgId}/dashboard")
    public ApiResponse<OrganizationDtos.DashboardResponse> getDashboard(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId
    ) {
        return ApiResponse.ok(organizationService.getDashboard(user.userId(), orgId));
    }

    @GetMapping("/{orgId}/branches")
    public ApiResponse<List<OrganizationDtos.BranchResponse>> listBranches(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId
    ) {
        return ApiResponse.ok(organizationService.listBranches(user.userId(), orgId));
    }

    @PostMapping("/{orgId}/branches")
    public ResponseEntity<ApiResponse<OrganizationDtos.BranchResponse>> createBranch(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @Valid @RequestBody OrganizationDtos.CreateBranchRequest req,
            HttpServletRequest httpReq
    ) {
        var created = organizationService.createBranch(
                user.userId(),
                user.email(),
                orgId,
                req,
                httpReq.getRemoteAddr()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @GetMapping("/{orgId}/teams")
    public ApiResponse<List<OrganizationDtos.TeamResponse>> listTeams(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId
    ) {
        return ApiResponse.ok(organizationService.listTeams(user.userId(), orgId));
    }

    @PostMapping("/{orgId}/teams")
    public ResponseEntity<ApiResponse<OrganizationDtos.TeamResponse>> createTeam(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @Valid @RequestBody OrganizationDtos.CreateTeamRequest req,
            HttpServletRequest httpReq
    ) {
        var created = organizationService.createTeam(
                user.userId(),
                user.email(),
                orgId,
                req,
                httpReq.getRemoteAddr()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @PostMapping("/{orgId}/teams/{teamId}/members")
    public ApiResponse<Void> addTeamMember(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID teamId,
            @Valid @RequestBody OrganizationDtos.AddTeamMemberRequest req,
            HttpServletRequest httpReq
    ) {
        organizationService.addTeamMember(
                user.userId(),
                user.email(),
                orgId,
                teamId,
                req.userId(),
                httpReq.getRemoteAddr()
        );
        return ApiResponse.ok(null);
    }

    @DeleteMapping("/{orgId}/teams/{teamId}/members/{targetUserId}")
    public ApiResponse<Void> removeTeamMember(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID teamId,
            @PathVariable UUID targetUserId,
            HttpServletRequest httpReq
    ) {
        organizationService.removeTeamMember(
                user.userId(),
                user.email(),
                orgId,
                teamId,
                targetUserId,
                httpReq.getRemoteAddr()
        );
        return ApiResponse.ok(null);
    }

    @GetMapping("/{orgId}/members")
    public ApiResponse<List<OrganizationDtos.MemberResponse>> listMembers(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId
    ) {
        return ApiResponse.ok(organizationService.listMembers(user.userId(), orgId));
    }

    @PatchMapping("/{orgId}/members/{membershipId}/role")
    public ApiResponse<OrganizationDtos.MemberResponse> updateMemberRole(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID membershipId,
            @Valid @RequestBody OrganizationDtos.UpdateMemberRoleRequest req,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(organizationService.updateMemberRole(
                user.userId(),
                user.email(),
                orgId,
                membershipId,
                req.roleId(),
                httpReq.getRemoteAddr()
        ));
    }

    @DeleteMapping("/{orgId}/members/{membershipId}")
    public ApiResponse<Void> removeMember(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID membershipId,
            HttpServletRequest httpReq
    ) {
        organizationService.removeMember(
                user.userId(),
                user.email(),
                orgId,
                membershipId,
                httpReq.getRemoteAddr()
        );
        return ApiResponse.ok(null);
    }

    @GetMapping("/{orgId}/invitations")
    public ApiResponse<List<OrganizationDtos.InvitationResponse>> listInvitations(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId
    ) {
        return ApiResponse.ok(organizationService.listInvitations(user.userId(), orgId));
    }

    @PostMapping("/{orgId}/invitations")
    public ResponseEntity<ApiResponse<OrganizationDtos.InvitationResponse>> createInvitation(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @Valid @RequestBody OrganizationDtos.InviteMemberRequest req,
            HttpServletRequest httpReq
    ) {
        var created = organizationService.createInvitation(
                user.userId(),
                user.email(),
                orgId,
                req,
                httpReq.getRemoteAddr()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @DeleteMapping("/{orgId}/invitations/{invitationId}")
    public ApiResponse<Void> revokeInvitation(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @PathVariable UUID invitationId,
            HttpServletRequest httpReq
    ) {
        organizationService.revokeInvitation(
                user.userId(),
                user.email(),
                orgId,
                invitationId,
                httpReq.getRemoteAddr()
        );
        return ApiResponse.ok(null);
    }
}
