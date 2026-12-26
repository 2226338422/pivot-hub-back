package com.pivothub.business.life.todo.controller;

import com.pivothub.business.annotation.MenuPermission;
import com.pivothub.business.life.todo.service.TodoService;
import com.pivothub.business.life.todo.service.TodoRepeatService;
import com.pivothub.pojo.vo.business.life.todo.TodoRepeatVo;
import com.pivothub.common.result.Result;
import com.pivothub.commoncore.enums.TodoStatus;
import com.pivothub.pojo.dto.business.life.todo.TodoCalendarDto;
import com.pivothub.pojo.dto.business.life.todo.TodoPageDto;
import com.pivothub.pojo.dto.business.life.todo.TodoSaveDto;
import com.pivothub.pojo.dto.business.life.todo.TodoStatusDto;
import com.pivothub.pojo.vo.PageVo;
import com.pivothub.pojo.vo.business.life.todo.TodoCalendarVo;
import com.pivothub.pojo.vo.business.life.todo.TodoVo;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@MenuPermission("life_todo")
@RequestMapping("/business/life/todo")
public class TodoController {
    @Autowired
    private TodoService todoService;

    @Autowired
    private TodoRepeatService todoRepeatService;

    @Operation(summary = "通过待办实例查询周期规则")
    @GetMapping("/repeat/detail")
    public Result<TodoRepeatVo> repeatDetail(@RequestParam("uuid") String uuid) {
        return Result.success(todoRepeatService.detail(uuid));
    }

    @Operation(summary = "编辑周期规则，保留历史及已处理的期次")
    @PutMapping("/repeat/update")
    public Result<Object> updateRepeat(@Valid @RequestBody TodoSaveDto form) {
        todoRepeatService.update(form);
        return Result.success();
    }

    @Operation(summary = "取消周期内所有未到期的待完成记录")
    @PutMapping("/repeat/cancel")
    public Result<Object> cancelRepeat(@Valid @RequestBody TodoStatusDto command) {
        todoRepeatService.cancelAllUnexpired(command.getUuid());
        return Result.success();
    }

    @Operation(summary = "恢复周期内所有未到期的已取消记录")
    @PutMapping("/repeat/restore")
    public Result<Object> restoreRepeat(@Valid @RequestBody TodoStatusDto command) {
        todoRepeatService.restoreAllUnexpired(command.getUuid());
        return Result.success();
    }

    @Operation(summary = "删除周期规则和所有未到期的待办")
    @DeleteMapping("/repeat/delete")
    public Result<Object> deleteRepeat(@RequestParam("uuid") String uuid) {
        todoRepeatService.deleteAllUnexpired(uuid);
        return Result.success();
    }

    @Operation(summary = "关闭周期规则及所有未到期且未触发的提醒")
    @PutMapping("/repeat/cancel-reminder")
    public Result<Object> cancelRepeatReminder(@Valid @RequestBody TodoStatusDto command) {
        todoRepeatService.cancelAllUnexpiredReminders(command.getUuid());
        return Result.success();
    }

    @Operation(summary = "取消单条待办提醒")
    @PutMapping("/cancel-reminder")
    public Result<Object> cancelReminder(@Valid @RequestBody TodoStatusDto command) {
        todoService.cancelReminder(command.getUuid());
        return Result.success();
    }

    @Operation(summary = "分页查询待办")
    @GetMapping("/page")
    public Result<PageVo<TodoVo>> page(@Valid TodoPageDto query) {
        return Result.success(todoService.page(query));
    }

    @Operation(summary = "查询待办日历")
    @GetMapping("/calendar")
    public Result<List<TodoCalendarVo>> calendar(@Valid TodoCalendarDto query) {
        return Result.success(todoService.calendar(query));
    }

    @Operation(summary = "查询待办详情")
    @GetMapping("/detail")
    public Result<TodoVo> detail(@RequestParam("uuid") String uuid) {
        return Result.success(todoService.detail(uuid));
    }

    @Operation(summary = "新增待办")
    @PostMapping("/add")
    public Result<String> add(@Valid @RequestBody TodoSaveDto form) {
        return Result.success(todoService.save(form, false));
    }

    @Operation(summary = "编辑待办")
    @PutMapping("/update")
    public Result<String> update(@Valid @RequestBody TodoSaveDto form) {
        return Result.success(todoService.save(form, true));
    }

    @Operation(summary = "完成待办")
    @PutMapping("/complete")
    public Result<Object> complete(@Valid @RequestBody TodoStatusDto command) {
        todoService.change(command.getUuid(), TodoStatus.PENDING, TodoStatus.COMPLETED);
        return Result.success();
    }

    @Operation(summary = "撤销完成")
    @PutMapping("/undo-complete")
    public Result<Object> undoComplete(@Valid @RequestBody TodoStatusDto command) {
        todoService.change(command.getUuid(), TodoStatus.COMPLETED, TodoStatus.PENDING);
        return Result.success();
    }

    @Operation(summary = "取消待办")
    @PutMapping("/cancel")
    public Result<Object> cancel(@Valid @RequestBody TodoStatusDto command) {
        todoService.change(command.getUuid(), TodoStatus.PENDING, TodoStatus.CANCELLED);
        return Result.success();
    }

    @Operation(summary = "恢复已取消的待办")
    @PutMapping("/restore")
    public Result<Object> restore(@Valid @RequestBody TodoStatusDto command) {
        todoService.change(command.getUuid(), TodoStatus.CANCELLED, TodoStatus.PENDING);
        return Result.success();
    }

    @Operation(summary = "删除待办")
    @DeleteMapping("/delete")
    public Result<Object> delete(@RequestParam("uuid") String uuid) {
        todoService.change(uuid, null, TodoStatus.DELETED);
        return Result.success();
    }
}
