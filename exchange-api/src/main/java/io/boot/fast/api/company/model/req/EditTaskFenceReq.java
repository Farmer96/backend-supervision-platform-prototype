package io.boot.fast.api.company.model.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 修改任务围栏表
 */
@Data
public class EditTaskFenceReq {
    /**
     * 操作状态,0:更新状态,1:删除数据
     */
    @ApiModelProperty(value = "操作状态,0:更新状态,1:删除数据")
    @NotNull(message = "操作状态不能为空")
    private Integer actionFlag;
    /**
     * 任务编码
     */
    @ApiModelProperty(value = "任务编码")
    @NotBlank(message = "任务编码不能为空")
    private String taskCode;
    /**
     * 围栏编码
     */
    @ApiModelProperty(value = "围栏编码")
    @NotBlank(message = "围栏编码不能为空")
    private String fenceCode;
    /**
     * 校验状态,0:异常,1:正常
     */
    @ApiModelProperty(value = "校验状态,0:异常,1:正常")
    private Integer verifyStatus;
}
