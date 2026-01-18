package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

/**
 * 资质审核状态
 *
 * @author qq
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.APTITUDE_APPROVAL_STATUS, typeName = "企业资质审核状态")
public enum AptitudeApprovalStatus implements EnumDict {
    WAITING("0", "待审核"),
    SUCCEED("1", "合规"),
    FAILED("2", "不合规"),
    ;

    private final String code;
    private final String text;

    AptitudeApprovalStatus(String code, String text) {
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
