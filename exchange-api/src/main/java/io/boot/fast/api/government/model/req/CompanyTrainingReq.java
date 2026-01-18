package io.boot.fast.api.government.model.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CompanyTrainingReq {

    /**
     * 培训主题
     */
    @ApiModelProperty(value = "培训主题")
    private String trainingTitle;

    /**
     * 培训编码
     */
    @ApiModelProperty(value = "培训编码")
    private String trainingCode;

    /**
     * 开始时间
     */
    @ApiModelProperty(value = "开始时间")
    private LocalDateTime StartTime;

    /**
     * 结束时间
     */
    @ApiModelProperty(value = "结束时间")
    private LocalDateTime endTime;

    /**
     * 审核状态 字典 {@link io.boot.fast.common.constant.DictTypeConstants#APTITUDE_APPROVAL_STATUS}
     */
    @ApiModelProperty("审核状态，字典aptitude_approval_status")
    private Integer approvalStatus;

    /**
     * 审批开始时间
     */
    @ApiModelProperty(value = "审批开始时间")
    private LocalDateTime approvalStartTime;

    /**
     * 审批结束时间
     */
    @ApiModelProperty(value = "审批结束时间")
    private LocalDateTime approvalEndTime;

    /**
     * 是否上报 字典 {@link io.boot.fast.common.constant.DictTypeConstants#APTITUDE_REPORT_STATUS}
     */
    @ApiModelProperty("是否上报 字典aptitude_report_status")
    private Integer reportStatus;

    /**
     * 上报开始时间
     */
    @ApiModelProperty(value = "上报开始时间")
    private LocalDateTime reportStartTime;

    /**
     * 上报结束时间
     */
    @ApiModelProperty(value = "上报结束时间")
    private LocalDateTime reportEndTime;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建开始时间")
    private LocalDateTime createStartTime;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建结束时间")
    private LocalDateTime createEndTime;

    @ApiModelProperty(value = "分页页码")
    private Integer  pageNum;

    @ApiModelProperty(value = "分页数量")
    private Integer  pageSize;
}
