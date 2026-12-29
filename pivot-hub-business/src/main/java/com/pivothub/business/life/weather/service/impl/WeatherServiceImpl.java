package com.pivothub.business.life.weather.service.impl;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pivothub.business.life.weather.mapper.WeatherCityMapper;
import com.pivothub.business.life.weather.service.WeatherService;
import com.pivothub.business.map.amap.service.AmapService;
import com.pivothub.common.exception.BusinessException;
import com.pivothub.common.util.TLUtil;
import com.pivothub.commoncore.util.CacheUtil;
import com.pivothub.pojo.po.business.life.weather.BizWeatherCity;
import com.pivothub.pojo.vo.business.life.weather.WeatherCityVo;
import com.pivothub.pojo.vo.business.life.weather.WeatherVo;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import static com.pivothub.commoncore.constants.redis.BusinessRedisConstants.WEATHER_DISTRICT_LIST_KEY;
import static com.pivothub.commoncore.constants.redis.BusinessRedisConstants.WEATHER_FORECAST_KEY_PREFIX;
import static com.pivothub.commoncore.constants.redis.BusinessRedisConstants.WEATHER_LIVE_KEY_PREFIX;

@Slf4j
@Service
public class WeatherServiceImpl implements WeatherService {
    private static final long DIRECTORY_CACHE_HOURS = 24L;
    /** 日报和预警任务按地区复用预报，共用任务限流标识，避免占用订阅用户的查询额度。 */
    private static final String WEATHER_SCHEDULER_OPERATOR = "weather-scheduler";

    @Autowired
    private WeatherCityMapper weatherCityMapper;
    @Autowired
    private AmapService amapService;
    @Autowired
    private CacheUtil cacheUtil;
    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public List<WeatherCityVo> districts() {
        String saved = cacheUtil.get(WEATHER_DISTRICT_LIST_KEY);
        if (saved != null) {
            try {
                return objectMapper.readValue(saved, new TypeReference<List<WeatherCityVo>>() {});
            } catch (JsonProcessingException invalid) {
                log.warn("天气地区目录缓存无效，重新加载");
            }
        }
        String userId = TLUtil.get(TLUtil.USER_ID);
        var options = amapService.districts(userId);
        var cities = options.stream()
                .map(city -> {
                    WeatherCityVo option = new WeatherCityVo();
                    option.setProvince(city.getProvince());
                    String parent = city.getParentCity();
                    boolean showParent = parent != null && !parent.equals(city.getName());
                    option.setCityName(showParent ? parent + " · " + city.getName() : city.getName());
                    option.setAdcode(city.getAdcode());
                    return option;
                }).toList();
        cacheUtil.set(WEATHER_DISTRICT_LIST_KEY, objectMapper.valueToTree(cities).toString(),
                DIRECTORY_CACHE_HOURS, TimeUnit.HOURS);
        return cities;
    }

    @Override
    public String add(String adcode) {
        String userId = TLUtil.get(TLUtil.USER_ID);
        if (weatherCityMapper.existsByUserAndAdcode(userId, adcode)) {
            throw new BusinessException(409, "已关注该地区");
        }
        var city = districts().stream().filter(c -> c.getAdcode().equals(adcode)).findFirst()
                .orElseThrow(() -> new BusinessException("请选择有效地区"));
        BizWeatherCity row = new BizWeatherCity();
        row.setUuid(IdWorker.getIdStr());
        row.setUserId(userId);
        row.setProvince(city.getProvince());
        row.setCityName(city.getCityName());
        row.setAdcode(city.getAdcode());
        try {
            weatherCityMapper.insert(row);
        } catch (DuplicateKeyException duplicate) {
            throw new BusinessException(409, "已关注该地区");
        }
        return row.getUuid();
    }

    @Override
    public void delete(String uuid) {
        if (weatherCityMapper.delete(TLUtil.get(TLUtil.USER_ID), uuid) == 0) {
            throw new BusinessException(404, "未关注该城市");
        }
    }

    @Override
    public List<WeatherVo> list() {
        String userId = TLUtil.get(TLUtil.USER_ID);
        return weatherCityMapper.findByUser(userId).stream().map(city -> {
            JsonNode live = read(city.getAdcode(), false, userId);
            JsonNode casts = read(city.getAdcode(), true, userId);
            WeatherVo result = new WeatherVo();
            result.setUuid(city.getUuid());
            result.setProvince(city.getProvince());
            result.setCityName(city.getCityName());
            result.setAdcode(city.getAdcode());
            result.setSort(city.getSort());
            result.setLive(objectMapper.convertValue(live, new TypeReference<Map<String, String>>() {}));
            result.setCasts(objectMapper.convertValue(casts, new TypeReference<List<Map<String, String>>>() {}));
            return result;
        }).toList();
    }

    @Override
    public JsonNode forecast(String adcode) {
        return read(adcode, true, WEATHER_SCHEDULER_OPERATOR);
    }

    private JsonNode read(String adcode, boolean forecast, String operator) {
        String key = (forecast ? WEATHER_FORECAST_KEY_PREFIX : WEATHER_LIVE_KEY_PREFIX) + adcode;
        try {
            String saved = cacheUtil.get(key);
            if (saved != null) return objectMapper.readTree(saved);
            JsonNode row = amapService.weather(adcode, forecast, operator)
                    .path(forecast ? "forecasts" : "lives").path(0);
            JsonNode value = forecast ? row.path("casts") : row;
            if (adcode.equals(row.path("adcode").asText()) && valid(value, forecast)) {
                cacheUtil.set(key, value.toString(), forecast ? 60L : 15L, TimeUnit.MINUTES);
                return value;
            }
        } catch (BusinessException | JsonProcessingException | org.springframework.dao.DataAccessException failure) {
            log.warn("天气读取失败 adcode={} forecast={} type={}", adcode, forecast, failure.getClass().getSimpleName());
        }
        return forecast ? objectMapper.createArrayNode() : null;
    }

    private boolean valid(JsonNode value, boolean forecast) {
        if (forecast && (!value.isArray() || value.isEmpty())) return false;
        for (JsonNode item : forecast ? value : List.of(value)) {
            if (!item.isObject() || !item.hasNonNull(forecast ? "date" : "temperature")) return false;
            for (JsonNode field : item) {
                if (!field.isValueNode()) return false;
            }
        }
        return true;
    }
}
