package com.pivothub.pojo.vo.business.life.weather;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;
import lombok.Data;

@Data
@Schema(description = "已订阅城市的天气实况与预报")
public class WeatherVo {
    @Schema(description = "天气订阅唯一标识")
    private String uuid;

    @Schema(description = "所属省级行政区名称")
    private String province;

    @Schema(description = "城市名称")
    private String cityName;

    @Schema(description = "六位高德行政区划编码")
    private String adcode;

    @Schema(description = "排序值，越小越靠前，同值按添加时间升序排列")
    private Integer sort;

    @Schema(description = "高德天气实况，获取失败时为空", nullable = true)
    private Map<String, String> live;

    @Schema(description = "高德逐日天气预报，获取失败时返回空列表")
    private List<Map<String, String>> casts;
}
