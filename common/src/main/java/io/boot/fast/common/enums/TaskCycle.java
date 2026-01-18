package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

/*
 * task_cycle
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.TASK_CYCLE, typeName = "任务周期")
public enum TaskCycle implements EnumDict {
    CYCLE1(500, "1"),
    CYCLE8(507, "2"),
    CYCLE9(508, "3"),
    CYCLE2(501, "7"),
    CYCLE3(502, "15"),
    CYCLE4(503, "30"),
    CYCLE5(504, "60"),
    CYCLE6(505, "180"),
    CYCLE7(506, "360");

    private final int code;
    private final String text;

    TaskCycle(int code, String text) {
        this.code = code;
        this.text = text;
    }

    public String getStringCode() {
        return code + "";
    }

    public Integer getText() {
        return Integer.valueOf(text);
    }

    @Override
    public String getDictCode() {
        return this.code + "";
    }

    @Override
    public String getDictLabel() {
        return this.text;
    }

    @Override
    public int getIntCode() {
        return this.code;
    }
}
