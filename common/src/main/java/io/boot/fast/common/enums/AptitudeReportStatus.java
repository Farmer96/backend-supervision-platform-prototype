package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

/**
 * 资质报备状态
 *
 * @author qq
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.APTITUDE_REPORT_STATUS, typeName = "企业资质上报状态")
public enum AptitudeReportStatus implements EnumDict {
    UNREPORTED("0", "未报备"),
    REPORTED("1", "已报备"),
    ;

    private final String code;
    private final String text;

    AptitudeReportStatus(String code, String text) {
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
