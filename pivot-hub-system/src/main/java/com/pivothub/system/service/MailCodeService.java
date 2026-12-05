package com.pivothub.system.service;

import com.pivothub.pojo.dto.system.feign.MailCodeDto;

public interface MailCodeService {
    void sendCode(String email, String scene);

    /** 按业务场景发送调用方提供的验证码。 */
    void sendCodeMail(MailCodeDto dto);

    boolean verifyAndConsume(String email, String scene, String code);
}
