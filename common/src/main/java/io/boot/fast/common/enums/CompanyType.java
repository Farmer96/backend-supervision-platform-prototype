package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

/**
 * @author qq
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.COMPANY_TYPE, typeName = "企业类型")
public enum CompanyType implements EnumDict {
    CAR("1000", "车企"),
    SERVICE("1001", "服务商"),
    ;
    private final String code;
    private final String text;

    CompanyType(String code, String text) {
        this.code = code;
        this.text = text;
    }

    public static CompanyType from(String code) {
        return "1".equals(code) ? CompanyType.SERVICE : CompanyType.CAR;
    }

    public static String getText(String code) {
        return CAR.code.equals(code) ? CAR.text : SERVICE.text;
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
