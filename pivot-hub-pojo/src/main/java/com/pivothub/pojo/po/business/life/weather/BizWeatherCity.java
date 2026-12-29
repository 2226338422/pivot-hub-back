package com.pivothub.pojo.po.business.life.weather;

import lombok.Data;
import java.time.LocalDateTime;

/** 用户关注的天气城市，消息接收开关由消息订阅模块管理。 */
@Data
public class BizWeatherCity {
    /** 天气订阅唯一标识。 */
    private String uuid;

    /** 所属用户唯一标识，与行政区划编码组成唯一键。 */
    private String userId;

    /** 所属省级行政区名称。 */
    private String province;

    /** 关注的城市名称。 */
    private String cityName;

    /** 六位高德行政区划编码。 */
    private String adcode;

    /** 排序值，默认 0，升序排列的首个城市为默认城市。 */
    private Integer sort;

    /** 添加城市的时间。 */
    private LocalDateTime createTime;

    /** 订阅记录最后更新时间。 */
    private LocalDateTime updateTime;
}
