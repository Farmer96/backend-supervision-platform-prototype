package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

@Getter
@EnumDictType(typeCode = DictTypeConstants.COMPLIANCE_UNIT_ABILITY_CODE, typeName = "合规商能力类型")
public enum ComplianceUnitAbilityCode implements EnumDict{
    CAR_ERROR("car_error", "车端异常"),
    CLOUD_ERROR("cloud_error", "云端异常"),
    ERROR_EVENT("error_event", "异常事件"),
    ERROR_REVIEW("error_review", "审查预警"),
    TRAINING("training", "企业培训"),
    REPORT("report", "结果上报"),
    SUBJECT("subject", "企业课题"),
    ;

    private final String code;
    private final String text;

    ComplianceUnitAbilityCode(String code, String text) {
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
