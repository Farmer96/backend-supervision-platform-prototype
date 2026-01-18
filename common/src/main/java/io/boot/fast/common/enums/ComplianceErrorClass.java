package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

@Getter
@EnumDictType(typeCode = DictTypeConstants.COMPLIANCE_ERROR_CLASS, typeName = "合规商异常分组")
public enum ComplianceErrorClass implements EnumDict{
    ERROR_CLASS1("100", "技术安全风险"),
    ERROR_CLASS2("101", "技术黑箱隐患"),
    ERROR_CLASS3("102", "主动合规"),

    ;

    private final String code;
    private final String text;

    ComplianceErrorClass(String code, String text) {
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
