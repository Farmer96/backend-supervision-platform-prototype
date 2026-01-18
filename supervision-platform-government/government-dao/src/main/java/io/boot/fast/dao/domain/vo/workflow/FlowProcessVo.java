package io.boot.fast.dao.domain.vo.workflow;

import io.boot.fast.common.enums.FlowProcessStatusEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 流程基本信息表
 */
@Data
public class FlowProcessVo {
    /**
     * 流程ID
     */
    @ApiModelProperty(value = "流程ID")
    private Long id;

    /**
     * 工作流的编码
     */
    @ApiModelProperty(value = "工作流的编码")
    private String workflowCode;

    /**
     * 业务类型
     */
    @ApiModelProperty(value = "业务类型")
    private String businessType;

    /**
     * 业务ID
     */
    @ApiModelProperty(value = "业务ID")
    private String businessId;

    /**
     * 状态,APPROVAL:审批中,RETURN:退回,COMPLETE:完成,CANCEL:已取消{@link FlowProcessStatusEnum}
     */
    @ApiModelProperty(value = "状态,APPROVAL:审批中,RETURN:退回,COMPLETE:完成,CANCEL:已取消")
    private Integer workflowStatus;

    /**
     * 结束时间
     */
    @ApiModelProperty(value = "结束时间")
    private LocalDateTime endTime;

    /**
     * 提交人用户ID
     */
    @ApiModelProperty(value = "提交人用户ID")
    private Long submitUserId;

    /**
     * 提交时间
     */
    @ApiModelProperty(value = "提交时间")
    private LocalDateTime submitTime;

    /**
     * 企业ID
     */
    @ApiModelProperty(value = "企业ID")
    private Long companyId;

    /**
     * 当前节点
     */
    @ApiModelProperty("当前节点")
    private CurrentNodeVo currentNode;

    /**
     * 流程节点列表
     */
    @ApiModelProperty("流程节点列表")
    private List<ProcessNodeVo> processNodeList;
}
