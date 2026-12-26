package com.pivothub.commoncore.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TodoRepeatType implements ValueEnum<Integer> {
    NONE(0, "不重复"),
    DAILY(1, "每天"),
    WEEKLY(2, "每周"),
    MONTHLY(3, "每月");

    private final Integer value;
    private final String name;
}
