package com.pivothub.pojo.vo.system;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "系统配置分组")
public class SystemConfigGroupVo {
    @Schema(description = "分组标识，未分组时为 ungrouped")
    private String groupUuid;

    @Schema(description = "分组名称")
    private String groupName;

    @Schema(description = "分组显示顺序，升序")
    private Integer groupSort;

    @Schema(description = "按组内显示顺序排列的配置项")
    private List<SystemConfigVo> configs;
}
