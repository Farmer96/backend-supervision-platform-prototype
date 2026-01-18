package io.boot.fast.dao.domain.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
public class FlowConfigNodeDTO {
    private Long id;

    @NotBlank(message = "节点名称不能为空")
    private String nodeName;

    private String nodeCode;
    private String appTypeCode;
    private String appTypeName;
    private Integer sort;
    private Integer isReturnNode;

    // 审批人列表（一个节点对应多个审批人）
    private List<FlowConfigApproverDTO> approverList;
}