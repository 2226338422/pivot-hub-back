-- 在系统库执行。先执行 init-system-data.sql 至 init-system-data-10.sql。
-- 按菜单编码更新微信小程序路由和图标。

-- ==================== sys_menu 字段 ====================
-- 缺哪列就执行对应的加列语句；已有字段跳过对应语句，新版 system.sql 已包含这两个字段。
ALTER TABLE sys_menu ADD COLUMN wxapp_url VARCHAR(256) NULL COMMENT '微信小程序路由路径' AFTER app_url;
ALTER TABLE sys_menu ADD COLUMN wxapp_icon VARCHAR(128) NULL COMMENT '微信小程序图标键' AFTER wxapp_url;

-- ==================== sys_menu 数据 ====================
-- wxapp_icon 直接保存字体图标类名。
-- 社区。
UPDATE sys_menu SET wxapp_icon = 'icon-chat' WHERE code = 'community';
UPDATE sys_menu SET wxapp_url = '/pages/community/developer/index' WHERE code = 'community_developer';
UPDATE sys_menu SET wxapp_icon = 'icon-code' WHERE code = 'community_developer';
UPDATE sys_menu SET wxapp_url = '/pages/community/public/index' WHERE code = 'community_public';
UPDATE sys_menu SET wxapp_icon = 'icon-globe' WHERE code = 'community_public';

-- 系统。
UPDATE sys_menu SET wxapp_icon = 'icon-settings' WHERE code = 'system';
UPDATE sys_menu SET wxapp_url = '/pages/system/roles/index' WHERE code = 'role_management';
UPDATE sys_menu SET wxapp_icon = 'icon-role' WHERE code = 'role_management';
UPDATE sys_menu SET wxapp_url = '/pages/system/settings/index' WHERE code = 'system_settings';
UPDATE sys_menu SET wxapp_icon = 'icon-settings' WHERE code = 'system_settings';
UPDATE sys_menu SET wxapp_url = '/pages/system/scheduled-tasks/index' WHERE code = 'scheduled_tasks';
UPDATE sys_menu SET wxapp_icon = 'icon-calendar' WHERE code = 'scheduled_tasks';

-- 地图。
UPDATE sys_menu SET wxapp_icon = 'icon-pin' WHERE code = 'map';
UPDATE sys_menu SET wxapp_url = '/pages/map/favorites/index' WHERE code = 'map_favorites';
UPDATE sys_menu SET wxapp_icon = 'icon-star' WHERE code = 'map_favorites';
UPDATE sys_menu SET wxapp_url = '/pages/map/typhoon/index' WHERE code = 'map_typhoon';
UPDATE sys_menu SET wxapp_icon = 'icon-wind' WHERE code = 'map_typhoon';

-- 通知。
UPDATE sys_menu SET wxapp_icon = 'icon-bell' WHERE code = 'notify';
UPDATE sys_menu SET wxapp_url = '/pages/notify/settings/index' WHERE code = 'notify_setting';
UPDATE sys_menu SET wxapp_icon = 'icon-settings' WHERE code = 'notify_setting';
UPDATE sys_menu SET wxapp_url = '/pages/notify/subscriptions/index' WHERE code = 'message_subscription';
UPDATE sys_menu SET wxapp_icon = 'icon-subscription' WHERE code = 'message_subscription';
UPDATE sys_menu SET wxapp_url = '/pages/notify/templates/index' WHERE code = 'message_template';
UPDATE sys_menu SET wxapp_icon = 'icon-template' WHERE code = 'message_template';
UPDATE sys_menu SET wxapp_url = '/pages/notify/inbox/index' WHERE code = 'inbox';
UPDATE sys_menu SET wxapp_icon = 'icon-inbox' WHERE code = 'inbox';

-- 公告。
UPDATE sys_menu SET wxapp_icon = 'icon-document' WHERE code = 'notice';
UPDATE sys_menu SET wxapp_url = '/pages/announcement/list/index' WHERE code = 'notice_list';
UPDATE sys_menu SET wxapp_icon = 'icon-document' WHERE code = 'notice_list';
UPDATE sys_menu SET wxapp_url = '/pages/announcement/manage/index' WHERE code = 'notice_manage';
UPDATE sys_menu SET wxapp_icon = 'icon-edit' WHERE code = 'notice_manage';

-- 生活助手。
UPDATE sys_menu SET wxapp_icon = 'icon-house' WHERE code = 'life';
UPDATE sys_menu SET wxapp_url = '/pages/life/todo/index' WHERE code = 'life_todo';
UPDATE sys_menu SET wxapp_icon = 'icon-check' WHERE code = 'life_todo';
UPDATE sys_menu SET wxapp_url = '/pages/life/ledger/index' WHERE code = 'life_ledger';
UPDATE sys_menu SET wxapp_icon = 'icon-wallet' WHERE code = 'life_ledger';
UPDATE sys_menu SET wxapp_url = '/pages/life/weather/index' WHERE code = 'life_weather';
UPDATE sys_menu SET wxapp_icon = 'icon-sun' WHERE code = 'life_weather';
