package com.tejasnirman.authorization;

import java.util.UUID;

public record AuthenticatedUser(
        UUID userId,
        UUID sessionId,
        String email,
        UUID activeOrganizationId
) {}
