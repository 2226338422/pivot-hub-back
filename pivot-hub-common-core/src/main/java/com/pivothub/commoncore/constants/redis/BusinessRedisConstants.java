package com.pivothub.commoncore.constants.redis;

/**
 * @ClassName: BusinessRedisConstants
 * @Description: 业务服务Redis key常量
 * @Author: lhb
 * @Date: 2026/10/7
 */

public class BusinessRedisConstants {
    public static final String KEY_BUSINESS_UNITE_PREFIX = "pivot:business:";

    /** 高德请求限流计数key前缀，后接用户标识:自然分钟窗口。 */
    public static final String MAP_AMAP_RATE_LIMIT_KEY_PREFIX = KEY_BUSINESS_UNITE_PREFIX + "map:amap:rate:";

    public static final String MAP_TYPHOON_CACHE_PREFIX = KEY_BUSINESS_UNITE_PREFIX + "map:typhoon:nmc:v1:";
    public static final String MAP_TYPHOON_LIST_CACHE_KEY = MAP_TYPHOON_CACHE_PREFIX + "list";
    public static final String MAP_TYPHOON_DETAIL_CACHE_KEY_PREFIX = MAP_TYPHOON_CACHE_PREFIX + "detail:";
    public static final String MAP_TYPHOON_LOCK_SUFFIX = ":rlock";
    public static final String MAP_TYPHOON_BACKOFF_SUFFIX = ":backoff";
    public static final String MAP_TYPHOON_FORECAST_LOCK_KEY = KEY_BUSINESS_UNITE_PREFIX + "map:typhoon:forecast:run";

    /** ym 邮箱验证码 key 前缀，后接规范化邮箱。 */
    public static final String YM_MAIL_CODE_KEY_PREFIX = KEY_BUSINESS_UNITE_PREFIX + "ym:mail:code:";
    /** ym 验证码发送限流 key 前缀，后接规范化邮箱。 */
    public static final String YM_MAIL_RATE_LIMIT_KEY_PREFIX = KEY_BUSINESS_UNITE_PREFIX + "ym:mail:rate:";
    /** ym 验证码错误次数 key 前缀，后接规范化邮箱。 */
    public static final String YM_LOGIN_FAILURE_KEY_PREFIX = KEY_BUSINESS_UNITE_PREFIX + "ym:login:failure:";
    /** ym 验证码有效期，单位：分钟。 */
    public static final Long YM_MAIL_CODE_TTL_MINUTES = 5L;
    /** ym 验证码发送间隔，单位：秒。 */
    public static final Long YM_MAIL_RATE_TTL_SECONDS = 60L;
    /** ym 验证码最大错误次数。 */
    public static final Long YM_LOGIN_FAILURE_LIMIT = 5L;

    /** 待办提醒定时任务的分布式锁 key。 */
    public static final String TODO_REMINDER_LOCK_KEY = KEY_BUSINESS_UNITE_PREFIX + "todo:reminder:run";
    /** 待办自动截止定时任务的分布式锁 key。 */
    public static final String TODO_AUTO_CLOSE_LOCK_KEY = KEY_BUSINESS_UNITE_PREFIX + "todo:auto-close:run";

    /** 天气助手城市目录缓存 key。 */
    public static final String WEATHER_CITY_LIST_KEY = KEY_BUSINESS_UNITE_PREFIX + "weather:cache:cities";
    /** 天气助手市区县完整目录缓存 key。 */
    public static final String WEATHER_DISTRICT_LIST_KEY = KEY_BUSINESS_UNITE_PREFIX + "weather:cache:districts";
    /** 天气实况缓存 key 前缀，后接行政区划编码。 */
    public static final String WEATHER_LIVE_KEY_PREFIX = KEY_BUSINESS_UNITE_PREFIX + "weather:cache:live:";
    /** 天气预报缓存 key 前缀，后接行政区划编码。 */
    public static final String WEATHER_FORECAST_KEY_PREFIX = KEY_BUSINESS_UNITE_PREFIX + "weather:cache:forecast:";
    /** 每日天气预报定时任务的分布式锁 key。 */
    public static final String WEATHER_DAILY_LOCK_KEY = KEY_BUSINESS_UNITE_PREFIX + "weather:reminder:weather_daily:run";
    /** 异常天气提醒定时任务的分布式锁 key。 */
    public static final String WEATHER_ALERT_LOCK_KEY = KEY_BUSINESS_UNITE_PREFIX + "weather:reminder:weather_alert:run";
    /** 天气提醒消息去重标记 key 前缀，后接消息事件 ID。 */
    public static final String WEATHER_REMINDER_DEDUP_KEY_PREFIX = KEY_BUSINESS_UNITE_PREFIX + "weather:reminder:";
}
