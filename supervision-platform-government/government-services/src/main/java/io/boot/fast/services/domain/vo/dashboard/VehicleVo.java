package io.boot.fast.services.domain.vo.dashboard;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author qq
 */
@Data
public class VehicleVo {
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
     * 所属企业
     */
    @ApiModelProperty("所属企业")
    private String company;
    @ApiModelProperty("所属企业id")
    private Long companyId;
    /**
     * 采集状态
     */
    @ApiModelProperty("采集状态")
    private String workStatus;
    @ApiModelProperty("采集状态code(0 空闲 1 工作中)")
    private String workStatusCode;
    /**
     * 合规状态
     */
    @ApiModelProperty("合规状态")
    private String complianceStatus;
    @ApiModelProperty("合规状态code(0 异常 1 合规)")
    private String complianceStatusCode;

}
