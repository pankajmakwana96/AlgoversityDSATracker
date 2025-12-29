package com.dsaprep.api.util;

/**
 * Application-wide constants
 */
public final class AppConstants {

    private AppConstants() {
        // Prevent instantiation
    }

    // API versioning
    public static final String API_V1 = "/api/v1";

    // Pagination defaults
    public static final String DEFAULT_PAGE_NUMBER = "0";
    public static final String DEFAULT_PAGE_SIZE = "20";
    public static final String MAX_PAGE_SIZE = "50";
    public static final String DEFAULT_SORT_BY = "id";
    public static final String DEFAULT_SORT_DIRECTION = "asc";

    // Cache names
    public static final String CACHE_QUESTIONS_LIST = "questions:list";
    public static final String CACHE_QUESTIONS_DETAIL = "questions:detail";
    public static final String CACHE_TOPICS_ALL = "topics:all";
    public static final String CACHE_PATTERNS_ALL = "patterns:all";
    public static final String CACHE_COMPANIES_ALL = "companies:all";
    public static final String CACHE_PROGRESS_DASHBOARD = "progress:dashboard";
    public static final String CACHE_PROGRESS_STREAK = "progress:streak";

    // JWT Claims
    public static final String JWT_CLAIM_USER_ID = "userId";
    public static final String JWT_CLAIM_ROLES = "roles";

    // Security
    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String TOKEN_PREFIX = "Bearer ";

    // OAuth2
    public static final String OAUTH2_AUTHORIZATION_REQUEST_COOKIE_NAME = "oauth2_auth_request";
    public static final String REDIRECT_URI_PARAM_COOKIE_NAME = "redirect_uri";
    public static final int OAUTH2_COOKIE_EXPIRE_SECONDS = 180;

    // Email templates
    public static final String EMAIL_VERIFICATION_SUBJECT = "Verify your email - DSA Prep";
    public static final String PASSWORD_RESET_SUBJECT = "Reset your password - DSA Prep";

    // Validation messages
    public static final String VALIDATION_EMAIL_REQUIRED = "Email is required";
    public static final String VALIDATION_EMAIL_INVALID = "Email is invalid";
    public static final String VALIDATION_PASSWORD_REQUIRED = "Password is required";
    public static final String VALIDATION_PASSWORD_PATTERN = "Password must be at least 8 characters with uppercase, lowercase, and number";
    public static final String VALIDATION_NAME_REQUIRED = "Name is required";

    // Error codes
    public static final String ERROR_AUTH_INVALID_CREDENTIALS = "AUTH_001";
    public static final String ERROR_AUTH_TOKEN_EXPIRED = "AUTH_002";
    public static final String ERROR_AUTH_INVALID_TOKEN = "AUTH_003";
    public static final String ERROR_AUTH_EMAIL_NOT_VERIFIED = "AUTH_004";
    public static final String ERROR_USER_NOT_FOUND = "USER_001";
    public static final String ERROR_USER_EMAIL_EXISTS = "USER_002";
    public static final String ERROR_QUESTION_NOT_FOUND = "QUESTION_001";
    public static final String ERROR_PROGRESS_INVALID_TRANSITION = "PROGRESS_001";
    public static final String ERROR_VALIDATION = "VALIDATION_001";
}
