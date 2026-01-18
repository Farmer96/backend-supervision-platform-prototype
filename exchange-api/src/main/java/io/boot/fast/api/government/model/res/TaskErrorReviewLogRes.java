package io.boot.fast.api.government.model.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 预警审查日志表
 */
@Data
public class TaskErrorReviewLogRes  implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "审查预警id")
    private Long taskErrorReviewId;

    @ApiModelProperty(value = "企业id")
    private Long companyId;

    @ApiModelProperty(value = "企业名称")
    private String companyName;

    @ApiModelProperty(value = "审查类型 1 企业问题 2合规问题")
    private Integer reviewType;

    /**
     * {@link io.boot.fast.common.enums.TaskErrorReviewLogTypeEnum}
     */
    @ApiModelProperty(value = "日志类型 1 企业提交整改 2企业认领 3 企业事件分析 4 合规提交整改 5 合规认领 6 合规事件分析  " +
            "7 企业端提交审批 8 合规端提交审批 9 政府端审批同意 10 政府端审批退回 ")
    private Integer LogType;

    /**
     * 审查状态
     */
    @ApiModelProperty(value = "审查状态 0：同意认领  1：不同意认领  2：异常申诉")
    private Integer reviewStatus;

    @ApiModelProperty(value = "整改措施")
    private String correctiveMeasure;

    /**
     * 整改附件
     */
    @ApiModelProperty("整改附件")
    private String fileName;

    /**
     * 整改附件地址
     */
    @ApiModelProperty("整改附件地址")
    private String fileUrl;


    @ApiModelProperty(value = "审查结果")
    private String reviewResult;

    @ApiModelProperty(value = "拒绝原因")
    private String  rejectReason;

    @ApiModelProperty(value = "备注")
    private String remarks;

    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "创建人ID")
    private Long creatorId;

    @ApiModelProperty(value = "创建人")
    private String creator;

    @ApiModelProperty(value = "流转方")
    private String routeNode;


}