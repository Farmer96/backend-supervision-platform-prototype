package io.boot.fast.services.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.api.government.model.res.FlowOperationRecordVo;
import io.boot.fast.api.government.model.res.FlowProcessVoRes;
import io.boot.fast.api.government.model.res.ProcessNodeVoRes;
import io.boot.fast.common.constant.WorkflowConstants;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.*;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.dao.domain.dto.*;
import io.boot.fast.dao.domain.dto.workflow.NodeApproveDto;
import io.boot.fast.dao.domain.dto.workflow.SubmitFlowDto;
import io.boot.fast.dao.domain.entity.*;
import io.boot.fast.dao.domain.vo.workflow.*;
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
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Slf4j
@Service
public class FlowProcessServiceImpl extends ServiceImpl<FlowProcessMapper, FlowProcess> implements IFlowProcessService {
    @Autowired
    private FlowConfigMapper flowConfigMapper;
    @Autowired
    private FlowProcessMapper flowProcessMapper;
    @Autowired
    private FlowProcessNodeMapper flowProcessNodeMapper;
    @Autowired
    private TransactionTemplate transactionTemplate;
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

    @Resource
    private ITaskSchedulingInfoService taskSchedulingInfoService;

    @Autowired
    private EnterpriseTechnologyClient enterpriseTechnologyClient;

    @Autowired
    private EnterpriseStandardClient enterpriseStandardClient;

    @Autowired
    private ITaskHgComplanyService taskHgComplanyService;

    @Autowired
    private ISysRoleService sysRoleService;

    //预览流程
    @Override
    public R<List<FlowPreviewVo>> flowPreview(String workflowCode) {
        List<FlowConfig> list = flowConfigMapper.selectList(Wrappers.lambdaQuery(FlowConfig.class)
                .eq(FlowConfig::getWorkflowCode, workflowCode)
                .orderByAsc(FlowConfig::getId));
        if (CollectionUtils.isEmpty(list)) {
            return R.success(new ArrayList<FlowPreviewVo>());
        }
        List<FlowPreviewVo> collect = list.stream().map(flowConfig -> {
            FlowPreviewVo flowPreviewVo = new FlowPreviewVo();
            BeanUtils.copyProperties(flowConfig, flowPreviewVo);
            return flowPreviewVo;
        }).collect(Collectors.toList());
        return R.success(collect);
    }

    //发起流程
    @Override
    public R<Long> submitFlow(SubmitFlowDto submitFlowDto, LoginUser currentUser) {
        log.debug("发起流程:{}", JSON.toJSONString(submitFlowDto));
        //根据工作流的编码查询所有节点
        List<FlowConfig> flowConfigList = flowConfigMapper.selectList(Wrappers.lambdaQuery(FlowConfig.class)
                .eq(FlowConfig::getWorkflowCode, submitFlowDto.getWorkflowCode())
                .orderByAsc(FlowConfig::getId));
        if (CollectionUtils.isEmpty(flowConfigList)) {
            return R.error("当前工作流没有配置节点");
        }
        //生成新的流程ID
        Long newProcessId = flowProcessMapper.getNewId();
        log.debug("新的流程ID:{}", newProcessId);
        LocalDateTime now = LocalDateTime.now();
        //新建流程信息表数据
        FlowProcess flowProcess = new FlowProcess();
        flowProcess.setId(newProcessId);
        flowProcess.setWorkflowCode(submitFlowDto.getWorkflowCode());
        flowProcess.setBusinessType(submitFlowDto.getBusinessType());
        flowProcess.setBusinessId(submitFlowDto.getBusinessId());
        flowProcess.setWorkflowStatus(FlowProcessStatusEnum.APPROVAL.getStatus());
        flowProcess.setSubmitUserId(submitFlowDto.getSubmitUserId());
        flowProcess.setSubmitUserName(submitFlowDto.getSubmitUserName());
        flowProcess.setSubmitTime(now);
        flowProcess.setCompanyId(submitFlowDto.getCompanyId());
        flowProcess.setCreateTime(now);
        flowProcess.setCreator(currentUser.getUsername());
        flowProcess.setCreatorId(currentUser.getUserId());
        //新建流程节点记录表数据
        List<FlowProcessNode> flowProcessNodeList = flowConfigList.stream().map(flowConfig -> {
            FlowProcessNode flowProcessNode = new FlowProcessNode();
            flowProcessNode.setNodeCode(flowConfig.getNodeCode());
            flowProcessNode.setNodeName(flowConfig.getNodeName());
            flowProcessNode.setProcessId(newProcessId);
            flowProcessNode.setCompanyId(flowProcess.getCompanyId());
            flowProcessNode.setCreateTime(now);
            flowProcessNode.setCreator(currentUser.getUsername());
            flowProcessNode.setCreatorId(currentUser.getUserId());
            flowProcessNode.setApplication("政府");
            flowProcessNode.setApproveRole(flowConfig.getApproveRole());
            //如果是起草端,则默认完成
            if (StringUtils.equals(flowConfig.getNodeCode(), WorkflowConstants.Draft)) {
                flowProcessNode.setApprovalUserId(submitFlowDto.getSubmitUserId());
                flowProcessNode.setApprovalUserName(submitFlowDto.getSubmitUserName());
                flowProcessNode.setStartTime(now);
                flowProcessNode.setApprovalTime(now);
                flowProcessNode.setNodeAction(FlowProcessNodeActionEnum.AGREE.getAction());
                flowProcessNode.setApprovalOpinion("提交");

                // 查询企业名称作为发起端的 application
                try {
                    CompanyInfo companyInfo = icompanyInfoService.getById(submitFlowDto.getCompanyId());
                    if (companyInfo != null && StringUtils.isNotBlank(companyInfo.getCompanyName())) {
                        flowProcessNode.setApplication(companyInfo.getCompanyName() + "(" + CompanyType.getText(companyInfo.getCompanyType()) + ")");
                    } else {
                        flowProcessNode.setApplication("车企");
                    }
                } catch (Exception e) {
                    log.error("查询企业信息失败", e);
                    flowProcessNode.setApplication("车企");
                }
            }
            return flowProcessNode;
        }).collect(Collectors.toList());
        //默认起草节点的下一个节点已经开始
        flowProcessNodeList.get(1).setStartTime(now);
        transactionTemplate.executeWithoutResult(status -> {
            flowProcessMapper.insert(flowProcess);
            flowProcessNodeMapper.insertList(flowProcessNodeList);
            log.debug("流程数据插入完成");
        });
        FlowProcessNode flowProcessNode = flowProcessNodeMapper.selectOne(Wrappers.lambdaQuery(FlowProcessNode.class)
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
    public R<Long> resubmitFlow(NodeApproveDto nodeApproveDto, LoginUser currentUser) {
        log.debug("重新提交退回状态的工作流:{}", JSON.toJSONString(nodeApproveDto));
        //再所有可审批的节点
        List<FlowProcessNode> flowProcessNodeList = flowProcessNodeMapper.selectList(Wrappers.lambdaQuery(FlowProcessNode.class)
                .eq(FlowProcessNode::getProcessId, nodeApproveDto.getProcessId())
                .isNull(FlowProcessNode::getApprovalTime)
                .orderByAsc(FlowProcessNode::getId));
        if (CollectionUtils.isEmpty(flowProcessNodeList)) {
            return R.error("当前流程没有可审批的节点,无法审批11");
        }
        //当前该审批的节点
        FlowProcessNode currentFlowProcessNode = flowProcessNodeList.get(0);
        if (!StringUtils.equals(currentFlowProcessNode.getNodeCode(), WorkflowConstants.Draft)) {
            return R.error("当前流程没有在起草节点,无法重新提交");
        }
        nodeApproveDto.setProcessNodeId(currentFlowProcessNode.getId());
        R<Void> voidR = nodeApprove(nodeApproveDto, null);
        if (voidR.isSuccess()) {
            return R.success(nodeApproveDto.getProcessId());
        }
        return R.error(voidR.getMsg());
    }

    //审批流程
    @Override
    public R<Void> nodeApprove(NodeApproveDto nodeApproveDto, LoginUser currentUser) {
        log.info("登录用户信息 {}", JSON.toJSONString(currentUser));
        //先查询流程
        FlowProcess flowProcess = flowProcessMapper.selectById(nodeApproveDto.getProcessId());
        if (flowProcess == null) {
            return R.error("流程ID[" + nodeApproveDto.getProcessId() + "]不存在");
        }

        // 审批类型为任务时 才判断
        if (Objects.equals(flowProcess.getBusinessType(), FlowBusinessTypeEnum.TASK.getBusinessType())
                && nodeApproveDto.getNodeAction().equals(FlowProcessNodeActionEnum.AGREE.getAction())) {
            // 判断是否有审批驳回的合规业务
            String busineCode = taskHgComplanyService.verificationTechByBusineCode(flowProcess.getBusinessId(), flowProcess.getCompanyId());
            if (StringUtils.isNotBlank(busineCode)) {
                return R.error("存在审批驳回的合规业务[" + busineCode + "]");
            }

            // 判断是否有审批驳回的合规技术
            String techCode = taskHgComplanyService.verificationTechByTaskCode(flowProcess.getBusinessId(), flowProcess.getCompanyId());
            if (StringUtils.isNotBlank(techCode)) {
                return R.error("存在审批驳回的合规技术[" + techCode + "]");
            }
        }

        //根据工作流的编码查询所有节点
        List<FlowConfig> flowConfigList = flowConfigMapper.selectList(Wrappers.lambdaQuery(FlowConfig.class)
                .eq(FlowConfig::getWorkflowCode, flowProcess.getWorkflowCode())
                .orderByAsc(FlowConfig::getId));
        //判断流程的状态是否可以审批
        Set<Integer> set = new HashSet<>(Arrays.asList(FlowProcessStatusEnum.APPROVAL.getStatus(), FlowProcessStatusEnum.RETURN.getStatus()));
        if (!set.contains(flowProcess.getWorkflowStatus())) {
            return R.error("当前流程状态为[" + flowProcess.getWorkflowStatus() + "],无法审批");
        }
        //再所有可审批的节点
        List<FlowProcessNode> flowProcessNodeList = flowProcessNodeMapper.selectList(Wrappers.lambdaQuery(FlowProcessNode.class)
                .eq(FlowProcessNode::getProcessId, nodeApproveDto.getProcessId())
                .isNull(FlowProcessNode::getApprovalTime)
                .orderByAsc(FlowProcessNode::getId));
        if (CollectionUtils.isEmpty(flowProcessNodeList)) {
            return R.error("当前流程没有可审批的节点,无法审批");
        }
        //当前该审批的节点
        FlowProcessNode currentFlowProcessNode = flowProcessNodeList.get(0);
        //判断当前节点与当前该审批的节点是否匹配
        if (!currentFlowProcessNode.getId().equals(nodeApproveDto.getProcessNodeId())) {
            return R.error("当前流程应审批的节点为[" + currentFlowProcessNode.getNodeName() + "],不匹配,无法审批");
        }
//        if (!currentFlowProcessNode.getApprovalUserId().equals(nodeApproveDto.getApprovalUserId())) {
//            return R.error("当前审批人不匹配");
//        }
        Set<String> currentRoleSet = Collections.emptySet();
        if (currentUser != null) {
            if (currentUser.getUser().getRoles() != null) {
                currentRoleSet = currentUser.getUser().getRoles().stream().map(SysRole::getRoleKey).filter(StringUtils::isNotBlank).collect(Collectors.toSet());
                log.debug("当前人的角色:{}", currentRoleSet);
            }

            if (currentUser.getAuthType() == AuthType.BASIC) {
                currentRoleSet = sysRoleService.selectRoleAll().stream().map(SysRole::getRoleKey).filter(StringUtils::isNotBlank).collect(Collectors.toSet());
            }
            if (!currentRoleSet.contains(currentFlowProcessNode.getApproveRole())) {
                return R.error("当前审批角色不匹配");
            }
        }
        //判断当前的审批节点是否是起草节点
        boolean draftFlag;
        if (StringUtils.equals(currentFlowProcessNode.getNodeCode(), WorkflowConstants.Draft)) {
            draftFlag = true;
        } else {
            draftFlag = false;
        }
        //判断审批动作
        FlowProcessNodeActionEnum flowNodeActionEnum = FlowProcessNodeActionEnum.getByAction(nodeApproveDto.getNodeAction());
        if (flowNodeActionEnum == null) {
            return R.error("无法识别动作[" + nodeApproveDto.getNodeAction() + "]");
        }
        //判断当前节点是否是最后一个节点
        FlowProcessNode endFlowProcessNode = flowProcessNodeList.get(flowProcessNodeList.size() - 1);
        if (endFlowProcessNode == null) {
            return R.error("流程异常,没有查询出最后一个节点");
        }
        //是否是最后一个节点
        boolean endNodeFlag;
        //获取下一个节点
        FlowProcessNode nextFlowProcessNode;
        if (endFlowProcessNode.getId().equals(nodeApproveDto.getProcessNodeId())) {
            endNodeFlag = true;
            nextFlowProcessNode = null;
        } else {
            endNodeFlag = false;
            nextFlowProcessNode = flowProcessNodeList.get(1);
        }
        log.debug("判断当前节点是否是最后一个节点:{}", endNodeFlag);
        log.debug("校验通过,开始审批:{}", JSON.toJSONString(nodeApproveDto));
        LocalDateTime now = LocalDateTime.now();
        //更新当前节点信息
        FlowProcessNode updateCurrent = new FlowProcessNode();
        updateCurrent.setId(currentFlowProcessNode.getId());
        updateCurrent.setApprovalTime(now);
        updateCurrent.setNodeCode(currentFlowProcessNode.getNodeCode());
        updateCurrent.setNodeName(currentFlowProcessNode.getNodeName());
        updateCurrent.setCompanyId(currentFlowProcessNode.getCompanyId());
        updateCurrent.setNodeAction(flowNodeActionEnum.getAction());
        updateCurrent.setApprovalOpinion(nodeApproveDto.getApprovalOpinion());
        updateCurrent.setApprovalUserId(nodeApproveDto.getApprovalUserId());
        updateCurrent.setApprovalUserName(nodeApproveDto.getApprovalUserName());
        updateCurrent.setTaskErrorReturnType(nodeApproveDto.getTaskErrorReturnType());
//        updateCurrent.setApplication("政府");
        if (currentUser != null) {
            updateCurrent.setUpdater(currentUser.getUsername());
            updateCurrent.setUpdaterId(currentUser.getUserId());
        }
        updateCurrent.setUpdateTime(now);
        //开始审批
        switch (flowNodeActionEnum) {
            //审批动作为同意时,则更新当前节点处理状态,如果不是最后一个节点,则更新下一个节点的审批开始时间,如果是最后一个节点,则更新流程的状态为完成
            case AGREE: {
                transactionTemplate.executeWithoutResult(status -> {
                    //如果是起草端,则默认完成
                    if (StringUtils.equals(updateCurrent.getNodeCode(), WorkflowConstants.Draft)) {
                        updateCurrent.setStartTime(now);
                        updateCurrent.setApprovalTime(now);
                        updateCurrent.setApprovalUserId(nodeApproveDto.getApprovalUserId());
                        updateCurrent.setApprovalUserName(nodeApproveDto.getApprovalUserName());
                        updateCurrent.setApprovalTime(now);
                        updateCurrent.setNodeAction(FlowProcessNodeActionEnum.AGREE.getAction());
                        CompanyInfo companyInfo = icompanyInfoService.getById(updateCurrent.getCompanyId());
                        if (companyInfo != null && StringUtils.isNotBlank(companyInfo.getCompanyName())) {
                            updateCurrent.setApplication(companyInfo.getCompanyName() + "(" + CompanyType.getText(companyInfo.getCompanyType()) + ")");
                        } else {
                            updateCurrent.setApplication("车企");
                        }
                        updateCurrent.setApprovalOpinion("提交");
                    }
                    flowProcessNodeMapper.updateById(updateCurrent);
                    //更新流程表状态
                    FlowProcess updateFlowProcess = new FlowProcess();
                    updateFlowProcess.setId(nodeApproveDto.getProcessId());

                    updateFlowProcess.setUpdateTime(now);
                    if (currentUser != null) {
                        updateFlowProcess.setUpdater(currentUser.getUsername());
                        updateFlowProcess.setUpdaterId(currentUser.getUserId());
                    }
                    if (draftFlag) {
                        //如果是起草节点
                        //新建流程节点记录表数据
                        List<FlowProcessNode> processNodeList = flowConfigList.stream()
                                .filter(f -> !StringUtils.equals(f.getNodeCode(), WorkflowConstants.Draft))
                                .map(flowConfig -> {
                                    FlowProcessNode flowProcessNode = new FlowProcessNode();
                                    flowProcessNode.setNodeCode(flowConfig.getNodeCode());
                                    flowProcessNode.setNodeName(flowConfig.getNodeName());
                                    flowProcessNode.setProcessId(nodeApproveDto.getProcessId());
                                    flowProcessNode.setCompanyId(flowProcess.getCompanyId());
                                    flowProcessNode.setCreateTime(now);
                                    flowProcessNode.setApplication("政府");
                                    flowProcessNode.setApproveRole(flowConfig.getApproveRole());
                                    if (currentUser != null) {
                                        flowProcessNode.setCreator(currentUser.getUsername());
                                        flowProcessNode.setCreatorId(currentUser.getUserId());
                                    }
                                    return flowProcessNode;
                                }).collect(Collectors.toList());
                        //默认起草节点的下一个节点已经开始
                        processNodeList.get(0).setStartTime(now);
                        //插入新的后续节点
                        flowProcessNodeMapper.insertList(processNodeList);
                        //更新流程的状态为审批中
                        updateFlowProcess.setWorkflowStatus(FlowProcessStatusEnum.APPROVAL.getStatus());
                    } else {
                        //如果不是起草节点
                        //更新下一个节点的审批开始时间
                        if (!endNodeFlag) {
                            FlowProcessNode updateNext = new FlowProcessNode();
                            updateNext.setId(nextFlowProcessNode.getId());
                            updateNext.setStartTime(now);
                            flowProcessNodeMapper.updateById(updateNext);
                            //更新流程的状态为审批中
                            updateFlowProcess.setWorkflowStatus(FlowProcessStatusEnum.APPROVAL.getStatus());
                        } else {
                            //更新流程的状态为完成
                            updateFlowProcess.setWorkflowStatus(FlowProcessStatusEnum.COMPLETE.getStatus());
                            updateFlowProcess.setEndTime(now);
                        }
                    }
                    flowProcessMapper.updateById(updateFlowProcess);
                });
                break;
            }
            //审批动作为拒绝时则,则更新当前节点处理状态,更新流程状态为退回,判断除该流程外是否还有其他未处理的节点,有则删除未处理的节点,并新增起草节点
            case RETURN: {
                transactionTemplate.executeWithoutResult(status -> {
                    flowProcessNodeMapper.updateById(updateCurrent);
                    if (!endNodeFlag) {
                        //删除未处理的节点
                        LambdaQueryWrapper<FlowProcessNode> deleteQW = Wrappers.lambdaQuery(FlowProcessNode.class)
                                .eq(FlowProcessNode::getProcessId, nodeApproveDto.getProcessId())
                                .isNull(FlowProcessNode::getApprovalTime)
                                .ne(FlowProcessNode::getId, nodeApproveDto.getProcessNodeId());
                        flowProcessNodeMapper.delete(deleteQW);
                    }
                    //查询起草
                    FlowConfig draftFlowConfig = flowConfigMapper.selectOne(Wrappers.lambdaQuery(FlowConfig.class)
                            .eq(FlowConfig::getWorkflowCode, flowProcess.getWorkflowCode())
                            .eq(FlowConfig::getNodeCode, WorkflowConstants.Draft)
                            .orderByAsc(FlowConfig::getId));
                    //新增起草节点
                    FlowProcessNode flowProcessNode = new FlowProcessNode();
                    flowProcessNode.setNodeCode(draftFlowConfig.getNodeCode());
                    flowProcessNode.setNodeName(draftFlowConfig.getNodeName());
                    flowProcessNode.setProcessId(flowProcess.getId());
                    flowProcessNode.setApprovalUserId(flowProcess.getSubmitUserId());
                    flowProcessNode.setApprovalUserName(flowProcess.getSubmitUserName());
                    flowProcessNode.setCompanyId(flowProcess.getCompanyId());
                    flowProcessNode.setStartTime(now);
                    flowProcessNode.setCreateTime(now);
                    if (currentUser != null) {
                        flowProcessNode.setCreator(currentUser.getUsername());
                        flowProcessNode.setCreatorId(currentUser.getUserId());
                    }
                    flowProcessNodeMapper.insert(flowProcessNode);
                    //更新流程表状态为已退回
                    FlowProcess updateFlowProcess = new FlowProcess();
                    updateFlowProcess.setId(nodeApproveDto.getProcessId());
                    updateFlowProcess.setWorkflowStatus(FlowProcessStatusEnum.RETURN.getStatus());
                    updateFlowProcess.setUpdateTime(now);
                    if (currentUser != null) {
                        updateFlowProcess.setUpdater(currentUser.getUsername());
                        updateFlowProcess.setUpdaterId(currentUser.getUserId());
                    }
                    flowProcessMapper.updateById(updateFlowProcess);
                });

                break;
            }
            default:
                throw new BusinessException("当前动作[" + flowNodeActionEnum.getAction() + "]无法处理");
        }
        log.debug("审批流程处理完成");

        // 只有当当前事务成功提交后，才会执行 notify
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    // 事务提交后，在异步线程中执行通知
                    CompletableFuture.runAsync(() -> {
                        try {
                            // 创建流程回调任务表
                            taskSchedulingInfoService.insertFlowProcess(nodeApproveDto.getProcessId(), nodeApproveDto.getProcessNodeId());
                            FlowProcessServiceImpl.this.notify(nodeApproveDto.getProcessId(), nodeApproveDto.getProcessNodeId());
                        } catch (Exception e) {
                            log.error("异步通知任务执行失败", e);
                        }
                    }, threadPoolTaskExecutor);
                }
            });
        } else {
            // 理论上不会走到这里，因为上面刚执行了 transactionTemplate
            // 为了防止极端情况，这里做一个兜底（如果不在事务中，直接异步执行）
            CompletableFuture.runAsync(() -> {
                notify(nodeApproveDto.getProcessId(), nodeApproveDto.getProcessNodeId());
            }, threadPoolTaskExecutor);
        }

        // ✅ 移除了 future.get()，接口无需阻塞等待通知完成，直接返回成功
        return R.success();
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
        List<FlowProcessNode> flowProcessNodeList = flowProcessNodeMapper.selectList(Wrappers.lambdaQuery(FlowProcessNode.class)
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
        log.info("流程信息 {}", JSON.toJSONString(flowProcess));
        if (flowProcess == null) {
            throw new BusinessException("流程ID[" + processId + "]不存在");
        }
        FlowProcessVoRes flowProcessVo = new FlowProcessVoRes();
        BeanUtils.copyProperties(flowProcess, flowProcessVo);
        //再查询所有节点
        List<FlowProcessNode> flowProcessNodeList = flowProcessNodeMapper.selectList(Wrappers.lambdaQuery(FlowProcessNode.class)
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

    //查询审批节点
    @Override
    public FlowProcessVo queryProcessNode(Long processId, Long processNodeId) {
        FlowProcessVo flowProcessVo = queryProcess(processId);
        Set<Long> collect = flowProcessVo.getProcessNodeList().stream().map(ProcessNodeVo::getId).collect(Collectors.toSet());
        if (!collect.contains(processNodeId)) {
            throw new BusinessException("节点id[" + processNodeId + "]和流程id[" + processId + "]不匹配");
        }
        FlowProcessNode flowProcessNode = flowProcessNodeMapper.selectOne(Wrappers.lambdaQuery(FlowProcessNode.class)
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

    @Override
    public Map<Long, CurrentNodeVo> queryActionButtonMap(Set<Long> processIdSet, LoginUser currentUser) {
        Map<Long, CurrentNodeVo> map = new HashMap<>();
        if (CollectionUtils.isEmpty(processIdSet)) {
            return map;
        }
        Set<String> currentRoleSet;
        if (currentUser.getUser() != null && CollectionUtils.isNotEmpty(currentUser.getUser().getRoles())) {
            currentRoleSet = currentUser.getUser().getRoles().stream().map(SysRole::getRoleKey).filter(StringUtils::isNotBlank).collect(Collectors.toSet());
            log.debug("当前人的角色:{}", currentRoleSet);
        } else if (currentUser.getUser() != null && currentUser.getAuthType() == AuthType.BASIC) {
            currentRoleSet = sysRoleService.selectRoleAll().stream().map(SysRole::getRoleKey).filter(StringUtils::isNotBlank).collect(Collectors.toSet());
        } else {
            currentRoleSet = new HashSet<>();
        }
        //再所有可审批的节点
        List<FlowProcessNode> flowProcessNodeList = flowProcessNodeMapper.selectList(Wrappers.lambdaQuery(FlowProcessNode.class)
                .in(FlowProcessNode::getProcessId, processIdSet)
                .isNull(FlowProcessNode::getApprovalTime)
                .orderByAsc(FlowProcessNode::getId));
        Map<Long, List<FlowProcessNode>> processNodeMap = flowProcessNodeList.stream().collect(Collectors.groupingBy(FlowProcessNode::getProcessId));
        processIdSet.forEach(processId -> {
            if (processNodeMap.containsKey(processId)) {
                List<FlowProcessNode> nodeList = processNodeMap.get(processId);
                //当前该审批的节点
                FlowProcessNode currentFlowProcessNode = nodeList.get(0);
                CurrentNodeVo currentNode = new CurrentNodeVo();
                BeanUtils.copyProperties(currentFlowProcessNode, currentNode);
                if (!StringUtils.equals(currentFlowProcessNode.getNodeCode(), WorkflowConstants.Draft) && currentRoleSet.contains(currentFlowProcessNode.getApproveRole())) {
                    List<NodeButtonVo> actionButtonList = NodeButtonVo.getNodeButtonVoList(FlowProcessNodeActionEnum.AGREE, FlowProcessNodeActionEnum.RETURN);
                    currentNode.setActionButtonList(actionButtonList);
                    map.put(processId, currentNode);
                }
            }
        });
        return map;
    }

    @Override
    public String getReturnReason(Long processId) {
        //再所有可审批的节点
        FlowProcessNode flowProcessNode = flowProcessNodeMapper.selectOne(Wrappers.lambdaQuery(FlowProcessNode.class)
                .eq(FlowProcessNode::getProcessId, processId)
                .eq(FlowProcessNode::getNodeAction, FlowProcessNodeActionEnum.RETURN.getAction())
                .orderByDesc(FlowProcessNode::getId));
        if (flowProcessNode != null) {
            return flowProcessNode.getApprovalOpinion();
        } else {
            return null;
        }
    }

    @Override
    public WaitApproveStatisticsVo waitApproveStatistics() {
        WaitApproveStatisticsVo waitApproveStatisticsVo = new WaitApproveStatisticsVo();
        List<QueryDataDto> queryDataDtoList = flowProcessMapper.queryFlowBusinessType();
        // 统计任务待处理数量
        Integer taskCount = taskInfoMapper.selectCount(Wrappers.lambdaQuery(TaskInfo.class)
                .eq(TaskInfo::getTaskProcessStatus, FlowProcessStatusEnum.APPROVAL.getStatus())
                .eq(TaskInfo::getIsDel, DeleteStatus.ACTIVE.getIntCode())
                .eq(TaskInfo::getDeleteFlag, 1));
        // 统计企业资质待处理数量
        Integer companyZZCount = companyAptitudeMapper.selectCount(Wrappers.lambdaQuery(CompanyAptitude.class)
                .eq(CompanyAptitude::getFlowProcessStatus, FlowProcessStatusEnum.APPROVAL.getStatus())
                .eq(CompanyAptitude::getIsDel, DeleteStatus.ACTIVE.getIntCode()));
        // 统计合规业务待处理数量
        Integer bussinsCount = businessMapper.selectCount(Wrappers.lambdaQuery(ComplianceBusiness.class)
                .eq(ComplianceBusiness::getProcessStatus, FlowProcessStatusEnum.APPROVAL.getStatus())
                .eq(ComplianceBusiness::getIsDel, DeleteStatus.ACTIVE.getIntCode()));
        // 统计合规技术待处理数量
        Integer techCount = technologyMapper.selectCount(Wrappers.lambdaQuery(ComplianceTechnology.class)
                .eq(ComplianceTechnology::getProcessStatus, FlowProcessStatusEnum.APPROVAL.getStatus())
                .eq(ComplianceTechnology::getIsDel, DeleteStatus.ACTIVE.getIntCode()));
        Map<String, Integer> map = queryDataDtoList.stream().collect(Collectors.toMap(QueryDataDto::getKey, q -> Integer.valueOf(q.getValueOne())));
        Arrays.stream(FlowBusinessTypeEnum.values()).forEach(flowBusinessTypeEnum -> {
            int count = 0;
            if (map.containsKey(flowBusinessTypeEnum.getBusinessType())) {
                count = map.get(flowBusinessTypeEnum.getBusinessType());
            }
            switch (flowBusinessTypeEnum) {
                case ELECTRONIC_FENCE: {
                    waitApproveStatisticsVo.setElectronicFenceCount(count);
                    break;
                }
                case COMPANY: {
                    waitApproveStatisticsVo.setCompanyCount(count);
                    break;
                }
                case COMPANYZZ: {
                    waitApproveStatisticsVo.setCompanyCount(companyZZCount);
                    break;
                }
                case TASK: {
                    waitApproveStatisticsVo.setTaskCount(taskCount);
                    break;
                }
                case HGTECH: {
                    waitApproveStatisticsVo.setTechCount(techCount);
                    break;
                }
                case HGBUSINESS: {
                    waitApproveStatisticsVo.setBussinsCount(bussinsCount);
                    break;
                }
                default:
                    log.debug("无法识别类型");
                    break;
            }
        });

        return waitApproveStatisticsVo;
    }

    @Override
    public List<MonthFlowApproveVo> queryMonthFlowApproveList(Integer year) {
        List<QueryDataCountDto> queryDataDtoList = flowProcessMapper.queryMonthFlowList(year);
        Map<Integer, Map<String, Integer>> map = queryDataDtoList.stream().collect(Collectors.groupingBy(QueryDataCountDto::getKey, Collectors.toMap(QueryDataCountDto::getValueOne, q -> Integer.valueOf(q.getValueTwo()))));
        List<MonthFlowApproveVo> list = IntStream.rangeClosed(1, 12).mapToObj(month -> {
            MonthFlowApproveVo monthFlowApproveVo = new MonthFlowApproveVo();
            monthFlowApproveVo.setMonth(month);
            Map<String, Integer> dataMap;
            if (map.containsKey(month)) {
                dataMap = map.get(month);
            } else {
                dataMap = new HashMap<>();
            }
            WaitApproveStatisticsVo waitApproveStatisticsVo = new WaitApproveStatisticsVo();
            Arrays.stream(FlowBusinessTypeEnum.values()).forEach(flowBusinessTypeEnum -> {
                int count = 0;
                if (dataMap.containsKey(flowBusinessTypeEnum.getBusinessType())) {
                    count = dataMap.get(flowBusinessTypeEnum.getBusinessType());
                }
                switch (flowBusinessTypeEnum) {
                    case ELECTRONIC_FENCE: {
                        waitApproveStatisticsVo.setElectronicFenceCount(count);
                        break;
                    }
                    case COMPANY: {
                        waitApproveStatisticsVo.setCompanyCount(count);
                        break;
                    }
                    case TASK: {
                        waitApproveStatisticsVo.setTaskCount(count);
                        break;
                    }
                    case HGTECH: {
                        waitApproveStatisticsVo.setTechCount(count);
                        break;
                    }
                    case HGBUSINESS: {
                        waitApproveStatisticsVo.setBussinsCount(count);
                        break;
                    }
                    case COMPANYZZ: {
                        waitApproveStatisticsVo.setZzBussinsCount(count);
                        break;
                    }
                    case QYJS: {
                        waitApproveStatisticsVo.setQyjsCount(count);
                        break;
                    }
                    case SUBJECT: {
                        waitApproveStatisticsVo.setSubjectCount(count);
                        break;
                    }
                    case TRAINING: {
                        waitApproveStatisticsVo.setTrainingCount(count);
                        break;
                    }
                    default:
                        //log.debug("无法识别类型");
                        break;
                }
            });
            // 企业资质 合规商资质合并一下
            waitApproveStatisticsVo.setCompanyCount(waitApproveStatisticsVo.getCompanyCount() + waitApproveStatisticsVo.getZzBussinsCount());
            monthFlowApproveVo.setWaitApproveStatisticsVo(waitApproveStatisticsVo);
            return monthFlowApproveVo;
        }).collect(Collectors.toList());
        return list;
    }


    /**
     * 通知接口
     *
     * @param processId     流程ID
     * @param processNodeId 流程节点ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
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
                    TaskInfo taskInfo = taskInfoMapper.selectOne(Wrappers.lambdaQuery(TaskInfo.class)
                            .eq(TaskInfo::getTaskCode, approveNotifyReq.getBusinessId())
                            .last("limit 1"));
                    if(Objects.nonNull(taskInfo)){
                        taskInfo.setTaskProcessStatus(approveNotifyReq.getFenceProcessStatus());
                        taskInfo.setUpdateTime(LocalDateTime.now());
                        taskInfoMapper.updateById(taskInfo);
                    }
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
            case QYBZ_FINAL: {
                log.debug("开始回调");
                try {
                    CompanyInfoContext.setCompanyInfo(companyInfo);
                    R<Void> voidR = enterpriseStandardClient.approveFinalNotify(approveNotifyReq);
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
    public List<FlowOperationRecordVo> queryFullProcessRecords(Long processId) {
        // 1. 查询流程基本信息
        FlowProcess flowProcess = flowProcessMapper.selectById(processId);
        if (flowProcess == null) {
            throw new BusinessException("流程ID[" + processId + "]不存在");
        }

        // 2. 查询所有节点记录
        List<FlowProcessNode> nodeList = flowProcessNodeMapper.selectList(
                Wrappers.lambdaQuery(FlowProcessNode.class)
                        .eq(FlowProcessNode::getProcessId, processId)
                        .orderByAsc(FlowProcessNode::getId)
        );

        // 3. 转换数据
        List<FlowOperationRecordVo> records = new ArrayList<>();

        // 添加节点操作记录
        nodeList.stream().filter(node -> Objects.nonNull(node.getNodeAction())).forEachOrdered(node -> {
            FlowOperationRecordVo record = new FlowOperationRecordVo();
            record.setProcessId(processId);
            record.setBusinessType(flowProcess.getBusinessType());
            record.setBusinessId(flowProcess.getBusinessId());
            record.setNodeName(node.getNodeName());
            record.setOperationType(node.getApprovalOpinion());
            record.setOperationTime(node.getApprovalTime() != null ? node.getApprovalTime() : node.getStartTime());
            record.setApplication(node.getApplication());
            record.setOperatorId(node.getApprovalUserId());
            record.setOperatorName(node.getApprovalUserName());
            record.setApproveRole(node.getApproveRole());
            record.setNodeAction(node.getNodeAction());
            record.setApprovalOpinion(node.getApprovalOpinion());
            record.setWorkflowStatus(flowProcess.getWorkflowStatus());
            records.add(record);
        });

        return records;
    }
}
