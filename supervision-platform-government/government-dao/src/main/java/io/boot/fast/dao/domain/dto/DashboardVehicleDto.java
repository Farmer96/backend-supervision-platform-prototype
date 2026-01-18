package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author qq
 */
@Data
public class DashboardVehicleDto {
    /**
     * 车辆 VIN 码
     */
    @ApiModelProperty("车辆 VIN 码")
    private String carVim;
    /**
     * 所属企业
     */
    @ApiModelProperty("所属企业id")
    private Long companyId;

    @ApiModelProperty("最大采集时间")
    private LocalDateTime maxCreateTime;

    @ApiModelProperty("异常数")
    private Integer errorCount;


}
