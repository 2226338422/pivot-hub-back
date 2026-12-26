package com.pivothub.business.life.todo.service;

import com.pivothub.pojo.dto.business.life.todo.TodoSaveDto;
import com.pivothub.pojo.vo.business.life.todo.TodoRepeatVo;

/** 根据当前用户的实例管理周期。 */
public interface TodoRepeatService {
    TodoRepeatVo detail(String id);

    /** 创建规则及实例，返回第一条实例的标识。 */
    String create(TodoSaveDto form);

    /** 通过实例定位原规则，就地调整今天起的待完成期次。 */
    void update(TodoSaveDto form);

    /** 取消周期规则及所有未到期的待完成实例。 */
    void cancelAllUnexpired(String uuid);

    /** 恢复周期规则及所有未到期的已取消实例。 */
    void restoreAllUnexpired(String uuid);

    /** 逻辑删除周期规则及所有未到期的实例。 */
    void deleteAllUnexpired(String uuid);

    /** 通过实例标识关闭周期规则及所有未到期、未触发的提醒。 */
    void cancelAllUnexpiredReminders(String id);
}
