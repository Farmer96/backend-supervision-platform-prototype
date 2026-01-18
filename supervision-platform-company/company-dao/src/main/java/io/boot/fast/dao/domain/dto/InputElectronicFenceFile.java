package io.boot.fast.dao.domain.dto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class InputElectronicFenceFile {
    
    /**
     * 电子围栏文件
     */
    @ApiModelProperty("电子围栏类型")
    private Integer fenceType;

    @ApiModelProperty("电子围栏")
    private String geom;

    @ApiModelProperty("围栏内容")
    private Boolean hasVideo;

    @ApiModelProperty("id")
    private String id;

    @ApiModelProperty("属地")
    private String platform;

    @ApiModelProperty("超时")
    private Integer timeOut;

    @ApiModelProperty("区域名称")
    private String areaName;

    @ApiModelProperty("区域编码")
    private String areaCode;
}
