package com.pivothub.common.feign;

import com.pivothub.pojo.dto.system.feign.MailCodeDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "pivot-hub-system", contextId = "systemMailClient", path = "/system/feign/mail")
public interface SystemMailClient {
    @PostMapping("/code")
    Boolean sendCodeMail(@RequestBody MailCodeDto dto);
}
