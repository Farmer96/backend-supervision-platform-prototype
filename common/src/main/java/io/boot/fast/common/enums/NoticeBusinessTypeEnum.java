package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import io.boot.fast.common.exception.BusinessException;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;

@Getter
@EnumDictType(typeCode = DictTypeConstants.NOTICE_BUSINESS_TYPE, typeName = "通知业务类型")
public enum NoticeBusinessTypeEnum implements EnumDict {
    ELECTRONIC_FENCE("electronic_fence", "电子围栏"),
    SYSTEM("system", "系统公告/通知"),
    TASK("task", "任务"),
    COMPANY_APPLY("company_apply", "合作申请"),
    EVENT_APPEAL("event_appeal", "异常申诉"),
    HG_TECH("tech", "合规技术"),
    REPORT("report", "结果上报"),
    SUBJECT("subject", "企业课题"),
    TRAINING("training", "企业培训"),
    QY_TECH("qy_tech", "企业技术"),
    QY_STANDARD("standard", "企业标准"),
    HG_BUSINESS("hg_business", "合规业务"),
    COMPANY_ZZ("company_zz", "企业资质"),
    CAR_COLLECTION("car_collection", "车辆采集"),
    REVIEW("review", "审查预警"),
    ;

    private final String businessType;
    private final String businessMsg;

    NoticeBusinessTypeEnum(String businessType, String businessMsg) {
        this.businessType = businessType;
        this.businessMsg = businessMsg;
    }

    /**
     * 根据字符串获取枚举
     *
     * @param businessType
     * @return
     */
    public static NoticeBusinessTypeEnum getByType(String businessType) {
        return Arrays.stream(NoticeBusinessTypeEnum.values()).filter(w -> StringUtils.equals(w.getBusinessType(), businessType)).findFirst().orElse(null);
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
