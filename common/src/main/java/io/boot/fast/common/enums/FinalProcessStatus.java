package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

/*
 * process_status
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.FINAL_PROCESS_STATUS, typeName = "流程状态")
public enum FinalProcessStatus implements EnumDict {
    DRAFT(0, "草稿"),
    SQZ(301, "申请中"),
    SQBH(302, "申请驳回"),
    SQTG(303, "申请通过"),
    FINAL_SQZ(304, "终审审核中"),
    FINAL_SQBH(305, "终审审核不通过"),
    FINAL_SQTG(306, "终审审核通过");
    private final int code;
    private final String text;

    FinalProcessStatus(int code, String text) {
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
