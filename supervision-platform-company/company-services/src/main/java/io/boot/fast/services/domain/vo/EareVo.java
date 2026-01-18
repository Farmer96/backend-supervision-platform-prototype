package io.boot.fast.services.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class EareVo {
 /**
     * 采集车数量
     */
    @ApiModelProperty("区域")
    private String eareCode;
    @ApiModelProperty("区域名称")
    private String eareName;
    @ApiModelProperty("采集车数量")
    private Integer carCount;
    @ApiModelProperty("围栏数量")
    private Integer fenceCount;
    @ApiModelProperty("已使用数量")
    private Integer usefenceCount;
}
