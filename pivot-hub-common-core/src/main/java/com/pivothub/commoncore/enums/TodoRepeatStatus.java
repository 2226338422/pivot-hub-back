package com.pivothub.commoncore.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TodoRepeatStatus implements ValueEnum<Integer> {
    ACTIVE(0, "生效"),
    CANCELLED(1, "已取消"),
    DELETED(2, "已删除");

    private final Integer value;
    private final String name;
}
