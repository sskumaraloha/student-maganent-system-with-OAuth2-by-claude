package com.studentmgmt.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "application")
@Getter
@Setter
public class ApplicationProperties {

    private String version;
    private Jwt jwt = new Jwt();
    private FileStorage fileStorage = new FileStorage();
    private String frontendUrl;
    private String backendUrl;
    private RateLimit rateLimit = new RateLimit();
    private PasswordReset passwordReset = new PasswordReset();
    private EmailVerification emailVerification = new EmailVerification();
    private AccountLock accountLock = new AccountLock();

    @Getter
    @Setter
    public static class Jwt {
        private String secret;
        private long accessTokenExpiration;
        private long refreshTokenExpiration;
        private String issuer;
    }

    @Getter
    @Setter
    public static class FileStorage {
        private String uploadDir;
        private String[] allowedExtensions;
        private long maxFileSize;
    }

    @Getter
    @Setter
    public static class RateLimit {
        private RateLimitConfig login = new RateLimitConfig();
        private RateLimitConfig otp = new RateLimitConfig();
        private RateLimitConfig forgotPassword = new RateLimitConfig();

        @Getter
        @Setter
        public static class RateLimitConfig {
            private int capacity;
            private int refillTokens;
            private int refillDurationMinutes;
        }
    }

    @Getter
    @Setter
    public static class PasswordReset {
        private int tokenExpiryHours;
    }

    @Getter
    @Setter
    public static class EmailVerification {
        private int tokenExpiryHours;
    }

    @Getter
    @Setter
    public static class AccountLock {
        private int maxFailedAttempts;
        private int lockDurationMinutes;
    }
}
