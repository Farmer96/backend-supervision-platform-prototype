package io.boot.fast.api.government.model.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TaskInfoLogReq {

    /**
     * 任务编码
     */
    @ApiModelProperty(value = "任务编码")
    private String taskCode;

    /**
     * 中断/重启
     */
    @ApiModelProperty(value = "中断/重启")
    private Integer status;

    /**
     * 中断原因
     */
    @ApiModelProperty(value = "中断原因")
    private String interruptionReason;

    @ApiModelProperty(value = "操作端")
    private String operator;

    @ApiModelProperty(value = "操作者")
    private String creator;

    @ApiModelProperty(value = "操作时间")
    private LocalDateTime createTime;
}
