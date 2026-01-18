package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

/**
 * 资质情况 扩展{@link AptitudeApprovalStatus}
 *
 * @author qq
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.COMPANY_APTITUDE_STATUS, typeName = "企业资质情况")
public enum CompanyAptitudeStatus implements EnumDict {
    NOT_UPLOADED("-1", "未上传"),
    WAITING("0", "待审核"),
    SUCCEED("1", "合规"),
    FAILED("2", "异常"),
    ;

    private final String code;
    private final String text;

    CompanyAptitudeStatus(String code, String text) {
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
