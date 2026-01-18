package io.boot.fast.common.enums;
import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;
/*
 * collect_status
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.COLLECT_STATUS, typeName = "采集状态")
public enum CollectStatus implements  EnumDict{
    CJZ(100, "采集中"),
    WCJ(101, "未采集")
    ;
    private final int code;
    private final String text;

    CollectStatus(int code, String text) {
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
