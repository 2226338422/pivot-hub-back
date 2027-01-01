ALTER TABLE sys_config
    ADD COLUMN group_uuid VARCHAR(32) NULL COMMENT '配置分组标识，同组配置使用同一标识' AFTER config_type,
    ADD COLUMN group_name VARCHAR(100) NULL COMMENT '分组名称' AFTER group_uuid,
    ADD COLUMN group_sort INT NOT NULL DEFAULT 0 COMMENT '分组显示顺序，升序，同组使用相同值' AFTER group_name,
    ADD COLUMN sort INT NOT NULL DEFAULT 0 COMMENT '组内配置项显示顺序，升序' AFTER group_sort;

UPDATE sys_config
CROSS JOIN (SELECT REPLACE(UUID(), '-', '') AS uuid_value LIMIT 1) AS login_group
SET group_uuid = login_group.uuid_value,
    group_name = '快捷登录',
    group_sort = 1,
    sort = CASE config_key
        WHEN 'auth.quick-login.enabled' THEN 1
        WHEN 'auth.quick-login.code' THEN 2
        WHEN 'auth.quick-login.emails' THEN 3
    END
WHERE config_key IN ('auth.quick-login.enabled', 'auth.quick-login.code', 'auth.quick-login.emails');

UPDATE sys_config
SET group_uuid = REPLACE(UUID(), '-', ''), group_name = 'Excel 导入', group_sort = 2, sort = 1
WHERE config_key = 'excel.import.mode';

UPDATE sys_config
SET group_uuid = REPLACE(UUID(), '-', ''), group_name = '台风预报', group_sort = 3, sort = 1
WHERE config_key = 'typhoon.forecast.query_time';
