package com.pivothub.pojo.dto.business.life.weather;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
@Schema(description = "添加天气订阅城市")
public class WeatherAddDto {
    @Schema(description = "城市目录中的六位高德行政区划编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    @Pattern(regexp = "[0-9]{6}", message = "城市编码无效")
    private String adcode;
}
