package com.tejasnirman.shared;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class AuthRateLimitFilter extends OncePerRequestFilter {
    private static final int MAX_TRACKED_KEYS = 5000;

    private final int maxAuthRequestsPerMinute;
    private final int maxPublicIntakeRequestsPerMinute;
    private final boolean trustProxyHeaders;
    private final ObjectMapper objectMapper;
    private final Map<String, WindowCounter> counters = new ConcurrentHashMap<>();

    public AuthRateLimitFilter(
            @Value("${tn.rate-limit.auth-requests-per-minute:30}") int maxAuthRequestsPerMinute,
            @Value("${tn.rate-limit.public-intake-per-minute:20}") int maxPublicIntakeRequestsPerMinute,
            @Value("${tn.security.trust-proxy-headers:false}") boolean trustProxyHeaders,
            ObjectMapper objectMapper
    ) {
        this.maxAuthRequestsPerMinute = maxAuthRequestsPerMinute;
        this.maxPublicIntakeRequestsPerMinute = maxPublicIntakeRequestsPerMinute;
        this.trustProxyHeaders = trustProxyHeaders;
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String path = request.getRequestURI();
        return !(isAuthEndpoint(path) || isPublicIntakeEndpoint(path));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String path = request.getRequestURI();
        long currentMinute = Instant.now().getEpochSecond() / 60;
        if (counters.size() > MAX_TRACKED_KEYS) {
            counters.entrySet().removeIf(entry -> entry.getValue().minuteWindow != currentMinute);
        }

        int limit = isAuthEndpoint(path) ? maxAuthRequestsPerMinute : maxPublicIntakeRequestsPerMinute;
        String bucket = isAuthEndpoint(path) ? path : "public-intake";
        String key = extractClientIp(request) + ":" + bucket;

        WindowCounter counter = counters.compute(key, (k, existing) -> {
            if (existing == null || existing.minuteWindow != currentMinute) {
                return new WindowCounter(currentMinute, 1);
            }
            return new WindowCounter(currentMinute, existing.count + 1);
        });

        if (counter.count > limit) {
            response.setStatus(ErrorCode.RATE_LIMIT_EXCEEDED.getStatus().value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            objectMapper.writeValue(
                    response.getOutputStream(),
                    ApiResponse.fail(ErrorCode.RATE_LIMIT_EXCEEDED, "Too many requests. Please wait a minute before retrying.")
            );
            return;
        }
        filterChain.doFilter(request, response);
    }

    private boolean isAuthEndpoint(String path) {
        return path.equals("/api/v1/auth/login")
                || path.equals("/api/v1/auth/register")
                || path.equals("/api/v1/auth/forgot-password")
                || path.equals("/api/v1/auth/reset-password");
    }

    private boolean isPublicIntakeEndpoint(String path) {
        return path.equals("/api/v1/public/enquiries")
                || path.equals("/api/v1/marketplace/loan-enquiries")
                || (path.startsWith("/api/v1/marketplace/properties/") && path.endsWith("/enquiries"))
                || (path.startsWith("/api/v1/services/") && path.endsWith("/enquiries"));
    }

    private String extractClientIp(HttpServletRequest request) {
        if (trustProxyHeaders) {
            String forwarded = request.getHeader("X-Forwarded-For");
            if (forwarded != null && !forwarded.isBlank()) {
                return forwarded.split(",")[0].trim();
            }
        }
        return request.getRemoteAddr() != null ? request.getRemoteAddr() : "unknown";
    }

    private record WindowCounter(long minuteWindow, int count) {}
}
