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

    @ApiModelProperty("任务编码")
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
    @JSONField(format = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDateTime createTimeStart;

    /**
     * 创建时间结束条件,格式:yyyy-MM-dd HH:mm:ss
     */
    @ApiModelProperty("创建时间结束条件,格式:yyyy-MM-dd HH:mm:ss")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTimeEnd;

    /**
     * 是否是未发起任务,0不是,1是
     */
    @ApiModelProperty(value = "是否是未发起任务,0不是,1是")
    private Integer draftStatusFlag;
    /**
     * 任务周期（天）
     */
    @ApiModelProperty("任务周期(天)")
    private Integer taskCycle;

    /**
     * 区域编码
     */
    @ApiModelProperty("区域编码")
    private String cityCode;

}
