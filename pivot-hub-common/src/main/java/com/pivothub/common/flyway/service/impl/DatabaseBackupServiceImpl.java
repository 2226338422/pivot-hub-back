package com.pivothub.common.flyway.service.impl;

import com.pivothub.common.flyway.FlywayBackupProperties;
import com.pivothub.common.flyway.service.DatabaseBackupService;
import lombok.extern.slf4j.Slf4j;
import org.flywaydb.core.api.callback.Context;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URI;
import java.nio.file.DirectoryIteratorException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.regex.Pattern;
import java.util.zip.GZIPOutputStream;

/**
 * 在 Flyway 执行迁移前，使用 mysqldump 导出当前数据库。
 */
@Slf4j
@Service
@ConditionalOnProperty(prefix = FlywayBackupProperties.PREFIX, name = "enabled", havingValue = "true")
public class DatabaseBackupServiceImpl implements DatabaseBackupService {

    private static final int DEFAULT_MYSQL_PORT = 3306;
    private static final Pattern DATABASE_NAME = Pattern.compile("[a-zA-Z0-9_][a-zA-Z0-9_-]*");
    private static final DateTimeFormatter BACKUP_TIME = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private static final Pattern BACKUP_FILE = Pattern.compile(
            "flyway_\\d{8}_\\d{6}_[0-9a-f]{6}\\.sql(\\.gz)?");
    private static final Pattern LEGACY_BACKUP_FILE = Pattern.compile(
            "flyway-\\d{13}-[0-9a-f]{8}(?:-[0-9a-f]{4}){3}-[0-9a-f]{12}\\.sql(\\.gz)?");

    @Autowired
    private FlywayBackupProperties flywayBackupProperties;

    @Autowired
    private DataSourceProperties dataSourceProperties;

    @Override
    public void backup(Context context) {
        long start = System.nanoTime();
        try {
            Connection connection = context.getConnection();
            URI server = parseDatabaseServer(connection.getMetaData().getURL());
            String database = connection.getCatalog();
            Path directory = createBackupDirectory(database);
            Path target = directory.resolve(generateBackupFileName());

            log.info("开始备份数据库 {}，目标文件 {}", database, target);
            executeDatabaseBackup(server, database, target);
            log.info("数据库备份完成 {}，大小 {} 字节，耗时 {} 毫秒",
                    target, Files.size(target), TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start));
            cleanExpiredBackups(directory);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("数据库备份被中断，停止迁移", e);
        } catch (TimeoutException e) {
            throw new IllegalStateException("mysqldump 执行超过 " + flywayBackupProperties.getTimeoutSeconds()
                    + " 秒，停止迁移", e);
        } catch (IOException | SQLException e) {
            throw new IllegalStateException("数据库备份失败，停止迁移", e);
        }
    }

    private URI parseDatabaseServer(String jdbcUrl) {
        if (jdbcUrl == null || !jdbcUrl.startsWith("jdbc:mysql://")) {
            throw new IllegalStateException("备份仅支持单主机 MySQL 连接");
        }
        URI server = URI.create(jdbcUrl.substring("jdbc:".length()).split("\\?", 2)[0]);
        if (server.getHost() == null) {
            throw new IllegalStateException("无法解析 MySQL 主机地址");
        }
        return server;
    }

    private Path createBackupDirectory(String database) throws IOException {
        if (database == null || !DATABASE_NAME.matcher(database).matches()) {
            throw new IllegalStateException("备份需要有效的数据库名");
        }
        return Files.createDirectories(flywayBackupProperties.getPath().toAbsolutePath().resolve(database));
    }

    private String generateBackupFileName() {
        String suffix = flywayBackupProperties.isCompress() ? ".sql.gz" : ".sql";
        String id = UUID.randomUUID().toString().substring(0, 6);
        return "flyway_" + LocalDateTime.now().format(BACKUP_TIME) + "_" + id + suffix;
    }

    /**
     * 先写入同目录下的临时文件，导出和压缩均成功后才发布正式文件。
     */
    private void executeDatabaseBackup(URI server, String database, Path target)
            throws IOException, InterruptedException, TimeoutException {
        Path partial = Files.createTempFile(target.getParent(), "flyway-", ".part");
        try {
            Path credentials = Files.createTempFile("flyway-client-", ".cnf");
            try {
                writeCredentials(credentials);
                runMysqldump(server, database, credentials, partial);
            } finally {
                Files.deleteIfExists(credentials);
            }
            Files.move(partial, target);
        } finally {
            Files.deleteIfExists(partial);
        }
    }

    // 凭据通过临时配置文件传入，避免密码出现在命令行参数中。
    private void writeCredentials(Path file) throws IOException {
        Files.writeString(file, "[client]\nuser=" + escapeOptionValue(dataSourceProperties.determineUsername())
                + "\npassword=" + escapeOptionValue(dataSourceProperties.determinePassword()) + "\n");
    }

    private String escapeOptionValue(String value) {
        if (value == null) {
            return "\"\"";
        }
        return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r") + "\"";
    }

    private void runMysqldump(URI server, String database, Path credentials, Path partial)
            throws IOException, InterruptedException, TimeoutException {
        int port = server.getPort() < 0 ? DEFAULT_MYSQL_PORT : server.getPort();
        Process process = new ProcessBuilder(flywayBackupProperties.getExecutable(),
                "--defaults-file=" + credentials, "--protocol=TCP", "--host=" + server.getHost(), "--port=" + port,
                "--single-transaction", "--quick", "--no-tablespaces", "--set-gtid-purged=OFF",
                "--routines", "--events", "--triggers", "--hex-blob", "--default-character-set=utf8mb4",
                database).redirectError(ProcessBuilder.Redirect.INHERIT).start();

        // 输出流可能阻塞，必须在开始读取前设置超时。
        var exit = process.onExit().orTimeout(flywayBackupProperties.getTimeoutSeconds(), TimeUnit.SECONDS);
        exit.exceptionally(error -> process.destroyForcibly());
        try {
            long bytes = writeDump(process, partial);
            int code = exit.get().exitValue();
            if (code != 0) {
                throw new IOException("mysqldump 失败，退出码 " + code);
            }
            if (bytes == 0) {
                throw new IOException("mysqldump 未输出任何数据");
            }
        } catch (ExecutionException e) {
            if (e.getCause() instanceof TimeoutException timeout) {
                throw timeout;
            }
            throw new IOException("等待 mysqldump 退出失败", e.getCause());
        } finally {
            if (process.isAlive()) {
                process.destroyForcibly().waitFor();
            }
        }
    }

    private long writeDump(Process process, Path partial) throws IOException {
        try (var input = process.getInputStream();
             var file = Files.newOutputStream(partial);
             OutputStream output = flywayBackupProperties.isCompress() ? new GZIPOutputStream(file) : file) {
            return input.transferTo(output);
        }
    }

    /**
     * 仅清理当前库的新旧两种备份文件，跳过目录、符号链接和未完成的备份。
     */
    private void cleanExpiredBackups(Path directory) {
        Instant cutoff = Instant.now().minus(flywayBackupProperties.getRetentionDays(), ChronoUnit.DAYS);
        try (var files = Files.newDirectoryStream(directory)) {
            for (Path file : files) {
                String name = file.getFileName().toString();
                if (!BACKUP_FILE.matcher(name).matches() && !LEGACY_BACKUP_FILE.matcher(name).matches()) {
                    continue;
                }
                try {
                    if (Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)
                            && Files.getLastModifiedTime(file).toInstant().isBefore(cutoff)) {
                        Files.deleteIfExists(file);
                    }
                } catch (IOException e) {
                    log.warn("删除过期备份失败 {}", file, e);
                }
            }
        } catch (IOException | DirectoryIteratorException e) {
            log.warn("读取备份目录失败 {}", directory, e);
        }
    }
}
