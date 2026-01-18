package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;
/*
 * car_type
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.CAR_TYPE, typeName = "车辆类型")
public enum CarType implements EnumDict{
    LCC(1001, "量产车"),
    CSC(1002, "测试车"),
    SYC(1003, "商用车")
    ;
    private final int code;
    private final String text;

    CarType(int code, String text) {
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
