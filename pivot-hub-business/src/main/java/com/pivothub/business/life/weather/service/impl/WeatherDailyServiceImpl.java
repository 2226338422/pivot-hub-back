package com.pivothub.business.life.weather.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.pivothub.business.life.weather.mapper.WeatherCityMapper;
import com.pivothub.business.life.weather.service.WeatherDailyService;
import com.pivothub.business.life.weather.service.WeatherService;
import com.pivothub.common.feign.SystemMessageTemplateClient;
import com.pivothub.common.notify.mq.NotifyMqProducer;
import com.pivothub.common.notify.template.MessageTemplateRenderer;
import com.pivothub.common.schedule.ScheduledTaskExecutionResult;
import com.pivothub.commoncore.constants.redis.BusinessRedisConstants;
import com.pivothub.commoncore.constants.system.ScheduledTaskConstants;
import com.pivothub.commoncore.enums.NotifyMessageType;
import com.pivothub.commoncore.enums.WeatherReminderKind;
import com.pivothub.commoncore.util.CacheUtil;
import com.pivothub.pojo.dto.system.notify.MessageTemplateQueryDto;
import com.pivothub.pojo.dto.system.notify.NotifyEventDto;
import com.pivothub.pojo.po.business.life.weather.BizWeatherCity;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class WeatherDailyServiceImpl implements WeatherDailyService {
    private static final List<String> FORECAST_DAYS = List.of("今天", "明天", "后天");

    private static final long DEDUP_TTL_DAYS = 2L;

    @Autowired
    private WeatherCityMapper weatherCityMapper;
    @Autowired
    private WeatherService weatherService;
    @Autowired
    private CacheUtil cacheUtil;
    @Autowired
    private NotifyMqProducer notifyMqProducer;
    @Lazy
    @Autowired
    private SystemMessageTemplateClient systemMessageTemplateClient;

    @Override
    public String taskCode() {
        return ScheduledTaskConstants.WEATHER_DAILY_TASK_CODE;
    }

    @Override
    public String lockKey() {
        return BusinessRedisConstants.WEATHER_DAILY_LOCK_KEY;
    }

    @Override
    public ScheduledTaskExecutionResult execute(String runId, Instant startedAt) {
        LocalDate startDate = startedAt.atZone(ZoneId.of("Asia/Shanghai")).toLocalDate();
        List<String> dates = startDate.datesUntil(startDate.plusDays(FORECAST_DAYS.size()))
                .map(LocalDate::toString).toList();
        String date = startDate.toString();
        String messageType = NotifyMessageType.WEATHER_DAILY.getValue();
        List<BizWeatherCity> rows = weatherCityMapper.findAll();
        Map<String, Map<String, JsonNode>> forecasts = new HashMap<>();
        int sent = 0;
        int failed = 0;
        String template = null;
        for (BizWeatherCity row : rows) {
            try {
                var byDate = forecasts.computeIfAbsent(row.getAdcode(), adcode -> {
                    Map<String, JsonNode> days = new HashMap<>();
                    for (JsonNode cast : weatherService.forecast(adcode)) {
                        String forecastDate = cast.path("date").asText();
                        if (dates.contains(forecastDate)) days.put(forecastDate, cast);
                    }
                    return days;
                });
                if (byDate.isEmpty()) {
                    failed++;
                    continue;
                }
                String eventKey = String.join(":", messageType, date, row.getUserId(), row.getAdcode());
                String id = UUID.nameUUIDFromBytes(eventKey.getBytes(StandardCharsets.UTF_8))
                        .toString().replace("-", "");
                String key = BusinessRedisConstants.WEATHER_REMINDER_DEDUP_KEY_PREFIX + id;
                if (cacheUtil.get(key) != null) {
                    continue;
                }
                if (template == null) {
                    MessageTemplateQueryDto query = new MessageTemplateQueryDto();
                    query.setMessageType(messageType);
                    template = systemMessageTemplateClient.get(query).getBodyTemplate();
                }
                NotifyEventDto event = new NotifyEventDto();
                event.setEventId(id);
                event.setMessageType(messageType);
                event.setTitle(WeatherReminderKind.DAILY.getName());
                event.setReceiverUserIds(List.of(row.getUserId()));
                event.setSourceId(row.getUuid());
                event.setBody(MessageTemplateRenderer.render(template, row.getCityName(), date, dailySummary(dates, byDate)));
                notifyMqProducer.send(event);
                sent++;
                cacheUtil.set(key, "1", DEDUP_TTL_DAYS, TimeUnit.DAYS);
            } catch (RuntimeException failure) {
                failed++;
                log.warn("天气提醒处理失败 runId={} subscriptionId={}", runId, row.getUuid(), failure);
            }
        }
        ScheduledTaskExecutionResult result = new ScheduledTaskExecutionResult();
        result.setResultSummary("扫描 " + rows.size() + " 条，已提交 " + sent + " 条，失败 " + failed + " 条");
        result.setResultJson("{\"scanned\":" + rows.size() + ",\"sent\":" + sent + ",\"failed\":" + failed + "}");
        if (failed > 0) {
            result.setErrorMessage("天气提醒处理失败 " + failed + " 条");
        }
        return result;
    }

    private static String dailySummary(List<String> dates, Map<String, JsonNode> byDate) {
        StringJoiner lines = new StringJoiner("\n");
        for (int i = 0; i < dates.size(); i++) {
            String date = dates.get(i);
            JsonNode cast = byDate.get(date);
            String detail = cast == null ? "暂无预报"
                    : "白天" + period(cast, "day") + "，夜间" + period(cast, "night") + "。";
            lines.add(FORECAST_DAYS.get(i) + "（" + date.substring(5) + "）" + detail);
        }
        return lines.toString();
    }

    private static String period(JsonNode cast, String prefix) {
        return cast.path(prefix + "weather").asText("未知") + " "
                + cast.path(prefix + "temp").asText("--") + "℃，风力"
                + cast.path(prefix + "power").asText("--") + "级";
    }
}
