package com.tejasnirman.identity;

import com.tejasnirman.authorization.SessionValidatorPort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Component
public class SessionValidatorAdapter implements SessionValidatorPort {
    private final UserSessionRepository sessionRepository;

    public SessionValidatorAdapter(UserSessionRepository sessionRepository) {
        this.sessionRepository = sessionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isSessionActive(UUID sessionId, UUID userId) {
        return sessionRepository.existsByIdAndUserIdAndRevokedAtIsNullAndExpiresAtAfter(
                sessionId, userId, OffsetDateTime.now());
    }
}
