package com.pivothub.business.life.todo.service;

import com.pivothub.commoncore.enums.TodoStatus;
import com.pivothub.pojo.dto.business.life.todo.TodoCalendarDto;
import com.pivothub.pojo.dto.business.life.todo.TodoPageDto;
import com.pivothub.pojo.dto.business.life.todo.TodoSaveDto;
import com.pivothub.pojo.vo.PageVo;
import com.pivothub.pojo.vo.business.life.todo.TodoCalendarVo;
import com.pivothub.pojo.vo.business.life.todo.TodoVo;
import java.util.List;

/** 当前登录用户的个人待办查询与管理服务。 */
public interface TodoService {

    /**
     * 按截止时间升序分页查询待办，不包含已删除的记录。
     *
     * @param query 分页参数及标题、状态、截止时间等筛选条件
     * @return 待办分页结果，包含当前页记录和符合条件的总数
     */
    PageVo<TodoVo> page(TodoPageDto query);

    /**
     * 按截止日期统计指定月份内每天的待办数量。
     *
     * @param query 查询月份，格式为 yyyy-MM
     * @return 有待办的日期及对应数量，不计入已删除的记录
     */
    List<TodoCalendarVo> calendar(TodoCalendarDto query);

    /**
     * 查询当前用户的待办详情。
     *
     * @param id 待办唯一标识
     * @return 待办详情
     */
    TodoVo detail(String id);

    /**
     * 新增或编辑待办。编辑时若提醒时间发生变化，则重置提醒触发标记。
     *
     * @param form 待办内容、截止时间及提醒设置，编辑时须包含待办唯一标识
     * @param editing 为 true 时编辑已有待办，为 false 时新增待办
     * @return 保存后的待办唯一标识
     */
    String save(TodoSaveDto form, boolean editing);

    /**
     * 将待办从预期状态变更为目标状态。逻辑删除时无需匹配原状态。
     *
     * @param id 待办唯一标识
     * @param from 预期的原状态，逻辑删除时传 null
     * @param target 目标状态
     */
    void change(String id, TodoStatus from, TodoStatus target);

    /** 仅取消当前用户指定待办尚未触发的提醒。 */
    void cancelReminder(String id);
}
