package com.pivothub.business.life.weather.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.pivothub.pojo.vo.business.life.weather.WeatherCityVo;
import com.pivothub.pojo.vo.business.life.weather.WeatherVo;
import java.util.List;

public interface WeatherService {
    /**
     * 查询天气助手完整地区目录，包含当前用户已关注的地区。
     *
     * @return 可关注的城市和区县，按行政区划编码去重
     */
    List<WeatherCityVo> districts();

    /**
     * 查询当前用户关注的城市及天气，首个城市为默认城市。
     *
     * @return 按用户排序展示的城市列表，实况不可用时为 null，预报不可用时为空列表
     */
    List<WeatherVo> list();

    /**
     * 从城市目录选择城市并添加到当前用户的关注列表，同一城市不能重复添加。
     *
     * @param adcode 六位高德行政区划编码
     * @return 新增关注记录的唯一标识
     */
    String add(String adcode);

    /**
     * 取消当前用户对指定城市的关注，保留消息订阅开关。
     *
     * @param uuid 当前用户的城市关注记录唯一标识
     */
    void delete(String uuid);

    /**
     * 为定时任务查询指定城市的逐日预报，无需登录用户上下文。
     *
     * @param adcode 六位高德行政区划编码
     * @return 高德逐日预报数组，数据不可用时返回空数组
     */
    JsonNode forecast(String adcode);
}
