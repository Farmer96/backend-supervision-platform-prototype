package io.boot.fast.dao.domain.dto.workflow;

import io.boot.fast.common.enums.FlowProcessNodeActionEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 节点审批参数
 */
@Data
public class NodeApproveDto {

    /**
     * 流程ID
     */
    @ApiModelProperty(value = "流程ID")
    @NotNull(message = "流程ID不能为空")
    private Long processId;

    /**
     * 节点ID
     */
    @ApiModelProperty(value = "节点ID")
    @NotNull(message = "节点ID不能为空")
    private Long processNodeId;
    /**
     * 审批动作,AGREE:同意,RETURN:退回{@link FlowProcessNodeActionEnum}
     */
    @ApiModelProperty(value = "审批动作,AGREE:同意,RETURN:退回")
    @NotBlank(message = "审批动作不能为空")
    private String nodeAction;

    /**
     * 审批意见
     */
    @ApiModelProperty(value = "审批意见")
    @Size(max = 500, message = "审批意见长度不能超过500")
    private String approvalOpinion;
    /**
     * 审批人用户ID
     */
    @ApiModelProperty(value = "审批人用户ID")
    private Long approvalUserId;

    /**
     * 审批人用户ID
     */
    @ApiModelProperty(value = "审批人用户ID")
    private String approvalUserName;
    /**
     * 审批角色
     */
    @ApiModelProperty(value = "审批角色")
    private String approveRole;


    /**
     * 任务异常退回类型
     */
    @ApiModelProperty(value = "任务异常退回类型")
    private String taskErrorReturnType;

    @ApiModelProperty(value = "企业id")
    private Long companyId;


}
