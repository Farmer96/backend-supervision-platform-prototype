package io.boot.fast.api.company.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 企业资质审核通知
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompanyAptitudeApprovalNotifyBody implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "企业资质ID")
    @NotBlank(message = "企业资质ID不能为空")
    private String dataId;

    /**
     * 审核状态 字典 {@link io.boot.fast.common.constant.DictTypeConstants#APTITUDE_APPROVAL_STATUS}
     */
    @ApiModelProperty("审核状态，字典aptitude_approval_status")
    @NotBlank(message = "审核状态不能为空")
    private String aptitudeApprovalStatus;

    @ApiModelProperty("审核备注")
    private String aptitudeApprovalRemark;

    /**
     * 流程ID
     */
    @ApiModelProperty(value = "流程ID")
    private Long processId;

    /**
     * 流程状态
     */
    @ApiModelProperty(value = "流程状态")
    private Integer processStatus;

}