package com.pivothub.common.flyway;

import com.pivothub.common.flyway.service.DatabaseBackupService;
import org.flywaydb.core.api.callback.Callback;
import org.flywaydb.core.api.callback.Context;
import org.flywaydb.core.api.callback.Event;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 每批迁移仅在第一条脚本执行前备份，无待执行脚本时跳过备份。
 */
@Component
@EnableConfigurationProperties(FlywayBackupProperties.class)
@ConditionalOnProperty(prefix = FlywayBackupProperties.PREFIX, name = "enabled", havingValue = "true")
public class FlywayBackupCallback implements Callback {

    @Autowired
    private DatabaseBackupService databaseBackupService;

    // Flyway 在调用线程同步执行回调，按线程隔离并发迁移的备份状态。
    private final ThreadLocal<Boolean> backupCompleted = new ThreadLocal<>();

    @Override
    public boolean supports(Event event, Context context) {
        return switch (event) {
            case BEFORE_MIGRATE, BEFORE_EACH_MIGRATE, AFTER_MIGRATE, AFTER_MIGRATE_ERROR -> true;
            default -> false;
        };
    }

    @Override
    public boolean canHandleInTransaction(Event event, Context context) {
        return false;
    }

    @Override
    public void handle(Event event, Context context) {
        switch (event) {
            case BEFORE_MIGRATE, AFTER_MIGRATE, AFTER_MIGRATE_ERROR -> backupCompleted.remove();
            case BEFORE_EACH_MIGRATE -> {
                if (!Boolean.TRUE.equals(backupCompleted.get())) {
                    databaseBackupService.backup(context);
                    backupCompleted.set(true);
                }
            }
        }
    }

    @Override
    public String getCallbackName() {
        return FlywayBackupCallback.class.getSimpleName();
    }
}
