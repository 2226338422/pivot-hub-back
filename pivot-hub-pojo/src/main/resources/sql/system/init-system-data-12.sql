-- 系统库，先执行至 init-system-data-11.sql，依赖 life_todo 菜单。
INSERT INTO sys_message_subscription
    (uuid, user_id, message_type, menu_id, name, detail, enabled, is_default, sort)
SELECT REPLACE(UUID(), '-', ''), NULL, 'todo_reminder', m.uuid, '待办提醒', '接收个人待办事项提醒', 0, 1, 3
FROM sys_menu m
WHERE m.code = 'life_todo' AND m.status = 1
  AND NOT EXISTS (SELECT 1 FROM sys_message_subscription
                  WHERE message_type = 'todo_reminder' AND user_id IS NULL AND is_default = 1)
ORDER BY m.uuid LIMIT 1;

INSERT INTO sys_message_template (uuid, message_type, body_template, item_template)
SELECT REPLACE(UUID(), '-', ''), 'todo_reminder',
       CONCAT('待办标题：{arg_1}', CHAR(10), '截止时间：{arg_2}', CHAR(10), '备注：{arg_3}'), NULL
WHERE NOT EXISTS (SELECT 1 FROM sys_message_template WHERE message_type = 'todo_reminder');

INSERT INTO sys_scheduled_task (uuid, task_code, task_name, service_name, cron, status, sort, remark)
SELECT REPLACE(UUID(), '-', ''), t.code, t.name, 'business', t.cron, 1, t.sort, t.detail
FROM (
    SELECT 'todo_reminder' AS code, '待办消息提醒' AS name, '0 0/5 * * * ?' AS cron,
           2 AS sort, '向待办所属用户发送到期提醒' AS detail
    UNION ALL
    SELECT 'todo_auto_close', '待办自动截止', '30 0/5 * * * ?', 3, '关闭已开启自动截止且到期未完成的待办'
) t
WHERE NOT EXISTS (SELECT 1 FROM sys_scheduled_task existing WHERE existing.task_code = t.code);
