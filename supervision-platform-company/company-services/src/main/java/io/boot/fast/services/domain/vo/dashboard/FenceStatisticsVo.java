package io.boot.fast.services.domain.vo.dashboard;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * @author qq
 */
@Data
@NoArgsConstructor
public class FenceStatisticsVo {
    @ApiModelProperty("电子围栏个数")
    private Integer total;
    @ApiModelProperty("任务使用数量")
    private Integer used;
    @ApiModelProperty("围栏启用数量")
    private Integer enableCount;
    @ApiModelProperty("匹配使用率")
    private Double percent;
    @ApiModelProperty("围栏面积")
    private Double area;
    @ApiModelProperty("围栏里程")
    private Double mileage;

    public FenceStatisticsVo(Integer total, Integer used, Double area,Double mileage) {
        this.total = total;
        this.used = used;
        this.area = area;
        this.mileage = mileage;
        if (total == 0) {
            this.percent = 0.0;
        } else {
            this.percent = BigDecimal.valueOf(used)
                    .divide(BigDecimal.valueOf(total),4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .doubleValue();
        }
    }
}
