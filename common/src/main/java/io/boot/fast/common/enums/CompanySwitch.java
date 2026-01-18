package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

/**
 * @author qq
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.COMPANY_SWITCH, typeName = "企业采集开关")
public enum CompanySwitch implements EnumDict {
    CLOSE("0", "关"),
    OPEN("1", "开"),
    ;
    private final String code;
    private final String text;

    CompanySwitch(String code, String text) {
        this.code = code;
        this.text = text;
    }

    public static CompanySwitch fromBool(boolean bool) {
        return bool ? OPEN : CLOSE;
    }

    public static CompanySwitch from(String code) {
        return "1".equals(code) ? CompanySwitch.OPEN : CompanySwitch.CLOSE;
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
