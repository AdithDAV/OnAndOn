package com.fittrack.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * A simple shared-secret check for a personal app. When fittrack.access-token is set, every
 * /api request must carry the same value in the X-App-Token header.
 */
public class AccessTokenInterceptor implements HandlerInterceptor {

    public static final String HEADER = "X-App-Token";
    private final String expected;

    public AccessTokenInterceptor(String expected) {
        this.expected = expected == null ? "" : expected;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (expected.isBlank() || HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }
        String given = request.getHeader(HEADER);
        if (given != null && MessageDigest.isEqual(given.getBytes(StandardCharsets.UTF_8),
                expected.getBytes(StandardCharsets.UTF_8))) {
            return true;
        }
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.getWriter().write("{\"status\":401,\"message\":\"Missing or wrong app token\",\"details\":[]}");
        return false;
    }
}
