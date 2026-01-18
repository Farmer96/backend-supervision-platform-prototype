package io.boot.fast.api.company.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author qq
 */
@Data
public class CarListResult {
    /**
     * 车辆唯一 ID
     */
    @ApiModelProperty("车辆唯一 ID")
    private Long id;

    @ApiModelProperty("企业id")
    private Long companyId;
    /**
     * 车辆 VIN 码
     */
    @ApiModelProperty("车辆 VIN 码")
    private String vin;
    /**
     * 车型名称
     */
    @ApiModelProperty("车型名称")
    private String model;
    /**
     * 采集状态
     */
    @ApiModelProperty("采集状态")
    private Integer workStatus;
    /**
     * 合规状态
     */
    @ApiModelProperty("合规状态")
    private Integer complianceStatus;

}
