package com.cyberrange.backend.practice.challenge.eduvault.security;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import tools.jackson.databind.json.JsonMapper;

@Configuration
public class EduVaultRateLimitConfig
        implements WebMvcConfigurer {

    private final EduVaultRateLimitInterceptor interceptor;

    public EduVaultRateLimitConfig(JsonMapper jsonMapper) {

        this.interceptor = new EduVaultRateLimitInterceptor(
                new EduVaultRateLimiter(),
                jsonMapper
        );
    }

    @Override
    public void addInterceptors(
            InterceptorRegistry registry
    ) {

        registry.addInterceptor(interceptor)
                .addPathPatterns(
                        "/api/v1/practice/database-security/eduvault",
                        "/api/v1/practice/database-security/eduvault/**"
                );
    }
}
