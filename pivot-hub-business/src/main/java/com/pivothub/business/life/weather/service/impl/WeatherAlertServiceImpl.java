package com.pivothub.business.life.weather.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.MissingNode;
import com.pivothub.business.life.weather.mapper.WeatherCityMapper;
import com.pivothub.business.life.weather.service.WeatherAlertService;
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
import java.time.ZoneId;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class WeatherAlertServiceImpl implements WeatherAlertService {
    private static final int HIGH_TEMPERATURE_CELSIUS = 35;
    private static final int LOW_TEMPERATURE_CELSIUS = 0;
    private static final int STRONG_WIND_LEVEL = 6;
    private static final Pattern WIND_LEVEL = Pattern.compile("[0-9]+");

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
        return ScheduledTaskConstants.WEATHER_ALERT_TASK_CODE;
    }

    @Override
    public String lockKey() {
        return BusinessRedisConstants.WEATHER_ALERT_LOCK_KEY;
    }

    @Override
    public ScheduledTaskExecutionResult execute(String runId, Instant startedAt) {
        String date = startedAt.atZone(ZoneId.of("Asia/Shanghai")).toLocalDate().toString();
        String messageType = NotifyMessageType.WEATHER_ALERT.getValue();
        List<BizWeatherCity> rows = weatherCityMapper.findAll();
        Map<String, JsonNode> forecasts = new HashMap<>();
        int sent = 0;
        int failed = 0;
        String template = null;
        for (BizWeatherCity row : rows) {
            try {
                JsonNode today = forecasts.computeIfAbsent(row.getAdcode(), adcode -> {
                    for (JsonNode cast : weatherService.forecast(adcode)) {
                        if (date.equals(cast.path("date").asText())) return cast;
                    }
                    return MissingNode.getInstance();
                });
                if (today.isMissingNode()) {
                    failed++;
                    continue;
                }
                for (WeatherReminderKind kind : alertKinds(today)) {
                    try {
                        String eventKey = String.join(":", messageType, date, row.getUserId(),
                                row.getAdcode(), kind.getValue());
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
                        event.setTitle(kind.getName());
                        event.setReceiverUserIds(List.of(row.getUserId()));
                        event.setSourceId(row.getUuid());
                        String summary = kind.getName() + "：白天" + period(today, "day")
                                + "，夜间" + period(today, "night") + "。";
                        event.setBody(MessageTemplateRenderer.render(template, row.getCityName(), date, summary));
                        notifyMqProducer.send(event);
                        sent++;
                        cacheUtil.set(key, "1", DEDUP_TTL_DAYS, TimeUnit.DAYS);
                    } catch (RuntimeException failure) {
                        failed++;
                        log.warn("天气消息处理失败 runId={} subscriptionId={} kind={}", runId, row.getUuid(), kind, failure);
                    }
                }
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

    private static EnumSet<WeatherReminderKind> alertKinds(JsonNode cast) {
        EnumSet<WeatherReminderKind> kinds = EnumSet.noneOf(WeatherReminderKind.class);
        for (String prefix : List.of("day", "night")) {
            double temperature = cast.path(prefix + "temp").asDouble(Double.NaN);
            String conditions = cast.path(prefix + "weather").asText();
            if (temperature >= HIGH_TEMPERATURE_CELSIUS) kinds.add(WeatherReminderKind.HEAT);
            if (temperature <= LOW_TEMPERATURE_CELSIUS) kinds.add(WeatherReminderKind.COLD);
            if (conditions.contains("雨")) kinds.add(WeatherReminderKind.RAIN);
            if (conditions.contains("雪")) kinds.add(WeatherReminderKind.SNOW);
            if (WIND_LEVEL.matcher(cast.path(prefix + "power").asText()).results()
                    .anyMatch(match -> Integer.parseInt(match.group()) >= STRONG_WIND_LEVEL)) {
                kinds.add(WeatherReminderKind.WIND);
            }
        }
        return kinds;
    }

    private static String period(JsonNode cast, String prefix) {
        return cast.path(prefix + "weather").asText("未知") + " "
                + cast.path(prefix + "temp").asText("--") + "℃，风力"
                + cast.path(prefix + "power").asText("--") + "级";
    }
}
