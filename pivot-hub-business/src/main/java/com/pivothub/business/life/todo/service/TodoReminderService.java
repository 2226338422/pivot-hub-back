package com.pivothub.business.life.todo.service;

import com.pivothub.common.schedule.ScheduledTaskHandler;

/** 定时扫描已到提醒时间且尚未触发的待办，向所属用户发送提醒。 */
public interface TodoReminderService extends ScheduledTaskHandler {
}
