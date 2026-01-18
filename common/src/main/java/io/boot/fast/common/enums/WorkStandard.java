package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

@Getter
@EnumDictType(typeCode = DictTypeConstants.WORK_STANDARD, typeName = "工作标准字段")
public enum WorkStandard implements EnumDict {
    WORK_PROCEDURE(1, "工作程序与操作方法");

    private final int code;
    private final String label;

    WorkStandard(int code, String label) {
        this.code = code;
        this.label = label;
    }

    @Override
    public String getDictCode() {
        return getCode() + "";
    }

    @Override
    public String getDictLabel() {
        return getLabel();
    }
}