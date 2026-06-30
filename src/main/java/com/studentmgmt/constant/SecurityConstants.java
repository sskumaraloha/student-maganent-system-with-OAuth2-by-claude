package com.studentmgmt.constant;

public final class SecurityConstants {

    private SecurityConstants() {}

    public static final String[] PUBLIC_URLS = {
            "/api/v1/auth/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/api-docs/**",
            "/api/v1/files/download/**",
            "/login",
            "/register",
            "/forgot-password",
            "/verify-otp",
            "/oauth2/**",
            "/login/oauth2/**",
            "/actuator/health"
    };

    public static final String[] SWAGGER_WHITELIST = {
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/api-docs/**",
            "/webjars/**"
    };
}
