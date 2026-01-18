package io.boot.fast.dao.domain.vo.workflow;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 当前节点
 */
@Data
public class CurrentNodeVo {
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
     * 审批人用户ID
     */
    @ApiModelProperty(value = "审批人用户ID")
    private Long approvalUserId;

    /**
     * 审批意见
     */
    @ApiModelProperty(value = "审批意见")
    private String approvalOpinion;

    /**
     * 操作按钮列表
     */
    @ApiModelProperty("操作按钮列表")
    private List<NodeButtonVo> actionButtonList;
}
