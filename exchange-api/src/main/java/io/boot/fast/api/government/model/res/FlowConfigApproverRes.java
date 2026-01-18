package io.boot.fast.api.government.model.res;

import lombok.Data;

@Data
public class FlowConfigApproverRes {
    private Long id;
    private Long approverId;
    private String approverName;
    private String approverRole;
    private Integer approverOrder;
    private Integer sortValue;
}