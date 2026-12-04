package com.tejasnirman.identity;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class IdentityDtos {
    private IdentityDtos() {}

    public record RegisterRequest(
            @NotBlank @Size(min = 2, max = 120) String fullName,
            @NotBlank @Email String email,
            @Pattern(regexp = "^$|^(\\+91)?[6-9]\\d{9}$", message = "Enter a valid Indian mobile number")
            String phone,
            @NotBlank
            @Size(min = 10, max = 128)
            @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$", message = "Password must include uppercase, lowercase, and a digit")
            String password
    ) {}

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password
    ) {}

    public record ForgotPasswordRequest(
            @NotBlank @Email String email
    ) {}

    public record ResetPasswordRequest(
            @NotBlank @Size(min = 16, max = 256) String token,
            @NotBlank
            @Size(min = 10, max = 128)
            @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$", message = "Password must include uppercase, lowercase, and a digit")
            String newPassword
    ) {}

    public record UpdateProfileRequest(
            @NotBlank @Size(min = 2, max = 120) String fullName,
            @Pattern(regexp = "^$|^(\\+91)?[6-9]\\d{9}$", message = "Enter a valid Indian mobile number")
            String phone,
            @NotBlank @Pattern(regexp = "^(METRIC_MM|METRIC_M|IMPERIAL_FT_IN)$")
            String preferredUnitSystem
    ) {}

    public record ForgotPasswordResponse(
            String message,
            String devResetToken
    ) {}

    public record AuthUserResponse(
            UUID id,
            String email,
            String fullName,
            String phone,
            String preferredUnitSystem,
            String preferredLocale,
            UUID activeOrganizationId,
            MembershipSummaryPort.OrgMembershipView activeOrganization,
            List<MembershipSummaryPort.OrgMembershipView> organizations,
            List<String> platformRoles
    ) {}

    public record SessionResponse(
            UUID id,
            String ipAddress,
            String userAgent,
            OffsetDateTime createdAt,
            OffsetDateTime expiresAt,
            boolean current
    ) {}
}
