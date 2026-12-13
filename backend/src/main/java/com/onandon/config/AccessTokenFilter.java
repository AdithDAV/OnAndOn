package com.onandon.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * When ONANDON_ACCESS_TOKEN is set (it should be on any public deployment), every /api call must
 * send it in the X-Access-Token header. Locally it is unset and the API is open.
 */
@Component
public class AccessTokenFilter extends OncePerRequestFilter {

    private final byte[] token;

    public AccessTokenFilter(@Value("${onandon.access-token:}") String token) {
        this.token = token.isBlank() ? null : token.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return token == null
                || !request.getRequestURI().startsWith("/api/")
                || "/api/health".equals(request.getRequestURI())
                // Browsers send a CORS preflight without custom headers; the real request still needs the passcode.
                || "OPTIONS".equalsIgnoreCase(request.getMethod());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String sent = req.getHeader("X-Access-Token");
        if (sent != null && MessageDigest.isEqual(token, sent.getBytes(StandardCharsets.UTF_8))) {
            chain.doFilter(req, res);
        } else {
            res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Passcode required");
        }
    }
}
