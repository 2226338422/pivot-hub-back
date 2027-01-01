package com.pivothub.system.service;

import com.pivothub.pojo.dto.system.SystemConfigItemDto;
import com.pivothub.pojo.vo.system.SystemConfigGroupVo;

import java.util.List;

public interface SystemConfigService {
    /**
     * 按分组和组内顺序查询当前用户可见的系统配置。
     *
     * @return 当前用户可见的配置分组，无可见配置时返回空列表
     */
    List<SystemConfigGroupVo> listAuthorizedConfigs();

    void saveConfigs(List<SystemConfigItemDto> items);

    String getConfigValue(String key);
}
