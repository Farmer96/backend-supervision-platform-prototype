package io.boot.fast.api.government.model.res;


import lombok.Data;
import java.util.List;

@Data
public class FlowConfigNodeRes {
    private Long id;
    private String nodeName;
    private String nodeCode;
    private String appTypeCode;
    private String appTypeName;
    private Integer sort;
    private Integer isReturnNode;
    private String isReturnNodeDesc;

    // 审批人列表
    private List<FlowConfigApproverRes> approverList;
}
