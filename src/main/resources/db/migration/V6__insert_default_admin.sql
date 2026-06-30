-- Default SUPER_ADMIN user: admin@system.com / Admin@1234!
-- Password is BCrypt encoded
INSERT INTO users (id, first_name, last_name, email, password, role, status, enabled, email_verified, auth_provider, created_at, failed_login_attempts, deleted)
VALUES (
    UUID(),
    'System',
    'Admin',
    'admin@system.com',
    '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj0oFHFKFxqe',
    'SUPER_ADMIN',
    'ACTIVE',
    TRUE,
    TRUE,
    'LOCAL',
    NOW(),
    0,
    FALSE
) ON DUPLICATE KEY UPDATE email = 'admin@system.com';
