package com.pivothub.business.ym.controller;

import com.pivothub.business.ym.intercept.BusinessYmAuthInterceptor;
import com.pivothub.business.ym.service.BusinessYmAuthService;
import com.pivothub.business.ym.service.BusinessYmDatabaseService;
import com.pivothub.common.result.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/business/ym")
public class BusinessYmController {
    @Autowired
    private BusinessYmAuthService authService;
    @Autowired
    private BusinessYmDatabaseService databaseService;

    @PostMapping("/auth/code")
    public Result<String> sendCode(@RequestParam("email") String email) {
        authService.sendCode(email);
        return Result.success("验证码已发送");
    }

    @PostMapping("/auth/login")
    public Result<String> login(@RequestParam("email") String email,
                                @RequestParam("code") String code) {
        return Result.success(authService.login(email, code));
    }

    @PostMapping("/upload")
    public Result<String> upload(
            @RequestAttribute(BusinessYmAuthInterceptor.EMAIL_ATTRIBUTE) String email,
            @RequestParam("file") MultipartFile file) {
        return Result.success(databaseService.upload(email, file));
    }

    @GetMapping("/download")
    public Result<String> download(
            @RequestAttribute(BusinessYmAuthInterceptor.EMAIL_ATTRIBUTE) String email) {
        return Result.success(databaseService.downloadUrl(email));
    }
}
