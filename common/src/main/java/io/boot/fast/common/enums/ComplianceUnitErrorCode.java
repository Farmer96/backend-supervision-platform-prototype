package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

@Getter
@EnumDictType(typeCode = DictTypeConstants.COMPLIANCE_UNIT_ERROR_CODE, typeName = "合规商异常类型")
public enum ComplianceUnitErrorCode implements EnumDict{
    ERROR_CODE1("U1", "非用途调用"),
    ERROR_CODE2("T3", "网络防护"),
    ERROR_CODE3("P4", "第三方模型后门"),
    ERROR_CODE4("T5", "多协议并发绕过检测"),
    ERROR_CODE5("S4", "访问控制薄弱"),
    ERROR_CODE6("SH4", "非备案路径分发"),
    ERROR_CODE7("C9", "数据未加密"),
    ERROR_CODE8("T1", "数据脱敏失效"),
    ERROR_CODE9("T2", "协议降级攻击"),
    ERROR_CODE10("S2", "加密存储缺失"),
    ERROR_CODE11("SH3", "接口滥用"), //地信判断
    ERROR_CODE12("SH1", "第三方资质失效"),  //没有采集日志
    ERROR_CODE13("SH5", "技术版本过期"), //没有采集日志
    ERROR_CODE14("SH6", "服务器异常"), //没有采集日志
    ERROR_CODE15("P3", "黑箱算法处理"), //没有采集日志
    ERROR_CODE16("P2", "数据血缘断裂"), //没有采集日志
    ERROR_CODE17("C10", "日志不全"), //没有采集日志
    ERROR_CODE18("error_review", "异常反馈"), //没有采集日志
    ERROR_CODE19("report", "结果上报"), //没有采集日志
    ERROR_CODE20("training", "企业培训"), //没有采集日志
    ERROR_CODE21("subject", "企业课题"), //没有采集日志
    ;

    private final String code;
    private final String text;

    ComplianceUnitErrorCode(String code, String text) {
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
