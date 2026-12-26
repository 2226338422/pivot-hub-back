package com.pivothub.business.life.todo.mapper;

import com.pivothub.pojo.dto.business.life.todo.TodoPageDto;
import com.pivothub.pojo.po.business.life.todo.BizTodo;
import com.pivothub.pojo.po.business.life.todo.BizTodoRepeat;
import com.pivothub.pojo.vo.business.life.todo.TodoVo;
import com.pivothub.pojo.vo.business.life.todo.TodoCalendarVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.time.LocalDate;

@Mapper
public interface TodoMapper {
    /**
     * 分页查询指定用户未删除的待办，按截止时间、待办唯一标识升序排列。
     *
     * @param userId 待办所属用户标识
     * @param query 先按标题、状态、截止时间范围和逾期筛选，再按需保留各周期尚未过期的最近一期
     * @return 当前页的待办列表
     */
    List<TodoVo> selectTodoPage(@Param("userId") String userId, @Param("q") TodoPageDto query);

    /**
     * 按截止日期统计指定用户未删除的待办数量。
     *
     * @param userId 待办所属用户标识
     * @param start 起始日期（含）
     * @param end 结束日期（不含）
     * @return 按日期升序排列的统计结果，仅包含有待办的日期
     */
    List<TodoCalendarVo> selectTodoCalendar(@Param("userId") String userId, @Param("start") LocalDate start,
                                            @Param("end") LocalDate end);

    /**
     * 查询指定用户的待办详情。
     *
     * @param userId 待办所属用户标识
     * @param id 待办唯一标识
     * @return 待办详情，记录不存在、已删除或不属于该用户时返回 {@code null}
     */
    TodoVo selectTodoById(@Param("userId") String userId, @Param("id") String id);

    /**
     * 在编辑事务中查询待完成的待办并加行锁，排除已开启自动截止且已到期的记录。
     *
     * @param userId 待办所属用户标识
     * @param id 待办唯一标识
     * @return 加锁后的待办记录，无可编辑记录时返回 {@code null}
     */
    BizTodo selectTodoForUpdate(@Param("userId") String userId, @Param("id") String id);

    /**
     * 新增一条待办。
     *
     * @param todo 包含唯一标识、所属用户、待办内容和时间设置的记录
     * @return 插入的行数
     */
    int insert(BizTodo todo);

    /** 保存周期规则，返回插入行数。与批量生成实例使用同一事务。 */
    int insertRule(BizTodoRepeat rule);

    /** 按用户和规则标识查询，不存在时返回 null。 */
    BizTodoRepeat selectRule(@Param("userId") String userId, @Param("repeatUuid") String repeatUuid);

    /** 批量写入非空的待办实例列表，返回插入行数。 */
    int insertInstances(@Param("rows") List<BizTodo> rows);

    /** 更新今天及以后的待完成实例，已触发的提醒保留原配置。 */
    int updateInstances(@Param("rule") BizTodoRepeat rule);

    /** 保存规则的可编辑内容和状态，重复方式及日期范围固定。 */
    int updateRule(BizTodoRepeat rule);

    /** 同一用户和规则内，按目标状态取消、恢复或删除所有未过截止时刻的实例。 */
    int updateUnexpiredStatus(@Param("userId") String userId, @Param("repeatUuid") String repeatUuid,
                              @Param("targetStatus") Integer targetStatus);

    /** 仅关闭本人指定实例尚未触发的提醒。 */
    int disableReminder(@Param("userId") String userId, @Param("id") String id);

    /** 关闭本人该规则所有未过截止时刻且未触发的提醒。 */
    int disableUnexpiredReminders(@Param("userId") String userId, @Param("repeatUuid") String repeatUuid);

    /**
     * 更新仍处于待完成状态的待办内容、时间设置和提醒触发标记。
     *
     * @param todo 包含所属用户标识、待办唯一标识和更新内容的记录
     * @return 更新的行数
     */
    int update(BizTodo todo);

    /**
     * 变更待办状态，完成时记录完成时间，恢复为待完成时清空完成时间。
     * 除逻辑删除外，原状态必须匹配，且已开启自动截止的待办必须尚未到期。
     *
     * @param userId 待办所属用户标识
     * @param id 待办唯一标识
     * @param fromStatus 预期的原状态，逻辑删除时传 {@code null}
     * @param targetStatus 目标状态
     * @return 更新的行数，未匹配到符合条件的记录时返回 0
     */
    int updateTodoStatus(@Param("userId") String userId, @Param("id") String id,
                         @Param("fromStatus") Integer fromStatus, @Param("targetStatus") Integer targetStatus);

    /**
     * 查询所有用户已开启提醒、已到提醒时间且尚未触发的待办。
     * 同时查询待完成和已截止的记录，避免自动截止任务先执行时漏发提醒。
     *
     * @return 按提醒时间、待办唯一标识升序排列的待办列表
     */
    List<BizTodo> selectPendingReminders();

    /**
     * 核对待办内容和时间设置，仅在记录仍满足提醒条件时标记为已触发，防止重复触发。
     *
     * @param todo 查询待发送提醒时取得的待办记录
     * @return 成功标记返回 1，否则返回 0。标记成功不代表消息已送达
     */
    int markReminderTriggered(BizTodo todo);

    /**
     * 将所有用户已开启自动截止、已到截止时间且仍待完成的待办批量更新为已截止。
     *
     * @return 本次自动截止的待办数量
     */
    int updateExpiredTodosToClosed();
}
