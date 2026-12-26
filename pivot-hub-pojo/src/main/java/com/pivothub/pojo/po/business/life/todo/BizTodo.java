package com.pivothub.pojo.po.business.life.todo;

import java.time.LocalDateTime;
import lombok.Data;

/** 个人待办。 */
@Data
public class BizTodo {
    /** 待办uuid */
    private String uuid;

    /** 周期规则标识，普通待办为空 */
    private String repeatUuid;

    /** 所属用户uuid */
    private String userId;

    /** 待办标题 */
    private String title;

    /** 备注 */
    private String remark;

    /** 状态 0-待完成 1-已完成 2-已截止 3-已取消 4-已删除 */
    private Integer status;

    /** 截止时间 */
    private LocalDateTime deadline;

    /** 是否到期自动截止 */
    private Boolean autoClose;

    /** 是否开启提醒 */
    private Boolean remindEnabled;

    /** 提醒时间 */
    private LocalDateTime remindTime;

    /** 是否已触发提醒 */
    private Boolean reminded;

    /** 实际完成时间 */
    private LocalDateTime completedTime;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
