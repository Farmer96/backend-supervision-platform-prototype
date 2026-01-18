package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author qq
 */
@Data
public class CarBusinessDto {

    @ApiModelProperty("采集公里数(m)")
    private BigDecimal mileage;
    @ApiModelProperty("数据大小(m)")
    private BigDecimal dataSize;
    @ApiModelProperty("采集车辆")
    private Integer cars;
    @ApiModelProperty("不合规车辆")
    private Integer noncompliance;
    @ApiModelProperty("日活")
    private Integer dayCarNum;
    @ApiModelProperty("月活")
    private Integer moonCarNum;
    @ApiModelProperty("日采集里程")
    private Integer dayMileage;
    @ApiModelProperty("月采集里程")
    private Integer moonMileage;
    @ApiModelProperty("年度车辆数据")
    private Integer yearCarNum;
}
