DROP TABLE IF EXISTS sys_config_option;

CREATE TABLE sys_config_option (
    uuid           VARCHAR(32)  NOT NULL PRIMARY KEY COMMENT '选项标识',
    config_id      VARCHAR(32)  NOT NULL COMMENT '关联 sys_config.uuid',
    option_value   VARCHAR(100) NOT NULL COMMENT '保存到配置的选项值，不含英文逗号',
    option_name    VARCHAR(100) NOT NULL COMMENT '选项显示名称',
    sort           INT          NOT NULL DEFAULT 0 COMMENT '显示顺序，升序',
    status         TINYINT      NOT NULL DEFAULT 1 COMMENT '0 禁用，1 启用',
    create_user_id VARCHAR(32)  NULL COMMENT '创建人标识',
    update_user_id VARCHAR(32)  NULL COMMENT '更新人标识',
    create_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_config_option_value (config_id, option_value),
    CONSTRAINT fk_config_option_config FOREIGN KEY (config_id) REFERENCES sys_config (uuid) ON DELETE CASCADE,
    CONSTRAINT chk_config_option_value CHECK (CHAR_LENGTH(TRIM(option_value)) > 0 AND option_value NOT LIKE '%,%')
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置选项表';

INSERT INTO sys_config (uuid, config_key, config_value, config_name, config_type, status, remark)
SELECT REPLACE(UUID(), '-', ''), 'excel.import.mode', '1', 'Excel 导入模式', 5, 1,
       '严格导入时任一行校验失败则整批不导入，部分导入时仅写入校验通过的数据'
WHERE NOT EXISTS (SELECT 1 FROM sys_config WHERE config_key = 'excel.import.mode');

INSERT INTO sys_config_option (uuid, config_id, option_value, option_name, sort)
SELECT REPLACE(UUID(), '-', ''), c.uuid, opt.option_value, opt.option_name, opt.sort
FROM sys_config c
CROSS JOIN (
    SELECT '1' AS option_value, '严格导入' AS option_name, 1 AS sort
    UNION ALL
    SELECT '2', '仅导入校验通过的数据', 2
) opt
WHERE c.config_key = 'excel.import.mode';

INSERT INTO sys_permission (uuid, name, menu_id, config_id, role_id, user_id, person_type, status)
SELECT REPLACE(UUID(), '-', ''), c.config_name, NULL, c.uuid, r.uuid, NULL, 1, 1
FROM sys_role r
INNER JOIN sys_config c ON c.config_key = 'excel.import.mode' AND c.status = 1
WHERE r.code = 'admin' AND r.status = 1
  AND NOT EXISTS (
      SELECT 1 FROM sys_permission p
      WHERE p.role_id = r.uuid AND p.person_type = 1 AND p.config_id = c.uuid
  );
