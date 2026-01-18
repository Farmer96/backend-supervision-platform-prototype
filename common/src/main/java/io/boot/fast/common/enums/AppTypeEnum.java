package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

/**
 * 应用类型
 * @author wzg
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.APP_TYPE_ENUM,typeName = "应用类型")
public enum AppTypeEnum implements EnumDict {
    COMP("COMP", "企业端"),
    GOV("GOV", "政府端"),
    COMPLIANCE("COMPLIANCE", "合规端"),
    ;
    private final String code;
    private final String text;

    AppTypeEnum(String code, String text) {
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
