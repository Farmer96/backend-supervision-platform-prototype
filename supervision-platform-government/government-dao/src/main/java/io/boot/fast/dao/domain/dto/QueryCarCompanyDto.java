package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class QueryCarCompanyDto {
    /**
     * 企业ID
     */
    @ApiModelProperty(value = "企业ID")
    private Long companyId;
    /**
     * 企业类型
     */
    @ApiModelProperty("企业类型")
    private String companyType;
    /**
     * 企业名称
     */
    @ApiModelProperty("企业名称")
    private String companyName;
    /**
     * 车辆状态,0:异常,1:正常
     */
    @ApiModelProperty("车辆状态,0:异常,1:正常")
    private Integer errorStatus;
    /**
     * 企业采集开关 0 关闭 1 开启
     */
    @ApiModelProperty("企业采集开关 0 关闭 1 开启")
    private Integer companySwitch;
}
