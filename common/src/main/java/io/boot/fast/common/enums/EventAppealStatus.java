package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

/**
 * @author qq
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.EVENT_APPEAL_STATUS, typeName = "异常事件申诉状态")
public enum EventAppealStatus implements EnumDict {
    WAITING("0", "未申诉"),
    SUBMIT("3", "已申诉"),
    SUCCEED("1", "申诉成功"),
    FAILED("2", "申诉失败"),
    ;
    private final String code;
    private final String text;

    EventAppealStatus(String code, String text) {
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
