DROP TABLE IF EXISTS biz_todo_repeat;

CREATE TABLE biz_todo_repeat (
    uuid VARCHAR(32) NOT NULL PRIMARY KEY COMMENT '周期规则唯一标识',
    user_id VARCHAR(32) NOT NULL COMMENT '所属用户标识',
    title VARCHAR(100) NOT NULL COMMENT '默认标题',
    remark VARCHAR(1000) COMMENT '默认备注',
    repeat_type TINYINT NOT NULL COMMENT '重复类型：1每天，2每周，3每月',
    repeat_days VARCHAR(100) COMMENT '逗号分隔，每周1至7，每月1至31或-1表示月末，每天为空',
    start_date DATE NOT NULL COMMENT '开始日期（含）',
    end_date DATE NOT NULL COMMENT '结束日期（含）',
    deadline_time TIME NOT NULL COMMENT '计划当天的截止时刻',
    auto_close TINYINT NOT NULL DEFAULT 0 COMMENT '是否自动截止',
    remind_enabled TINYINT NOT NULL DEFAULT 0 COMMENT '是否开启提醒',
    remind_time TIME COMMENT '计划当天的提醒时刻',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0生效，1已取消，2已删除',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_repeat_user (user_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='周期待办规则';

ALTER TABLE biz_todo
    ADD COLUMN repeat_uuid VARCHAR(32) COMMENT '所属周期规则标识，普通待办为空',
    ADD UNIQUE INDEX uk_todo_repeat_day (repeat_uuid, (DATE(deadline)));
