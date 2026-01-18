package io.boot.fast.api.government.model;

import java.io.Serializable;
import java.time.LocalDateTime;

import javax.validation.constraints.NotBlank;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 处理任务日志表
 */
@Data
public class TaskRunCompleteReportBody implements Serializable{
    private static final long serialVersionUID = 1L;
    // @ApiModelProperty(value = "企业处理日志ID")
    // @NotBlank(message = "企业处理日志ID不能为空")
    // private Long id;

    @ApiModelProperty(value = "任务子类编码ID、Code")
    @NotBlank(message = "任务编码不能为空")
    private String taskCode;

    /**
     * 车辆VIM
     */
    @ApiModelProperty("车辆VIM")
    private String carVim;

     @ApiModelProperty(value = "文件名称")
    private String completeFileName;


    @ApiModelProperty(value = "文件类型")
    private String completeFileType;

    /**
     * 传输开始时间
     */
    @ApiModelProperty(value = "处理开始时间")
    private LocalDateTime completeStartTime;

    /**
     * 传输开始时间
     */
    @ApiModelProperty(value = "处理结束时间")
    private LocalDateTime completeEndTime;

    /**
     * 处理类型:如数据清洗、分析、挖掘等，明确处理操作的性质
     */
    @ApiModelProperty(value = "处理内容")
    private String completeContent;

    @ApiModelProperty(value = "数据流向")
    private String completeDestination;

    /**
     * 操作员
     */
    @ApiModelProperty(value = "操作员")
    private String completeUserName;

    /**
     * 处理数据类型（图像，视频，轨迹,混合）
     */
    @ApiModelProperty(value = "处理数据类型")
    private String completeDataType;

    /**
     * 数据大小
     */
    @ApiModelProperty(value = "数据大小")
    private double completeDataSize;

    /**
     * 处理时长
     */
    @ApiModelProperty(value = "处理时长")
    private String completeTileLong;

    /**
     * 处理环境
     */
    @ApiModelProperty(value = "处理环境")
    private String completeEnv;


    @ApiModelProperty(value = "日志数据校验结果")
    private String taskDataValidation;

    @ApiModelProperty(value = "异常关联codeList")
    private String exceptionCodes;

    /**
     * 企业ID
     */
    private Long companyId;
}
