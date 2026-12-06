package com.tejasnirman.identity;

import com.tejasnirman.audit.AuditService;
import com.tejasnirman.authorization.AuthCookieService;
import com.tejasnirman.authorization.JwtTokenService;
import com.tejasnirman.authorization.TenantAuthorizationService;
import com.tejasnirman.shared.DomainException;
import com.tejasnirman.shared.ErrorCode;
import com.tejasnirman.shared.TokenHashUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;
    private final UserSessionRepository sessionRepository;
    private final PasswordResetTokenRepository resetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    private final AuthCookieService authCookieService;
    private final MembershipSummaryPort membershipSummaryPort;
    private final PlatformRolePort platformRolePort;
    private final TenantAuthorizationService tenantAuth;
    private final PasswordResetNotifier passwordResetNotifier;
    private final AuditService auditService;
    private final long refreshTokenTtlSeconds;
    private final boolean exposeDevTokens;

    public AuthService(
            UserRepository userRepository,
            UserProfileRepository profileRepository,
            UserSessionRepository sessionRepository,
            PasswordResetTokenRepository resetTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenService jwtTokenService,
            AuthCookieService authCookieService,
            MembershipSummaryPort membershipSummaryPort,
            PlatformRolePort platformRolePort,
            TenantAuthorizationService tenantAuth,
            PasswordResetNotifier passwordResetNotifier,
            AuditService auditService,
            @Value("${tn.security.jwt.refresh-token-ttl-seconds:604800}") long refreshTokenTtlSeconds,
            @Value("${tn.security.expose-dev-tokens:false}") boolean exposeDevTokens
    ) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.sessionRepository = sessionRepository;
        this.resetTokenRepository = resetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenService = jwtTokenService;
        this.authCookieService = authCookieService;
        this.membershipSummaryPort = membershipSummaryPort;
        this.platformRolePort = platformRolePort;
        this.tenantAuth = tenantAuth;
        this.passwordResetNotifier = passwordResetNotifier;
        this.auditService = auditService;
        this.refreshTokenTtlSeconds = refreshTokenTtlSeconds;
        this.exposeDevTokens = exposeDevTokens;
    }

    @Transactional
    public IdentityDtos.AuthUserResponse register(
            IdentityDtos.RegisterRequest req,
            String ipAddress,
            String userAgent,
            HttpServletResponse response
    ) {
        String email = req.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DomainException(ErrorCode.RESOURCE_CONFLICT, "An account with this email already exists");
        }

        OffsetDateTime now = OffsetDateTime.now();
        UserEntity user = new UserEntity();
        user.setId(UUID.randomUUID());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setFullName(req.fullName().trim());
        user.setPhone(req.phone() != null && !req.phone().isBlank() ? req.phone().trim() : null);
        user.setStatus("ACTIVE");
        user.setMfaEnabled(false);
        user.setLastLoginAt(now);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        userRepository.save(user);

        UserProfileEntity profile = new UserProfileEntity();
        profile.setUserId(user.getId());
        profile.setPreferredLocale("en-IN");
        profile.setPreferredUnitSystem("METRIC_MM");
        profile.setUpdatedAt(now);
        profileRepository.save(profile);

        UserSessionEntity session = createSessionAndCookies(user, null, ipAddress, userAgent, response);

        auditService.record(
                null,
                user.getId(),
                user.getEmail(),
                "USER_REGISTERED",
                "USER",
                user.getId().toString(),
                ipAddress,
                Map.of("sessionId", session.getId().toString())
        );

        return buildAuthUserResponse(user, profile, session.getActiveOrganizationId());
    }

    @Transactional
    public IdentityDtos.AuthUserResponse login(
            IdentityDtos.LoginRequest req,
            String ipAddress,
            String userAgent,
            HttpServletResponse response
    ) {
        String email = req.email().trim().toLowerCase();
        UserEntity user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new DomainException(ErrorCode.INVALID_CREDENTIALS, "Invalid email or password"));

        if (!"ACTIVE".equals(user.getStatus()) || !passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            auditService.record(
                    null,
                    user.getId(),
                    email,
                    "USER_LOGIN_FAILED",
                    "USER",
                    user.getId().toString(),
                    ipAddress,
                    Map.of()
            );
            throw new DomainException(ErrorCode.INVALID_CREDENTIALS, "Invalid email or password");
        }

        user.setLastLoginAt(OffsetDateTime.now());
        user.setUpdatedAt(OffsetDateTime.now());
        userRepository.save(user);

        List<MembershipSummaryPort.OrgMembershipView> orgs = membershipSummaryPort.listMembershipsForUser(user.getId());
        UUID defaultOrgId = orgs.isEmpty() ? null : orgs.get(0).organizationId();

        UserSessionEntity session = createSessionAndCookies(user, defaultOrgId, ipAddress, userAgent, response);
        UserProfileEntity profile = getOrCreateProfile(user.getId());

        auditService.record(
                defaultOrgId,
                user.getId(),
                user.getEmail(),
                "USER_LOGGED_IN",
                "SESSION",
                session.getId().toString(),
                ipAddress,
                Map.of()
        );

        return buildAuthUserResponse(user, profile, defaultOrgId);
    }

    @Transactional
    public IdentityDtos.AuthUserResponse refresh(
            String refreshRawToken,
            String ipAddress,
            HttpServletResponse response
    ) {
        if (refreshRawToken == null || refreshRawToken.isBlank()) {
            throw new DomainException(ErrorCode.AUTHENTICATION_REQUIRED, "Refresh token is missing");
        }
        String hash = TokenHashUtil.sha256Hex(refreshRawToken);
        UserSessionEntity session = sessionRepository.findByRefreshTokenHash(hash)
                .orElseThrow(() -> new DomainException(ErrorCode.AUTHENTICATION_REQUIRED, "Session not found"));

        OffsetDateTime now = OffsetDateTime.now();
        if (session.getRevokedAt() != null || session.getExpiresAt().isBefore(now)) {
            sessionRepository.revokeAllActiveByUserId(session.getUserId(), now);
            authCookieService.clearAuthCookies(response);
            throw new DomainException(ErrorCode.AUTHENTICATION_REQUIRED, "Session has expired or been revoked");
        }

        UserEntity user = userRepository.findById(session.getUserId())
                .orElseThrow(() -> new DomainException(ErrorCode.AUTHENTICATION_REQUIRED, "User not found"));
        if (!"ACTIVE".equals(user.getStatus())) {
            sessionRepository.revokeAllActiveByUserId(user.getId(), now);
            authCookieService.clearAuthCookies(response);
            throw new DomainException(ErrorCode.AUTHENTICATION_REQUIRED, "Your account is currently suspended");
        }

        String nextRefreshRaw = TokenHashUtil.generateOpaqueToken();
        session.setRefreshTokenHash(TokenHashUtil.sha256Hex(nextRefreshRaw));
        session.setExpiresAt(now.plusSeconds(refreshTokenTtlSeconds));
        sessionRepository.save(session);

        String accessJwt = jwtTokenService.issueAccessToken(
                user.getId(), session.getId(), user.getEmail(), session.getActiveOrganizationId());
        authCookieService.writeAuthCookies(response, accessJwt, nextRefreshRaw);

        UserProfileEntity profile = getOrCreateProfile(user.getId());
        return buildAuthUserResponse(user, profile, session.getActiveOrganizationId());
    }

    @Transactional
    public void logout(UUID userId, UUID sessionId, String email, String ipAddress, HttpServletResponse response) {
        if (sessionId != null && userId != null) {
            sessionRepository.findByIdAndUserId(sessionId, userId).ifPresent(session -> {
                session.setRevokedAt(OffsetDateTime.now());
                sessionRepository.save(session);
                auditService.record(
                        session.getActiveOrganizationId(),
                        userId,
                        email,
                        "USER_LOGGED_OUT",
                        "SESSION",
                        sessionId.toString(),
                        ipAddress,
                        Map.of()
                );
            });
        }
        authCookieService.clearAuthCookies(response);
    }

    @Transactional
    public IdentityDtos.ForgotPasswordResponse requestPasswordReset(
            IdentityDtos.ForgotPasswordRequest req,
            String ipAddress
    ) {
        String email = req.email().trim().toLowerCase();
        Optional<UserEntity> userOpt = userRepository.findByEmailIgnoreCase(email);
        String devToken = null;
        if (userOpt.isPresent()) {
            UserEntity user = userOpt.get();
            String rawToken = TokenHashUtil.generateOpaqueToken();
            PasswordResetTokenEntity tokenEntity = new PasswordResetTokenEntity();
            tokenEntity.setId(UUID.randomUUID());
            tokenEntity.setUserId(user.getId());
            tokenEntity.setTokenHash(TokenHashUtil.sha256Hex(rawToken));
            tokenEntity.setCreatedAt(OffsetDateTime.now());
            tokenEntity.setExpiresAt(OffsetDateTime.now().plusMinutes(30));
            resetTokenRepository.save(tokenEntity);

            passwordResetNotifier.sendResetLink(user.getEmail(), user.getFullName(), rawToken);
            auditService.record(
                    null,
                    user.getId(),
                    user.getEmail(),
                    "PASSWORD_RESET_REQUESTED",
                    "USER",
                    user.getId().toString(),
                    ipAddress,
                    Map.of()
            );
            if (exposeDevTokens) {
                devToken = rawToken;
            }
        }
        return new IdentityDtos.ForgotPasswordResponse(
                "If an account exists for that email, a password reset link has been issued.",
                devToken
        );
    }

    @Transactional
    public void resetPassword(IdentityDtos.ResetPasswordRequest req, String ipAddress) {
        String tokenHash = TokenHashUtil.sha256Hex(req.token().trim());
        PasswordResetTokenEntity resetToken = resetTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new DomainException(ErrorCode.TOKEN_INVALID_OR_EXPIRED, "Password reset token is invalid"));

        OffsetDateTime now = OffsetDateTime.now();
        if (resetToken.getUsedAt() != null || resetToken.getExpiresAt().isBefore(now)) {
            throw new DomainException(ErrorCode.TOKEN_INVALID_OR_EXPIRED, "Password reset token has expired or already been used");
        }

        UserEntity user = userRepository.findById(resetToken.getUserId())
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "User not found"));

        user.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        user.setUpdatedAt(now);
        userRepository.save(user);

        resetToken.setUsedAt(now);
        resetTokenRepository.save(resetToken);

        sessionRepository.revokeAllActiveByUserId(user.getId(), now);

        auditService.record(
                null,
                user.getId(),
                user.getEmail(),
                "PASSWORD_RESET_COMPLETED",
                "USER",
                user.getId().toString(),
                ipAddress,
                Map.of("revokedSessions", true)
        );
    }

    @Transactional(readOnly = true)
    public IdentityDtos.AuthUserResponse getCurrentUser(UUID userId, UUID sessionId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new DomainException(ErrorCode.AUTHENTICATION_REQUIRED, "User not found"));
        UserProfileEntity profile = getOrCreateProfile(userId);
        UUID activeOrgId = sessionRepository.findByIdAndUserId(sessionId, userId)
                .map(UserSessionEntity::getActiveOrganizationId)
                .orElse(null);
        return buildAuthUserResponse(user, profile, activeOrgId);
    }

    @Transactional
    public IdentityDtos.AuthUserResponse switchActiveOrganization(
            UUID userId,
            UUID sessionId,
            UUID targetOrgId,
            String ipAddress,
            HttpServletResponse response
    ) {
        tenantAuth.requireMembership(userId, targetOrgId);
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new DomainException(ErrorCode.AUTHENTICATION_REQUIRED, "User not found"));
        UserSessionEntity session = sessionRepository.findByIdAndUserId(sessionId, userId)
                .orElseThrow(() -> new DomainException(ErrorCode.AUTHENTICATION_REQUIRED, "Active session not found"));

        session.setActiveOrganizationId(targetOrgId);
        String nextRefreshRaw = TokenHashUtil.generateOpaqueToken();
        session.setRefreshTokenHash(TokenHashUtil.sha256Hex(nextRefreshRaw));
        sessionRepository.save(session);

        String accessJwt = jwtTokenService.issueAccessToken(user.getId(), session.getId(), user.getEmail(), targetOrgId);
        authCookieService.writeAuthCookies(response, accessJwt, nextRefreshRaw);

        auditService.record(
                targetOrgId,
                userId,
                user.getEmail(),
                "ORGANIZATION_SWITCHED",
                "ORGANIZATION",
                targetOrgId.toString(),
                ipAddress,
                Map.of("sessionId", sessionId.toString())
        );

        UserProfileEntity profile = getOrCreateProfile(userId);
        return buildAuthUserResponse(user, profile, targetOrgId);
    }

    @Transactional
    public void bindActiveOrganizationQuietly(UUID userId, UUID sessionId, UUID orgId, HttpServletResponse response) {
        UserEntity user = userRepository.findById(userId).orElse(null);
        UserSessionEntity session = sessionRepository.findByIdAndUserId(sessionId, userId).orElse(null);
        if (user != null && session != null) {
            session.setActiveOrganizationId(orgId);
            String nextRefreshRaw = TokenHashUtil.generateOpaqueToken();
            session.setRefreshTokenHash(TokenHashUtil.sha256Hex(nextRefreshRaw));
            sessionRepository.save(session);
            String accessJwt = jwtTokenService.issueAccessToken(user.getId(), session.getId(), user.getEmail(), orgId);
            authCookieService.writeAuthCookies(response, accessJwt, nextRefreshRaw);
        }
    }

    @Transactional
    public IdentityDtos.AuthUserResponse updateProfile(
            UUID userId,
            UUID sessionId,
            IdentityDtos.UpdateProfileRequest req,
            String ipAddress
    ) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "User not found"));
        user.setFullName(req.fullName().trim());
        user.setPhone(req.phone() != null && !req.phone().isBlank() ? req.phone().trim() : null);
        user.setUpdatedAt(OffsetDateTime.now());
        userRepository.save(user);

        UserProfileEntity profile = getOrCreateProfile(userId);
        profile.setPreferredUnitSystem(req.preferredUnitSystem());
        profile.setUpdatedAt(OffsetDateTime.now());
        profileRepository.save(profile);

        UUID activeOrgId = sessionRepository.findByIdAndUserId(sessionId, userId)
                .map(UserSessionEntity::getActiveOrganizationId)
                .orElse(null);

        auditService.record(
                activeOrgId,
                userId,
                user.getEmail(),
                "USER_PROFILE_UPDATED",
                "USER",
                userId.toString(),
                ipAddress,
                Map.of("preferredUnitSystem", req.preferredUnitSystem())
        );

        return buildAuthUserResponse(user, profile, activeOrgId);
    }

    @Transactional(readOnly = true)
    public List<IdentityDtos.SessionResponse> listActiveSessions(UUID userId, UUID currentSessionId) {
        return sessionRepository
                .findByUserIdAndRevokedAtIsNullAndExpiresAtAfterOrderByCreatedAtDesc(userId, OffsetDateTime.now())
                .stream()
                .map(s -> new IdentityDtos.SessionResponse(
                        s.getId(),
                        s.getIpAddress(),
                        s.getUserAgent(),
                        s.getCreatedAt(),
                        s.getExpiresAt(),
                        s.getId().equals(currentSessionId)
                ))
                .toList();
    }

    @Transactional
    public void revokeSession(UUID userId, UUID targetSessionId, String email, String ipAddress) {
        UserSessionEntity session = sessionRepository.findByIdAndUserId(targetSessionId, userId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Session not found"));
        session.setRevokedAt(OffsetDateTime.now());
        sessionRepository.save(session);
        auditService.record(
                session.getActiveOrganizationId(),
                userId,
                email,
                "SESSION_REVOKED",
                "SESSION",
                targetSessionId.toString(),
                ipAddress,
                Map.of()
        );
    }

    private UserSessionEntity createSessionAndCookies(
            UserEntity user,
            UUID activeOrgId,
            String ipAddress,
            String userAgent,
            HttpServletResponse response
    ) {
        OffsetDateTime now = OffsetDateTime.now();
        String refreshRaw = TokenHashUtil.generateOpaqueToken();
        UserSessionEntity session = new UserSessionEntity();
        session.setId(UUID.randomUUID());
        session.setUserId(user.getId());
        session.setActiveOrganizationId(activeOrgId);
        session.setRefreshTokenHash(TokenHashUtil.sha256Hex(refreshRaw));
        session.setIpAddress(ipAddress);
        session.setUserAgent(userAgent != null && userAgent.length() > 500 ? userAgent.substring(0, 500) : userAgent);
        session.setCreatedAt(now);
        session.setExpiresAt(now.plusSeconds(refreshTokenTtlSeconds));
        sessionRepository.save(session);

        String accessJwt = jwtTokenService.issueAccessToken(user.getId(), session.getId(), user.getEmail(), activeOrgId);
        authCookieService.writeAuthCookies(response, accessJwt, refreshRaw);
        return session;
    }

    private UserProfileEntity getOrCreateProfile(UUID userId) {
        return profileRepository.findById(userId).orElseGet(() -> {
            UserProfileEntity p = new UserProfileEntity();
            p.setUserId(userId);
            p.setPreferredLocale("en-IN");
            p.setPreferredUnitSystem("METRIC_MM");
            p.setUpdatedAt(OffsetDateTime.now());
            return profileRepository.save(p);
        });
    }

    private IdentityDtos.AuthUserResponse buildAuthUserResponse(
            UserEntity user,
            UserProfileEntity profile,
            UUID activeOrgId
    ) {
        List<MembershipSummaryPort.OrgMembershipView> orgs = membershipSummaryPort.listMembershipsForUser(user.getId());
        UUID resolvedActiveOrgId = activeOrgId;
        if (activeOrgId != null && orgs.stream().noneMatch(o -> o.organizationId().equals(activeOrgId))) {
            resolvedActiveOrgId = orgs.isEmpty() ? null : orgs.get(0).organizationId();
        }
        UUID finalOrgId = resolvedActiveOrgId;
        MembershipSummaryPort.OrgMembershipView activeOrg = finalOrgId == null
                ? null
                : orgs.stream().filter(o -> o.organizationId().equals(finalOrgId)).findFirst().orElse(null);

        return new IdentityDtos.AuthUserResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getPhone(),
                profile.getPreferredUnitSystem(),
                profile.getPreferredLocale(),
                finalOrgId,
                activeOrg,
                orgs,
                platformRolePort.listPlatformRoles(user.getId())
        );
    }
}
