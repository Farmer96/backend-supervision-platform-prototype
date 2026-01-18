package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

@Getter
@EnumDictType(typeCode = DictTypeConstants.TECH_TYPE, typeName = "技术类型")
public enum TechType implements EnumDict {
    HARD(0, "硬件"), SOFT(1, "软件"), ALGORITHM(2, "算法");
    private final int code;
    private final String label;

    TechType(int code, String text) {
        this.code = code;
        this.label = text;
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
