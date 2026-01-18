package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

/**
 * @author wzg
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.TASK_ERROR_RETURN_TYPE,typeName = "任务异常退回类型")
public enum TaskErrorReturnType implements EnumDict {
    FENCE("fence", "围栏异常"),
    TECH("tech", "合规技术异常"),
    BUSINESS("business", "合规业务异常"),
    OTHER("other", "其他"),
    ;
    private final String code;
    private final String text;

    TaskErrorReturnType(String code, String text) {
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
