package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

@Getter
@EnumDictType(typeCode = DictTypeConstants.APPROVAL_STATUS, typeName = "审批状态")
public enum ApprovalStatus implements EnumDict {
    EDITING(0, "编辑中"), CLOUD(301, "已提交审核"),  VEHICLE_CLOUD(303, "审核通过"),CLOUD_CLOUD(302, "已退回");
    private final int code;
    private final String label;

    ApprovalStatus(int code, String text) {
        this.code = code;
        this.label = text;
    }

    @Override
    public String getDictCode() {
        return getCode() + "";
    }

    @Override
    public String getDictLabel() {
        return getLabel();
    }
}
