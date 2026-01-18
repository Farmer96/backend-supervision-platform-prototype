package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

/*
 * error_handle_status
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.EXCEPTION_CATEGORY, typeName = "异常类别")
public enum ExceptionCategory implements EnumDict {
    YCSS(0, "异常申诉"),
    QYWT(1, "企业问题"),
    WTFK(2, "问题反馈"),
    ;
    private final int code;
    private final String text;

    ExceptionCategory(int code, String text) {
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
