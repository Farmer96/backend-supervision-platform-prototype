package io.boot.fast.dao.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 车辆统计接口
 */
@ApiModel("车辆统计接口")
@Data
public class CarStatisticsVo {
    /**
     * 车辆总数
     */
    @ApiModelProperty("车辆总数")
    private Integer carCount;

    /**
     * 合规车辆
     */
    @ApiModelProperty("合规车辆")
    private Integer conformRuleFenceCount;

    /**
     * 不合规车辆
     */
    @ApiModelProperty("不合规车辆")
    private Integer notConformRuleFenceCount;
}
