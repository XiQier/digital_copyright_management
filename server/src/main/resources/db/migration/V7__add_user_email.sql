-- 为用户表添加邮箱字段
ALTER TABLE sys_user 
ADD COLUMN email VARCHAR(128) DEFAULT NULL COMMENT '邮箱地址' AFTER id_no_hash;
