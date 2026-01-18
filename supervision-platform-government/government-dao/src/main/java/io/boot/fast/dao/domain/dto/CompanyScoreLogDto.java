package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author wzg
 * 企业信誉分日志表
 */
@Data
public class CompanyScoreLogDto implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 合作企业id
     */
    @ApiModelProperty("合作企业ID")
    private Long companyId;

    /**
     * 合作企业名称
     */
    @ApiModelProperty("合作企业名称")
    private String companyName;

    /**
     * 合作企业编码
     */
    @ApiModelProperty("合作企业编码")
    private String companyCode;

    /**
     * 企业类型 字典 {@link io.boot.fast.common.constant.DictTypeConstants#COMPANY_TYPE}
     */
    @ApiModelProperty("企业类型")
    private String companyType;

    /**
     * 异常Code
     */
    @ApiModelProperty("异常Code")
    private String taskErrorCode;

    /**
     * 异常信息
     */
    @ApiModelProperty(value = "异常信息")
    private String taskErrorText;

    @ApiModelProperty(value = "业务类型 1 审查预警 2 企业技术 3 标准制定 4结果上报 ")
    private String businessType;

    @ApiModelProperty(value = "业务类型 code")
    private String businessCode;

    /**
     * 状态
     */
    @ApiModelProperty("状态 0正常 1无效")
    private Integer status;

    /**
     * 备注
     */
    @ApiModelProperty("备注")
    private String remarks;

    /**
     *  实际扣分分数
     */
    @ApiModelProperty("实际扣分分数")
    private Double finalScore;

    /**
     *  扣分分数
     */
    @ApiModelProperty("扣分分数")
    private Double score;

    /**
     *  分值类型 add 加分 deduct 减分
     */
    @ApiModelProperty("分值类型 add 加分 deduct 减分")
    private String scoreType;

    /**
     *  企业规模系数
     */
    @ApiModelProperty("企业规模系数")
    private Double scaleCoefficient;

    private LocalDateTime updateTime;

    private LocalDateTime createTime;

}
