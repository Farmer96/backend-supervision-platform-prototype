package io.boot.fast.services.service;

import io.boot.fast.api.government.model.req.QueryActionReq;
import io.boot.fast.api.government.model.res.FlowProcessVoRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.workflow.NodeApproveDto;
import io.boot.fast.dao.domain.dto.workflow.SubmitFlowDto;
import io.boot.fast.dao.domain.vo.workflow.CurrentNodeVo;
import io.boot.fast.dao.domain.vo.workflow.FlowProcessVo;
import io.boot.fast.services.domain.model.LoginUser;

public interface IFlowCustomProcessService {

    R<Long> submitCustomFlow(SubmitFlowDto submitFlowDto);

    R<Void> approveCustomFlow(NodeApproveDto nodeApproveDto, LoginUser currentUser);

    /**
     * 查询流程
     *
     * @param processId 流程ID
     * @return
     */
    FlowProcessVo queryProcess(Long processId);


    /**
     * 查询流程
     *
     * @param processId 流程ID
     * @return
     */
    FlowProcessVoRes queryProcessRes(Long processId);

    /**
     * 查询审批节点
     *
     * @param processId     流程ID
     * @param processNodeId 节点ID
     * @return
     */
    FlowProcessVo queryProcessNode(Long processId, Long processNodeId);

    /**
     * 流程回调
     *
     * @param processId     流程ID
     * @param processNodeId 流程操作ID
     * @return
     */
    void notify(Long processId, Long processNodeId);

    CurrentNodeVo queryActionButtonMap(QueryActionReq queryActionReq);
}