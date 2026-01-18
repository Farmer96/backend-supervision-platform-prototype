package io.boot.fast.api.government.model.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 发起工作流
 */
@Data
public class SubmitFlowReq {
    /**
     * 工作流的编码
     */
    @ApiModelProperty(value = "工作流的编码", required = false)
    private String workflowCode;

    /**
     * 业务类型
     */
    @ApiModelProperty(value = "业务类型")
    @NotBlank(message = "业务类型不能为空")
    private String businessType;

    /**
     * 业务ID
     */
    @ApiModelProperty(value = "业务ID")
    @NotNull(message = "业务ID不能为空")
    private String businessId;
    /**
     * 提交人用户ID
     */
    @ApiModelProperty(value = "提交人用户ID")
    private Long submitUserId;

    @ApiModelProperty(value = "提交人用户名字")
    private String submitUserName;
    /**
     * 企业ID
     */
    @ApiModelProperty(value = "企业ID")
    private Long companyId;
    /**
     * 流程ID,重新发起时调用
     */
    @ApiModelProperty("流程ID,重新发起时调用")
    private Long processId;
}
