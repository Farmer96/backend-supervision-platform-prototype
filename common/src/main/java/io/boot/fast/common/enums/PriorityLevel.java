package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

/*
 * 风险等级
 */

@Getter
@EnumDictType(typeCode = DictTypeConstants.PRIORITY_LEVEL, typeName = "问题优先级")
public enum PriorityLevel implements EnumDict {

    high(1, "高"),
    middle(2, "中"),
    low(3, "低");

    private Integer code;
    private String text;

    PriorityLevel(Integer code, String text) {
        this.code = code;
        this.text = text;
    }


    @Override
    public String getDictCode() {
        return this.code + "";
    }

    @Override
    public String getDictLabel() {
        return this.text;
    }

}
