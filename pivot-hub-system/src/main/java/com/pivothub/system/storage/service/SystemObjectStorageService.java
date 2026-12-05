package com.pivothub.system.storage.service;

import org.springframework.web.multipart.MultipartFile;

public interface SystemObjectStorageService {
    /**
     * 上传并覆盖指定所有者的业务文件，同时新增或更新文件元数据。
     *
     * @param file 文件内容
     * @param email 已认证邮箱
     * @param type 文件业务类型
     * @param acl 文件访问模式
     * @return 固定文件 UUID
     */
    String upload(MultipartFile file, String email, String type, String acl);

    /**
     * 查询指定业务文件的访问地址。
     *
     * @param uuid 文件 UUID，ym 数据库可为空
     * @param email 已认证邮箱
     * @param type 文件业务类型
     * @return 公共访问地址或私有签名地址
     */
    String url(String uuid, String email, String type);
}
