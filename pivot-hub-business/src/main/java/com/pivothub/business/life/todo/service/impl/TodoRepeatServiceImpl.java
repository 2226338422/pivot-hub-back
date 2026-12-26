package com.pivothub.business.life.todo.service.impl;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.pivothub.business.life.todo.mapper.TodoMapper;
import com.pivothub.business.life.todo.service.TodoRepeatService;
import com.pivothub.common.exception.BusinessException;
import com.pivothub.common.util.TLUtil;
import com.pivothub.commoncore.enums.TodoRepeatStatus;
import com.pivothub.commoncore.enums.TodoRepeatType;
import com.pivothub.commoncore.enums.TodoStatus;
import com.pivothub.pojo.dto.business.life.todo.TodoSaveDto;
import com.pivothub.pojo.po.business.life.todo.BizTodo;
import com.pivothub.pojo.po.business.life.todo.BizTodoRepeat;
import com.pivothub.pojo.vo.business.life.todo.TodoRepeatVo;
import com.pivothub.pojo.vo.business.life.todo.TodoVo;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TodoRepeatServiceImpl implements TodoRepeatService {
    private static final int MAX_SPAN_DAYS = 365;
    private static final int LAST_DAY = -1;

    @Autowired
    private TodoMapper todoMapper;

    @Override
    public TodoRepeatVo detail(String id) {
        String userId = TLUtil.get(TLUtil.USER_ID);
        TodoVo row = todoMapper.selectTodoById(userId, id);
        if (row == null || row.getRepeatUuid() == null) {
            throw new BusinessException(404, "周期待办不存在");
        }
        BizTodoRepeat rule = todoMapper.selectRule(userId, row.getRepeatUuid());
        if (rule == null) {
            throw new BusinessException(404, "周期规则不存在");
        }

        TodoRepeatVo result = new TodoRepeatVo();
        BeanUtils.copyProperties(rule, result);
        result.setRepeatStartDate(rule.getStartDate());
        result.setRepeatEndDate(rule.getEndDate());
        result.setDeadline(rule.getStartDate().atTime(rule.getDeadlineTime()));
        if (rule.getRemindEnabled()) {
            result.setRemindTime(rule.getStartDate().atTime(rule.getRemindTime()));
        }
        return result;
    }

    @Override
    @Transactional
    public String create(TodoSaveDto form) {
        LocalDate start = form.getRepeatStartDate();
        LocalDate end = form.getRepeatEndDate();
        if (start == null || end == null || end.isBefore(start) || end.isAfter(start.plusDays(MAX_SPAN_DAYS))) {
            throw new BusinessException("重复起止日期无效或相差超过" + MAX_SPAN_DAYS + "天");
        }
        TodoRepeatType type = Arrays.stream(TodoRepeatType.values())
                .filter(item -> item != TodoRepeatType.NONE && item.getValue().equals(form.getRepeatType()))
                .findFirst().orElseThrow(() -> new BusinessException("重复类型无效"));
        Set<Integer> days = parseRepeatDays(type, form.getRepeatDays());

        BizTodoRepeat rule = new BizTodoRepeat();
        rule.setUuid(IdWorker.getIdStr());
        rule.setUserId(TLUtil.get(TLUtil.USER_ID));
        rule.setStatus(TodoRepeatStatus.ACTIVE.getValue());
        rule.setStartDate(start);
        rule.setEndDate(end);
        rule.setRepeatType(type.getValue());
        rule.setRepeatDays(days.isEmpty() ? null : days.stream().map(String::valueOf).collect(Collectors.joining(",")));
        setRepeatSettings(form, rule);

        List<BizTodo> todos = buildTodoList(rule, type, days);
        todoMapper.insertRule(rule);
        todoMapper.insertInstances(todos);
        return todos.get(0).getUuid();
    }

    @Override
    @Transactional
    public void update(TodoSaveDto form) {
        if (form.getUuid() == null || form.getUuid().isBlank()) {
            throw new BusinessException("缺少待办ID");
        }
        String userId = TLUtil.get(TLUtil.USER_ID);
        TodoVo row = todoMapper.selectTodoById(userId, form.getUuid());
        if (row == null || row.getRepeatUuid() == null) {
            throw new BusinessException(404, "周期待办不存在");
        }
        BizTodoRepeat rule = todoMapper.selectRule(userId, row.getRepeatUuid());
        if (rule == null) {
            throw new BusinessException(404, "周期规则不存在");
        }
        if (TodoRepeatStatus.DELETED.getValue().equals(rule.getStatus())) {
            throw new BusinessException(409, "周期规则已删除");
        }

        if (!rule.getRepeatType().equals(form.getRepeatType())
                || !Objects.equals(rule.getRepeatDays(), form.getRepeatDays())
                || !rule.getStartDate().equals(form.getRepeatStartDate())
                || !rule.getEndDate().equals(form.getRepeatEndDate())) {
            throw new BusinessException("重复方式、重复日期及起止日期不可修改");
        }
        setRepeatSettings(form, rule);
        todoMapper.updateRule(rule);
        todoMapper.updateInstances(rule);
    }

    @Override
    @Transactional
    public void cancelAllUnexpired(String uuid) {
        String userId = TLUtil.get(TLUtil.USER_ID);
        TodoVo row = todoMapper.selectTodoById(userId, uuid);
        if (row == null || row.getRepeatUuid() == null) {
            throw new BusinessException(404, "周期待办不存在");
        }
        BizTodoRepeat rule = todoMapper.selectRule(userId, row.getRepeatUuid());
        if (rule == null) {
            throw new BusinessException(404, "周期规则不存在");
        }
        if (TodoRepeatStatus.DELETED.getValue().equals(rule.getStatus())) {
            throw new BusinessException(409, "周期规则已删除");
        }

        todoMapper.updateUnexpiredStatus(userId, rule.getUuid(), TodoStatus.CANCELLED.getValue());
        rule.setStatus(TodoRepeatStatus.CANCELLED.getValue());
        todoMapper.updateRule(rule);
    }

    @Override
    @Transactional
    public void restoreAllUnexpired(String uuid) {
        String userId = TLUtil.get(TLUtil.USER_ID);
        TodoVo row = todoMapper.selectTodoById(userId, uuid);
        if (row == null || row.getRepeatUuid() == null) {
            throw new BusinessException(404, "周期待办不存在");
        }
        BizTodoRepeat rule = todoMapper.selectRule(userId, row.getRepeatUuid());
        if (rule == null) {
            throw new BusinessException(404, "周期规则不存在");
        }
        if (TodoRepeatStatus.DELETED.getValue().equals(rule.getStatus())) {
            throw new BusinessException(409, "周期规则已删除");
        }

        todoMapper.updateUnexpiredStatus(userId, rule.getUuid(), TodoStatus.PENDING.getValue());
        rule.setStatus(TodoRepeatStatus.ACTIVE.getValue());
        todoMapper.updateRule(rule);
    }

    @Override
    @Transactional
    public void deleteAllUnexpired(String uuid) {
        String userId = TLUtil.get(TLUtil.USER_ID);
        TodoVo row = todoMapper.selectTodoById(userId, uuid);
        if (row == null || row.getRepeatUuid() == null) {
            throw new BusinessException(404, "周期待办不存在");
        }
        BizTodoRepeat rule = todoMapper.selectRule(userId, row.getRepeatUuid());
        if (rule == null) {
            throw new BusinessException(404, "周期规则不存在");
        }
        if (TodoRepeatStatus.DELETED.getValue().equals(rule.getStatus())) {
            throw new BusinessException(409, "周期规则已删除");
        }

        todoMapper.updateUnexpiredStatus(userId, rule.getUuid(), TodoStatus.DELETED.getValue());
        rule.setStatus(TodoRepeatStatus.DELETED.getValue());
        todoMapper.updateRule(rule);
    }

    @Override
    @Transactional
    public void cancelAllUnexpiredReminders(String id) {
        String userId = TLUtil.get(TLUtil.USER_ID);
        TodoVo row = todoMapper.selectTodoById(userId, id);
        if (row == null || row.getRepeatUuid() == null) {
            throw new BusinessException(404, "周期待办不存在");
        }
        BizTodoRepeat rule = todoMapper.selectRule(userId, row.getRepeatUuid());
        if (rule == null) {
            throw new BusinessException(404, "周期规则不存在");
        }
        if (TodoRepeatStatus.DELETED.getValue().equals(rule.getStatus())) {
            throw new BusinessException(409, "周期规则已删除");
        }

        rule.setRemindEnabled(false);
        rule.setRemindTime(null);
        todoMapper.updateRule(rule);
        todoMapper.disableUnexpiredReminders(rule.getUserId(), rule.getUuid());
    }

    /** 按日期升序生成有效期内的待办，包含今天已过截止时刻的期次和结束日。 */
    private List<BizTodo> buildTodoList(BizTodoRepeat rule, TodoRepeatType type, Set<Integer> days) {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Shanghai"));
        LocalDate start = rule.getStartDate().isBefore(today) ? today : rule.getStartDate();
        List<BizTodo> todos = new ArrayList<>();
        for (LocalDate day = start; !day.isAfter(rule.getEndDate()); day = day.plusDays(1)) {
            boolean matches = switch (type) {
                case DAILY -> true;
                case WEEKLY -> days.contains(day.getDayOfWeek().getValue());
                case MONTHLY -> days.contains(day.getDayOfMonth())
                        || (days.contains(LAST_DAY) && day.getDayOfMonth() == day.lengthOfMonth());
                case NONE -> false;
            };
            if (!matches) {
                continue;
            }
            BizTodo todo = new BizTodo();
            BeanUtils.copyProperties(rule, todo, "status", "uuid");
            todo.setUuid(IdWorker.getIdStr());
            todo.setRepeatUuid(rule.getUuid());
            todo.setDeadline(day.atTime(rule.getDeadlineTime()));
            todo.setStatus(TodoStatus.PENDING.getValue());
            todo.setReminded(false);
            if (rule.getRemindEnabled()) {
                todo.setRemindTime(day.atTime(rule.getRemindTime()));
            }
            todos.add(todo);
        }
        if (todos.isEmpty()) {
            throw new BusinessException("重复范围内没有今天或以后的计划日期");
        }
        return todos;
    }

    /** 新增和编辑共用的可修改项，不改变重复方式、重复日期和有效期。 */
    private void setRepeatSettings(TodoSaveDto form, BizTodoRepeat rule) {
        rule.setTitle(form.getTitle().strip());
        rule.setRemark(form.getRemark());
        rule.setAutoClose(form.getAutoClose());
        rule.setDeadlineTime(form.getDeadline().toLocalTime());
        rule.setRemindEnabled(form.getRemindEnabled());
        if (form.getRemindEnabled() && (!form.getRemindTime().toLocalDate().equals(form.getDeadline().toLocalDate())
                || form.getRemindTime().isAfter(form.getDeadline()))) {
            throw new BusinessException("周期提醒必须在截止当天且不晚于截止时间");
        }
        rule.setRemindTime(form.getRemindEnabled() ? form.getRemindTime().toLocalTime() : null);
    }

    /** 每周用 1 至 7 表示周一至周日，每月用 1 至 31 表示日期，-1 表示月末。 */
    private Set<Integer> parseRepeatDays(TodoRepeatType type, String raw) {
        if (type == TodoRepeatType.DAILY) {
            return Set.of();
        }
        if (raw == null || !raw.matches("(-1|[0-9]{1,2})(,(-1|[0-9]{1,2}))*")) {
            throw new BusinessException("请选择有效的重复日期");
        }
        Set<Integer> days = new TreeSet<>();
        for (String part : raw.split(",")) {
            int day = Integer.parseInt(part);
            boolean valid = type == TodoRepeatType.WEEKLY ? day >= 1 && day <= 7
                    : day == LAST_DAY || (day >= 1 && day <= 31);
            if (!valid) {
                throw new BusinessException("重复日期超出范围");
            }
            days.add(day);
        }
        return days;
    }
}
