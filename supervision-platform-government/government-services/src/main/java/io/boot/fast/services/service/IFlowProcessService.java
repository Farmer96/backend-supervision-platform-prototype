package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.government.model.res.FlowOperationRecordVo;
import io.boot.fast.api.government.model.res.FlowProcessVoRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.workflow.NodeApproveDto;
import io.boot.fast.dao.domain.dto.workflow.SubmitFlowDto;
import io.boot.fast.dao.domain.entity.FlowProcess;
import io.boot.fast.dao.domain.vo.workflow.*;
import io.boot.fast.services.domain.model.LoginUser;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 流程信息接口
 */
public interface IFlowProcessService extends IService<FlowProcess> {

    /**
     * 预览流程
     *
     * @param workflowCode
     * @return
     */
    R<List<FlowPreviewVo>> flowPreview(String workflowCode);


    /**
     * 发起流程
     *
     * @param submitFlowDto
     * @param currentUser   当前操作人
     * @return
     */
    R<Long> submitFlow(SubmitFlowDto submitFlowDto, LoginUser currentUser);

    /**
     * 重新提交退回状态的工作流
     *
     * @param submitFlowDto
     * @param currentUser
     * @return
     */
    R<Long> resubmitFlow(NodeApproveDto nodeApproveDto, LoginUser currentUser);

    /**
     * 审批流程
     *
     * @param nodeApproveDto
     * @param currentUser
     * @return
     */
    R<Void> nodeApprove(NodeApproveDto nodeApproveDto, LoginUser currentUser);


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
     * 查询工作流对应的按钮
     *
     * @param processIdSet
     * @return
     */
    Map<Long, CurrentNodeVo> queryActionButtonMap(Set<Long> processIdSet, LoginUser currentUser);

    /**
     * 获取退回原因
     *
     * @param processId
     * @return
     */
    String getReturnReason(Long processId);

    /**
     * 待审批统计
     *
     * @return
     */
    WaitApproveStatisticsVo waitApproveStatistics();

    /**
     * 月份审批记录统计
     *
     * @param year 指定年份
     * @return
     */
    List<MonthFlowApproveVo> queryMonthFlowApproveList(Integer year);

    /**
     * 流程回调
     *
     * @param processId     流程ID
     * @param processNodeId 流程操作ID
     * @return
     */
    void notify(Long processId, Long processNodeId);

    // 在 IFlowProcessService.java 中添加

    /**
     * 查询完整流程操作记录
     *
     * @param processId 流程ID
     * @return 流程操作记录列表
     */
    List<FlowOperationRecordVo> queryFullProcessRecords(Long processId);

}
