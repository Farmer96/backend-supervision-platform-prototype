package io.boot.fast.dao.domain.dto;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.boot.fast.common.enums.TaskStatusEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class QueryTaskInfoDto {
    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    private Long id;

    /*
     * 任务Code
     */
    @ApiModelProperty("任务Code")
    private String taskCode;

    /**
     * 任务类型,字典task_type
     */
    @ApiModelProperty("任务类型,字典task_type")
    private Integer taskType;
    /**
     * 状态,字典task_status{@link TaskStatusEnum}
     */
    @ApiModelProperty(value = "状态,字典task_status")
    private Integer status;
    /**
     * 流程状态
     */
    @ApiModelProperty(value = "流程状态")
    private Integer taskProcessStatus;
    /**
     * 创建时间开始条件,格式:yyyy-MM-dd HH:mm:ss
     */
    @ApiModelProperty("创建时间开始条件,格式:yyyy-MM-dd HH:mm:ss")
    @JSONField(format="yyyy-MM-dd")
    @JsonFormat(pattern="yyyy-MM-dd",timezone="GMT+8")
    private LocalDateTime createTimeStart;

    /**
     * 创建时间结束条件,格式:yyyy-MM-dd HH:mm:ss
     */
    @ApiModelProperty("创建时间结束条件,格式:yyyy-MM-dd HH:mm:ss")
    @JSONField(format="yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private LocalDateTime createTimeEnd;

    /**
     * 审批时间开始条件,格式:yyyy-MM-dd HH:mm:ss
     */
    @ApiModelProperty("审批时间开始条件,格式:yyyy-MM-dd HH:mm:ss")
    @JSONField(format="yyyy-MM-dd")
    @JsonFormat(pattern="yyyy-MM-dd",timezone="GMT+8")
    private LocalDateTime approvalTimeStart;

    /**
     * 审批时间结束条件,格式:yyyy-MM-dd HH:mm:ss
     */
    @ApiModelProperty("审批时间结束条件,格式:yyyy-MM-dd HH:mm:ss")
    @JSONField(format="yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private LocalDateTime approvalTimeEnd;

    /**
     * 企业ID
     */
    @ApiModelProperty(value = "企业ID")
    private Long companyId;
    /**
     * 企业类型
     */
    @ApiModelProperty("企业类型")
    private String companyType;
    /**
     * 企业名称
     */
    @ApiModelProperty("企业名称")
    private String companyName;
    /**
     * 任务周期,字典:task_cycle
     */
    @ApiModelProperty("任务周期,字典:task_cycle")
    private Integer taskCycle;

    private Integer pageSize;

    private Integer pageNum;
}
