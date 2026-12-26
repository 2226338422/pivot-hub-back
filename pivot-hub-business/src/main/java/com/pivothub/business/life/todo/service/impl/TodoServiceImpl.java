package com.pivothub.business.life.todo.service.impl;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.pivothub.business.life.todo.mapper.TodoMapper;
import com.pivothub.business.life.todo.service.TodoService;
import com.pivothub.business.life.todo.service.TodoRepeatService;
import com.pivothub.commoncore.enums.TodoRepeatType;
import com.pivothub.common.exception.BusinessException;
import com.pivothub.common.util.TLUtil;
import com.pivothub.commoncore.enums.TodoStatus;
import com.pivothub.pojo.dto.business.life.todo.TodoCalendarDto;
import com.pivothub.pojo.dto.business.life.todo.TodoPageDto;
import com.pivothub.pojo.dto.business.life.todo.TodoSaveDto;
import com.pivothub.pojo.po.business.life.todo.BizTodo;
import com.pivothub.pojo.vo.PageVo;
import com.pivothub.pojo.vo.business.life.todo.TodoCalendarVo;
import com.pivothub.pojo.vo.business.life.todo.TodoVo;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TodoServiceImpl implements TodoService {
    @Autowired
    private TodoMapper todoMapper;

    @Autowired
    private TodoRepeatService todoRepeatService;

    @Override
    public PageVo<TodoVo> page(TodoPageDto query) {
        String userId = TLUtil.get(TLUtil.USER_ID);
        if (query.getStatus() != null && Arrays.stream(TodoStatus.values())
                .noneMatch(status -> status != TodoStatus.DELETED && status.getValue().equals(query.getStatus()))) {
            throw new BusinessException("待办状态无效");
        }
        PageHelper.startPage(query.getPageNum(), query.getPageSize());
        try {
            List<TodoVo> rows = todoMapper.selectTodoPage(userId, query);
            return PageVo.of(query.getPageNum(), query.getPageSize(), new PageInfo<>(rows).getTotal(), rows);
        } finally {
            PageHelper.clearPage();
        }
    }

    @Override
    public List<TodoCalendarVo> calendar(TodoCalendarDto query) {
        String userId = TLUtil.get(TLUtil.USER_ID);
        LocalDate start = YearMonth.parse(query.getMonth()).atDay(1);
        return todoMapper.selectTodoCalendar(userId, start, start.plusMonths(1));
    }

    @Override
    public TodoVo detail(String id) {
        String userId = TLUtil.get(TLUtil.USER_ID);
        TodoVo row = todoMapper.selectTodoById(userId, id);
        if (row == null) {
            throw new BusinessException(404, "待办不存在");
        }
        return row;
    }

    @Override
    @Transactional
    public String save(TodoSaveDto form, boolean editing) {
        String userId = TLUtil.get(TLUtil.USER_ID);
        if (editing && (form.getUuid() == null || form.getUuid().isBlank())) {
            throw new BusinessException("缺少待办ID");
        }
        if (!TodoRepeatType.NONE.getValue().equals(form.getRepeatType())) {
            if (editing) {
                throw new BusinessException("请通过编辑周期规则修改重复配置");
            }
            return todoRepeatService.create(form);
        }
        BizTodo old = editing ? todoMapper.selectTodoForUpdate(userId, form.getUuid()) : null;
        if (editing && old == null) {
            throw new BusinessException(409, "待办不存在或已不可编辑");
        }
        if (old != null && old.getRepeatUuid() != null) {
            throw new BusinessException("周期待办不支持单独编辑，请编辑周期规则");
        }
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Shanghai"));
        if (!form.getDeadline().isAfter(now) && (old == null || form.getAutoClose()
                || !form.getDeadline().equals(old.getDeadline()))) {
            throw new BusinessException("截止时间必须晚于当前时间");
        }
        BizTodo row = new BizTodo();
        BeanUtils.copyProperties(form, row);
        row.setTitle(form.getTitle().strip());
        row.setUuid(editing ? old.getUuid() : IdWorker.getIdStr());
        row.setUserId(userId);
        if (!row.getRemindEnabled()) {
            row.setRemindTime(null);
        }
        boolean sameRemindTime = old != null && Objects.equals(row.getRemindTime(), old.getRemindTime());
        row.setReminded(sameRemindTime && old.getReminded());
        if (row.getRemindEnabled()) {
            if (row.getRemindTime().isAfter(row.getDeadline())) {
                throw new BusinessException("提醒时间不能晚于截止时间");
            }
            if (!sameRemindTime && !row.getRemindTime().isAfter(now)) {
                throw new BusinessException("提醒时间必须晚于当前时间");
            }
        }
        if (editing) {
            todoMapper.update(row);
        } else {
            todoMapper.insert(row);
        }
        return row.getUuid();
    }

    @Override
    public void change(String id, TodoStatus from, TodoStatus target) {
        String userId = TLUtil.get(TLUtil.USER_ID);
        if (todoMapper.updateTodoStatus(userId, id, from == null ? null : from.getValue(), target.getValue()) != 1) {
            throw new BusinessException(409, "待办不存在或状态已变化，请刷新");
        }
    }

    @Override
    public void cancelReminder(String id) {
        String userId = TLUtil.get(TLUtil.USER_ID);
        if (todoMapper.disableReminder(userId, id) == 0) {
            throw new BusinessException(409, "提醒不存在或已经触发");
        }
    }
}
