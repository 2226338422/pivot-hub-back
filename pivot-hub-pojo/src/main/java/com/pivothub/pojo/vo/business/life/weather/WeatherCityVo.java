package com.pivothub.pojo.vo.business.life.weather;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "可订阅的天气城市")
public class WeatherCityVo {
    @Schema(description = "所属省级行政区名称")
    private String province;

    @Schema(description = "城市名称")
    private String cityName;

    @Schema(description = "六位高德行政区划编码")
    private String adcode;
}
