package com.pivothub.pojo.vo.system;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "系统配置可选项")
public class SystemConfigOptionVo {
    @Schema(description = "配置保存的选项值")
    private String value;

    @Schema(description = "选项显示名称")
    private String label;
}
