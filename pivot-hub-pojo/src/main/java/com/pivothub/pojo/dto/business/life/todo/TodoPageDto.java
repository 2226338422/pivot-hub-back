package com.pivothub.pojo.dto.business.life.todo;

import com.pivothub.pojo.dto.PageDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "待办分页查询")
public class TodoPageDto extends PageDto {
    @Schema(description = "待办标题，包含匹配")
    @Size(max = 100)
    private String title;

    @Schema(description = "待办状态，0-待完成、1-已完成、2-已截止、3-已取消")
    private Integer status;

    @Schema(description = "截止时间起点，含该时刻，格式为 yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deadlineStart;

    @Schema(description = "截止时间终点，不含该时刻，格式为 yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deadlineEnd;

    @Schema(description = "是否已逾期，不传则不限")
    private Boolean overdue;

    @Schema(description = "同一周期仅显示未过截止时间的最近一期")
    private Boolean onlyLatestRepeat = true;

    @AssertTrue(message = "截止时间起点必须早于终点")
    @Schema(hidden = true)
    public boolean isDeadlineRangeValid() {
        return deadlineStart == null || deadlineEnd == null || deadlineStart.isBefore(deadlineEnd);
    }
}
