package io.boot.fast.dao.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;


/**
 * 车辆任务详情数据
 */
@ApiModel("车辆任务详情数据")
@Data
public class CarManageTasksVo {
    /**
     * 任务名称
     */
    @ApiModelProperty(value = "任务名称")
    private String taskName;

    /**
     * 任务编码
     */
    @ApiModelProperty(value = "任务编码")
    private String taskCode;

    /**
     * 车辆VIM码
     */
    @ApiModelProperty(value = "车辆VIM码")
    private String carVim;

    /**
     * 任务ID
     */
    @ApiModelProperty(value = "任务ID")
    private long taskID;

    /**
     * 各个环节异常日志记录
     */
    @ApiModelProperty(value = "各个环节异常日志记录")
    private Map<String,Integer> logsMap;
}
