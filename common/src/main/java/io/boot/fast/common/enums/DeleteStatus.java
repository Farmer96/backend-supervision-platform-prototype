package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

/**
 * 删除状态
 *
 * @author wzg
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.DELETE_STATUS, typeName = "删除状态")
public enum DeleteStatus implements EnumDict {
    ACTIVE(0, "正常"),
    DELETED(1, "已删除"),
    ;

    private final Integer code;
    private final String text;

    DeleteStatus(Integer code, String text) {
        this.code = code;
        this.text = text;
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
