package io.boot.fast.common.enums;

import lombok.Getter;

import java.util.Arrays;

/**
 * 流程信息表状态
 */
@Getter
public enum TaskErrorReviewLogTypeEnum {
    //状态,APPROVAL:审批中,RETURN:退回,COMPLETE:完成,CANCEL:已取消
    CORRECTIVE_COMPANY(1, "企业提交整改"),
    CLAIM_COMPANY(2, "企业反馈合规问题"),
    RETURN_COMPANY(3, "企业事件分析驳回"),
    CORRECTIVE_SUPPORT_UNIT(4, "合规提交整改"),
    CLAIM_SUPPORT_UNIT(5, "合规认领"),
    RETURN_SUPPORT_UNIT(6, "合规事件分析驳回"),
    APPROVAL_COMPANY(7, "企业端提交审批"),
    APPROVAL_SUPPORT_UNIT(8, "合规端提交审批"),
    RETURN_GOVERN(9, "政府端驳回"),
    COMPLETE_GOVERN(10, "政府端通过"),
    COMPANY_AGREE_SUPPORT(11, "企业同意合规商整改"),
    COMPANY_RETURN_SUPPORT(12, "企业退回合规商整改"),
    APPEAL_COMPANY(13, "企业申诉"),
    APPEAL_SUPPORT_UNIT(14, "合规服务商申诉"),
    RETURN_APPEAL_GOVERN(15, "政府端申诉驳回"),
    COMPLETE_APPEAL_GOVERN(16, "政府端申诉通过"),
    ;

    private Integer code;

    private String msg;

    TaskErrorReviewLogTypeEnum(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    /**
     * 根据字符串获取枚举
     *
     * @param code
     * @return
     */
    public static TaskErrorReviewLogTypeEnum getByStatus(Integer code) {
        TaskErrorReviewLogTypeEnum reviewLogTypeEnum = Arrays.stream(TaskErrorReviewLogTypeEnum.values()).filter(w -> w.getCode().equals(code)).findFirst().orElse(null);
        return reviewLogTypeEnum;
    }
}
