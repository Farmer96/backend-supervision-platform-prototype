package io.boot.fast.common.domain.geo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 圆形
 *
 * @author qq
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("地图圆形")
public class Circle {

    @ApiModelProperty("圆心")
    private CaPoint center;

    @ApiModelProperty("半径（米）")
    private Double radius;

}
