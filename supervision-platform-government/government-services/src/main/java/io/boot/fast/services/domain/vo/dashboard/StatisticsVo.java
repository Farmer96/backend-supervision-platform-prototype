package io.boot.fast.services.domain.vo.dashboard;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author qq
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatisticsVo {

    /**
     * 车辆数量
     */
    @ApiModelProperty("车辆数量")
    private Integer vehicleCount;
    /**
     * 围栏数量
     */
    @ApiModelProperty("围栏数量")
    private Integer fenceCount;
    /**
     * 采集里程（单位：米）
     */
    @ApiModelProperty("采集里程（单位：米）")
    private Double mileageCount;
}
