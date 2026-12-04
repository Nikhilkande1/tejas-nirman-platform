package com.tejasnirman.authorization;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

@Service
public class AuthCookieService {
    public static final String ACCESS_COOKIE = "tn_access";
    public static final String REFRESH_COOKIE = "tn_refresh";

    private final boolean cookieSecure;
    private final long accessTtlSeconds;
    private final long refreshTtlSeconds;

    public AuthCookieService(
            @Value("${tn.security.cookie-secure:true}") boolean cookieSecure,
            @Value("${tn.security.jwt.access-token-ttl-seconds:900}") long accessTtlSeconds,
            @Value("${tn.security.jwt.refresh-token-ttl-seconds:604800}") long refreshTtlSeconds
    ) {
        this.cookieSecure = cookieSecure;
        this.accessTtlSeconds = accessTtlSeconds;
        this.refreshTtlSeconds = refreshTtlSeconds;
    }

    public void writeAuthCookies(HttpServletResponse response, String accessJwt, String refreshRawToken) {
        response.addHeader(HttpHeaders.SET_COOKIE, ResponseCookie.from(ACCESS_COOKIE, accessJwt)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/")
                .maxAge(accessTtlSeconds)
                .build()
                .toString());

        response.addHeader(HttpHeaders.SET_COOKIE, ResponseCookie.from(REFRESH_COOKIE, refreshRawToken)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/api/v1/auth")
                .maxAge(refreshTtlSeconds)
                .build()
                .toString());
    }

    public void clearAuthCookies(HttpServletResponse response) {
        response.addHeader(HttpHeaders.SET_COOKIE, ResponseCookie.from(ACCESS_COOKIE, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/")
                .maxAge(0)
                .build()
                .toString());

        response.addHeader(HttpHeaders.SET_COOKIE, ResponseCookie.from(REFRESH_COOKIE, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/api/v1/auth")
                .maxAge(0)
                .build()
                .toString());
    }
}
