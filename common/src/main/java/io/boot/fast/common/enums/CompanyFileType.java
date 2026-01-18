package io.boot.fast.common.enums;
import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;
/*
 * company_file_type
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.COMPANY_FILE_TYPE, typeName = "企业文件类型")
public enum CompanyFileType implements EnumDict {
    CJHGZZ(100, "采集合规资质"),
    CLHGZZ(101, "车辆合规资质"),
    CCHJHGZZ(102, "存储环境合规资质")
    ;
    private final int code;
    private final String text;

    CompanyFileType(int code, String text) {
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
