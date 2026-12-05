package com.pivothub.system.storage.service.impl;

import com.pivothub.common.config.AliyunConfig;
import com.pivothub.common.exception.SystemException;
import com.pivothub.common.util.OSSUtil;
import com.pivothub.commoncore.constants.oss.OssConstants;
import com.pivothub.commoncore.enums.FileType;
import com.pivothub.pojo.po.system.SysFile;
import com.pivothub.pojo.po.system.SysUser;
import com.pivothub.system.file.service.FileService;
import com.pivothub.system.mapper.SysFileMapper;
import com.pivothub.system.mapper.SysUserMapper;
import com.pivothub.system.config.IntegrationProperties;
import com.pivothub.system.storage.service.SystemObjectStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.List;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

@Service
public class SystemObjectStorageServiceImpl implements SystemObjectStorageService {
    private static final String ACL_PRIVATE = "private";
    private static final String ACL_PUBLIC = "public";

    @Autowired
    private AliyunConfig aliyunConfig;
    @Autowired
    private SysFileMapper fileMapper;
    @Autowired
    private SysUserMapper userMapper;
    @Autowired
    private FileService fileService;
    @Autowired
    private IntegrationProperties integrationProperties;

    @Override
    public String upload(MultipartFile file, String email, String type, String acl) {
        FileType fileType = resolveType(type);
        if (file == null || file.isEmpty()) {
            throw new SystemException(400, "文件不能为空");
        }
        boolean isPrivate = ACL_PRIVATE.equalsIgnoreCase(acl);
        if (!isPrivate && !ACL_PUBLIC.equalsIgnoreCase(acl)) {
            throw new SystemException(400, "acl 必须为 private 或 public");
        }

        String uuid = generateUuid(fileType, email);
        String path = resolveStoragePath(fileType, uuid);
        int separator = path.lastIndexOf('/');
        String filename = path.substring(separator + 1);
        String extension = StringUtils.getFilenameExtension(filename);
        String suffix = StringUtils.hasText(extension) ? "." + extension : "";
        String objectKey;
        try (InputStream input = file.getInputStream()) {
            objectKey = OSSUtil.uploadFileToAli(
                    path.substring(0, separator),
                    suffix,
                    StringUtils.stripFilenameExtension(filename),
                    input,
                    aliyunConfig,
                    isPrivate);
        } catch (IOException ex) {
            throw new SystemException(503, "文件上传失败");
        }

        SysUser user = userMapper.selectByEmail(email);
        SysFile record = new SysFile();
        record.setUuid(uuid);
        record.setFileName(filename);
        record.setFilePath(objectKey);
        record.setFileSize(file.getSize());
        record.setFileType(StringUtils.hasText(file.getContentType())
                ? file.getContentType() : MediaType.APPLICATION_OCTET_STREAM_VALUE);
        record.setExtension(extension == null ? "" : extension);
        record.setModule(fileType.getModule());
        record.setType(fileType.getValue());
        record.setAcl(isPrivate ? ACL_PRIVATE : ACL_PUBLIC);
        record.setStatus(1);
        if (user != null) {
            record.setUploaderId(user.getUuid());
            record.setUploaderName(StringUtils.hasText(user.getNickname()) ? user.getNickname() : user.getCode());
            record.setCreateUserId(user.getUuid());
            record.setUpdateUserId(user.getUuid());
        }
        if (fileMapper.updateByUuid(record) == 0) {
            fileMapper.insert(record);
        }
        return uuid;
    }

    @Override
    public String url(String uuid, String email, String type) {
        FileType fileType = resolveType(type);
        String resolvedUuid = resolveDownloadUuid(fileType, uuid, email);
        List<SysFile> files = fileMapper.selectByUuids(List.of(resolvedUuid));
        SysFile file = files.isEmpty() ? null : files.get(0);
        if (file == null || !fileType.getValue().equals(file.getType())) {
            throw new SystemException(404, "文件不存在");
        }
        String url = fileService.url(resolvedUuid);
        if (!StringUtils.hasText(url)) {
            throw new SystemException(404, "文件不存在");
        }
        return url;
    }

    private String resolveDownloadUuid(FileType fileType, String uuid, String email) {
        if (!StringUtils.hasText(uuid)) {
            return generateUuid(fileType, email);
        }
        if (fileType == FileType.YM_DATABASE && !uuid.equals(generateUuid(fileType, email))) {
            throw new SystemException(403, "无权访问该云端备份");
        }
        return uuid;
    }

    private String resolveStoragePath(FileType fileType, String uuid) {
        if (fileType == FileType.YM_DATABASE) {
            return OssConstants.YM_DATABASE_CATALOG + "/" + uuid + "/" + OssConstants.YM_DATABASE_FILE_NAME;
        }
        throw new SystemException(400, "该文件类型暂不支持上传：" + fileType.getValue());
    }

    private FileType resolveType(String type) {
        try {
            return FileType.fromValue(type);
        } catch (IllegalArgumentException ex) {
            throw new SystemException(400, ex.getMessage());
        }
    }

    private String generateUuid(FileType fileType, String email) {
        if (fileType == FileType.YM_DATABASE) {
            return ymDatabaseUuid(email);
        }
        throw new SystemException(400, "该文件类型暂不支持生成 UUID：" + fileType.getValue());
    }

    private String ymDatabaseUuid(String email) {
        if (!StringUtils.hasText(email)) {
            throw new SystemException(400, "邮箱不能为空");
        }
        String secret = integrationProperties.getYmSecret();
        if (!StringUtils.hasText(secret)) {
            throw new SystemException(503, FileType.YM_DATABASE.getName() + " UUID 密钥未配置");
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] digest = mac.doFinal((FileType.YM_DATABASE.getValue() + ":" + email).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest).substring(0, 32);
        } catch (Exception ex) {
            throw new SystemException(500, "HMAC-SHA256 不可用");
        }
    }

}
