package io.boot.fast.common.enums;
import java.util.Arrays;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;
/*
 * company_zz_type
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.COMPANY_ZZ_TYPE, typeName = "企业资质类型")
public enum CompanyZzType implements EnumDict {
    HGZJ(100, "合规资质"),
    JFZJ(101, "机房资质"),
    BMZJ(102, "保密资质")
    ;
    private final int code;
    private final String text;

    CompanyZzType(int code, String text) {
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

    /**
     * 根据字符串获取枚举
     *
     * @param status
     * @return
     */
    public static CompanyZzType GetCodeText(int status)
    {
        CompanyZzType companyZzType = Arrays.stream(CompanyZzType.values()).filter(w ->w.getIntCode() == status).findFirst().orElse(null);
        return companyZzType;
    }

}
