package com.pivothub.business.life.todo.service;

import com.pivothub.common.schedule.ScheduledTaskHandler;

/** 定时将已开启自动截止、到达截止时间且仍待完成的待办标记为已截止。 */
public interface TodoAutoCloseService extends ScheduledTaskHandler {
}
