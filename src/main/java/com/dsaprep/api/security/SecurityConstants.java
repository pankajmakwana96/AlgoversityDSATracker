package com.dsaprep.api.security;

/**
 * Security-related constants
 */
public final class SecurityConstants {

    private SecurityConstants() {
        // Prevent instantiation
    }

    public static final String TOKEN_PREFIX = "Bearer ";
    public static final String HEADER_STRING = "Authorization";
    public static final String TOKEN_TYPE = "JWT";

    // Public endpoints that don't require authentication
    public static final String[] PUBLIC_URLS = {
        "/api/v1/auth/**",
        "/api/v1/health",
        "/actuator/**",
        "/swagger-ui/**",
        "/api-docs/**",
        "/v3/api-docs/**",
        "/swagger-resources/**",
        "/webjars/**"
    };

    // OAuth2 endpoints
    public static final String[] OAUTH2_URLS = {
        "/oauth2/**",
        "/login/oauth2/**"
    };
}
