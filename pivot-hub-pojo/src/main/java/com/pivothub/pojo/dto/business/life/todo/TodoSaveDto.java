package com.pivothub.pojo.dto.business.life.todo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.OptBoolean;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@Schema(description = "新增或编辑待办")
public class TodoSaveDto {
    @Schema(description = "待办唯一标识，新增时不传，编辑时必填")
    @Size(max = 32)
    private String uuid;

    @Schema(description = "待办标题，最多100字")
    @NotBlank(message = "请输入待办标题")
    @Size(max = 100, message = "标题最多100字")
    private String title;

    @Schema(description = "备注，最多1000字")
    @Size(max = 1000, message = "备注最多1000字")
    private String remark;

    @Schema(description = "截止时间，格式为 yyyy-MM-dd HH:mm:ss，以5分钟为单位")
    @NotNull(message = "请选择截止时间")
    @JsonFormat(pattern = "uuuu-MM-dd HH:mm:ss", lenient = OptBoolean.FALSE)
    private LocalDateTime deadline;

    @Schema(description = "是否到期自动截止")
    @NotNull
    private Boolean autoClose = false;

    @Schema(description = "是否开启提醒")
    @NotNull
    private Boolean remindEnabled = false;

    @Schema(description = "提醒时间，开启提醒时必填，以5分钟为单位且不能晚于截止时间")
    @JsonFormat(pattern = "uuuu-MM-dd HH:mm:ss", lenient = OptBoolean.FALSE)
    private LocalDateTime remindTime;

    @AssertTrue(message = "请选择以5分钟为单位的时间")
    @Schema(hidden = true)
    public boolean isTimePrecisionValid() {
        return (deadline == null || isFiveMinuteMark(deadline))
                && (!Boolean.TRUE.equals(remindEnabled) || isFiveMinuteMark(remindTime));
    }

    private boolean isFiveMinuteMark(LocalDateTime time) {
        return time != null && time.getMinute() % 5 == 0 && time.getSecond() == 0 && time.getNano() == 0;
    }
}
