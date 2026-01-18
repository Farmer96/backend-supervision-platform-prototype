package io.boot.fast.api.government.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Transient;
import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 采集车辆日志表
 */
@Data
public class TaskRunCarInfoReportBody implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "企业采集日志ID")
    @NotBlank(message = "企业采集日志ID不能为空")
    private String dataId;

    @ApiModelProperty(value = "任务编码")
    // @NotBlank(message = "任务编码不能为空")
    private String taskCode;

    /**
     * 数据类型
     */
    @ApiModelProperty(value = "数据类型 字典task_file_type")
    private String taskDataType;

    /**
     * 文件地址
     */
    @ApiModelProperty(value = "文件地址")
    private String taskDataFile;

    /**
     * 文件地址
     */
    @ApiModelProperty(value = "文件地址1")
    private String taskDataFile1;

    /**
     * 文件状态
     */
    @ApiModelProperty(value = "文件状态")
    private Integer taskDataFileStatus;

    /**
     * 数据大小(M)
     */
    @ApiModelProperty(value = "数据大小(M)")
    private Double taskDataSize;

    /**
     * 文件类型
     */
    @ApiModelProperty(value = "文件类型")
    private String taskDataFileType;

    @ApiModelProperty(value = "文件名称")
    private String taskFileName;
    
    /**
     * 车辆VIM
     */
    @ApiModelProperty("车辆VIM")
    private String carVim;

    /**
     * 车辆类型
     */
    @ApiModelProperty("车辆类型")
    private String carType;

    /**
     * 采集时长
     */
    @ApiModelProperty(value = "采集时长(秒)")
    private Integer taskDataDuration;

    @ApiModelProperty(value="起点坐标")
    private String taskCoordinate;
    /**
     * 采集行驶里程
     */
    @ApiModelProperty(value = "采集行驶里程（米）")
    private Integer taskDataMileage;

    @ApiModelProperty(value = "围栏code")
    private String electronicFenceCode;

    @ApiModelProperty(value = "日志数据校验结果")
    private String taskDataValidation;

    @ApiModelProperty(value = "安全类别，字典task_log_error_type")
    private String errorTypeCode;

    @ApiModelProperty(value = "安全类别文本")
    private String errorTypeText;

    @ApiModelProperty(value="采集目的")
    private String taskContent;

    @ApiModelProperty(value="采集员")
    private String taskUserName;

    @ApiModelProperty(value = "异常关联codeList")
    private String exceptionCodes;
}