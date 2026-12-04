package com.tejasnirman.authorization;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

@Service
public class JwtTokenService {
    private final SecretKey signingKey;
    private final long accessTokenTtlSeconds;

    public JwtTokenService(
            @Value("${tn.security.jwt.secret}") String rawSecret,
            @Value("${tn.security.jwt.access-token-ttl-seconds:900}") long accessTokenTtlSeconds
    ) {
        if (rawSecret == null || rawSecret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException(
                    "TN_JWT_SECRET (tn.security.jwt.secret) must be configured with at least 32 bytes."
            );
        }
        this.signingKey = Keys.hmacShaKeyFor(rawSecret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenTtlSeconds = accessTokenTtlSeconds;
    }

    public String issueAccessToken(UUID userId, UUID sessionId, String email, UUID activeOrganizationId) {
        Instant now = Instant.now();
        Instant expires = now.plusSeconds(accessTokenTtlSeconds);
        var builder = Jwts.builder()
                .subject(userId.toString())
                .claim("sid", sessionId.toString())
                .claim("email", email)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expires));
        if (activeOrganizationId != null) {
            builder.claim("orgId", activeOrganizationId.toString());
        }
        return builder.signWith(signingKey).compact();
    }

    public Optional<AuthenticatedUser> parseAccessToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            UUID userId = UUID.fromString(claims.getSubject());
            UUID sessionId = UUID.fromString(claims.get("sid", String.class));
            String email = claims.get("email", String.class);
            String orgIdRaw = claims.get("orgId", String.class);
            UUID orgId = orgIdRaw != null ? UUID.fromString(orgIdRaw) : null;
            return Optional.of(new AuthenticatedUser(userId, sessionId, email, orgId));
        } catch (Exception ex) {
            return Optional.empty();
        }
    }

    public long getAccessTokenTtlSeconds() {
        return accessTokenTtlSeconds;
    }
}
