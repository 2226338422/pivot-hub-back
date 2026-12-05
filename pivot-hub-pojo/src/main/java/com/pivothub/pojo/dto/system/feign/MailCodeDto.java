package com.pivothub.pojo.dto.system.feign;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
@Schema(description = "验证码邮件请求")
public class MailCodeDto {
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String email;

    @NotBlank(message = "验证码不能为空")
    private String code;

    @NotNull(message = "验证码有效期不能为空")
    @Positive(message = "验证码有效期必须大于0")
    private Long ttlMinutes;

    @NotBlank(message = "验证码场景不能为空")
    private String scene;
}
