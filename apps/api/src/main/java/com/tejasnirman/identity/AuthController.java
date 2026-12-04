package com.tejasnirman.identity;

import com.tejasnirman.authorization.AuthCookieService;
import com.tejasnirman.authorization.AuthenticatedUser;
import com.tejasnirman.shared.ApiResponse;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<IdentityDtos.AuthUserResponse>> register(
            @Valid @RequestBody IdentityDtos.RegisterRequest req,
            HttpServletRequest httpReq,
            HttpServletResponse httpRes
    ) {
        var user = authService.register(req, httpReq.getRemoteAddr(), httpReq.getHeader("User-Agent"), httpRes);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(user));
    }

    @PostMapping("/login")
    public ApiResponse<IdentityDtos.AuthUserResponse> login(
            @Valid @RequestBody IdentityDtos.LoginRequest req,
            HttpServletRequest httpReq,
            HttpServletResponse httpRes
    ) {
        return ApiResponse.ok(authService.login(req, httpReq.getRemoteAddr(), httpReq.getHeader("User-Agent"), httpRes));
    }

    @PostMapping("/refresh")
    public ApiResponse<IdentityDtos.AuthUserResponse> refresh(
            HttpServletRequest httpReq,
            HttpServletResponse httpRes
    ) {
        String refreshToken = extractRefreshCookie(httpReq);
        return ApiResponse.ok(authService.refresh(refreshToken, httpReq.getRemoteAddr(), httpRes));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(
            @AuthenticationPrincipal AuthenticatedUser user,
            HttpServletRequest httpReq,
            HttpServletResponse httpRes
    ) {
        authService.logout(
                user != null ? user.userId() : null,
                user != null ? user.sessionId() : null,
                user != null ? user.email() : null,
                httpReq.getRemoteAddr(),
                httpRes
        );
        return ApiResponse.ok(null);
    }

    @PostMapping("/forgot-password")
    public ApiResponse<IdentityDtos.ForgotPasswordResponse> forgotPassword(
            @Valid @RequestBody IdentityDtos.ForgotPasswordRequest req,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(authService.requestPasswordReset(req, httpReq.getRemoteAddr()));
    }

    @PostMapping("/reset-password")
    public ApiResponse<Void> resetPassword(
            @Valid @RequestBody IdentityDtos.ResetPasswordRequest req,
            HttpServletRequest httpReq
    ) {
        authService.resetPassword(req, httpReq.getRemoteAddr());
        return ApiResponse.ok(null);
    }

    @GetMapping("/me")
    public ApiResponse<IdentityDtos.AuthUserResponse> me(@AuthenticationPrincipal AuthenticatedUser user) {
        return ApiResponse.ok(authService.getCurrentUser(user.userId(), user.sessionId()));
    }

    private String extractRefreshCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return null;
        for (Cookie cookie : cookies) {
            if (AuthCookieService.REFRESH_COOKIE.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }
}
