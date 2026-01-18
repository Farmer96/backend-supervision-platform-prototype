package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TaskInfoDto {
    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    private Long id;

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
     *
     */
    @ApiModelProperty(value = "")
    private String taskGouname;

    /**
     *
     */
    @ApiModelProperty(value = "")
    private Integer taskGroupId;

    /**
     * 流程ID
     */
    @ApiModelProperty(value = "流程ID")
    private String taskProcessId;

    /**
     * 流程状态
     */
    @ApiModelProperty(value = "流程状态")
    private String taskProcessStatus;

    /**
     * 任务开始时间
     */
    @ApiModelProperty(value = "任务开始时间")
    private LocalDateTime taskStartTime;

    /**
     * 任务区域
     */
    @ApiModelProperty(value = "任务区域")
    private String taskValidity;

    /**
     * 任务范围
     */
    @ApiModelProperty(value = "任务范围")
    private String taskRange;

    /**
     * 状态,0:未启用，1：启用
     */
    @ApiModelProperty(value = "状态,0:未启用，1：启用")
    private Short status;
    /**
     * 企业ID
     */
    private Long companyId;
}
