package com.pivothub.business.life.weather.service;

import com.pivothub.common.schedule.ScheduledTaskHandler;

/** 定时检查当日预报，按城市及异常天气类型分别提醒。 */
public interface WeatherAlertService extends ScheduledTaskHandler {
}
