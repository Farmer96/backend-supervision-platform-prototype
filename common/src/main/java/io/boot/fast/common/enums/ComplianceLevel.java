package io.boot.fast.common.enums;

import java.util.Arrays;

import org.apache.commons.lang3.StringUtils;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import io.boot.fast.common.exception.BusinessException;
import lombok.Getter;

/*
 * 合规等级
 */

@Getter
@EnumDictType(typeCode = DictTypeConstants.ComplianceLevel, typeName = "合规等级")
public enum ComplianceLevel  implements EnumDict{
    excellent("excellent", "优"),
    good("good", "良"),
    middle("middle", "中")
    ;
    private String reskcode;
    private String riskname;

    ComplianceLevel(String reskcode, String riskname) {
        this.reskcode = reskcode;
        this.riskname = riskname;
    }

    /**
     * 根据字符串获取枚举
     *
     * @param businessType
     * @return
     */
    public static FlowBusinessTypeEnum getByType(String businessType) {
        FlowBusinessTypeEnum flowProcessNodeActionEnum = Arrays.stream(FlowBusinessTypeEnum.values()).filter(w -> StringUtils.equals(w.getBusinessType(), businessType)).findFirst().orElse(null);
        return flowProcessNodeActionEnum;
    }

    @Override
    public String getDictCode() {
        return this.reskcode;
    }

    @Override
    public String getDictLabel() {
        return this.riskname;
    }

    @Override
    public int getIntCode() {
        throw new BusinessException("字典不是数字类型");
    }
}
