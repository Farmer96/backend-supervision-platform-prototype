package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 采集任务日志信息表
 */
@Data
public class TaskRunInfoDto {

    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    private Long id;

    /**
     * 任务ID
     */
    @ApiModelProperty(value = "任务ID")
    private Long taskId;

    @ApiModelProperty(value = "任务名称")
    private String taskName;

    /**
     * 任务时间
     */
    @ApiModelProperty(value = "任务时间")
    private LocalDateTime taskStartTime;

    /**
     * 流程ID
     */
    @ApiModelProperty(value = "流程ID")
    private Long taskProcessId;

    /**
     * 区域
     */
    @ApiModelProperty(value = "区域")
    private String taskCity;

    /**
     * 围栏ID
     */
    @ApiModelProperty(value = "围栏ID")
    private Long taskWlId;

    /**
     * 日志状态
     */
    @ApiModelProperty(value = "日志状态")
    private Integer taskStatus;
}
