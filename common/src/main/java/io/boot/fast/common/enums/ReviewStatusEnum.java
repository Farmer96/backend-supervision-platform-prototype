package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

@Getter
@EnumDictType(typeCode = DictTypeConstants.REVIEW_STATUS, typeName = "异常事件审查预警状态")
public enum ReviewStatusEnum implements EnumDict {
    COMPANY_ERROR(0, "企业问题提交整改待政府审批"),
    GOVERN_BACK_COMPANY(1, "政府端退回企业整改"),
    GOVERN_AGREE_COMPANY(2, "政府端通过企业整改"),
    SUPPORT_TO_COMPANY(3, "合规端分析问题退回到企业端"),
    COMPANY_TO_SUPPORT(4, "企业端退回问题到合规端"),
    SUPPORT_APPEAL(5, "合规端异常申诉"),
    SUPPORT_ERROR(6, "合规问题提交整改待企业审批"),
    COMPANY_BACK_SUPPORT(7, "企业端退回合规端整改"),
    COMPANY_AGREE_SUPPORT(8, "企业端通过合规端整改"),
    GOVERN_BACK_SUPPORT(9, "政府端退回合规端整改"),
    GOVERN_AGREE_SUPPORT(10, "政府端通过合规端整改"),
    COMPANY_APPEAL(11, "企业端异常申诉"),
    COMPANY_END(12, "企业端已提交整改措施"),
    SUPPORT_END(13, "合规端已提交整改措施")
    ;

    private final int code;
    private final String text;

    ReviewStatusEnum(int code, String text) {
        this.code = code;
        this.text = text;
    }


    @Override
    public String getDictCode() {
        return this.code + "";
    }

    @Override
    public String getDictLabel() {
        return this.text;
    }
}
