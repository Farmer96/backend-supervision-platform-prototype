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
public class CityStatisticsVo {
    @ApiModelProperty("车辆数")
    private Integer cars;
    @ApiModelProperty("里程（km）")
    private Double mileage;
    @ApiModelProperty("区域")
    private String county;
    @ApiModelProperty("区域编码")
    private String areaCode;
}
