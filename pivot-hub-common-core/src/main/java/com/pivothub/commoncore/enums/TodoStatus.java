package com.pivothub.commoncore.enums;

/** 待办状态。 */
public enum TodoStatus implements ValueEnum<Integer> {
    PENDING(0, "待完成"),
    COMPLETED(1, "已完成"),
    CLOSED(2, "已截止"),
    CANCELLED(3, "已取消"),
    DELETED(4, "已删除");

    private final Integer value;
    private final String name;

    TodoStatus(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public String getName() {
        return name;
    }
}
