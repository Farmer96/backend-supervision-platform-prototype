package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

/*
 * feedBack_type
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.FEEDBACK_TYPE, typeName = "反馈类型")
public enum FeedBackType implements EnumDict{
    COMPANY(1, "企业端"),
    SUPPORT_UNIT(2, "合规端"),
    GOVERNMENT(3, "政府端"),
    ;
    private final int code;
    private final String text;

    FeedBackType(int code, String text) {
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
