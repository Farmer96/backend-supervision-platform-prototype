package io.boot.fast.api.company.model.req;

import io.boot.fast.common.enums.FlowProcessStatusEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 审批流回调参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApproveNotifyReq {
    /**
     * 业务ID
     */
    private String businessId;
    /**
     * 流程状态{@link FlowProcessStatusEnum}
     */
    private Integer fenceProcessStatus;
    /**
     * 流程ID
     */
    private Long processId;
    /**
     * 审批意见
     */
    @ApiModelProperty(value = "审批意见")
    private String approvalOpinion;
}
