package com.pivothub.pojo.dto.business.life.todo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
@Schema(description = "待办日历查询")
public class TodoCalendarDto {
    @Schema(description = "查询月份，格式为 yyyy-MM")
    @NotBlank
    @Pattern(regexp = "[1-9][0-9]{3}-(0[1-9]|1[0-2])")
    private String month;
}
