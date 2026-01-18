package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

@Getter
@EnumDictType(typeCode = DictTypeConstants.COMPANY_TECH_TYPE, typeName = "企业技术算法类型")
public enum CompanyTechType implements EnumDict {
    OTHER(0, "其他"),
    GMSF(1, "国密算法"),
    ;
    private final int code;
    private final String text;

    CompanyTechType(int code, String text) {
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
