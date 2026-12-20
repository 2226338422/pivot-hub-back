package com.pivothub.business.life.todo.service.impl;

import com.pivothub.business.life.todo.mapper.TodoMapper;
import com.pivothub.business.life.todo.service.TodoReminderService;
import com.pivothub.common.feign.SystemMessageTemplateClient;
import com.pivothub.common.notify.mq.NotifyMqProducer;
import com.pivothub.common.notify.template.MessageTemplateRenderer;
import com.pivothub.common.schedule.ScheduledTaskExecutionResult;
import com.pivothub.commoncore.constants.redis.BusinessRedisConstants;
import com.pivothub.commoncore.constants.system.ScheduledTaskConstants;
import com.pivothub.commoncore.enums.NotifyMessageType;
import com.pivothub.pojo.dto.system.notify.MessageTemplateQueryDto;
import com.pivothub.pojo.dto.system.notify.NotifyEventDto;
import com.pivothub.pojo.po.business.life.todo.BizTodo;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class TodoReminderServiceImpl implements TodoReminderService {
    @Autowired
    private TodoMapper todoMapper;

    @Lazy
    @Autowired
    private SystemMessageTemplateClient systemMessageTemplateClient;

    @Autowired
    private NotifyMqProducer notifyMqProducer;

    @Override
    public String taskCode() {
        return ScheduledTaskConstants.TODO_REMINDER_TASK_CODE;
    }

    @Override
    public String lockKey() {
        return BusinessRedisConstants.TODO_REMINDER_LOCK_KEY;
    }

    @Override
    public ScheduledTaskExecutionResult execute(String runId, Instant startedAt) {
        ScheduledTaskExecutionResult result = new ScheduledTaskExecutionResult();
        List<BizTodo> rows = todoMapper.selectPendingReminders();
        int sent = 0;
        int failed = 0;
        if (!rows.isEmpty()) {
            MessageTemplateQueryDto query = new MessageTemplateQueryDto();
            query.setMessageType(NotifyMessageType.TODO_REMINDER.getValue());
            String template = systemMessageTemplateClient.get(query).getBodyTemplate();
            for (BizTodo row : rows) {
                try {
                    NotifyEventDto event = new NotifyEventDto();
                    event.setMessageType(query.getMessageType());
                    event.setSourceId(row.getUuid());
                    event.setReceiverUserIds(List.of(row.getUserId()));
                    event.setTitle("待办提醒");
                    String body = MessageTemplateRenderer.render(template, row.getTitle(),
                            row.getDeadline().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                            Objects.toString(row.getRemark(), ""));
                    event.setBody(body.length() <= 500 ? body : body.substring(0,
                            Character.isHighSurrogate(body.charAt(498)) ? 498 : 499) + "…");
                    // 先独立提交触发标记，再投递。MQ 未确认时也不重复发送。
                    if (todoMapper.markReminderTriggered(row) != 1) {
                        continue;
                    }
                    notifyMqProducer.send(event);
                    sent++;
                } catch (RuntimeException failure) {
                    failed++;
                    log.warn("待办提醒处理失败 runId={} todoId={}", runId, row.getUuid(), failure);
                }
            }
        }
        result.setResultSummary("扫描 " + rows.size() + " 条，已提交 " + sent + " 条，失败 " + failed + " 条");
        result.setResultJson("{\"scanned\":" + rows.size() + ",\"sent\":" + sent + ",\"failed\":" + failed + "}");
        if (failed > 0) {
            result.setErrorMessage("待办提醒处理失败 " + failed + " 条");
        }
        return result;
    }
}
