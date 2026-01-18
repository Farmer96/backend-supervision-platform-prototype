package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

@Getter
@EnumDictType(typeCode = DictTypeConstants.TASK_ERROR_CLASS, typeName = "企业异常分组")
public enum TaskErrorClass implements EnumDict{
    ERROR_CLASS1("100", "任务违规"),
    ERROR_CLASS2("101", "处置异常"),
    ERROR_CLASS3("102", "数据风险"),
    ERROR_CLASS4("103", "主动合规"),

    ;

    private final String code;
    private final String text;

    TaskErrorClass(String code, String text) {
        this.code = code;
        this.text = text;
    }

    @Override
    public String getDictCode() {
        return this.code;
    }

    @Override
    public String getDictLabel() {
        return this.text;
    }
}
