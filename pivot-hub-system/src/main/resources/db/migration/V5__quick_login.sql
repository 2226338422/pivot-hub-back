ALTER TABLE sys_config MODIFY COLUMN config_type TINYINT NULL
    COMMENT '表单类型 1-文本 2-开关 3-整数 4-小数 5-单选 6-多选 7-日期时间 8-自定义多选';

INSERT INTO sys_config (uuid, config_key, config_value, config_name, config_type, status, remark)
SELECT REPLACE(UUID(), '-', ''), item.config_key, item.config_value, item.config_name,
       item.config_type, 1, item.remark
FROM (
    SELECT 'auth.quick-login.enabled' AS config_key, 'false' AS config_value,
           '快捷登录开关' AS config_name, 2 AS config_type, '仅允许已注册的白名单邮箱使用共享验证码' AS remark
    UNION ALL
    SELECT 'auth.quick-login.emails', '', '快捷登录邮箱', 8, '输入邮箱后按回车添加，支持批量粘贴'
    UNION ALL
    SELECT 'auth.quick-login.code', '', '快捷登录验证码', 1, '所有快捷登录邮箱共用一个六位数字验证码'
) item
WHERE NOT EXISTS (SELECT 1 FROM sys_config existing WHERE existing.config_key = item.config_key);

INSERT INTO sys_permission (uuid, name, menu_id, config_id, role_id, user_id, person_type, status)
SELECT REPLACE(UUID(), '-', ''), config.config_name, NULL, config.uuid, role.uuid, NULL, 1, 1
FROM sys_role role
INNER JOIN sys_config config
    ON config.config_key IN ('auth.quick-login.enabled', 'auth.quick-login.emails', 'auth.quick-login.code')
WHERE role.code = 'admin' AND role.status = 1 AND config.status = 1
  AND NOT EXISTS (
      SELECT 1 FROM sys_permission existing
      WHERE existing.role_id = role.uuid AND existing.person_type = 1 AND existing.config_id = config.uuid
  );
