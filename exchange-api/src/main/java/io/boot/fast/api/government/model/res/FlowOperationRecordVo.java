package io.boot.fast.api.government.model.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 流程操作记录VO
 */
@Data
@ApiModel(description = "流程操作记录")
public class FlowOperationRecordVo {

    @ApiModelProperty(value = "流程ID")
    private Long processId;

    @ApiModelProperty(value = "业务类型")
    private String businessType;

    @ApiModelProperty(value = "业务ID")
    private String businessId;

    @ApiModelProperty(value = "节点名称")
    private String nodeName;

    @ApiModelProperty(value = "操作类型: SUBMIT-发起, APPROVE-审批")
    private String operationType;

    @ApiModelProperty(value = "操作时间")
    private LocalDateTime operationTime;

    @ApiModelProperty(value = "操作端: 企业端/政府端")
    private String application;

    @ApiModelProperty(value = "操作人ID")
    private Long operatorId;

    @ApiModelProperty(value = "操作人姓名")
    private String operatorName;

    @ApiModelProperty(value = "操作角色")
    private String approveRole;

    @ApiModelProperty(value = "审批动作: AGREE-同意, RETURN-退回")
    private String nodeAction;

    @ApiModelProperty(value = "审批意见")
    private String approvalOpinion;

    @ApiModelProperty(value = "流程状态")
    private Integer workflowStatus;
}