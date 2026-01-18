package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import io.boot.fast.common.exception.BusinessException;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;

@Getter
@EnumDictType(typeCode = DictTypeConstants.FLOW_BUSINESS_TYPE, typeName = "流程类型")
public enum FlowBusinessTypeEnum implements EnumDict {
    ELECTRONIC_FENCE("electronic_fence", "电子围栏"),
    TASK("task", "任务"),
    COMPANY("company", "企业资质审批"),
    EVENT_APPEAL("event_appeal", "异常申诉审批"),
    HGTECH("tech", "合规技术"),
    SUBJECT("subject", "企业课题"),
    TRAINING("training", "企业培训"),
    QYJS("qyjs", "企业技术"),
    QYBZ("qybz", "企业标准"),
    QYBZ_FINAL("qybz_final", "企业标准二审"),
    HGBUSINESS("hgbusiness", "合规业务"),
    COMPANYZZ("zzbusiness", "合规支持单位资质审批"),
    QYTESKERROREVIEW("taskerrorreviewqy", "企业端审查预警审批"),
    HGTESKERROREVIEW("taskerrorreviewhg", "合规端审查预警审批"),
    HG_EVENT_APPEAL("hg_event_appeal", "合规端异常申诉审批"),
    QY_EVENT_APPEAL("qy_event_appeal", "企业端异常申诉审批"),
    ;

    private String businessType;
    private String businessMsg;

    FlowBusinessTypeEnum(String businessType, String businessMsg) {
        this.businessType = businessType;
        this.businessMsg = businessMsg;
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
        return this.businessType;
    }

    @Override
    public String getDictLabel() {
        return this.businessMsg;
    }

    @Override
    public int getIntCode() {
        throw new BusinessException("字典不是数字类型");
    }
}
