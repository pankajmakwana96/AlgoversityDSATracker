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
        "/api/v1/topics/**",          // Public: Browse topics
        "/api/v1/patterns/**",        // Public: Browse patterns
        "/api/v1/companies/**",       // Public: Browse companies
        "/api/v1/questions/**",       // Public: Browse questions (read-only)
        "/dashboard/**",              // Public: Dashboard UI and APIs
        "/login",                     // Custom login page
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
