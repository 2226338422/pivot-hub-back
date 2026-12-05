package com.pivothub.system.storage.controller.feign;

import com.pivothub.common.result.Result;
import com.pivothub.system.storage.service.SystemObjectStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/system/feign/storage")
public class SystemStorageFeignController {
    @Autowired
    private SystemObjectStorageService objectStorageService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<String> upload(@RequestPart("file") MultipartFile file,
                                 @RequestParam("email") String email,
                                 @RequestParam("type") String type,
                                 @RequestParam("acl") String acl) {
        return Result.success(objectStorageService.upload(file, email, type, acl));
    }

    @GetMapping("/url")
    public Result<String> url(@RequestParam(value = "uuid", required = false) String uuid,
                              @RequestParam("email") String email,
                              @RequestParam("type") String type) {
        return Result.success(objectStorageService.url(uuid, email, type));
    }
}
