package io.boot.fast.common.domain.geo;

import io.swagger.annotations.ApiModel;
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
@ApiModel("地图矩形")
public class Rectangle {

    @ApiModelProperty("矩形左下(西南角)经纬度")
    private CaPoint bottomLeft;

    @ApiModelProperty("矩形右上(东北角)经纬度值")
    private CaPoint topRight;

}
