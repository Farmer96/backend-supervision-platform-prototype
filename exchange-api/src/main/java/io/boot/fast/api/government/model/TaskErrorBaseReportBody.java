package io.boot.fast.api.government.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 异常数上报
 */
@Data
public class TaskErrorBaseReportBody implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "企业异常日志ID")
    @NotBlank(message = "企业异常日志ID不能为空")
    private String dataId;

    @ApiModelProperty(value = "企业采集日志ID")
    @NotNull(message = "企业采集日志ID不能为空")
    private String taskRunCarInfoId;

    @ApiModelProperty(value = "企业编码")
    private String companyCode;

    /**
     * 异常码 {@link io.boot.fast.common.constant.DictTypeConstants#TASK_DATA_VALIDATION}
     */
    @ApiModelProperty(value = "异常码，字典task_data_validation")
    private String taskErrorCode;

    /**
     * 异常信息
     */
    @ApiModelProperty(value = "异常信息")
    private String taskErrorText;

    /**
     * 异常时间
     */
    @ApiModelProperty(value = "异常时间")
    private LocalDateTime taskErrorTime;

    @ApiModelProperty(value = "任务车辆vim")
    private String carVim;

    /*
     * 异常环节 1-8
     */
    @ApiModelProperty(value = "异常环节")
    private String taskSonCode;

    /*
     * 任务Code
     */
    @ApiModelProperty(value = "任务Code")
    private String taskCode;

    @ApiModelProperty(value = "异常编码 ")
    private String exceptionCode;


}