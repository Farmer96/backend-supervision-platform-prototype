package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

@Getter
@EnumDictType(typeCode = DictTypeConstants.TECHNICAL_STANDARD, typeName = "技术标准字段")
public enum TechnicalStandard implements EnumDict {
    PRODUCT_STANDARD(1, "产品标准"),
    EQUIPMENT_STANDARD(2, "设备标准"),
    MEASUREMENT_STANDARD(3, "计量和测量标准"),
    IT_STANDARD(4, "信息技术标准");

    private final int code;
    private final String label;

    TechnicalStandard(int code, String label) {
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