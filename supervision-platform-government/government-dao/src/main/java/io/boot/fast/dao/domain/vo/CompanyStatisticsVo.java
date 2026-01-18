package io.boot.fast.dao.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 企业统计
 */
@ApiModel("企业统计")
@Data
public class CompanyStatisticsVo {

    /**
     * 月
     */
    @ApiModelProperty("月")
    private Integer month;

    /**
     * 车辆总数量
     */
    @ApiModelProperty("车辆总数量")
    private Integer carTotalCount;

    /**
     * 车辆新增数量
     */
    @ApiModelProperty("车辆新增数量")
    private Integer carNewCount;

    /**
     * 新增企业数量
     */
    @ApiModelProperty("新增企业数量")
    private Integer companyCount;

    /**
     * 新增服务商数量
     */
    @ApiModelProperty("新增服务商数量")
    private Integer serviceCount;

    /**
     * 服务商总数量
     */
    @ApiModelProperty("服务商总数量")
    private Integer serviceTotalCount;

    /**
     * 企业总数量
     */
    @ApiModelProperty("企业总数量")
    private Integer companyTotalCount;
}
