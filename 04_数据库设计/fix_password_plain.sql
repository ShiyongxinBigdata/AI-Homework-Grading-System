/* 
 * 临时修复脚本：重置密码为明文
 * 用途：MVP阶段方便测试，生产环境严禁使用明文密码
 */
USE `ai_homework_db`;

UPDATE `sys_user` 
SET `password` = '123456' 
WHERE `username` IN ('teacher01', 'student01');

COMMIT;

