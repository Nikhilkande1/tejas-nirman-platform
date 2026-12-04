package com.tejasnirman.identity;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LoggingPasswordResetNotifier implements PasswordResetNotifier {
    private static final Logger log = LoggerFactory.getLogger(LoggingPasswordResetNotifier.class);

    @Override
    public void sendResetLink(String email, String fullName, String rawResetToken) {
        log.info("Password reset dispatched for user={} (token length={})", email, rawResetToken.length());
    }
}
