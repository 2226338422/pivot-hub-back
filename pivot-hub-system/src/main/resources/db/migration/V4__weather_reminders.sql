UPDATE sys_menu
SET menu_name = '天气助手'
WHERE code = 'life_weather' AND menu_name = '天气订阅';

INSERT INTO sys_message_subscription (uuid, user_id, message_type, menu_id, name, detail, enabled, is_default, sort)
SELECT REPLACE(UUID(), '-', ''), NULL, s.message_type, m.uuid, s.name, s.detail, 0, 1, s.sort
FROM (
    SELECT 'weather_daily' AS message_type, '每日天气预报' AS name, '每天 08:00 接收订阅城市今天、明天和后天的天气预报' AS detail, 4 AS sort
    UNION ALL
    SELECT 'weather_alert', '异常天气提醒', '每天 07:00 至 21:00 整点检查高温、低温、大风、降雨和降雪，每个城市每类每天最多提醒一次', 5
) s JOIN sys_menu m ON m.code = 'life_weather';

INSERT INTO sys_message_template (uuid, message_type, body_template, item_template) VALUES
    (REPLACE(UUID(), '-', ''), 'weather_daily', CONCAT('{arg_1} 三天天气预报（{arg_2}）', CHAR(10), '{arg_3}'), NULL),
    (REPLACE(UUID(), '-', ''), 'weather_alert', CONCAT('{arg_1} {arg_2} 异常天气提醒', CHAR(10), '{arg_3}', CHAR(10), '请留意天气变化，合理安排出行。'), NULL);

INSERT INTO sys_scheduled_task (uuid, task_code, task_name, service_name, cron, status, sort, remark) VALUES
    (REPLACE(UUID(), '-', ''), 'weather_daily', '每日天气预报', 'business', '0 0 8 * * *', 1, 4, '按城市合并发送今天、明天和后天的天气预报'),
    (REPLACE(UUID(), '-', ''), 'weather_alert', '异常天气提醒', 'business', '0 0 7-21 * * *', 1, 5, '每天 07:00 至 21:00 整点检查各城市的当日预报，按异常类型分别提醒');
