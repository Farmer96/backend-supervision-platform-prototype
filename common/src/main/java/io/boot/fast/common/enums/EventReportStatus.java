package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

/**
 * @author qq
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.EVENT_REPORT_STATUS,typeName = "异常事件上报状态")
public enum EventReportStatus implements EnumDict {
    INITIAL("0", "未上报"),
    REPORTED("1", "已上报"),
    ;
    private final String code;
    private final String text;

    EventReportStatus(String code, String text) {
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
