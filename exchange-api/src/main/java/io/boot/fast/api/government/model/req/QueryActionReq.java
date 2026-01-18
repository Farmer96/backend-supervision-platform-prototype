package io.boot.fast.api.government.model.req;

import lombok.Data;

@Data
public class QueryActionReq {
    private Long processId;
    private String appTypeCode;
    private Long approvalUserId;
    private String approvalUserName;
    private String approveRole;
}
