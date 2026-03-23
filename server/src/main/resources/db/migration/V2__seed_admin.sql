-- V2: Seed admin user with BCrypt hashed password
-- Password: 12345678 -> $2b$10$acq1AOW5EmZMFARynT.L0u8qPpqZBc7WcU8uXB26nWb4fZa5iq93S
DELETE FROM sys_user WHERE id = 1;
INSERT INTO sys_user (id, username, password_hash, role, status, real_name, credit_score, created_at, updated_at)
VALUES (1, 'admin', '$2b$10$acq1AOW5EmZMFARynT.L0u8qPpqZBc7WcU8uXB26nWb4fZa5iq93S', 'ADMIN', 'ACTIVE', '系统管理员', 100, CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3));
