package com.pivothub.pojo.vo.business.life.todo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@Schema(description = "待办列表及详情")
public class TodoVo {
    @Schema(description = "待办唯一标识")
    private String uuid;

    @Schema(description = "周期规则标识，普通待办为空")
    private String repeatUuid;

    @Schema(description = "待办标题")
    private String title;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态：0-待完成、1-已完成、2-已截止、3-已取消")
    private Integer status;

    @Schema(description = "是否已逾期，未开启自动截止且到期未完成时为真")
    private Boolean overdue;

    @Schema(description = "是否到期自动截止")
    private Boolean autoClose;

    @Schema(description = "是否开启提醒")
    private Boolean remindEnabled;

    @Schema(description = "是否已触发提醒，不代表消息已送达")
    private Boolean reminded;

    @Schema(description = "截止时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deadline;

    @Schema(description = "提醒时间，关闭提醒时为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime remindTime;

    @Schema(description = "实际完成时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime completedTime;
}
