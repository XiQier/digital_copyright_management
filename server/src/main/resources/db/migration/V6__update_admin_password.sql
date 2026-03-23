-- V6: 更新管理员密码为 12345678
-- BCrypt hash: $2b$10$acq1AOW5EmZMFARynT.L0u8qPpqZBc7WcU8uXB26nWb4fZa5iq93S
UPDATE sys_user SET password_hash = '$2b$10$acq1AOW5EmZMFARynT.L0u8qPpqZBc7WcU8uXB26nWb4fZa5iq93S' WHERE username = 'admin' AND id = 1;
