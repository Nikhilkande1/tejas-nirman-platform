package com.tejasnirman.identity;

public interface PasswordResetNotifier {
    void sendResetLink(String email, String fullName, String rawResetToken);
}
