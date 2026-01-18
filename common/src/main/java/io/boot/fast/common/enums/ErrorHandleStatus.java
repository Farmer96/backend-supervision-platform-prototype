package io.boot.fast.common.enums;
import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;
/*
 * error_handle_status
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.ERROR_HANDLE_STATUS, typeName = "异常处理状态")
public enum ErrorHandleStatus implements EnumDict {
    YCL(100, "已处理"),
    CLZ(101, "处理中"),
    WCL(102, "未处理"),
    ZGZ(103, "整改中"),
    YSS(104, "已申诉"),
    CLZ_YJ(105, "审查预警处理中")
    ;
    private final int code;
    private final String text;

    ErrorHandleStatus(int code, String text) {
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
