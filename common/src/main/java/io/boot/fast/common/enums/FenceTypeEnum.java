package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;
/**
 * @author qq
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.FENCE_TYPE,typeName = "围栏类型")
public enum FenceTypeEnum implements EnumDict {
    GOVWL("101", "非敏感区围栏"),
    MYSELWL("102", "企业围栏")
    ;
    private final String code;
    private final String text;

    FenceTypeEnum(String code, String text) {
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
