package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;
/*
 * task_type
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.TASK_TYPE, typeName = "任务类型")
public enum TaskType implements EnumDict {
    Caiji(401, "采集任务"),
    Hunhe(402, "混合任务")
    ;
    private final int code;
    private final String text;

    TaskType(int code, String text) {
        this.code = code;
        this.text = text;
    }

    public String getStringCode() {
        return code + "";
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
