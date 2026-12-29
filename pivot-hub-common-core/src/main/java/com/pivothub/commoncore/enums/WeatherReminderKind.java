package com.pivothub.commoncore.enums;

/** 天气提醒类别。异常类别编码参与消息去重，修改展示名称时保留编码。 */
public enum WeatherReminderKind implements ValueEnum<String> {
    DAILY("DAILY", NotifyMessageType.WEATHER_DAILY.getName()),
    HEAT("HEAT", "高温提醒"),
    COLD("COLD", "低温提醒"),
    WIND("WIND", "大风提醒"),
    RAIN("RAIN", "降雨提醒"),
    SNOW("SNOW", "降雪提醒");

    private final String value;
    private final String name;

    WeatherReminderKind(String value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public String getValue() {
        return value;
    }

    @Override
    public String getName() {
        return name;
    }
}
