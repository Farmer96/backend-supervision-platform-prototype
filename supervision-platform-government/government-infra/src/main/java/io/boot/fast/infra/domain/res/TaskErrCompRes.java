package io.boot.fast.infra.domain.res;


import io.boot.fast.services.domain.res.ComplianceTechnologyRes;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class TaskErrCompRes implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    private Long id;

    /**
     * 任务编号
     */
    @ApiModelProperty("任务编号")
    private Long taskErrorId;

    /**
     * 合作企业
     */
    @ApiModelProperty(value = "合作企业")
    private Integer companyId;

    /**
     * 异常问题
     */
    @ApiModelProperty(value = "异常问题")
    private String abnormalProblem;

    /**
     * 整改措施
     */
    @ApiModelProperty(value = "整改措施")
    private String correctiveMeasure;

    /**
     * 审查类型
     * {@link io.boot.fast.common.constant.DictTypeConstants#REVIEW_TYPE}
     */
    @ApiModelProperty(value = "审查类型 字典review_type")
    private Integer reviewType;

    /**
     * 风险等级
     * {@link io.boot.fast.common.constant.DictTypeConstants#RISK_LEVEL}
     */
    @ApiModelProperty(value = "风险等级 字典risk_leve")
    private String riskLevel;

    /**
     * 审查时间
     */
    @ApiModelProperty(value = "审查时间")
    private LocalDateTime reviewTime;

    /**
     * 审查状态
     */
    @ApiModelProperty(value = "审查状态 0：政府端分配  1：企业端整改  2：合规端整改")
    private Integer reviewStatus;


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

    /**
     * 审查结果
     *
     */
    @ApiModelProperty(value = "审查结果 字典review_result")
    private String reviewResult;

    /**
     * 流程ID
     */
    @ApiModelProperty(value = "流程ID")
    private Long taskProcessId;

    /**
     * 流程状态
     */
    @ApiModelProperty(value = "流程状态")
    private Integer taskProcessStatus;

    /**
     * 退回时间
     */
    @ApiModelProperty("退回时间")
    private LocalDateTime returnTime;
    /**
     * 退回原因
     */
    @ApiModelProperty("退回原因")
    private String returnReason;

    /**
     * 退回原因
     */
    @ApiModelProperty("流程详情")
    private ComplianceTechnologyRes complianceTechnologyRes;



}
