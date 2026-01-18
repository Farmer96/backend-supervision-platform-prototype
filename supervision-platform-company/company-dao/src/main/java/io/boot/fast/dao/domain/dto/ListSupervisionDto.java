package io.boot.fast.dao.domain.dto;

import lombok.Data;

import java.time.LocalDateTime;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author qq
 */
@Data
public class ListSupervisionDto {
    /**
     * 任务子类id
     */
    private Long id;
    /*
     * 任务ID
     */
    private Long taskId;
    /**
     * 环节类型
     */
    private String businessType;
    /**
     * 地区编码
     */
    private String areaCode;
       /**
     * 地区名称
     */
    private String areaName;
    /**
     * 任务名称
     */
    private String taskName;
    /**
     * 任务编码
     */
    private String taskCode;
    /**
     * 车辆vin码
     */
    private String carVim;
    /**
     * 任务开始时间
     */
    private LocalDateTime taskStartTime;

    /*
     * 结束时间
     */
    private LocalDateTime taskEndTime;

    /*
     * 处理时长
     */
    private String useTimesec;

    /**
     * 任务周期
     */
    private Integer taskCycle;
    /**
     * 违规次数
     */
    private Integer errorCount;
    /**
     * 错误码
     */
    private String errorCode;

    /**
     * 错误
     */
    private String errorText;

    /**
     * 任务情况
     */
    private String taskStatus;

    /**
     * 事件类型
     */
    private String eventType;

    /**
     * 任务状态
     */
    private Integer status;

    /**
     * 异常编码
     */
    private String taskErrorCode;
}
