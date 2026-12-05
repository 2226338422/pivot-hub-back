package com.pivothub.business.ym.service.impl;

import com.pivothub.business.ym.service.BusinessYmDatabaseService;
import com.pivothub.common.feign.SystemStorageClient;
import com.pivothub.commoncore.enums.FileType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class BusinessYmDatabaseServiceImpl implements BusinessYmDatabaseService {
    private static final String ACL_PRIVATE = "private";

    @Lazy
    @Autowired
    private SystemStorageClient storageClient;

    @Override
    public String upload(String email, MultipartFile file) {
        return storageClient.upload(
                file, email, FileType.YM_DATABASE.getValue(), ACL_PRIVATE).getData();
    }

    @Override
    public String downloadUrl(String email) {
        return storageClient.url(null, email, FileType.YM_DATABASE.getValue()).getData();
    }
}
