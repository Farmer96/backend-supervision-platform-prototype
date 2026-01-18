package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

@Getter
@EnumDictType(typeCode = DictTypeConstants.STANDARD_CATEGORY, typeName = "标准分类")
public enum StandardCategory implements EnumDict {
    INTERNATIONAL_STANDARD(1, "国际标准"),
    NATIONAL_STANDARD(2, "国家标准"),
    INDUSTRY_STANDARD(3, "行业标准"),
    GROUP_STANDARD(4, "团体标准"),
    ENTERPRISE_STANDARD(5, "企业标准");

    private final int code;
    private final String label;

    StandardCategory(int code, String label) {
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