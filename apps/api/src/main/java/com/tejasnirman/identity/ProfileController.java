package com.tejasnirman.identity;

import com.tejasnirman.authorization.AuthenticatedUser;
import com.tejasnirman.shared.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/profile")
public class ProfileController {
    private final AuthService authService;

    public ProfileController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping
    public ApiResponse<IdentityDtos.AuthUserResponse> getProfile(@AuthenticationPrincipal AuthenticatedUser user) {
        return ApiResponse.ok(authService.getCurrentUser(user.userId(), user.sessionId()));
    }

    @PatchMapping
    public ApiResponse<IdentityDtos.AuthUserResponse> updateProfile(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody IdentityDtos.UpdateProfileRequest req,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(authService.updateProfile(user.userId(), user.sessionId(), req, httpReq.getRemoteAddr()));
    }

    @GetMapping("/sessions")
    public ApiResponse<List<IdentityDtos.SessionResponse>> listSessions(
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return ApiResponse.ok(authService.listActiveSessions(user.userId(), user.sessionId()));
    }

    @DeleteMapping("/sessions/{sessionId}")
    public ApiResponse<Void> revokeSession(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID sessionId,
            HttpServletRequest httpReq
    ) {
        authService.revokeSession(user.userId(), sessionId, user.email(), httpReq.getRemoteAddr());
        return ApiResponse.ok(null);
    }
}
