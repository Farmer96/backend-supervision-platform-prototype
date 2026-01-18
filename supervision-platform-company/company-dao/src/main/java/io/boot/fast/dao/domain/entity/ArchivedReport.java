package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;


@ApiModel(description = "归档报告表")
@Table(name = "archived_report")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class ArchivedReport extends BaseEntity implements Serializable {
    /**
     * 主键ID
     */
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    @ApiModelProperty(value = "主键ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 报告来源类型 {@link io.boot.fast.common.enums.FeedBackType}
     */
    @ApiModelProperty(value = "报告来源类型 1 企业端 2合规端")
    private Integer sourceType;

    /**
     * 报告标题
     */
    @ApiModelProperty(value = "报告标题")
    private String reportTitle;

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
    @ApiModelProperty(value = "企业审查状态 3 待合规填写报告 0待审查  1审查完成 2已退回 4企业填写报告 ")
    private Integer companyReviewStatus;

    /**
     * 政府审查状态
     */
    @ApiModelProperty(value = "政府审查状态  3 待企业审批 0待审查  1审查完成 2已退回 ")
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

    /**
     * 审查预警关联列表
     */
    @ApiModelProperty(value = "审查预警关联列表")
    @TableField(exist = false)
    @Transient
    private List<ArchivedReportReview> reportReviews;
    
    @Override
    public String cacheFormat() {
        return null;
    }
}
