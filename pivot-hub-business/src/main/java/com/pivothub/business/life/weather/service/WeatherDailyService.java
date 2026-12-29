package com.pivothub.business.life.weather.service;

import com.pivothub.common.schedule.ScheduledTaskHandler;

/** 每天按城市合并推送今天、明天和后天的天气预报。 */
public interface WeatherDailyService extends ScheduledTaskHandler {
}
