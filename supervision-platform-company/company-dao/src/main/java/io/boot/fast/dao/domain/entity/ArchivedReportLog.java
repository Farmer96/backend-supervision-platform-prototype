package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.io.Serializable;


@ApiModel(description = "归档报告日志表")
@Table(name = "archived_report_log")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class ArchivedReportLog extends BaseEntity implements Serializable {
    /**
     * 主键ID
     */
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    @ApiModelProperty(value = "主键ID")
    @TableId(type = IdType.AUTO)
    private Long id;


    /**
     * 日志标题
     */
    @ApiModelProperty(value = "日志标题")
    private String logTitle;

    /**
     * 日志类型 {@link io.boot.fast.common.enums.ReportLogType}
     */
    @ApiModelProperty(value = "日志类型")
    private Integer logType;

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
     * 报告ID
     */
    @ApiModelProperty(value = "报告ID")
    private Long reportId;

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

    @Override
    public String cacheFormat() {
        return null;
    }
}
