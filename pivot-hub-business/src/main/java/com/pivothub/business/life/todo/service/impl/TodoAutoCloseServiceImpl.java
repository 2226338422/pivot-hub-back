package com.pivothub.business.life.todo.service.impl;

import com.pivothub.business.life.todo.mapper.TodoMapper;
import com.pivothub.business.life.todo.service.TodoAutoCloseService;
import com.pivothub.common.schedule.ScheduledTaskExecutionResult;
import com.pivothub.commoncore.constants.redis.BusinessRedisConstants;
import com.pivothub.commoncore.constants.system.ScheduledTaskConstants;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TodoAutoCloseServiceImpl implements TodoAutoCloseService {
    @Autowired
    private TodoMapper todoMapper;

    @Override
    public String taskCode() {
        return ScheduledTaskConstants.TODO_AUTO_CLOSE_TASK_CODE;
    }

    @Override
    public String lockKey() {
        return BusinessRedisConstants.TODO_AUTO_CLOSE_LOCK_KEY;
    }

    @Override
    public ScheduledTaskExecutionResult execute(String runId, Instant startedAt) {
        ScheduledTaskExecutionResult result = new ScheduledTaskExecutionResult();
        int count = todoMapper.updateExpiredTodosToClosed();
        result.setResultSummary("自动截止 " + count + " 条");
        result.setResultJson("{\"closed\":" + count + "}");
        return result;
    }
}
