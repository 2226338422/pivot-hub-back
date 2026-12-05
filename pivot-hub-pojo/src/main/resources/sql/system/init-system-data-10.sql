-- 在系统库执行。先执行 system.sql，再按顺序执行 init-system-data.sql 至 init-system-data-9.sql。
-- 仅补充生活助手菜单和管理员权限，不覆盖已有菜单、角色或授权状态。

INSERT INTO sys_menu (uuid, code, menu_name, parent_id, web_url, icon, sort, status)
SELECT REPLACE(UUID(), '-', ''), 'life', '生活助手', '0',
       NULL, 'el-icon-house', 60, 1
WHERE NOT EXISTS (
    SELECT 1 FROM sys_menu existing WHERE existing.code = 'life'
);

INSERT INTO sys_menu (uuid, code, menu_name, parent_id, web_url, icon, sort, status)
SELECT REPLACE(UUID(), '-', ''), seed.code, seed.menu_name, parent.uuid,
       seed.web_url, seed.icon, seed.sort, 1
FROM (
    SELECT 'life_todo' AS code, '待办清单' AS menu_name,
           '/life/todo' AS web_url, 'el-icon-date' AS icon, 0 AS sort
    UNION ALL
    SELECT 'life_ledger', '记账', '/life/ledger', 'el-icon-wallet', 1
    UNION ALL
    SELECT 'life_weather', '天气订阅', '/life/weather', 'el-icon-sunny', 2
) seed
INNER JOIN sys_menu parent ON parent.code = 'life'
                          AND parent.parent_id = '0'
                          AND parent.status = 1
WHERE parent.uuid = (
    SELECT MIN(candidate.uuid)
    FROM sys_menu candidate
    WHERE candidate.code = 'life'
      AND candidate.parent_id = '0'
      AND candidate.status = 1
)
  AND NOT EXISTS (
      SELECT 1 FROM sys_menu existing WHERE existing.code = seed.code
  );

INSERT INTO sys_permission (uuid, name, menu_id, role_id, user_id, person_type, status)
SELECT REPLACE(UUID(), '-', ''), menu.menu_name,
       menu.uuid, role.uuid, NULL, 1, 1
FROM sys_menu menu
INNER JOIN sys_role role ON role.code = 'admin' AND role.status = 1
WHERE menu.status = 1
  AND menu.code IN ('life', 'life_todo', 'life_ledger', 'life_weather')
  AND NOT EXISTS (
      SELECT 1 FROM sys_permission existing
      WHERE existing.menu_id = menu.uuid
        AND existing.role_id = role.uuid
        AND existing.person_type = 1
  );
