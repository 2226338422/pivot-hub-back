package com.pivothub.common.flyway;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.file.Path;

@Data
@ConfigurationProperties(FlywayBackupProperties.PREFIX)
public class FlywayBackupProperties {
    public static final String PREFIX = "pivothub.flyway.backup";

    /** 是否在 Flyway 执行迁移前备份数据库。 */
    private boolean enabled;

    /** 备份根目录，按数据库名创建子目录。 */
    private Path path;

    /** 备份文件保留天数，每次备份成功后清理过期文件。 */
    private int retentionDays;

    /** 是否使用 GZIP 压缩备份文件。 */
    private boolean compress;

    /** mysqldump 可执行文件的名称或完整路径。 */
    private String executable;

    /** mysqldump 执行超时时间，单位为秒。 */
    private int timeoutSeconds;
}
