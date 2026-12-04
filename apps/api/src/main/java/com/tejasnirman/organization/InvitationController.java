package com.tejasnirman.organization;

import com.tejasnirman.authorization.AuthenticatedUser;
import com.tejasnirman.identity.IdentityDtos;
import com.tejasnirman.shared.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/invitations")
public class InvitationController {
    private final OrganizationService organizationService;

    public InvitationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    @PostMapping("/accept")
    public ApiResponse<IdentityDtos.AuthUserResponse> acceptInvitation(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody OrganizationDtos.AcceptInvitationRequest req,
            HttpServletRequest httpReq,
            HttpServletResponse httpRes
    ) {
        return ApiResponse.ok(organizationService.acceptInvitation(
                user.userId(),
                user.sessionId(),
                user.email(),
                req.token(),
                httpReq.getRemoteAddr(),
                httpRes
        ));
    }
}
