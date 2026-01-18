package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

/**
 * @author wzg on 2025/12/19
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.SCORE_TYPE, typeName = "积分类型")
public enum ScoreType {
    /**
     *
     */
    ADD("add", "加分"),
    DEDUCT("deduct", "减分"),
    ;

    ScoreType(String code, String text) {
        this.code = code;
        this.text = text;
    }

    private final String code;
    private final String text;

}
