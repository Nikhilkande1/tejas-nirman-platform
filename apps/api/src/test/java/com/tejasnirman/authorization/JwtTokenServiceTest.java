package com.tejasnirman.authorization;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenServiceTest {

    @Test
    void rejectsWeakSecretUnder32Bytes() {
        assertThrows(IllegalStateException.class, () -> new JwtTokenService("short-secret", 900));
    }

    @Test
    void issuesAndParsesValidToken() {
        JwtTokenService service = new JwtTokenService("test-signing-key-with-more-than-thirty-two-bytes-length", 900);
        UUID userId = UUID.randomUUID();
        UUID sessionId = UUID.randomUUID();
        UUID orgId = UUID.randomUUID();

        String jwt = service.issueAccessToken(userId, sessionId, "user@tejasnirman.in", orgId);
        AuthenticatedUser parsed = service.parseAccessToken(jwt).orElseThrow();

        assertEquals(userId, parsed.userId());
        assertEquals(sessionId, parsed.sessionId());
        assertEquals("user@tejasnirman.in", parsed.email());
        assertEquals(orgId, parsed.activeOrganizationId());
    }
}
