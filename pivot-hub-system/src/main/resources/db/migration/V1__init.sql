-- PivotHub 系统库初始化脚本
-- 对应 pivot-hub-pojo/src/main/java/com/pivothub/pojo/po/system

CREATE TABLE sys_config (
    uuid           VARCHAR(32)  NOT NULL PRIMARY KEY COMMENT '主键',
    config_key     VARCHAR(100) NOT NULL COMMENT '配置键',
    config_value   TEXT         NULL COMMENT '配置值',
    config_name    VARCHAR(100) NULL COMMENT '配置名称',
    config_type    TINYINT      NULL COMMENT '表单类型 1-文本 2-开关 3-整数 4-小数 5-单选 6-多选 7-日期时间',
    status         TINYINT      NOT NULL DEFAULT 1 COMMENT '状态 0-禁用 1-正常',
    remark         VARCHAR(500) NULL COMMENT '备注',
    create_user_id VARCHAR(32)  NULL COMMENT '创建人uuid',
    update_user_id VARCHAR(32)  NULL COMMENT '更新人uuid',
    create_time    DATETIME     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time    DATETIME     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_sys_config_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

CREATE TABLE sys_scheduled_task (
    uuid           VARCHAR(32)  NOT NULL PRIMARY KEY COMMENT '主键',
    task_code      VARCHAR(64)  NOT NULL COMMENT '任务编码，全局唯一',
    task_name      VARCHAR(100) NOT NULL COMMENT '任务名称',
    service_name   VARCHAR(64)  NOT NULL COMMENT '执行任务的服务名称',
    cron           VARCHAR(64)  NOT NULL COMMENT 'Spring Cron执行表达式',
    status         TINYINT      NOT NULL DEFAULT 1 COMMENT '状态 0-停用 1-启用',
    sort           INT          NOT NULL DEFAULT 0 COMMENT '排序',
    remark         VARCHAR(500) NULL COMMENT '备注',
    create_user_id VARCHAR(32)  NULL COMMENT '创建人uuid',
    update_user_id VARCHAR(32)  NULL COMMENT '更新人uuid',
    create_time    DATETIME     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time    DATETIME     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_sys_scheduled_task_code (task_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统定时任务表';

CREATE TABLE sys_scheduled_task_run (
    uuid           VARCHAR(32)  NOT NULL PRIMARY KEY COMMENT '本次执行uuid',
    task_id        VARCHAR(32)  NOT NULL COMMENT '任务uuid，关联 sys_scheduled_task.uuid',
    status         TINYINT      NOT NULL COMMENT '0-执行中 1-成功 2-失败',
    result_summary VARCHAR(500) NULL COMMENT '执行结果摘要',
    result_json    JSON         NULL COMMENT '任务执行结果明细',
    error_message  VARCHAR(500) NULL COMMENT '失败原因',
    started_time   DATETIME     NOT NULL COMMENT '开始时间',
    finished_time  DATETIME     NULL COMMENT '结束时间',
    create_time    DATETIME     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time    DATETIME     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_sys_scheduled_task_run_task_time (task_id, started_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统定时任务执行记录表';

CREATE TABLE sys_file (
    uuid           VARCHAR(32)  NOT NULL PRIMARY KEY COMMENT '主键',
    file_name      VARCHAR(200) NOT NULL COMMENT '原始文件名',
    file_path      VARCHAR(500) NULL COMMENT '文件存储路径（OSS objectKey）',
    file_size      BIGINT       NULL COMMENT '文件大小（字节）',
    file_type      VARCHAR(100) NULL COMMENT '文件类型（MIME）',
    extension      VARCHAR(20)  NULL COMMENT '文件扩展名',
    module         VARCHAR(50)  NULL COMMENT '所属业务模块',
    type           VARCHAR(50)  NULL COMMENT '文件类型（avatar-头像 default_avatar-默认头像）',
    acl            VARCHAR(10)  NOT NULL DEFAULT 'public' COMMENT '访问模式 public-公共读 private-私有读',
    uploader_id    VARCHAR(32)  NULL COMMENT '上传者uuid',
    uploader_name  VARCHAR(50)  NULL COMMENT '上传者名称',
    status         TINYINT      NOT NULL DEFAULT 1 COMMENT '状态 0-删除 1-正常',
    create_user_id VARCHAR(32)  NULL COMMENT '创建人uuid',
    update_user_id VARCHAR(32)  NULL COMMENT '更新人uuid',
    create_time    DATETIME     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time    DATETIME     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_sys_file_module (module),
    KEY idx_sys_file_uploader (uploader_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件记录表';

CREATE TABLE sys_mail_code (
    uuid           VARCHAR(32)  NOT NULL PRIMARY KEY COMMENT '主键',
    email          VARCHAR(100) NOT NULL COMMENT '邮箱地址',
    code           VARCHAR(10)  NOT NULL COMMENT '验证码',
    scene          VARCHAR(20)  NULL COMMENT '用途 register/login/reset',
    used           TINYINT      NOT NULL DEFAULT 0 COMMENT '是否已使用 0-未使用 1-已使用',
    expire_time    DATETIME     NOT NULL COMMENT '过期时间',
    create_user_id VARCHAR(32)  NULL COMMENT '创建人uuid',
    update_user_id VARCHAR(32)  NULL COMMENT '更新人uuid',
    create_time    DATETIME     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time    DATETIME     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_sys_mail_code_email (email),
    KEY idx_sys_mail_code_expire_time (expire_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='邮箱验证码表';

CREATE TABLE sys_menu (
    uuid           VARCHAR(32)  NOT NULL PRIMARY KEY COMMENT '主键',
    code           VARCHAR(64)  NULL COMMENT '菜单编码',
    menu_name      VARCHAR(64)  NOT NULL COMMENT '菜单名称',
    parent_id      VARCHAR(32)  NULL DEFAULT '0' COMMENT '父菜单uuid，0为顶级',
    module_id      VARCHAR(32)  NULL COMMENT '模块uuid',
    web_url        VARCHAR(256) NULL COMMENT 'Web端路由路径',
    app_url        VARCHAR(256) NULL COMMENT 'App端路由路径',
    wxapp_url      VARCHAR(256) NULL COMMENT '微信小程序路由路径',
    wxapp_icon     VARCHAR(128) NULL COMMENT '微信小程序图标键',
    icon           VARCHAR(128) NULL COMMENT '图标',
    sort           INT          NOT NULL DEFAULT 0 COMMENT '排序',
    status         TINYINT      NOT NULL DEFAULT 1 COMMENT '状态 0-禁用 1-正常',
    create_user_id VARCHAR(32)  NULL COMMENT '创建人uuid',
    update_user_id VARCHAR(32)  NULL COMMENT '更新人uuid',
    create_time    DATETIME     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time    DATETIME     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_sys_menu_parent_id (parent_id),
    KEY idx_sys_menu_module_id (module_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统菜单表';

CREATE TABLE sys_notify_setting (
    uuid           VARCHAR(32) NOT NULL PRIMARY KEY COMMENT '主键',
    user_id        VARCHAR(32) NULL COMMENT '用户uuid，NULL 表示全局默认行',
    channel        VARCHAR(32) NOT NULL COMMENT '通知渠道 inbox/email/wxpusher',
    name           VARCHAR(64) NULL COMMENT '渠道名称',
    detail         VARCHAR(256) NULL COMMENT '渠道说明文案',
    enabled        TINYINT     NOT NULL DEFAULT 0 COMMENT '0-关闭 1-开启',
    require_bind   TINYINT     NOT NULL DEFAULT 0 COMMENT '0-无需绑定 1-需绑定',
    is_default     TINYINT     NOT NULL DEFAULT 0 COMMENT '0-用户设置 1-全局默认',
    sort           INT         NOT NULL DEFAULT 0 COMMENT '排序，正序展示',
    create_user_id VARCHAR(32) NULL COMMENT '创建人uuid',
    update_user_id VARCHAR(32) NULL COMMENT '更新人uuid',
    create_time    DATETIME    NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time    DATETIME    NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_sys_notify_setting_user_channel (user_id, channel)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户通知渠道设置表';

CREATE TABLE sys_operation_log (
    uuid            VARCHAR(32)  NOT NULL PRIMARY KEY COMMENT '主键',
    user_id         VARCHAR(32)  NULL COMMENT '用户uuid',
    username        VARCHAR(50)  NULL COMMENT '用户名',
    title           VARCHAR(100) NULL COMMENT '操作模块',
    method          VARCHAR(50)  NULL COMMENT '操作类型',
    request_method  VARCHAR(20)  NULL COMMENT '请求方法名',
    request_url     VARCHAR(200) NULL COMMENT '请求URL',
    request_params  TEXT         NULL COMMENT '请求参数JSON',
    response_result TEXT         NULL COMMENT '响应结果JSON',
    cost_time       BIGINT       NULL COMMENT '消耗时间（毫秒）',
    ip              VARCHAR(50)  NULL COMMENT '操作IP',
    location        VARCHAR(100) NULL COMMENT 'IP属地',
    browser         VARCHAR(50)  NULL COMMENT '浏览器',
    os              VARCHAR(50)  NULL COMMENT '操作系统',
    status          TINYINT      NOT NULL DEFAULT 1 COMMENT '状态 0-失败 1-成功',
    error_msg       TEXT         NULL COMMENT '异常信息',
    create_user_id  VARCHAR(32)  NULL COMMENT '创建人uuid',
    update_user_id  VARCHAR(32)  NULL COMMENT '更新人uuid',
    create_time     DATETIME     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_sys_operation_log_user_id (user_id),
    KEY idx_sys_operation_log_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

CREATE TABLE sys_permission (
    uuid           VARCHAR(32)  NOT NULL PRIMARY KEY COMMENT '主键',
    name           VARCHAR(100) NULL COMMENT '权限名称',
    menu_id        VARCHAR(32)  NULL COMMENT '菜单uuid',
    config_id      VARCHAR(32)  NULL COMMENT '系统配置uuid，关联 sys_config.uuid',
    role_id        VARCHAR(32)  NULL COMMENT '角色uuid',
    user_id        VARCHAR(32)  NULL COMMENT '用户uuid',
    person_type    TINYINT      NOT NULL COMMENT '归属类型 1-角色 2-用户',
    status         TINYINT      NOT NULL DEFAULT 1 COMMENT '状态 0-禁用 1-正常',
    create_user_id VARCHAR(32)  NULL COMMENT '创建人uuid',
    update_user_id VARCHAR(32)  NULL COMMENT '更新人uuid',
    create_time    DATETIME     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time    DATETIME     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_sys_permission_menu_id (menu_id),
    KEY idx_sys_permission_config_id (config_id),
    KEY idx_sys_permission_role_id (role_id),
    KEY idx_sys_permission_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统权限表';

CREATE TABLE sys_qq_info (
    uuid           VARCHAR(32)  NOT NULL PRIMARY KEY COMMENT '主键',
    openid         VARCHAR(128) NOT NULL COMMENT 'QQ openid',
    gender         VARCHAR(8)   NULL COMMENT '性别',
    gender_type    TINYINT      NULL COMMENT '性别类型',
    nickname       VARCHAR(128) NULL COMMENT '昵称',
    figureurl2     VARCHAR(512) NULL COMMENT '头像大图',
    figureurl1     VARCHAR(512) NULL COMMENT '头像中图',
    figureurl      VARCHAR(512) NULL COMMENT '头像',
    figureurl_qq   VARCHAR(512) NULL COMMENT 'QQ头像',
    figureurl_qq1  VARCHAR(512) NULL COMMENT 'QQ头像1',
    figureurl_qq2  VARCHAR(512) NULL COMMENT 'QQ头像2',
    status         TINYINT      NOT NULL DEFAULT 1 COMMENT '状态 0-弃用 1-启用',
    create_user_id VARCHAR(32)  NULL COMMENT '创建人uuid',
    update_user_id VARCHAR(32)  NULL COMMENT '更新人uuid',
    create_time    DATETIME     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time    DATETIME     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_sys_qq_info_openid (openid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='QQ用户信息表';

CREATE TABLE sys_role (
    uuid           VARCHAR(32)  NOT NULL PRIMARY KEY COMMENT '主键',
    code           VARCHAR(64)  NULL COMMENT '角色编码',
    name           VARCHAR(64)  NOT NULL COMMENT '角色名称',
    defa           TINYINT      NOT NULL DEFAULT 0 COMMENT '是否默认角色 0-否 1-是',
    sort           INT          NOT NULL DEFAULT 0 COMMENT '排序',
    status         TINYINT      NOT NULL DEFAULT 1 COMMENT '状态 0-已删除 1-正常',
    remark         VARCHAR(500) NULL COMMENT '备注',
    create_user_id VARCHAR(32)  NULL COMMENT '创建人uuid',
    update_user_id VARCHAR(32)  NULL COMMENT '更新人uuid',
    create_time    DATETIME     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time    DATETIME     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_sys_role_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统角色表';

CREATE TABLE sys_user (
    uuid           VARCHAR(32)  NOT NULL PRIMARY KEY COMMENT '主键',
    code           VARCHAR(64)  NULL COMMENT '用户编码',
    nickname       VARCHAR(64)  NULL COMMENT '昵称',
    email          VARCHAR(128) NULL COMMENT '邮箱',
    avatar_file_id VARCHAR(32)  NULL COMMENT '头像文件uuid（关联 sys_file.uuid）',
    province_codes JSON         NULL COMMENT '所在省份行政区划编码列表',
    role_id        VARCHAR(32)  NULL COMMENT '角色uuid',
    status         TINYINT      NOT NULL DEFAULT 1 COMMENT '状态 0-禁用 1-正常',
    remark         VARCHAR(500) NULL COMMENT '备注',
    create_user_id VARCHAR(32)  NULL COMMENT '创建人uuid',
    update_user_id VARCHAR(32)  NULL COMMENT '更新人uuid',
    create_time    DATETIME     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time    DATETIME     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_sys_user_code (code),
    UNIQUE KEY uk_sys_user_email (email),
    KEY idx_sys_user_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

CREATE TABLE sys_user_platform (
    uuid           VARCHAR(32)  NOT NULL PRIMARY KEY COMMENT '主键',
    user_id        VARCHAR(32)  NOT NULL COMMENT '用户uuid',
    qq_open_id     VARCHAR(128) NULL COMMENT 'QQ开放平台openid',
    qq_status      TINYINT      NOT NULL DEFAULT 0 COMMENT 'QQ绑定状态 0-未绑定 1-已绑定',
    wx_open_id     VARCHAR(128) NULL COMMENT '微信开放平台openid',
    wx_status      TINYINT      NOT NULL DEFAULT 0 COMMENT '微信绑定状态 0-未绑定 1-已绑定',
    wxpusher_uid   VARCHAR(64)  NULL COMMENT 'WxPusher推送uid',
    wxpusher_status TINYINT     NOT NULL DEFAULT 0 COMMENT 'WxPusher绑定状态 0-未绑定 1-已绑定',
    mall_aes       VARCHAR(256) NULL COMMENT 'Mall AES加密key',
    mall_status    TINYINT      NOT NULL DEFAULT 0 COMMENT 'Mall状态 0-禁用 1-正常',
    create_user_id VARCHAR(32)  NULL COMMENT '创建人uuid',
    update_user_id VARCHAR(32)  NULL COMMENT '更新人uuid',
    create_time    DATETIME     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time    DATETIME     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_sys_user_platform_user_id (user_id),
    UNIQUE KEY uk_sys_user_platform_qq_open_id (qq_open_id),
    UNIQUE KEY uk_sys_user_platform_wx_open_id (wx_open_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户平台账户表';

CREATE TABLE sys_user_role (
    uuid           VARCHAR(32) NOT NULL PRIMARY KEY COMMENT '主键',
    user_id        VARCHAR(32) NOT NULL COMMENT '用户uuid',
    role_id        VARCHAR(32) NOT NULL COMMENT '角色uuid',
    create_user_id VARCHAR(32) NULL COMMENT '创建人uuid',
    update_user_id VARCHAR(32) NULL COMMENT '更新人uuid',
    create_time    DATETIME    NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time    DATETIME    NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_sys_user_role_user_role (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

CREATE TABLE sys_announcement (
    uuid              VARCHAR(32)  NOT NULL PRIMARY KEY COMMENT '主键',
    title             VARCHAR(200) NOT NULL COMMENT '公告标题',
    content           TEXT         NOT NULL COMMENT '公告正文',
    status            TINYINT      NOT NULL DEFAULT 0 COMMENT '0-草稿 1-已发布 2-已撤回',
    publisher_id      VARCHAR(32)  NULL COMMENT '发布人uuid',
    publish_time      DATETIME     NULL COMMENT '发布时间',
    create_user_id    VARCHAR(32)  NULL COMMENT '创建人uuid',
    update_user_id    VARCHAR(32)  NULL COMMENT '更新人uuid',
    create_time       DATETIME     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time       DATETIME     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_sys_announcement_status_publish (status, publish_time, uuid),
    KEY idx_sys_announcement_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统公告表';

CREATE TABLE sys_announcement_file (
    uuid              VARCHAR(32) NOT NULL PRIMARY KEY COMMENT '主键',
    announcement_id   VARCHAR(32) NOT NULL COMMENT '公告uuid',
    file_id           VARCHAR(32) NOT NULL COMMENT '附件uuid',
    sort              INT NOT NULL DEFAULT 0 COMMENT '图片展示顺序',
    create_user_id    VARCHAR(32) NULL COMMENT '创建人uuid',
    update_user_id    VARCHAR(32) NULL COMMENT '更新人uuid',
    create_time       DATETIME NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time       DATETIME NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_sys_announcement_file (announcement_id, file_id),
    KEY idx_sys_announcement_file_sort (announcement_id, sort, uuid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告附件关联表';

CREATE TABLE sys_message_subscription (
    uuid         VARCHAR(32)  NOT NULL PRIMARY KEY COMMENT '主键',
    user_id      VARCHAR(32)  NULL COMMENT '用户 UUID，NULL 表示全局默认',
    message_type VARCHAR(32)  NOT NULL COMMENT '消息类型应用编码，如 public_push、typhoon_forecast',
    menu_id      VARCHAR(32)  NOT NULL COMMENT '来源菜单 UUID，关联 sys_menu.uuid',
    name         VARCHAR(64)  NULL COMMENT '订阅名称，由默认行提供',
    detail       VARCHAR(256) NULL COMMENT '订阅说明，由默认行提供',
    enabled      TINYINT      NOT NULL DEFAULT 0 COMMENT '0-关闭 1-开启',
    is_default   TINYINT      NOT NULL DEFAULT 0 COMMENT '0-用户设置 1-全局默认',
    sort         INT          NOT NULL DEFAULT 0 COMMENT '展示顺序，由默认行提供',
    create_time  DATETIME     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_sys_message_subscription_user_type (user_id, message_type),
    KEY idx_sys_message_subscription_type (message_type, is_default, enabled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息订阅设置表';

CREATE TABLE sys_user_message (
    uuid            VARCHAR(32)  NOT NULL PRIMARY KEY COMMENT '主键',
    event_id        VARCHAR(32)  NOT NULL COMMENT '消息事件 ID，MQ 重投时保持不变',
    user_id         VARCHAR(32)  NOT NULL COMMENT '接收用户 UUID',
    message_type    VARCHAR(32)  NOT NULL COMMENT '消息类型',
    menu_id         VARCHAR(32)  NOT NULL COMMENT '来源菜单 UUID，关联 sys_menu.uuid',
    channel         VARCHAR(32)  NOT NULL COMMENT '渠道：inbox、email、wxpusher',
    source_id       VARCHAR(64)  NULL COMMENT '来源业务 ID，如公告 UUID 或台风 ID',
    title           VARCHAR(200) NOT NULL COMMENT '消息标题',
    body            TEXT         NOT NULL COMMENT '消息正文',
    delivery_status TINYINT      NOT NULL DEFAULT 0 COMMENT '0-待投递 1-成功 2-失败',
    read_time       DATETIME     NULL COMMENT '站内信阅读时间，NULL 表示未读',
    create_time     DATETIME     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_sys_user_message_event_user_channel (event_id, user_id, channel),
    KEY idx_sys_user_message_inbox (user_id, channel, delivery_status, create_time, uuid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户消息与渠道投递记录表';

CREATE TABLE sys_message_template (
    uuid          VARCHAR(32) NOT NULL PRIMARY KEY COMMENT '主键',
    message_type  VARCHAR(32) NOT NULL COMMENT '消息类型应用编码，如 public_push、typhoon_forecast',
    body_template TEXT        NOT NULL COMMENT '正文模板，支持占位符',
    item_template TEXT        NULL COMMENT '单条明细模板，用于生成多行内容',
    create_time   DATETIME    NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME    NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_sys_message_template_type (message_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息模板表';

CREATE TABLE sys_mail_template (
    uuid             VARCHAR(32)  NOT NULL PRIMARY KEY COMMENT '主键',
    template_code    VARCHAR(64)  NOT NULL COMMENT '模板编码',
    template_name    VARCHAR(100) NOT NULL COMMENT '模板名称',
    subject_template VARCHAR(255) NOT NULL COMMENT '邮件主题模板',
    body_template    MEDIUMTEXT   NOT NULL COMMENT 'HTML 邮件正文模板',
    status           TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：0-停用 1-启用',
    create_user_id   VARCHAR(32)  NULL COMMENT '创建人',
    update_user_id   VARCHAR(32)  NULL COMMENT '更新人',
    create_time      DATETIME     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time      DATETIME     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_sys_mail_template_code (template_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='邮件模板表';

INSERT INTO sys_role (uuid, code, name, defa, sort, status) VALUES
    (REPLACE(UUID(), '-', ''), 'admin', '管理员', 0, 0, 1),
    (REPLACE(UUID(), '-', ''), 'default_user', '普通用户', 1, 0, 1);

INSERT INTO sys_menu (uuid, code, menu_name, parent_id, web_url, icon, wxapp_url, wxapp_icon, sort, status) VALUES
    (REPLACE(UUID(), '-', ''), 'home', '首页', '0', '/home', 'el-icon-s-home', NULL, NULL, 0, 1),
    (REPLACE(UUID(), '-', ''), 'community', '社区', '0', NULL, 'el-icon-chat-dot-round', NULL, 'icon-chat', 10, 1),
    (REPLACE(UUID(), '-', ''), 'system', '系统', '0', NULL, 'el-icon-setting', NULL, 'icon-settings', 20, 1),
    (REPLACE(UUID(), '-', ''), 'map', '地图', '0', NULL, 'el-icon-map-location', NULL, 'icon-pin', 30, 1),
    (REPLACE(UUID(), '-', ''), 'notify', '通知', '0', NULL, 'el-icon-bell', NULL, 'icon-bell', 40, 1),
    (REPLACE(UUID(), '-', ''), 'notice', '公告', '0', NULL, 'el-icon-document', NULL, 'icon-document', 50, 1),
    (REPLACE(UUID(), '-', ''), 'life', '生活助手', '0', NULL, 'el-icon-house', NULL, 'icon-house', 60, 1);

INSERT INTO sys_menu (uuid, code, menu_name, parent_id, web_url, icon, wxapp_url, wxapp_icon, sort, status)
SELECT REPLACE(UUID(), '-', ''), seed.code, seed.menu_name, parent.uuid,
       seed.web_url, seed.icon, seed.wxapp_url, seed.wxapp_icon, seed.sort, 1
FROM (
    SELECT 'community_developer' AS code, '开发者社区' AS menu_name, 'community' AS parent_code, '/community/developer' AS web_url,
           'el-icon-cpu' AS icon, '/pages/community/developer/index' AS wxapp_url, 'icon-code' AS wxapp_icon, 0 AS sort
    UNION ALL
    SELECT 'community_public', '公共社区', 'community', '/community/public',
           'el-icon-chat-line-round', '/pages/community/public/index', 'icon-globe', 1
    UNION ALL
    SELECT 'role_management', '角色管理', 'system', '/system/roles',
           'el-icon-user-solid', '/pages/system/roles/index', 'icon-role', 0
    UNION ALL
    SELECT 'system_settings', '系统设置', 'system', '/system/settings',
           'el-icon-setting', '/pages/system/settings/index', 'icon-settings', 2
    UNION ALL
    SELECT 'scheduled_tasks', '定时任务', 'system', '/system/scheduled-tasks',
           'el-icon-time', '/pages/system/scheduled-tasks/index', 'icon-calendar', 3
    UNION ALL
    SELECT 'map_favorites', '地点收藏', 'map', '/map/favorites',
           'el-icon-star-off', '/pages/map/favorites/index', 'icon-star', 0
    UNION ALL
    SELECT 'map_typhoon', '台风预测', 'map', '/map/typhoon',
           'el-icon-wind-power', '/pages/map/typhoon/index', 'icon-wind', 1
    UNION ALL
    SELECT 'notify_setting', '通知设置', 'notify', '/notify/settings',
           'el-icon-setting', '/pages/notify/settings/index', 'icon-settings', 0
    UNION ALL
    SELECT 'message_subscription', '消息订阅管理', 'notify', '/notify/subscriptions',
           'el-icon-message', '/pages/notify/subscriptions/index', 'icon-subscription', 1
    UNION ALL
    SELECT 'message_template', '消息模板管理', 'notify', '/notify/templates',
           'el-icon-document', '/pages/notify/templates/index', 'icon-template', 2
    UNION ALL
    SELECT 'inbox', '站内信', 'notify', '/notify/inbox',
           'el-icon-message', '/pages/notify/inbox/index', 'icon-inbox', 3
    UNION ALL
    SELECT 'notice_list', '公告列表', 'notice', '/notice/list',
           'el-icon-document', '/pages/announcement/list/index', 'icon-document', 0
    UNION ALL
    SELECT 'notice_manage', '公告管理', 'notice', '/notice/manage',
           'el-icon-edit-outline', '/pages/announcement/manage/index', 'icon-edit', 1
    UNION ALL
    SELECT 'life_todo', '待办清单', 'life', '/life/todo',
           'el-icon-date', '/pages/life/todo/index', 'icon-check', 0
    UNION ALL
    SELECT 'life_ledger', '记账', 'life', '/life/ledger',
           'el-icon-wallet', '/pages/life/ledger/index', 'icon-wallet', 1
    UNION ALL
    SELECT 'life_weather', '天气订阅', 'life', '/life/weather',
           'el-icon-sunny', '/pages/life/weather/index', 'icon-sun', 2
) seed
INNER JOIN sys_menu parent ON parent.code = seed.parent_code
                          AND parent.parent_id = '0';

INSERT INTO sys_config (uuid, config_key, config_value, config_name, config_type, status, remark) VALUES
    (REPLACE(UUID(), '-', ''), 'typhoon.forecast.query_time', '', '台风预报查询时间', 7, 1, '按北京时间填写，留空使用任务实际执行时间');

INSERT INTO sys_permission (uuid, name, menu_id, role_id, person_type, status)
SELECT REPLACE(UUID(), '-', ''), m.menu_name, m.uuid, r.uuid, 1, 1
FROM sys_menu m CROSS JOIN sys_role r WHERE r.code = 'admin';

INSERT INTO sys_permission (uuid, name, config_id, role_id, person_type, status)
SELECT REPLACE(UUID(), '-', ''), c.config_name, c.uuid, r.uuid, 1, 1
FROM sys_config c CROSS JOIN sys_role r WHERE r.code = 'admin';

INSERT INTO sys_notify_setting (uuid, user_id, channel, name, detail, enabled, require_bind, is_default, sort) VALUES
    (REPLACE(UUID(), '-', ''), NULL, 'inbox', '站内信', '消息将发送到站内信', 1, 0, 1, 1),
    (REPLACE(UUID(), '-', ''), NULL, 'email', '邮箱', '绑定邮箱后可通过邮件接收通知', 0, 0, 1, 2),
    (REPLACE(UUID(), '-', ''), NULL, 'wxpusher', 'WxPusher 消息推送平台', '使用微信绑定后，可通过WxPusher 消息推送平台接收推送', 0, 1, 1, 3);

INSERT INTO sys_message_subscription (uuid, user_id, message_type, menu_id, name, detail, enabled, is_default, sort)
SELECT REPLACE(UUID(), '-', ''), NULL, s.message_type, m.uuid, s.name, s.detail, s.enabled, 1, s.sort
FROM (
    SELECT 'public_push' AS message_type, 'notice_list' AS menu_code, '公告推送' AS name, '接收新公告发布通知' AS detail, 1 AS enabled, 1 AS sort
    UNION ALL
    SELECT 'typhoon_forecast', 'map_typhoon', '台风预测', '接收台风预报更新通知', 0, 2
    UNION ALL
    SELECT 'todo_reminder', 'life_todo', '待办提醒', '接收个人待办事项提醒', 0, 3
) s JOIN sys_menu m ON m.code = s.menu_code;

INSERT INTO sys_message_template (uuid, message_type, body_template, item_template) VALUES
    (REPLACE(UUID(), '-', ''), 'public_push', '{arg_1}', NULL),
    (REPLACE(UUID(), '-', ''), 'typhoon_forecast',
     CONCAT('本次台风提醒共 {arg_1} 条。', CHAR(10), CHAR(10), '{arg_2}'), '- 台风「{arg_1}」｜{arg_2}'),
    (REPLACE(UUID(), '-', ''), 'todo_reminder',
     CONCAT('待办标题：{arg_1}', CHAR(10), '截止时间：{arg_2}', CHAR(10), '备注：{arg_3}'), NULL);

INSERT INTO sys_scheduled_task (uuid, task_code, task_name, service_name, cron, status, sort, remark) VALUES
    (REPLACE(UUID(), '-', ''), 'typhoon_forecast', '台风预报提醒', 'business', '0 0 10 * * *', 1, 1, '根据台风预测路径和用户所在省份发送提醒'),
    (REPLACE(UUID(), '-', ''), 'todo_reminder', '待办消息提醒', 'business', '0 0/5 * * * ?', 1, 2, '向待办所属用户发送到期提醒'),
    (REPLACE(UUID(), '-', ''), 'todo_auto_close', '待办自动截止', 'business', '30 0/5 * * * ?', 1, 3, '关闭已开启自动截止且到期未完成的待办');

INSERT INTO sys_mail_template
    (uuid, template_code, template_name, subject_template, body_template, status)
SELECT REPLACE(UUID(), '-', ''),
       'email_code',
       '邮箱验证码',
       '【枢集】您的安全验证码',
       CONCAT(
           '<html><body style="margin:0;padding:0;background-color:#f4f6f8;font-family:Arial,sans-serif;">',
           '<div style="width:100%;padding:40px 0;">',
           '<div style="max-width:600px;margin:0 auto;background-color:#ffffff;border-radius:8px;overflow:hidden;">',
           '<div style="background:linear-gradient(to bottom,#ffffff,#b2ebf2);padding:20px;text-align:center;">',
           '<img src="cid:Logo" alt="Logo" style="height:80px;width:auto;display:inline-block;"/>',
           '<div style="color:#006064;font-size:18px;margin-top:10px;font-weight:bold;">枢集</div></div>',
           '<div style="padding:40px 30px;">',
           '<h2 style="margin:0 0 20px;color:#333;font-size:24px;">身份验证</h2>',
           '<p style="color:#666;font-size:16px;line-height:1.5;">您好，{name}：</p>',
           '<p style="color:#666;font-size:16px;line-height:1.5;">您正在进行{scene}操作，本次验证码如下：</p>',
           '<div style="background-color:#f8f9fa;border-left:4px solid #4a90e2;padding:15px;margin:25px 0;text-align:center;">',
           '<span style="font-size:32px;font-weight:bold;color:#4a90e2;letter-spacing:5px;">{code}</span></div>',
           '<p style="color:#999;font-size:14px;">请勿将此验证码泄露给他人。</p>',
           '<p style="color:#999;font-size:14px;">该验证码将在 <strong>{ttl}分钟</strong> 后失效。</p>',
           '</div><div style="background-color:#f4f6f8;padding:20px;text-align:center;color:#999;font-size:12px;">',
           '<p style="margin:0;">系统邮件，请勿回复</p></div></div></div></body></html>'
       ),
       1;
