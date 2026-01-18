package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CompanySubjectDto {

    /**
     * 课题主题
     */
    @ApiModelProperty(value = "课题主题")
    private String subjectTitle;

    /**
     * 企业编码
     */
    @ApiModelProperty(value = "企业编码")
    private String companyCode;

    /**
     * 企业名称
     */
    @ApiModelProperty(value = "企业名称")
    private String companyName;

    /**
     * 服务商名称
     */
    @ApiModelProperty(value = "服务商名称")
    private String serviceCompanyName;

    /**
     * 课题编码
     */
    @ApiModelProperty(value = "课题编码")
    private String subjectCode;

    /**
     * 审核状态 字典 {@link io.boot.fast.common.constant.DictTypeConstants#APTITUDE_APPROVAL_STATUS}
     */
    @ApiModelProperty("审核状态，字典aptitude_approval_status")
    private String approvalStatus;

    /**
     * 流程状态
     */
    @ApiModelProperty(value = "流程状态，字典flow_process_status")
    private Integer processStatus;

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
    private String reportStatus;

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
}
