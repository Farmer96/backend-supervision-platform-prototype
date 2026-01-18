package io.boot.fast.dao.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TaskFencePz {

    @ApiModelProperty(value = "任务编码")
    private String taskCode;

    @ApiModelProperty(value = "围栏编码")
    private String fenceCode;

    @ApiModelProperty(value = "围栏类型")
    private String fenceType;

    @ApiModelProperty(value = "围栏数据")
    private String geom;

    @ApiModelProperty(value = "是否视频")
    private String hasVideo;

    @ApiModelProperty(value = "硬件平台")
    private String platform;

    @ApiModelProperty(value = "超时时间")
    private String timeOut;
}
