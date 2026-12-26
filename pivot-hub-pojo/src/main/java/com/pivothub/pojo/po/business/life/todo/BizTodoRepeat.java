package com.pivothub.pojo.po.business.life.todo;

import java.time.LocalDate;
import java.time.LocalTime;
import lombok.Data;

/** 生成独立待办实例的周期配置。 */
@Data
public class BizTodoRepeat {
    /** 周期规则唯一标识 */
    private String uuid;

    /** 所属用户标识 */
    private String userId;

    /** 每期待办的默认标题 */
    private String title;

    /** 每期待办的默认备注 */
    private String remark;

    /** 重复类型 1-每天 2-每周 3-每月 */
    private Integer repeatType;

    /** 重复日期用英文逗号分隔。每天重复时为空，每周用 1 至 7 表示周一至周日，每月用 1 至 31 表示日期，-1 表示月末 */
    private String repeatDays;

    /** 周期开始日期（含当天） */
    private LocalDate startDate;

    /** 周期结束日期（含当天） */
    private LocalDate endDate;

    /** 每期计划当天的截止时刻 */
    private LocalTime deadlineTime;

    /** 每期待办是否到期自动截止 */
    private Boolean autoClose;

    /** 是否为每期待办开启提醒 */
    private Boolean remindEnabled;

    /** 每期计划当天的提醒时刻，不得晚于截止时刻，关闭提醒时为空 */
    private LocalTime remindTime;

    /** 周期规则状态 0-生效 1-已取消 2-已删除 */
    private Integer status;
}
