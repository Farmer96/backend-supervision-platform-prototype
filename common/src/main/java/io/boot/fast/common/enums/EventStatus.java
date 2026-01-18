package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

/**
 * @author qq
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.EVENT_STATUS, typeName = "异常事件状态")
public enum EventStatus implements EnumDict {
    ABNORMAL("0", "异常"),
    NORMAL("1", "正常"),
    NORMAL_NEW("2", "异常已处理"),
    NO_TASK("3", "无任务关联"),
    ;
    private final String code;
    private final String text;

    EventStatus(String code, String text) {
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
