package io.boot.fast.api.government.model.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TaskErrReviewReq {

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

    @ApiModelProperty("企业名称")
    private String companyName;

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
     * 审查结果
     *
     */
    @ApiModelProperty(value = "审查结果 字典review_result")
    private String reviewResult;

}
