package io.boot.fast.common.enums;
import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;
/*
 * compliance_status
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.COMPLIANCE_STATUS, typeName = "合规状态")
public enum ComplianceStatus implements EnumDict{
    DRAFT(99, "待定"),
    ZC(100, "合规"),
    YC(101, "异常"),
    APPROVAL(102, "审批中"),
    RETURN(103, "驳回"),
    ;
    private final int code;
    private final String text;

    ComplianceStatus(int code, String text) {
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
