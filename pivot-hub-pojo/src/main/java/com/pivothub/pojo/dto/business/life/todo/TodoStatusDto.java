package com.pivothub.pojo.dto.business.life.todo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "待办状态变更")
public class TodoStatusDto {
    @Schema(description = "待办唯一标识")
    @NotBlank
    @Size(max = 32)
    private String uuid;
}
