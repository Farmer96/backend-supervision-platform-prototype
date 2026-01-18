package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import io.boot.fast.common.exception.BusinessException;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Objects;

/*
 * 风险等级
 */

@Getter
@EnumDictType(typeCode = DictTypeConstants.RiskLevel, typeName = "风险等级")
public enum risklevel implements EnumDict {

    high("high", "高"),
    middle("medium", "中"),
    low("low", "低");

    private String reskcode;
    private String riskname;

    risklevel(String reskcode, String riskname) {
        this.reskcode = reskcode;
        this.riskname = riskname;
    }


    public static Integer getNameByCode(String code) {
        switch (code) {
            case "high":
                return 1;
            case "medium":
                return 2;
            case "low":
                return 3;
        }
        return 0;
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
