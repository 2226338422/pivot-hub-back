package com.pivothub.pojo.vo.business.life.todo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@Schema(description = "周期待办规则详情")
public class TodoRepeatVo {
    @Schema(description = "待办标题")
    private String title;

    @Schema(description = "待办备注")
    private String remark;

    @Schema(description = "重复类型：1每天，2每周，3每月")
    private Integer repeatType;

    @Schema(description = "重复日期，英文逗号分隔。每天为空，每周1至7表示周一至周日，每月1至31表示日期，-1表示月末")
    private String repeatDays;

    @Schema(description = "重复开始日期（含当天）")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate repeatStartDate;

    @Schema(description = "重复结束日期（含当天）")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate repeatEndDate;

    @Schema(description = "每期截止时刻，日期部分为规则开始日")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deadline;

    @Schema(description = "是否到期自动截止")
    private Boolean autoClose;

    @Schema(description = "是否开启提醒")
    private Boolean remindEnabled;

    @Schema(description = "每期提醒时刻，日期部分为规则开始日，关闭提醒时为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime remindTime;

    @Schema(description = "周期规则状态：0生效，1已取消，2已删除")
    private Integer status;
}
