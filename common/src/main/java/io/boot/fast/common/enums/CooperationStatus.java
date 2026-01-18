package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

/**
 * 合作企业状态
 *
 * @author wzg
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.COOPERATION_STATUS, typeName = "合作企业状态")
public enum CooperationStatus implements EnumDict {
    NOt_APPLY(0, "未申请"),
    SUCCESS(1, "已通过"),
    WAITING(2, "申请中"),
    FAILED(3, "未通过"),
    UNBIND(4, "已解绑"),
    EXPIRED(5,"已过期"),
    PENDING_EFFECT(6,"待生效"),
    ;

    private final Integer code;
    private final String text;

    CooperationStatus(Integer code, String text) {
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
