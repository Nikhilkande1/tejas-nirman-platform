package com.tejasnirman.authorization;

import java.util.UUID;

public interface SessionValidatorPort {
    boolean isSessionActive(UUID sessionId, UUID userId);
}
