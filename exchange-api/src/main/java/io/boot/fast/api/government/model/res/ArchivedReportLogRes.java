package io.boot.fast.api.government.model.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;


@ApiModel(description = "归档报告日志表")
@Data
public class ArchivedReportLogRes  implements Serializable {

    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    private Long id;

    /**
     * 企业ID
     */
    @ApiModelProperty(value = "企业ID")
    private Long companyId;

    /**
     * 服务商ID
     */
    @ApiModelProperty(value = "服务商ID")
    private Long serviceCompanyId;

    /**
     * 企业名称
     */
    @ApiModelProperty(value = "企业名称")
    private String companyName;

    /**
     * 日志标题
     */
    @ApiModelProperty(value = "日志标题")
    private String logTitle;

    /**
     * 日志类型
     */
    @ApiModelProperty(value = "日志类型")
    private Integer logType;

    /**
     * 报告ID
     */
    @ApiModelProperty(value = "报告ID")
    private Long ReportId;

    /**
     * 整改计划
     */
    @ApiModelProperty(value = "整改计划")
    private String rectificationPlan;

    /**
     * 风险评估
     */
    @ApiModelProperty(value = "风险评估")
    private String riskAssessment;

    /**
     * 审查结论
     */
    @ApiModelProperty(value = "审查结论")
    private String reviewConclusion;

    /**
     * 审批状态
     */
    @ApiModelProperty(value = "审批状态")
    private Integer reviewStatus;

    /**
     * 审批结果
     */
    @ApiModelProperty(value = "审批结果")
    private String reviewResult;

    /**
     * 审查负责人
     */
    @ApiModelProperty(value = "审查负责人")
    private String personCharge;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
