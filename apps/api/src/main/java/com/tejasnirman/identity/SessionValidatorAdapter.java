package com.tejasnirman.identity;

import com.tejasnirman.authorization.SessionValidatorPort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Component
public class SessionValidatorAdapter implements SessionValidatorPort {
    private final UserSessionRepository sessionRepository;
    private final UserRepository userRepository;

    public SessionValidatorAdapter(UserSessionRepository sessionRepository, UserRepository userRepository) {
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isSessionActive(UUID sessionId, UUID userId) {
        boolean userActive = userRepository.findById(userId)
                .map(u -> "ACTIVE".equals(u.getStatus()))
                .orElse(false);
        return userActive && sessionRepository.existsByIdAndUserIdAndRevokedAtIsNullAndExpiresAtAfter(
                sessionId, userId, OffsetDateTime.now());
    }
}
