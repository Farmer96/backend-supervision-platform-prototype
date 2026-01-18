package io.boot.fast.dao.domain.dto;

import java.time.LocalDateTime;

import javax.validation.constraints.NotNull;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TaskRunCarInfoDto {

    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    private Long id;


    @ApiModelProperty(value = "任务编码")
    private String taskCode;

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
     * 数据类型
     */
    @ApiModelProperty(value = "数据类型 字典task_file_type")
    private String taskDataType;

    /**
     * 数据大小(M)
     */
    @ApiModelProperty(value = "数据大小(M)")
    private Double taskDataSize;

    /**
     * 文件地址
     */
    @ApiModelProperty(value = "文件地址")
    private String taskFileName;

    /**
     * 文件类型
     */
    @ApiModelProperty(value = "文件类型")
    private Integer taskFileType;

    /**
     * 文件地址
     */
    @ApiModelProperty(value = "文件地址")
    private String taskFileAddr;

    /**
     * 采集时长
     */
    @ApiModelProperty(value = "采集时长(秒)")
    private Integer taskDataDuration;

    @ApiModelProperty(value = "围栏code")
    private String electronicFenceCode;

    /**
     * 采集行驶里程
     */
    @ApiModelProperty(value = "采集行驶里程（米）")
    private Integer taskDataMileage;

    @ApiModelProperty(value="起点坐标")
    private String taskCoordinate;

    @ApiModelProperty(value="采集目的")
    private String taskContent;

    @ApiModelProperty(value="采集员")
    private String taskUserName;

    @ApiModelProperty(value = "日志数据校验结果")
    private String taskDataValidation;

    @ApiModelProperty(value = "围栏区域编码")
    private String areaCode;

    @ApiModelProperty(value = "围栏区域名字")
    private String areaName;


}
