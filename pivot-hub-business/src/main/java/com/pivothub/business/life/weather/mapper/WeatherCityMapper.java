package com.pivothub.business.life.weather.mapper;

import com.pivothub.pojo.po.business.life.weather.BizWeatherCity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface WeatherCityMapper {
    /**
     * 判断当前用户是否已关注指定地区。
     *
     * @param userId 登录用户唯一标识
     * @param adcode 六位行政区划编码
     * @return 已关注时返回 true
     */
    boolean existsByUserAndAdcode(@Param("userId") String userId, @Param("adcode") String adcode);

    /**
     * 查询当前用户关注的城市。
     *
     * @param userId 登录用户唯一标识
     * @return 按排序值、创建时间和唯一标识升序排列的城市列表，第一项为默认城市
     */
    List<BizWeatherCity> findByUser(@Param("userId") String userId);

    /**
     * 供天气定时任务跨用户查询，消息接收权限由通知模块校验。
     *
     * @return 按行政区划编码排序的全部城市订阅，每条记录对应一个用户和城市
     */
    List<BizWeatherCity> findAll();

    /**
     * 添加城市，同一用户不能重复关注同一行政区划。
     *
     * @param city 包含登录用户标识和城市目录信息的订阅记录
     * @return 新增记录数
     */
    int insert(BizWeatherCity city);

    /**
     * 仅删除当前用户自己的天气订阅。
     *
     * @param userId 登录用户唯一标识
     * @param uuid 天气订阅唯一标识
     * @return 删除记录数，记录不存在或不属于当前用户时返回 0
     */
    int delete(@Param("userId") String userId, @Param("uuid") String uuid);
}
