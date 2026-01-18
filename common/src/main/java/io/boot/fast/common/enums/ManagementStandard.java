package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

@Getter
@EnumDictType(typeCode = DictTypeConstants.MANAGEMENT_STANDARD, typeName = "管理标准字段")
public enum ManagementStandard implements EnumDict {
    QUALITY_MANAGEMENT(1, "质量管理"),
    DOCUMENT_MANAGEMENT(2, "文件与记录管理"),
    SECURITY_MANAGEMENT(3, "信息安全管理");

    private final int code;
    private final String label;

    ManagementStandard(int code, String label) {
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