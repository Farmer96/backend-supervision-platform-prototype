package io.boot.fast.dao.domain.dto;

import java.time.LocalDateTime;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModelProperty;


/**
 * 采集任务日志信息表
 */
@Data
public class TaskRunCompleteDto {
    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    private Long id;

    /**
     * 任务Code
     */
    @ApiModelProperty(value = "任务编码")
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


    @ApiModelProperty(value = "数据流向")
    private String completeDestination;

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
    private Integer completeDataSize;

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

    /**
     * 企业ID
     */
    @ApiModelProperty("企业ID")
    private Long companyId;
}
