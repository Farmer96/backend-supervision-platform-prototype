package io.boot.fast.common.enums;

import io.boot.fast.common.enums.dict.EnumDict;
import lombok.Getter;

/**
 * 审查报告日志类别
 *
 * @author wzg
 */
@Getter
public enum ReportLogType implements EnumDict {
    NEW_ADD(0, "报告生成"),
    UINT_APPEAL(1, "合规填写审查报告"),
    COMPANY_APPROVAL(2, "企业审批"),
    GOVERNMENT_APPROVAL(3, "政府审批"),
    COMPANY_APPEAL(4, "企业填写审查报告")
    ;

    private final int code;
    private final String text;

    ReportLogType(int code, String text) {
        this.code = code;
        this.text = text;
    }

    public String getStringCode() {
        return code + "";
    }


    @Override
    public String getDictCode() {
        return this.code + "";
    }

    @Override
    public String getDictLabel() {
        return this.text;
    }

    @Override
    public int getIntCode() {
        return this.code;
    }
}
