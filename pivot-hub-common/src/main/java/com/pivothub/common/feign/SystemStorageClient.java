package com.pivothub.common.feign;

import com.pivothub.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

@FeignClient(name = "pivot-hub-system", contextId = "systemStorageClient", path = "/system/feign/storage")
public interface SystemStorageClient {
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    Result<String> upload(@RequestPart("file") MultipartFile file,
                          @RequestParam("email") String email,
                          @RequestParam("type") String type,
                          @RequestParam("acl") String acl);

    @GetMapping("/url")
    Result<String> url(@RequestParam(value = "uuid", required = false) String uuid,
                       @RequestParam("email") String email,
                       @RequestParam("type") String type);
}
