package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

/**
 * @author qq
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.COMPANY_STATUS, typeName = "企业合规状态")
public enum CompanyStatus implements EnumDict {
    NONCOMPLIANCE("0", "异常"),
    COMPLIANCE("1", "合规"),
    ;
    private final String code;
    private final String text;

    CompanyStatus(String code, String text) {
        this.code = code;
        this.text = text;
    }

    public static CompanyStatus from(String code) {
        return "1".equals(code) ? CompanyStatus.COMPLIANCE : CompanyStatus.NONCOMPLIANCE;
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
