package io.boot.fast.dao.domain.dto.workflow;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 发起工作流
 */
@Data
public class SubmitFlowDto {
    public static final String COMMON_WORKFLOW = "common_workflow";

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
    /**
     * 企业ID
     */
    @ApiModelProperty(value = "企业ID")
    @NotNull(message = "企业ID不能为空")
    private Long companyId;

    /**
     * 业务ID
     */
    @ApiModelProperty(value = "提交人用户姓名")
    private String submitUserName;
}
