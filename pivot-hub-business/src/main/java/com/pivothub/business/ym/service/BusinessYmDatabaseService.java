package com.pivothub.business.ym.service;

import org.springframework.web.multipart.MultipartFile;

public interface BusinessYmDatabaseService {
    /**
     * 将 ym 数据库文件转发到系统存储服务。
     *
     * @param email 已认证的 ym 邮箱
     * @param file 数据库文件
     * @return 固定文件 UUID
     */
    String upload(String email, MultipartFile file);

    /**
     * 获取当前 ym 账号云端数据库的下载地址。
     *
     * @param email 已认证的 ym 邮箱
     * @return 私有签名下载地址
     */
    String downloadUrl(String email);
}
