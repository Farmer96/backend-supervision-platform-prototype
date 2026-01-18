package io.boot.fast.api.government.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 异常申述
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskErrorBaseAppealBody implements Serializable {

    private static final long serialVersionUID = 1L;


    @ApiModelProperty(value = "企业异常日志ID")
    @NotBlank(message = "企业异常日志ID不能为空")
    private String dataId;

    @ApiModelProperty(value = "申诉描述")
    private String appealDesc;

    @ApiModelProperty(value = "申诉附件")
    private String attach;

    /*
     * 异常环节 1-8
     */
    @ApiModelProperty(value = "异常环节")
    private String taskSonCode;

    @ApiModelProperty(value = "状态")
    private String status;

    @ApiModelProperty(value = "处理状态")
    private String processStatus;

    public TaskErrorBaseAppealBody(String string, String appealDesc, String attach, String taskSonCode) {
        this.dataId = string;
        this.appealDesc = appealDesc;
        this.attach = attach;
        this.taskSonCode = taskSonCode;
    }
}