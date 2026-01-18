package io.boot.fast.common.enums;
import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;
/*
 * fence_chk_type
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.FENCE_CHK_TYPE, typeName = "围栏检查分类")
public enum FenceChkType implements EnumDict {
    INGOVFENCE(100, "在政府下发围栏中"),
    NOTGOVFENCE(101, "不在政府下发围栏中")
    ;
    private final int code;
    private final String text;

    FenceChkType(int code, String text) {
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
