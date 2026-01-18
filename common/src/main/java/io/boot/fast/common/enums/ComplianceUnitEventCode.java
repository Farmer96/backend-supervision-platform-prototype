package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import io.boot.fast.common.exception.BusinessException;
import lombok.Getter;

@Getter
@EnumDictType(typeCode = DictTypeConstants.COMPLIANCE_UNIT_EVENT_CODE, typeName = "合规商事件类型")
public enum ComplianceUnitEventCode implements EnumDict{
    EVENT_CODE1("10001", "接口异常"),
    EVENT_CODE2("10002", "模型脱敏失败"),
    EVENT_CODE3("10003", "服务宕机"),
    EVENT_CODE4("10004", "接口频繁失败"),
    EVENT_CODE5("10005", "资质过期"),
    EVENT_CODE6("10006", "版本不合规"),
    EVENT_CODE7("10007", "提供违规算法"),
    EVENT_CODE8("10008", "拒绝溯源配合"),
    EVENT_CODE9("10009", "日志链缺失"),
    EVENT_CODE10("10010", "协查延迟"),
    EVENT_CODE11("10011", "报告规范问题"), //地信判断
    EVENT_CODE12("10012", "培训输出"),  //没有采集日志
    EVENT_CODE13("10013", "技术建议"), //没有采集日志
    ;

    private final String code;
    private final String text;

    ComplianceUnitEventCode(String code, String text) {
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
