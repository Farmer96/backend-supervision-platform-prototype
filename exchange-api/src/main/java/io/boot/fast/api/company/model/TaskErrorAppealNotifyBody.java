package io.boot.fast.api.company.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 异常申述结果通知
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskErrorAppealNotifyBody implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "企业异常日志ID")
    @NotBlank(message = "企业异常日志ID不能为空")
    private String dataId;

    /**
     * {@link io.boot.fast.common.constant.DictTypeConstants#EVENT_APPEAL_STATUS}
     */
    @ApiModelProperty(value = "申诉状态 字典event_appeal_status")
    @NotBlank(message = "申诉状态不能为空")
    private String appealStatus;

    @ApiModelProperty(value = "申诉回执")
    private String appealRemark;

}