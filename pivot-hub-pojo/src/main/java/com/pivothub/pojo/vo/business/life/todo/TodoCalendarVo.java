package com.pivothub.pojo.vo.business.life.todo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "每日待办统计")
public class TodoCalendarVo {
    @Schema(description = "截止日期，格式为 yyyy-MM-dd")
    private String day;

    @Schema(description = "当天截止的待办总数，不含已删除记录")
    private Integer total;
}
