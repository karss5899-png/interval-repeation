-- 迁移脚本：将管理员信息从 sys_admin 表迁移到 sys_user 表
-- 1. 添加 is_admin 字段到 sys_user 表
ALTER TABLE `sys_user` 
ADD COLUMN `is_admin` INT DEFAULT 0 COMMENT '是否是超级管理员 0-否 1-是' AFTER `avatar`;

-- 2. 将 sys_admin 表中的管理员信息迁移到 sys_user 表
UPDATE `sys_user` u
INNER JOIN `sys_admin` a ON u.id = a.user_id
SET u.is_admin = 1
WHERE a.is_deleted = 0;

-- 3. 可选：删除 sys_admin 表（如果确认迁移成功）
-- DROP TABLE IF EXISTS `sys_admin`;

