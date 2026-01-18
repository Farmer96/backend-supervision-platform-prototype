package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author wzg
 * table 企业规模系数关联表
 */
@Data
public class CompanyScaleCoefficientDto {

    /**
     * 合作企业id
     */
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
     * 上月车辆活跃数
     */
    @ApiModelProperty(value = "上月车辆活跃数")
    private Integer lastMonthCarNum;

    /**
     * 规模系数
     */
    @ApiModelProperty(value = "规模系数")
    private Double scaleCoefficient;

    /**
     * 年月
     */
    @ApiModelProperty(value = "年月")
    private String yearMonth;

}
