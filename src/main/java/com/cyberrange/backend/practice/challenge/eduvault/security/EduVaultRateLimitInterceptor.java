package com.cyberrange.backend.practice.challenge.eduvault.security;

import com.cyberrange.backend.common.response.ApiResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.servlet.HandlerInterceptor;

import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;

public final class EduVaultRateLimitInterceptor
        implements HandlerInterceptor {

    private final EduVaultRateLimiter limiter;
    private final JsonMapper jsonMapper;

    public EduVaultRateLimitInterceptor(
            EduVaultRateLimiter limiter,
            JsonMapper jsonMapper
    ) {
        this.limiter = limiter;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler
    ) throws Exception {

        var authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (!(authentication instanceof JwtAuthenticationToken jwt)
                || !jwt.isAuthenticated()) {
            return true;
        }

        boolean student = jwt.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        "ROLE_STUDENT".equals(
                                authority.getAuthority()
                        )
                );

        if (!student) {
            return true;
        }

        String method = request.getMethod();

        if ("OPTIONS".equalsIgnoreCase(method)) {
            return true;
        }

        boolean write =
                !"GET".equalsIgnoreCase(method)
                && !"HEAD".equalsIgnoreCase(method);

        var decision = limiter.acquire(
                jwt.getToken().getSubject(),
                write
        );

        if (decision.allowed()) {
            return true;
        }

        response.setStatus(
                HttpStatus.TOO_MANY_REQUESTS.value()
        );

        response.setContentType(
                MediaType.APPLICATION_JSON_VALUE
        );

        response.setCharacterEncoding(
                StandardCharsets.UTF_8.name()
        );

        response.setHeader(
                "Retry-After",
                Long.toString(decision.retryAfterSeconds())
        );

        response.setHeader(
                "Cache-Control",
                "no-store"
        );

        jsonMapper.writeValue(
                response.getOutputStream(),
                ApiResponse.error(
                        "EduVault request limit exceeded. "
                        + "Please try again later."
                )
        );

        return false;
    }
}
