package io.boot.fast.services.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.api.government.model.req.QueryActionReq;
import io.boot.fast.api.government.model.res.FlowProcessVoRes;
import io.boot.fast.api.government.model.res.ProcessNodeVoRes;
import io.boot.fast.common.constant.WorkflowConstants;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.*;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.dao.domain.dto.CompanyAptitudeAuditDto;
import io.boot.fast.dao.domain.dto.CompanySubjectAuditDto;
import io.boot.fast.dao.domain.dto.CompanyTrainingAuditDto;
import io.boot.fast.dao.domain.dto.FlowConfigApproverDTO;
import io.boot.fast.dao.domain.dto.workflow.NodeApproveDto;
import io.boot.fast.dao.domain.dto.workflow.SubmitFlowDto;
import io.boot.fast.dao.domain.entity.*;
import io.boot.fast.dao.domain.vo.workflow.CurrentNodeVo;
import io.boot.fast.dao.domain.vo.workflow.FlowProcessVo;
import io.boot.fast.dao.domain.vo.workflow.NodeButtonVo;
import io.boot.fast.dao.domain.vo.workflow.ProcessNodeVo;
import io.boot.fast.dao.mapper.*;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.facade.EventFacade;
import io.boot.fast.services.feign.CompanyInfoContext;
import io.boot.fast.services.feign.client.*;
import io.boot.fast.services.service.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Slf4j
@Service
public class FlowCustomProcessServiceImpl implements IFlowCustomProcessService {

    @Autowired
    private FlowCustomConfigMapper flowCustomConfigMapper;
    @Autowired
    private FlowConfigAppMapper flowConfigAppMapper;
    @Autowired
    private FlowConfigNodeMapper flowConfigNodeMapper;
    @Autowired
    private FlowConfigApproverMapper flowConfigApproverMapper;
    @Autowired
    private FlowProcessMapper flowProcessMapper;
    @Autowired
    private IFlowProcessNodeService flowProcessNodeService;
    @Autowired
    private TransactionTemplate transactionTemplate;
    @Autowired
    private FlowConfigMapper flowConfigMapper;
    @Resource
    private ITaskSchedulingInfoService taskSchedulingInfoService;

    @Autowired
    @Qualifier("threadPoolTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Autowired
    private CompanyElectronicFenceClient companyElectronicFenceClient;
    @Autowired
    private CompanyTaskInfoClient companyTaskInfoClient;
    @Autowired
    private ICompanyInfoService icompanyInfoService;
    @Autowired
    private ComplianceTechnologyClient complianceTechnologyClient;
    @Autowired
    private ComplianceBusinessClient complianceBusinessClient;
    @Autowired
    private TaskErrorReviewClientGovern taskErrorReviewClientGovern;

    @Resource
    private ICompanyAptitudeService companyAptitudeService;

    @Resource
    private ICompanySubjectService companySubjectService;

    @Resource
    private ICompanyTrainingService companyTrainingService;

    @Resource
    private EventFacade eventFacade;

    @Autowired
    private TaskInfoMapper taskInfoMapper;

    @Autowired
    private ComplianceBusinessMapper businessMapper;

    @Autowired
    private ComplianceTechnologyMapper technologyMapper;

    @Resource
    private CompanyAptitudeMapper companyAptitudeMapper;

    @Autowired
    private EnterpriseTechnologyClient enterpriseTechnologyClient;

    @Autowired
    private EnterpriseStandardClient enterpriseStandardClient;

    @Autowired
    private ITaskHgComplanyService taskHgComplanyService;


    @Override
    public R<Long> submitCustomFlow(SubmitFlowDto submitFlowDto) {
        log.info("发起自定义流程: {}", submitFlowDto.getBusinessType());

        FlowCustomConfig flowConfig = getFlowConfigByBusinessType(submitFlowDto.getBusinessType());
        if (flowConfig == null) {
            return R.error("未找到对应的流程配置");
        }

        // 查询应用端口
        List<FlowConfigApp> configAppList = flowConfigAppMapper.selectList(Wrappers.<FlowConfigApp>lambdaQuery()
                .eq(FlowConfigApp::getFlowConfigId, flowConfig.getId())
                .eq(FlowConfigApp::getIsDel, DeleteStatus.ACTIVE.getCode())
                .orderByAsc(FlowConfigApp::getSort));

        List<FlowConfigNode> customNodes = new ArrayList<>();
        configAppList.forEach(flowConfigApp -> {
            LambdaQueryWrapper<FlowConfigNode> queryWrapper = Wrappers.lambdaQuery(FlowConfigNode.class)
                    .eq(FlowConfigNode::getFlowConfigId, flowConfigApp.getFlowConfigId())
                    .eq(FlowConfigNode::getFlowConfigAppId, flowConfigApp.getId())
                    .orderByAsc(FlowConfigNode::getSort);
            if (Objects.equals(flowConfigApp.getTypeCode(), AppTypeEnum.COMPLIANCE.getCode())) {
                queryWrapper.eq(FlowConfigNode::getCompanyId, submitFlowDto.getCompanyId());
            }
            if (Objects.equals(flowConfigApp.getTypeCode(), AppTypeEnum.COMP.getCode())) {
                queryWrapper.eq(FlowConfigNode::getCompanyId, 1);
            }
            List<FlowConfigNode> flowConfigNodes = flowConfigNodeMapper.selectList(queryWrapper);
            customNodes.addAll(flowConfigNodes);
        });

        if (CollectionUtils.isEmpty(customNodes)) {
            return R.error("未配置流程节点");
        }

        Long newProcessId = flowProcessMapper.getNewId();
        LocalDateTime now = LocalDateTime.now();

        FlowProcess flowProcess = new FlowProcess();
        flowProcess.setId(newProcessId);
        flowProcess.setWorkflowCode("CUSTOM_" + flowConfig.getFlowTypeCode());
        flowProcess.setBusinessType(submitFlowDto.getBusinessType());
        flowProcess.setBusinessId(submitFlowDto.getBusinessId());
        flowProcess.setWorkflowStatus(FlowProcessStatusEnum.APPROVAL.getStatus());
        flowProcess.setSubmitUserId(submitFlowDto.getSubmitUserId());
        flowProcess.setSubmitUserName(submitFlowDto.getSubmitUserName());
        flowProcess.setSubmitTime(now);
        flowProcess.setCompanyId(submitFlowDto.getCompanyId());
        flowProcess.setCreateTime(now);
        flowProcess.setCreator(submitFlowDto.getSubmitUserName());
        flowProcess.setCreatorId(submitFlowDto.getSubmitUserId());

        List<FlowProcessNode> flowProcessNodeList = customNodes.stream().map(customNode -> {
            // 查询审批人信息
            List<FlowConfigApprover> configApproverList = flowConfigApproverMapper.selectList(
                    Wrappers.<FlowConfigApprover>lambdaQuery()
                            .eq(FlowConfigApprover::getNodeId, customNode.getId()));

            List<FlowConfigApproverDTO> approverDTOList = configApproverList.stream()
                    .map(approver -> {
                        FlowConfigApproverDTO dto = new FlowConfigApproverDTO();
                        dto.setApproverId(approver.getApproverId());
                        dto.setApproverName(approver.getApproverName());
                        dto.setApproverRole(approver.getApproverRole());
                        dto.setId(approver.getId());
                        return dto;
                    })
                    .collect(Collectors.toList());
            FlowProcessNode flowProcessNode = new FlowProcessNode();
            flowProcessNode.setNodeCode(customNode.getNodeCode());
            if (!CollectionUtils.isEmpty(approverDTOList)) {
                // 把审批数据转为 JSON字符串
                flowProcessNode.setApproveJsonData(JSON.toJSONString(approverDTOList));
            }
            flowProcessNode.setNodeName(customNode.getNodeName());
            flowProcessNode.setProcessId(newProcessId);
            flowProcessNode.setCompanyId(customNode.getCompanyId());
            flowProcessNode.setCreateTime(now);
            flowProcessNode.setCreator(customNode.getCreator());
            flowProcessNode.setCreatorId(customNode.getCreatorId());
            flowProcessNode.setApproveRole(getNodeApproveRole(customNode.getId()));
            flowProcessNode.setIsReturnNode(customNode.getIsReturnNode());
            flowProcessNode.setApplication(customNode.getAppTypeCode());
            // 如果是第一个节点，设置为开始状态
            if (customNodes.indexOf(customNode) == 0) {
                flowProcessNode.setStartTime(now);
            }

            return flowProcessNode;
        }).collect(Collectors.toList());

        transactionTemplate.executeWithoutResult(status -> {
            flowProcessMapper.insert(flowProcess);
            flowProcessNodeService.saveBatch(flowProcessNodeList);
        });
        FlowProcessNode flowProcessNode = flowProcessNodeService.getOne(Wrappers.lambdaQuery(FlowProcessNode.class)
                .eq(FlowProcessNode::getProcessId, newProcessId)
                .orderByAsc(FlowProcessNode::getId)
                .last("limit 1"));
        log.debug("起草节点的ID:{}", flowProcessNode.getId());
        // 创建流程回调任务表
        taskSchedulingInfoService.insertFlowProcess(newProcessId, flowProcessNode.getId());

        CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
            notify(newProcessId, flowProcessNode.getId());
        }, threadPoolTaskExecutor);
        try {
            future.get();
        } catch (InterruptedException | ExecutionException e) {
            log.error(e.getMessage(), e);
        }
        return R.success(newProcessId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<Void> approveCustomFlow(NodeApproveDto nodeApproveDto, LoginUser currentUser) {
        try {
            log.info("开始审批自定义流程，流程ID：{}，节点ID：{}", nodeApproveDto.getProcessId(), nodeApproveDto.getProcessNodeId());

            FlowProcess flowProcess = flowProcessMapper.selectById(nodeApproveDto.getProcessId());
            if (flowProcess == null) {
                return R.error("流程不存在");
            }

            // 审批类型为任务时 才判断
            if (Objects.equals(flowProcess.getBusinessType(), FlowBusinessTypeEnum.TASK.getBusinessType())
             && nodeApproveDto.getNodeAction().equals(FlowProcessNodeActionEnum.AGREE.getAction())) {
                // 判断是否有审批驳回的合规技术
                String busineCode =  taskHgComplanyService.verificationTechByBusineCode(flowProcess.getBusinessId(), flowProcess.getCompanyId());
                if (StringUtils.isNotBlank(busineCode)) {
                    return R.error("存在审批驳回的合规技术[" + busineCode + "]");
                }
                // 判断是否有审批驳回的合规技术
                String techCode =  taskHgComplanyService.verificationTechByTaskCode(flowProcess.getBusinessId(), flowProcess.getCompanyId());
                if (StringUtils.isNotBlank(techCode)) {
                    return R.error("存在审批驳回的合规技术[" + techCode + "]");
                }
            }

            FlowProcessNode currentProcessNode = flowProcessNodeService.getById(nodeApproveDto.getProcessNodeId());
            if (currentProcessNode == null) {
                return R.error("审批节点不存在");
            }


            if (!currentProcessNode.getProcessId().equals(flowProcess.getId())) {
                return R.error("节点与流程不匹配");
            }


            if (currentProcessNode.getApprovalTime() != null) {
                return R.error("该节点已审批，无法重复审批");
            }

            // 验证审批顺序（只能审批第一个未处理的节点）
            List<FlowProcessNode> pendingNodes = flowProcessNodeService.list(
                    Wrappers.<FlowProcessNode>lambdaQuery()
                            .eq(FlowProcessNode::getProcessId, flowProcess.getId())
                            .isNull(FlowProcessNode::getApprovalTime)
                            .orderByAsc(FlowProcessNode::getId)
            );

            if (CollectionUtils.isEmpty(pendingNodes) || !pendingNodes.get(0).getId().equals(currentProcessNode.getId())) {
                return R.error("请按顺序审批流程节点");
            }

            if (!validateApproverPermission(currentProcessNode, nodeApproveDto)) {
                return R.error("无审批权限或审批人不匹配");
            }

            FlowProcessNodeActionEnum action = FlowProcessNodeActionEnum.getByAction(nodeApproveDto.getNodeAction());
            if (action == null) {
                return R.error("无效的审批动作");
            }

            return executeCustomFlowApproval(flowProcess, currentProcessNode, pendingNodes, action, nodeApproveDto, currentUser);

        } catch (Exception e) {
            log.error("审批自定义流程失败", e);
            return R.error("审批失败：" + e.getMessage());
        }
    }

    /**
     * 验证审批人权限
     */
    private boolean validateApproverPermission(FlowProcessNode processNode, NodeApproveDto nodeApproveDto) {
        // 验证审批人JSON数据中的审批人
        if (StringUtils.isNotBlank(processNode.getApproveJsonData())) {
            try {
                List<FlowConfigApproverDTO> approvers = JSON.parseArray(
                        processNode.getApproveJsonData(), FlowConfigApproverDTO.class);

                if (CollectionUtils.isNotEmpty(approvers)) {
                    boolean hasPermission = approvers.stream()
                            .anyMatch(approver -> approver.getApproverId().equals(nodeApproveDto.getApprovalUserId())
                                    && approver.getApproverName().equals(nodeApproveDto.getApprovalUserName()));

                    if (!hasPermission) {
                        log.warn("审批人不在配置的审批人列表中");
                        return false;
                    }
                }
            } catch (Exception e) {
                log.warn("解析审批人数据失败", e);
            }
        }

        return true;
    }

    private R<Void> executeCustomFlowApproval(FlowProcess flowProcess, FlowProcessNode currentProcessNode, List<FlowProcessNode> pendingNodes, FlowProcessNodeActionEnum action, NodeApproveDto nodeApproveDto, LoginUser currentUser) {
        LocalDateTime now = LocalDateTime.now();
        boolean shouldNotify = false;

        try {
            switch (action) {
                case AGREE:
                    updateCurrentProcessNode(currentProcessNode, action, nodeApproveDto, currentUser, now);
                    shouldNotify = handleAgreeAction(flowProcess, pendingNodes, currentUser, now);
                    break;
                case RETURN:
                    shouldNotify = handleReturnAction(flowProcess, currentProcessNode, currentUser, now);
                    if(shouldNotify){
                        updateCurrentProcessNode(currentProcessNode, action, nodeApproveDto, currentUser, now);
                    }
                    break;
                default:
                    throw new BusinessException("不支持的审批动作：" + action.getAction());
            }

            // 根据条件决定是否调用notify
            if (shouldNotify) {
                taskSchedulingInfoService.insertFlowProcess(nodeApproveDto.getProcessId(), nodeApproveDto.getProcessNodeId());
                CompletableFuture.runAsync(() -> notify(nodeApproveDto.getProcessId(), nodeApproveDto.getProcessNodeId()), threadPoolTaskExecutor);
            }

            log.info("自定义流程审批成功，流程ID：{}，节点ID：{}，动作：{}", nodeApproveDto.getProcessId(), nodeApproveDto.getProcessNodeId(), action.getAction());
            return R.success();
        } catch (Exception e) {
            log.error("执行审批事务失败", e);
            return R.error("审批失败：" + e.getMessage());
        }
    }


    /**
     * 更新当前处理节点
     */
    private void updateCurrentProcessNode(FlowProcessNode currentProcessNode, FlowProcessNodeActionEnum action,
                                          NodeApproveDto nodeApproveDto, LoginUser currentUser, LocalDateTime now) {
        FlowProcessNode updateNode = new FlowProcessNode();
        updateNode.setId(currentProcessNode.getId());
        updateNode.setApprovalTime(now);
        updateNode.setNodeAction(action.getAction());
        updateNode.setApprovalOpinion(nodeApproveDto.getApprovalOpinion());
        updateNode.setApprovalUserId(nodeApproveDto.getApprovalUserId());
        updateNode.setUpdateTime(now);

        if (currentUser != null) {
            updateNode.setUpdater(currentUser.getUsername());
            updateNode.setUpdaterId(currentUser.getUserId());
        }

        flowProcessNodeService.updateById(updateNode);
    }

    /**
     * 处理同意动作 - 返回是否需要通知
     */
    private boolean handleAgreeAction(FlowProcess flowProcess, List<FlowProcessNode> pendingNodes, LoginUser currentUser, LocalDateTime now) {
        // 判断是否是最后一个节点
        boolean isLastNode = pendingNodes.size() == 1;

        FlowProcess updateProcess = new FlowProcess();
        updateProcess.setId(flowProcess.getId());
        updateProcess.setUpdateTime(now);

        if (currentUser != null) {
            updateProcess.setUpdater(currentUser.getUsername());
            updateProcess.setUpdaterId(currentUser.getUserId());
        }

        if (isLastNode) {
            // 最后一个节点同意 - 流程完成，需要通知
            updateProcess.setWorkflowStatus(FlowProcessStatusEnum.COMPLETE.getStatus());
            updateProcess.setEndTime(now);
            flowProcessMapper.updateById(updateProcess);
            return true; // 最后一个节点同意需要通知
        } else {
            // 中间节点同意 - 激活下一个节点，不需要通知
            FlowProcessNode nextNode = pendingNodes.get(1);
            FlowProcessNode updateNextNode = new FlowProcessNode();
            updateNextNode.setId(nextNode.getId());
            updateNextNode.setStartTime(now);
            updateNextNode.setUpdateTime(now);

            if (currentUser != null) {
                updateNextNode.setUpdater(currentUser.getUsername());
                updateNextNode.setUpdaterId(currentUser.getUserId());
            }

            flowProcessNodeService.updateById(updateNextNode);
            updateProcess.setWorkflowStatus(FlowProcessStatusEnum.APPROVAL.getStatus());
            flowProcessMapper.updateById(updateProcess);
            return false; // 中间节点同意不需要通知
        }
    }

    /**
     * 处理退回动作 - 返回是否需要通知
     */
    private boolean handleReturnAction(FlowProcess flowProcess, FlowProcessNode currentProcessNode, LoginUser currentUser, LocalDateTime now) {
        // 获取所有已审批的节点（按审批时间倒序）
        List<FlowProcessNode> approvedNodes = flowProcessNodeService.list(
                Wrappers.<FlowProcessNode>lambdaQuery()
                        .eq(FlowProcessNode::getProcessId, flowProcess.getId())
                        .isNotNull(FlowProcessNode::getApprovalTime)
                        .orderByDesc(FlowProcessNode::getApprovalTime)
        );

        // 查找上一个可退回节点
        FlowProcessNode returnNode = findReturnableNode(approvedNodes);

        boolean shouldNotify = false;

        if (returnNode != null) {
            // 找到可退回节点，重置状态并退回到该节点
            handleReturnToNode(flowProcess, currentProcessNode, returnNode, currentUser, now);
        } else {
            // 没有可退回节点，直接结束流程并通知
            handleReturnWithoutNode(flowProcess, currentUser, now);
            shouldNotify = true; // 没有可退回节点需要通知
        }

        return shouldNotify;
    }

    /**
     * 重置节点状态 - 清空审批信息，使其变为未审批状态
     */
    private void resetProcessNode(FlowProcessNode node, LoginUser currentUser, LocalDateTime now) {

        flowProcessNodeService.update(Wrappers.lambdaUpdate(FlowProcessNode.class)
                .eq(FlowProcessNode::getId, node.getId())
                .set(FlowProcessNode::getApprovalTime, null)
                .set(FlowProcessNode::getNodeAction, null)
                .set(FlowProcessNode::getApprovalOpinion, null)
                .set(FlowProcessNode::getApprovalUserId, null)
                .set(FlowProcessNode::getStartTime, null)
                .set(FlowProcessNode::getUpdateTime, now)
                .set(Objects.nonNull(currentUser), FlowProcessNode::getUpdater, currentUser.getUsername())
                .set(FlowProcessNode::getUpdaterId, currentUser.getUserId())
        );
    }

    private void resetReturnProcessNode(FlowProcessNode node, LoginUser currentUser, LocalDateTime now) {

        flowProcessNodeService.update(Wrappers.lambdaUpdate(FlowProcessNode.class)
                .eq(FlowProcessNode::getId, node.getId())
                .set(FlowProcessNode::getApprovalTime, null)
                .set(FlowProcessNode::getNodeAction, null)
                .set(FlowProcessNode::getApprovalOpinion, null)
                .set(FlowProcessNode::getApprovalUserId, null)
                .set(FlowProcessNode::getStartTime, now)
                .set(FlowProcessNode::getUpdateTime, now)
                .set(Objects.nonNull(currentUser), FlowProcessNode::getUpdater, currentUser.getUsername())
                .set(FlowProcessNode::getUpdaterId, currentUser.getUserId())
        );
    }

    /**
     * 重置后续节点状态
     */
    private void resetSubsequentNodes(Long processId, Long returnNodeId, Long currentProcessNodeId,
                                      LoginUser currentUser, LocalDateTime now) {
        // 查询returnNodeId之后的所有节点（除了currentProcessNodeId）
        List<FlowProcessNode> subsequentNodes = flowProcessNodeService.list(
                Wrappers.<FlowProcessNode>lambdaQuery()
                        .eq(FlowProcessNode::getProcessId, processId)
                        .gt(FlowProcessNode::getId, returnNodeId)
                        .ne(FlowProcessNode::getId, currentProcessNodeId) // 排除当前节点
                        .orderByAsc(FlowProcessNode::getId)
        );

        // 重置这些节点的状态
        for (FlowProcessNode node : subsequentNodes) {
            resetProcessNode(node, currentUser, now);
        }
    }

    /**
     * 没有可退回节点时的处理
     */
    private void handleReturnWithoutNode(FlowProcess flowProcess, LoginUser currentUser, LocalDateTime now) {
        // 直接结束流程
        FlowProcess updateProcess = new FlowProcess();
        updateProcess.setId(flowProcess.getId());
        updateProcess.setWorkflowStatus(FlowProcessStatusEnum.RETURN.getStatus());
        updateProcess.setEndTime(now);
        updateProcess.setUpdateTime(now);

        if (currentUser != null) {
            updateProcess.setUpdater(currentUser.getUsername());
            updateProcess.setUpdaterId(currentUser.getUserId());
        }

        flowProcessMapper.updateById(updateProcess);

        log.info("没有可退回节点，流程直接结束");
    }


    /**
     * 查找可退回节点（从最近的已审批节点开始往前找）
     */
    private FlowProcessNode findReturnableNode(List<FlowProcessNode> approvedNodes) {
        for (FlowProcessNode node : approvedNodes) {
            if (node.getIsReturnNode() != null && node.getIsReturnNode() == 1) {
                return node;
            }
        }
        return null; // 没有找到可退回节点
    }

    /**
     * 退回到指定节点
     */
    private void handleReturnToNode(FlowProcess flowProcess, FlowProcessNode currentProcessNode,
                                    FlowProcessNode returnNode, LoginUser currentUser, LocalDateTime now) {

        // 1. 重置当前节点状态（清空审批信息）
        resetProcessNode(currentProcessNode, currentUser, now);

        // 2. 重置退回节点状态（使其重新变为当前节点）
        resetReturnProcessNode(returnNode, currentUser, now);

        // 3. 删除退回节点之后所有节点的审批信息（除了当前节点）
        resetSubsequentNodes(flowProcess.getId(), returnNode.getId(), currentProcessNode.getId(), currentUser, now);

        // 4. 更新流程状态为审批中（重新开始）
        FlowProcess updateProcess = new FlowProcess();
        updateProcess.setId(flowProcess.getId());
        updateProcess.setWorkflowStatus(FlowProcessStatusEnum.APPROVAL.getStatus());
        updateProcess.setUpdateTime(now);

        if (currentUser != null) {
            updateProcess.setUpdater(currentUser.getUsername());
            updateProcess.setUpdaterId(currentUser.getUserId());
        }

        flowProcessMapper.updateById(updateProcess);

        log.info("流程从节点 {} 退回到节点：{}", currentProcessNode.getNodeName(), returnNode.getNodeName());
    }


    //查询流程
    @Override
    public FlowProcessVo queryProcess(Long processId) {
        //先查询流程
        FlowProcess flowProcess = flowProcessMapper.selectById(processId);
        if (flowProcess == null) {
            throw new BusinessException("流程ID[" + processId + "]不存在");
        }
        FlowProcessVo flowProcessVo = new FlowProcessVo();
        BeanUtils.copyProperties(flowProcess, flowProcessVo);
        //再查询所有节点
        List<FlowProcessNode> flowProcessNodeList = flowProcessNodeService.list(Wrappers.lambdaQuery(FlowProcessNode.class)
                .eq(FlowProcessNode::getProcessId, processId)
                .orderByAsc(FlowProcessNode::getId));
        List<ProcessNodeVo> processNodeList = flowProcessNodeList.stream().map(flowProcessNode -> {
            ProcessNodeVo processNodeVo = new ProcessNodeVo();
            BeanUtils.copyProperties(flowProcessNode, processNodeVo);
            return processNodeVo;
        }).collect(Collectors.toList());
        flowProcessVo.setProcessNodeList(processNodeList);
        return flowProcessVo;
    }

    //查询流程
    @Override
    public FlowProcessVoRes queryProcessRes(Long processId) {
        //先查询流程
        FlowProcess flowProcess = flowProcessMapper.selectById(processId);
        if (flowProcess == null) {
            throw new BusinessException("流程ID[" + processId + "]不存在");
        }
        FlowProcessVoRes flowProcessVo = new FlowProcessVoRes();
        BeanUtils.copyProperties(flowProcess, flowProcessVo);
        //再查询所有节点
        List<FlowProcessNode> flowProcessNodeList = flowProcessNodeService.list(Wrappers.lambdaQuery(FlowProcessNode.class)
                .eq(FlowProcessNode::getProcessId, processId)
                .orderByAsc(FlowProcessNode::getId));
        List<ProcessNodeVoRes> processNodeList = flowProcessNodeList.stream().map(flowProcessNode -> {
            ProcessNodeVoRes processNodeVo = new ProcessNodeVoRes();
            BeanUtils.copyProperties(flowProcessNode, processNodeVo);
            return processNodeVo;
        }).collect(Collectors.toList());
        flowProcessVo.setProcessNodeList(processNodeList);
        return flowProcessVo;
    }

    @Override
    public FlowProcessVo queryProcessNode(Long processId, Long processNodeId) {
        FlowProcessVo flowProcessVo = queryProcess(processId);
        Set<Long> collect = flowProcessVo.getProcessNodeList().stream().map(ProcessNodeVo::getId).collect(Collectors.toSet());
        if (!collect.contains(processNodeId)) {
            throw new BusinessException("节点id[" + processNodeId + "]和流程id[" + processId + "]不匹配");
        }
        FlowProcessNode flowProcessNode = flowProcessNodeService.getOne(Wrappers.lambdaQuery(FlowProcessNode.class)
                .eq(FlowProcessNode::getProcessId, processId)
                .eq(FlowProcessNode::getId, processNodeId)
                .orderByAsc(FlowProcessNode::getId)
                .last("limit 1"));
        CurrentNodeVo currentNode = new CurrentNodeVo();
        BeanUtils.copyProperties(flowProcessNode, currentNode);
        List<NodeButtonVo> actionButtonList;
        if (flowProcessNode.getApprovalTime() == null) {
            if (StringUtils.equals(flowProcessNode.getNodeCode(), WorkflowConstants.Draft)) {
                actionButtonList = NodeButtonVo.getNodeButtonVoList(FlowProcessNodeActionEnum.AGREE);
            } else {
                actionButtonList = NodeButtonVo.getNodeButtonVoList(FlowProcessNodeActionEnum.AGREE, FlowProcessNodeActionEnum.RETURN);
            }
        } else {
            actionButtonList = new ArrayList<>();
        }
        currentNode.setActionButtonList(actionButtonList);
        flowProcessVo.setCurrentNode(currentNode);
        return flowProcessVo;
    }


    /**
     * 通知接口
     *
     * @param processId     流程ID
     * @param processNodeId 流程节点ID
     */
    @Override
    public void notify(Long processId, Long processNodeId) {
        log.debug("通知接口,processId:{},processNodeId:{}", processId, processNodeId);
        FlowProcessVo flowProcessVo = queryProcessNode(processId, processNodeId);
        log.debug("通知下游的数据:{}", JSON.toJSONString(flowProcessVo));
        ApproveNotifyReq approveNotifyReq = new ApproveNotifyReq();
        approveNotifyReq.setProcessId(processId);
        approveNotifyReq.setBusinessId(flowProcessVo.getBusinessId());
        approveNotifyReq.setFenceProcessStatus(flowProcessVo.getWorkflowStatus());
        approveNotifyReq.setApprovalOpinion(flowProcessVo.getCurrentNode().getApprovalOpinion());
        log.debug("回调参数组装:{}", JSON.toJSONString(approveNotifyReq));
        FlowBusinessTypeEnum flowBusinessTypeEnum = FlowBusinessTypeEnum.getByType(flowProcessVo.getBusinessType());
        if (flowBusinessTypeEnum == null) {
            throw new BusinessException("无法识别业务类型[" + flowProcessVo.getBusinessType() + "]");
        }
        CompanyInfo companyInfo = icompanyInfoService.getById(flowProcessVo.getCompanyId());

        log.debug("查询到的企业数据:{}", JSON.toJSONString(companyInfo));
        boolean notifyStatus = false;
        switch (flowBusinessTypeEnum) {
            case ELECTRONIC_FENCE: {
                log.debug("开始回调");
                try {
                    CompanyInfoContext.setCompanyInfo(companyInfo);
                    R<Void> voidR = companyElectronicFenceClient.approveNotify(approveNotifyReq);
                    log.debug("回调结果:{}", JSON.toJSONString(voidR));
                    if (voidR.isSuccess()) {
                        notifyStatus = true;
                        log.debug("回调成功");
                    } else {
                        log.debug("回调失败");
                    }
                } finally {
                    CompanyInfoContext.removeCompanyInfo();
                }
                break;
            }
            case TASK: {
                log.debug("开始回调");
                try {
                    CompanyInfoContext.setCompanyInfo(companyInfo);
                    R<Void> voidR = companyTaskInfoClient.approveNotify(approveNotifyReq);
                    log.debug("回调结果:{}", JSON.toJSONString(voidR));
                    if (voidR.isSuccess()) {
                        notifyStatus = true;
                        log.debug("回调成功");
                    } else {
                        log.debug("回调失败");
                    }
                } finally {
                    CompanyInfoContext.removeCompanyInfo();
                }
                break;
            }
            case HGTECH: {
                log.debug("开始合规技术回调");
                try {
                    CompanyInfoContext.setCompanyInfo(companyInfo);
                    R<Void> voidR = complianceTechnologyClient.approveNotify(approveNotifyReq);
                    log.debug("回调结果:{}", JSON.toJSONString(voidR));
                    if (voidR.isSuccess()) {
                        notifyStatus = true;
                        log.debug("回调成功");
                    } else {
                        log.debug("回调失败");
                    }
                } finally {
                    CompanyInfoContext.removeCompanyInfo();
                }
                break;
            }
            case HGBUSINESS: {
                log.debug("开始合规业务回调");
                try {
                    CompanyInfoContext.setCompanyInfo(companyInfo);
                    R<Void> voidR = complianceBusinessClient.approveNotify(approveNotifyReq);
                    log.debug("回调结果:{}", JSON.toJSONString(voidR));
                    if (voidR.isSuccess()) {
                        notifyStatus = true;
                        log.debug("回调成功");
                    } else {
                        log.debug("回调失败");
                    }
                } finally {
                    CompanyInfoContext.removeCompanyInfo();
                }
                break;
            }
            case QYTESKERROREVIEW: {
                try {
                    log.debug("企业端审查预警审批回调");
                    CompanyInfoContext.setCompanyInfo(companyInfo);
                    R<Boolean> res = taskErrorReviewClientGovern.approval(approveNotifyReq);
                    log.debug("回调结果:{}", JSON.toJSONString(res));
                    if (res.isSuccess()) {
                        notifyStatus = true;
                        log.debug("回调成功");
                    } else {
                        log.debug("回调失败");
                    }
                } finally {
                    CompanyInfoContext.removeCompanyInfo();
                }
                break;
            }
            case HGTESKERROREVIEW: {
                try {
                    log.debug("合规端审查预警审批回调");
                    CompanyInfoContext.setCompanyInfo(companyInfo);
                    R<Boolean> res = taskErrorReviewClientGovern.approvalsubport(approveNotifyReq);
                    if (res.isSuccess()) {
                        notifyStatus = true;
                        log.debug("回调成功");
                    } else {
                        log.debug("回调失败");
                    }
                } finally {
                    CompanyInfoContext.removeCompanyInfo();
                }
                break;
            }
            case COMPANY: {
                Integer processStatus = approveNotifyReq.getFenceProcessStatus();
                //同意或驳回才处理
                boolean agree = false;
                if ((agree = FlowProcessStatusEnum.COMPLETE.getStatus().equals(processStatus)) || FlowProcessStatusEnum.RETURN.getStatus().equals(processStatus)) {
                    CompanyAptitude companyAptitude = companyAptitudeService.selectByCompanyIdAndDataId(companyInfo.getId(), approveNotifyReq.getBusinessId());
                    if (Objects.nonNull(companyAptitude)) {
                        try {
                            companyAptitudeService.audit(new CompanyAptitudeAuditDto(companyAptitude.getId(), agree, approveNotifyReq.getApprovalOpinion(), processId, processStatus));
                            notifyStatus = true;
                        } catch (Exception e) {
                            log.error("企业资质审批回调失败", e);
                        }
                    }
                }
                break;
            }
            case COMPANYZZ: {
                Integer processStatus = approveNotifyReq.getFenceProcessStatus();
                //同意或驳回才处理
                boolean agree = false;
                if ((agree = FlowProcessStatusEnum.COMPLETE.getStatus().equals(processStatus)) || FlowProcessStatusEnum.RETURN.getStatus().equals(processStatus)) {
                    CompanyAptitude companyAptitude = companyAptitudeService.selectByCompanyIdAndDataId(companyInfo.getId(), approveNotifyReq.getBusinessId());
                    if (Objects.nonNull(companyAptitude)) {
                        try {
                            companyAptitudeService.auditZz(new CompanyAptitudeAuditDto(companyAptitude.getId(), agree, approveNotifyReq.getApprovalOpinion(), processId, processStatus));
                            notifyStatus = true;
                        } catch (Exception e) {
                            log.error("企业资质审批回调失败", e);
                        }
                    }
                }
                break;
            }
            case SUBJECT: {
                Integer processStatus = approveNotifyReq.getFenceProcessStatus();
                //同意或驳回才处理
                boolean agree = false;
                if ((agree = FlowProcessStatusEnum.COMPLETE.getStatus().equals(processStatus)) || FlowProcessStatusEnum.RETURN.getStatus().equals(processStatus)) {
                    CompanySubject companySubject = companySubjectService.selectByCompanyIdAndDataId(companyInfo.getId(), approveNotifyReq.getBusinessId());
                    if (Objects.nonNull(companySubject)) {
                        try {
                            companySubjectService.audit(new CompanySubjectAuditDto(companySubject.getId(), agree, approveNotifyReq.getApprovalOpinion(), processId, processStatus));
                            notifyStatus = true;
                        } catch (Exception e) {
                            log.error("企业课题审批回调失败", e);
                        }
                    }
                }
                break;
            }
            case TRAINING: {
                Integer processStatus = approveNotifyReq.getFenceProcessStatus();
                //同意或驳回才处理
                boolean agree = false;
                if ((agree = FlowProcessStatusEnum.COMPLETE.getStatus().equals(processStatus)) || FlowProcessStatusEnum.RETURN.getStatus().equals(processStatus)) {
                    CompanyTraining companyTraining = companyTrainingService.selectByCompanyIdAndDataId(companyInfo.getId(), approveNotifyReq.getBusinessId());
                    if (Objects.nonNull(companyTraining)) {
                        try {
                            companyTrainingService.audit(new CompanyTrainingAuditDto(companyTraining.getId(), agree, approveNotifyReq.getApprovalOpinion(), processId, processStatus));
                            notifyStatus = true;
                        } catch (Exception e) {
                            log.error("企业培训审批回调失败", e);
                        }
                    }
                }
                break;
            }
            case QYJS: {
                log.debug("开始回调");
                try {
                    CompanyInfoContext.setCompanyInfo(companyInfo);
                    R<Void> voidR = enterpriseTechnologyClient.approveNotify(approveNotifyReq);
                    log.debug("回调结果:{}", JSON.toJSONString(voidR));
                    if (voidR.isSuccess()) {
                        notifyStatus = true;
                        log.debug("回调成功");
                    } else {
                        log.debug("回调失败");
                    }
                } finally {
                    CompanyInfoContext.removeCompanyInfo();
                }
                break;
            }
            case QYBZ: {
                log.debug("开始回调");
                try {
                    CompanyInfoContext.setCompanyInfo(companyInfo);
                    R<Void> voidR = enterpriseStandardClient.approveNotify(approveNotifyReq);
                    log.debug("回调结果:{}", JSON.toJSONString(voidR));
                    if (voidR.isSuccess()) {
                        notifyStatus = true;
                        log.debug("回调成功");
                    } else {
                        log.debug("回调失败");
                    }
                } finally {
                    CompanyInfoContext.removeCompanyInfo();
                }
                break;
            }
            case EVENT_APPEAL: {
                Integer processStatus = approveNotifyReq.getFenceProcessStatus();
                //同意或驳回才处理
                boolean agree = false;
                if ((agree = FlowProcessStatusEnum.COMPLETE.getStatus().equals(processStatus)) || FlowProcessStatusEnum.RETURN.getStatus().equals(processStatus)) {
                    try {
                        eventFacade.approval(companyInfo.getId(), approveNotifyReq.getBusinessId(), agree, approveNotifyReq.getApprovalOpinion());
                        notifyStatus = true;
                    } catch (Exception e) {
                        log.error("异常申诉审批回调失败", e);
                    }
                }
                break;
            }
            default: {
                break;
            }
        }
        if (notifyStatus) {
            // 修改调度任务表状态
            taskSchedulingInfoService.update(
                    new LambdaUpdateWrapper<TaskSchedulingInfo>()
                            .eq(TaskSchedulingInfo::getBusinessId, processId)
                            .eq(TaskSchedulingInfo::getBusinessSonId, processNodeId)
                            .set(TaskSchedulingInfo::getStatus, 1)
                            .set(TaskSchedulingInfo::getUpdateTime, LocalDateTime.now())
            );
        }
        log.debug("通知下游完成");
    }

    @Override
    public CurrentNodeVo queryActionButtonMap(QueryActionReq queryActionReq) {
        if (Objects.isNull(queryActionReq)) {
            return new CurrentNodeVo();
        }
        //再所有可审批的节点
        List<FlowProcessNode> flowProcessNodeList = flowProcessNodeService.list(Wrappers.lambdaQuery(FlowProcessNode.class)
                .eq(FlowProcessNode::getProcessId, queryActionReq.getProcessId())
                .eq(FlowProcessNode::getApplication, queryActionReq.getAppTypeCode())
                .isNull(FlowProcessNode::getApprovalTime)
                .orderByAsc(FlowProcessNode::getId));

        if (CollectionUtils.isEmpty(flowProcessNodeList)) {
            return new CurrentNodeVo();
        }

        //当前该审批的节点
        FlowProcessNode currentFlowProcessNode = flowProcessNodeList.get(0);
        CurrentNodeVo currentNode = new CurrentNodeVo();
        BeanUtils.copyProperties(currentFlowProcessNode, currentNode);
        NodeApproveDto nodeApproveDto = new NodeApproveDto();
        nodeApproveDto.setApprovalUserId(queryActionReq.getApprovalUserId());
        nodeApproveDto.setApprovalUserName(queryActionReq.getApprovalUserName());
        if (validateApproverPermission(currentFlowProcessNode, nodeApproveDto)) {
            List<NodeButtonVo> actionButtonList = NodeButtonVo.getNodeButtonVoList(FlowProcessNodeActionEnum.AGREE, FlowProcessNodeActionEnum.RETURN);
            currentNode.setActionButtonList(actionButtonList);
        }
        return currentNode;
    }

    /**
     * 根据业务类型获取流程配置
     */
    private FlowCustomConfig getFlowConfigByBusinessType(String businessType) {
        return flowCustomConfigMapper.selectOne(Wrappers.<FlowCustomConfig>lambdaQuery()
                .eq(FlowCustomConfig::getFlowTypeCode, businessType)
                .eq(FlowCustomConfig::getStatus, 2) // 已启用的配置
                .last("LIMIT 1"));
    }

    /**
     * 获取节点的审批角色
     */
    private String getNodeApproveRole(Long nodeId) {
        List<FlowConfigApprover> approvers = flowConfigApproverMapper.selectList(Wrappers.<FlowConfigApprover>lambdaQuery()
                .eq(FlowConfigApprover::getNodeId, nodeId)
                .orderByAsc(FlowConfigApprover::getApproverOrder));

        if (CollectionUtils.isNotEmpty(approvers)) {
            return approvers.get(0).getApproverRole(); // 返回第一个审批人的角色
        }
        return null;
    }
}
