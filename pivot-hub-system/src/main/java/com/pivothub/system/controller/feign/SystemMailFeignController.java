package com.pivothub.system.controller.feign;

import com.pivothub.pojo.dto.system.feign.MailCodeDto;
import com.pivothub.system.service.MailCodeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/system/feign/mail")
public class SystemMailFeignController {
    @Autowired
    private MailCodeService mailCodeService;

    @PostMapping("/code")
    public Boolean sendCodeMail(@Valid @RequestBody MailCodeDto dto) {
        mailCodeService.sendCodeMail(dto);
        return true;
    }
}
