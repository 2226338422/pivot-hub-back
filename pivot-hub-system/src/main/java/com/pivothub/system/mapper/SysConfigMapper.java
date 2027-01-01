package com.pivothub.system.mapper;

import com.pivothub.pojo.vo.system.SystemConfigGroupVo;
import com.pivothub.pojo.vo.system.SystemConfigVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysConfigMapper {
    List<SystemConfigGroupVo> selectAuthorizedConfigGroups(@Param("userId") String userId);

    int batchUpdateAuthorizedConfigs(@Param("configs") List<SystemConfigVo> configs,
                                     @Param("userId") String userId);

    SystemConfigVo selectActiveConfig(@Param("configKey") String configKey);
}
