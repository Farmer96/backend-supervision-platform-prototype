package io.boot.fast.api.government.model.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@ApiModel(description = "归档报告关联预警表")
@Data
public class ArchivedReportReviewRes implements Serializable {

    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    private Long id;

    /**
     * 报告ID
     */
    @ApiModelProperty(value = "报告ID")
    private Long reportId;

    /**
     * 预警ID
     */
    @ApiModelProperty(value = "预警Id")
    private Long reviewId;

    /**
     * 来源
     */
    @ApiModelProperty(value = "来源 0异常发现 1企业发现")
    private Integer sourceType;

    /**
     * 问题反馈内容
     */
    @ApiModelProperty(value = "问题反馈内容")
    private String abnormalProblem;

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
     * 附件名
     */
    @ApiModelProperty(value = "附件名")
    private String fileName;

    /**
     * 附件地址
     */
    @ApiModelProperty(value = "附件地址")
    private String fileUrl;

    /**
     * 报告填写状态
     */
    @ApiModelProperty(value = "报告填写状态 0为填写 1已填写")
    private Integer updateStatus;

}
