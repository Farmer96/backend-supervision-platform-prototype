package io.boot.fast.dao.domain.vo;

import io.boot.fast.dao.domain.entity.FlowConfigApprover;
import io.boot.fast.dao.domain.entity.FlowConfigNode;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class FlowConfigNodeVO extends FlowConfigNode {

    private String isReturnNodeDesc;
    // 审批人列表
    private List<FlowConfigApprover> approverList;
}