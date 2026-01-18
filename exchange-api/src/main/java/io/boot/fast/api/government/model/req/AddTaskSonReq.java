package io.boot.fast.api.government.model.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 添加任务子类数据
 */
@Data
public class AddTaskSonReq {

    /**
     * 任务名称
     */
    @ApiModelProperty(value = "任务名称")
    @NotBlank(message = "子任务名称不能为空")
    private String taskSonName;

    /**
     * 任务编码
     */
    @ApiModelProperty(value = "任务编码")
    @NotBlank(message = "子任务编码不能为空")
    private String taskSonCode;

    /**
     *
     */
    @ApiModelProperty(value = "")
    private String taskNone;

    /**
     * 关联任务id
     */
    @ApiModelProperty(value = "关联任务id")
    private Long taskId;

    /**
     * 关联任务id
     */
    @ApiModelProperty(value = "关联任务Code")
    private String taskCode;

    /**
     * 企业ID
     */
    @ApiModelProperty("企业ID")
    private Long companyId;
    /**
     * 任务状态,0:异常,1:正常
     */
    @ApiModelProperty(value = "任务状态,0:异常,1:正常")
    private Integer taskStatus;
}
