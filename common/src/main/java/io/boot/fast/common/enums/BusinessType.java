package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

/**
 * 业务类型
 *
 * @author qq
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.BUSINESS_TYPE, typeName = "业务类型")
public enum BusinessType implements EnumDict {
    FETCH(1, "采集"),
    PROCESS(2, "处理"),
    STORE(3, "存储"),
    TRANSPORT(4, "传输"),
    USE(5, "使用"),
    OUTBOUND(6, "出境"),
    SHARE(7, "共享"),
    DESTROY(8, "销毁"),
    ;

    private final int code;
    private final String text;

    BusinessType(int code, String text) {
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
