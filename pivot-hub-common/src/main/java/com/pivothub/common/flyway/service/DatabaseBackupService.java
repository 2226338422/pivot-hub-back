package com.pivothub.common.flyway.service;

import org.flywaydb.core.api.callback.Context;

public interface DatabaseBackupService {
    void backup(Context context);
}
