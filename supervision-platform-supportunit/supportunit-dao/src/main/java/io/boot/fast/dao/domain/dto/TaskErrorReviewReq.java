package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TaskErrorReviewReq {
    @ApiModelProperty(value = "问题类型")
    private Integer exceptionType;

    @ApiModelProperty(value = "数据类型文本")
    private String dataType;

    @ApiModelProperty(value = "任务环节")
    private String businessType;

    @ApiModelProperty(value = "任务类型")
    private Integer taskType;

    @ApiModelProperty(value = "车辆VIN码")
    private String vin;

    @ApiModelProperty(value = "异常码，字典")
    private String errorCode;
    @ApiModelProperty(value = "异常信息")
    private String errorText;
}
