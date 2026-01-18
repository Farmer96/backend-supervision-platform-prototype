package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class InputElectronicFenceFile {
/**
     * 围栏类型
     */
    @ApiModelProperty("围栏类型")
    private Integer fenceType;

    @ApiModelProperty("围栏内容")
    private String geom;

    @ApiModelProperty("是否采集视频")
    private Boolean hasVideo;

    @ApiModelProperty("id")
    private String id;

    @ApiModelProperty("设备")
    private String platform;

    @ApiModelProperty("超时")
    private Integer timeOut;

    @ApiModelProperty("文件leix")
    private String fileType;

    @ApiModelProperty("区域名称")
    private String areaCode;

    @ApiModelProperty("区域编码")
    private String areaName;
}
