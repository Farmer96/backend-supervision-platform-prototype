package io.boot.fast.common.enums;
import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;
/*
 * wl_file_type
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.WL_FILE_TYPE, typeName = "围栏文件类型")
public enum WlFileType implements EnumDict {
    Wenjian(701, "文件"),
    Shujuliu(702, "数据流")
    ;
    private final int code;
    private final String text;

    WlFileType(int code, String text) {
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
