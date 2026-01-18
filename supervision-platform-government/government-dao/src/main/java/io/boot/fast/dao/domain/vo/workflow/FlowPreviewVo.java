package io.boot.fast.dao.domain.vo.workflow;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 流程预览数据
 */
@ApiModel(description = "流程预览数据")
@Data
public class FlowPreviewVo {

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
     * 审批人ID
     */
    @ApiModelProperty(value = "审批人ID")
    private Long approveUserId;
}
