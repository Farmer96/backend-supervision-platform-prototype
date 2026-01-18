package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

@Getter
@EnumDictType(typeCode = DictTypeConstants.APPLICATION_SCOPE, typeName = "通知类型")
public enum NoticeType implements EnumDict {
    ANNOUNCEMENT(1,"公告"),
    NOTICE(2,"通知");
    private final int code;
    private final String label;

    NoticeType(int code, String text) {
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
