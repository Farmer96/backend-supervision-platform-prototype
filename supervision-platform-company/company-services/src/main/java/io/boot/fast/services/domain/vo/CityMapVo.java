package io.boot.fast.services.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CityMapVo {
    /**
     * 采集车数量
     */
    @ApiModelProperty("区域")
    private String areaCode;
    @ApiModelProperty("区域名称")
    private String areaName;
    @ApiModelProperty("采集车数量")
    private Integer carCount = 0;
    @ApiModelProperty("围栏数量")
    private Long  fenceCount = 0L;
}
