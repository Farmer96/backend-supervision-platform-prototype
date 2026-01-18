package io.boot.fast.dao.domain.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class FlowConfigApproverDTO {
    private Long id;

    @NotNull(message = "审批人ID不能为空")
    private Long approverId;

    @NotNull(message = "审批人姓名不能为空")
    private String approverName;

    private String approverRole;

    @NotNull(message = "审批人顺序不能为空")
    private Integer approverOrder;

    private Integer sortValue;
}