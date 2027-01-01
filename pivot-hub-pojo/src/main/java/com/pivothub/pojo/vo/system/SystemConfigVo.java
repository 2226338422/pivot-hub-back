package com.pivothub.pojo.vo.system;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(title = "系统设置")
public class SystemConfigVo {
    @Schema(description = "配置 UUID")
    private String uuid;
    @Schema(description = "配置键")
    private String configKey;
    @Schema(description = "配置名称")
    private String configName;
    @Schema(description = "配置类型：1-文本，2-开关，3-整数，4-小数，5-单选，6-多选，7-日期时间，8-自定义多选")
    private Integer configType;
    @Schema(description = "组内配置项显示顺序，升序")
    private Integer sort;
    @Schema(description = "配置值，按文本返回")
    private String configValue;
    @Schema(description = "单选和多选的启用选项，按显示顺序返回，无选项时只读")
    private List<SystemConfigOptionVo> options;
    @Schema(description = "配置备注")
    private String remark;
}
