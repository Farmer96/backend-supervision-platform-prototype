package io.boot.fast.services.domain.vo.dashboard;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * @author qq
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResourceVo {
    @ApiModelProperty("车企数量")
    private Integer carCompany;
    @ApiModelProperty("车企增长率")
    private Double carCompanyPercent;
    @ApiModelProperty("服务商数量")
    private Integer serviceCompany;
    @ApiModelProperty("服务商增长率")
    private Double serviceCompanyPercent;
    @ApiModelProperty("车辆数量")
    private Integer vehicles;
    @ApiModelProperty("车辆增长率")
    private Double vehiclePercent;

    public ResourceVo buildCarCompany(int total, int last) {
        this.carCompany = total - last;
        if (total == 0 && last == 0) {
            this.carCompanyPercent = 0d;
        } else if (last == 0) {
            this.carCompanyPercent = 100d;
        } else {
            this.carCompanyPercent = BigDecimal.valueOf(this.carCompany)
                    .divide(BigDecimal.valueOf(last), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .doubleValue();
        }
        return this;
    }

    public ResourceVo buildServiceCompany(int total, int last) {
        this.serviceCompany = total - last;
        if (total == 0 && last == 0) {
            this.serviceCompanyPercent = 0d;
        }else if (last == 0) {
            this.serviceCompanyPercent = 100d;
        } else {
            this.serviceCompanyPercent = BigDecimal.valueOf(this.carCompany)
                    .divide(BigDecimal.valueOf(last), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .doubleValue();
        }
        return this;
    }

    public ResourceVo buildVehicles(int total, int last) {
        this.vehicles = total - last;
        if (total == 0 && last == 0) {
            this.vehiclePercent = 0d;
        }else if (last == 0) {
            this.vehiclePercent = 100d;
        } else {
            this.vehiclePercent = BigDecimal.valueOf(this.carCompany)
                    .divide(BigDecimal.valueOf(last), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .doubleValue();
        }
        return this;
    }
}
