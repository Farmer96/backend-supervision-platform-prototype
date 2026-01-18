package io.boot.fast.api.government.model.res;

import io.boot.fast.common.enums.FlowProcessNodeActionEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 流程节点数据
 */
@Data
public class ProcessNodeVoRes {


    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    private Long id;

    /**
     * 节点编码
     */
    @ApiModelProperty(value = "节点编码")
    private String nodeCode;

    /**
     * 节点名称
     */
    @ApiModelProperty(value = "节点名称")
    private String nodeName;


    /**
     * 审批开始时间
     */
    @ApiModelProperty(value = "审批开始时间")
    private LocalDateTime startTime;

    /**
     * 审批时间
     */
    @ApiModelProperty(value = "审批时间")
    private LocalDateTime approvalTime;

    /**
     * 审批人用户ID
     */
    @ApiModelProperty(value = "审批人用户ID")
    private Long approvalUserId;

    /**
     * 审批动作,AGREE:同意,RETURN:退回{@link FlowProcessNodeActionEnum}
     */
    @ApiModelProperty(value = "审批动作,AGREE:同意,RETURN:退回")
    private String nodeAction;

    /**
     * 审批意见
     */
    @ApiModelProperty(value = "审批意见")
    private String approvalOpinion;

    /**
     * 任务异常退回类型
     */
    @ApiModelProperty(value = "任务异常退回类型")
    private String taskErrorReturnType;
}
