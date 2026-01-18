package io.boot.fast.api.government.model.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Data
public class ArchivedReportRes {
    @ApiModelProperty(value = "主键ID")
    private Long id;

    /**
     * 报告标题
     */
    @ApiModelProperty(value = "报告标题")
    private String reportTitle;

    /**
     * 报告来源类型 {@link io.boot.fast.common.enums.FeedBackType}
     */
    @ApiModelProperty(value = "报告来源类型 1 企业端 2合规端")
    private Integer sourceType;

    /**
     * 报告编码
     */
    @ApiModelProperty(value = "报告编码")
    private String reportCode;

    /**
     * 报告类型{@link io.boot.fast.common.enums.BusinessType}
     */
    @ApiModelProperty(value = "报告类型 1采集 2处理 3存储 4传输 5使用 6出境 7分享 8销毁")
    private Integer reportType;

    /**
     * 报告类型名称 {@link io.boot.fast.common.enums.BusinessType}
     *
     */
    @ApiModelProperty(value = "报告类型名称 1采集 2处理 3存储 4传输 5使用 6出境 7分享 8销毁")
    private String reportTypeName;

    /**
     * 来源合作商
     */
    @ApiModelProperty(value = "来源合作商")
    private String sourceCompany;

    /**
     * 合作企业
     */
    @ApiModelProperty(value = "合作企业")
    private Long companyId;

    /**
     * 合作企业
     */
    @ApiModelProperty(value = "合作企业")
    private String companyIdCode;

    /**
     * 合作企业名称
     */
    @ApiModelProperty(value = "合作企业名称")
    private String companyIdName;

    /**
     * 服务商ID
     */
    @ApiModelProperty(value = "服务商ID")
    private Long serviceCompanyId;

    /**
     * 服务商名称
     */
    @ApiModelProperty(value = "服务商名称")
    private String serviceCompanyName;


    /**
     * 开始时间
     */
    @ApiModelProperty(value = "开始时间")
    private Date startTime;

    /**
     * 结束时间
     */
    @ApiModelProperty(value = "结束时间")
    private Date endTime;

    /**
     * 问题反馈
     */
    @ApiModelProperty(value = "问题反馈")
    private String feedbackInfo;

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
     * 企业审查状态
     */
    @ApiModelProperty(value = "企业审查状态  0待审查  1审查完成 2已退回 ")
    private Integer companyReviewStatus;

    /**
     * 政府审查状态
     */
    @ApiModelProperty(value = "政府审查状态 0待审查  1审查完成 2已退回 ")
    private Integer governReviewStatus;

    /**
     * 企业审查结果
     */
    @ApiModelProperty(value = "企业审查结果")
    private String companyResult;

    /**
     * 政府审查结果
     */
    @ApiModelProperty(value = "政府审查结果")
    private String governReviewResult;

    /**
     * 审查时间
     */
    @ApiModelProperty(value = "审查时间")
    private LocalDateTime reviewTime;

    /**
     * 审查负责人
     */
    @ApiModelProperty(value = "审查负责人")
    private String personCharge;


    /**
     * 归档日期
     */
    @ApiModelProperty(value = "归档日期")
    private LocalDateTime archiveTime;

    /**
     * 报告文件
     */
    @ApiModelProperty(value = "报告文件")
    private String archiveFile;

    /**
     * 报告状态
     */
    @ApiModelProperty(value = "报告状态 0 待归档 1已归档")
    private Integer archiveStatus;


    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Long creatorId;

    private String creator;

    //@Column(columnDefinition = "varchar(20) COMMENT '是否已删除 0未删除 1已删除'")
    private Integer isDel = 0;

    private Long updaterId;

    private String updater;

    /**
     * 审查预警关联列表
     */
    @ApiModelProperty(value = "审查预警关联列表")
    List<ArchivedReportReviewRes> reportReviewRes;

    /**
     * 报告日志列表
     */
    @ApiModelProperty(value = "报告日志列表")
    List<ArchivedReportLogRes> reportLogRes;
}
