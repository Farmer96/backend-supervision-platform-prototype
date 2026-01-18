package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.ProcessStatus;
import io.boot.fast.common.enums.TaskStatusEnum;
import io.boot.fast.dao.domain.dto.ComplianceTechnologyDto;
import io.boot.fast.dao.domain.entity.*;
import io.boot.fast.dao.domain.vo.workflow.CurrentNodeVo;
import io.boot.fast.dao.mapper.ComplianceTechnologyMapper;
import io.boot.fast.services.domain.converter.ComplianceTechnologyConverter;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.domain.res.ComplianceTechnologyRes;
import io.boot.fast.services.feign.CompanyInfoContext;
import io.boot.fast.services.feign.client.CompanyTaskInfoClient;
import io.boot.fast.services.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ComplianceTechnologyServiceImpl extends ServiceImpl<ComplianceTechnologyMapper, ComplianceTechnology> implements IComplianceTechnologyService{
    @Autowired
    private ComplianceTechnologyMapper technologyMapper;
    @Autowired
    private IFlowProcessService iFlowProcessService;

    @Autowired
    private IBusinessTechnologyServer businessTechnologyServer;

    @Autowired
    private IComplianceBusinessService complianceBusinessService;

    @Autowired
    private ITaskHgComplanyService taskHgComplanyService;

    @Autowired
    private CompanyTaskInfoClient companyTaskInfoClient;

    @Autowired
    private ICompanyInfoService icompanyInfoService;

    @Autowired
    private TaskInfoServiceImpl iTaskInfoService;

    @Override
    public List<ComplianceTechnology> selectList(ComplianceTechnologyDto technologDto,LoginUser currentUser)
    {
        List<ComplianceTechnology> reslist = technologyMapper.selectList(getQW(technologDto));
        for(ComplianceTechnology item : reslist)
        {
            Set<Long> processIdSet = new HashSet<>(Arrays.asList(item.getProcessId()));
            Map<Long, CurrentNodeVo> actionButtonMap = iFlowProcessService.queryActionButtonMap(processIdSet, currentUser);
            if (actionButtonMap.containsKey(item.getProcessId())) {
                item.setCurrentNode(actionButtonMap.get(item.getProcessId()));
            }
        }
        return reslist;
    }

    @Override
    public ComplianceTechnology detailsById(Long id,LoginUser currentUser)
    {
        ComplianceTechnology resitem = technologyMapper.selectById(id);
        if(null != resitem)
        {
            Set<Long> processIdSet = new HashSet<>(Arrays.asList(resitem.getProcessId()));
            Map<Long, CurrentNodeVo> actionButtonMap = iFlowProcessService.queryActionButtonMap(processIdSet, currentUser);
            if (actionButtonMap.containsKey(resitem.getProcessId())) {
                resitem.setCurrentNode(actionButtonMap.get(resitem.getProcessId()));
            }
            // 查询流程信息
            if (resitem.getProcessId() != null) {
                resitem.setFlowProcessVo(iFlowProcessService.queryProcess(resitem.getProcessId()));
            }
        }
        return resitem;
    }

    @Override
    public ComplianceTechnology detailsByTechCode(String techCode,LoginUser currentUser)
    {
        if(null == techCode) return null;
        ComplianceTechnology resitem = technologyMapper.selectOne(Wrappers.lambdaQuery(ComplianceTechnology.class)
        .eq(techCode != null, ComplianceTechnology::getTechCode, techCode));
        if(null != resitem)
        {
            Set<Long> processIdSet = new HashSet<>(Arrays.asList(resitem.getProcessId()));
            Map<Long, CurrentNodeVo> actionButtonMap = iFlowProcessService.queryActionButtonMap(processIdSet, currentUser);
            if (actionButtonMap.containsKey(resitem.getProcessId())) {
                resitem.setCurrentNode(actionButtonMap.get(resitem.getProcessId()));
            }
        }
        return resitem;
    }

    @Override
    public List<ComplianceTechnology> selectListBusinessCode(String businessCode){
        return technologyMapper.selectListBusinessCode(businessCode);
    }

    @Override
    public R<ComplianceTechnology> insert(ComplianceTechnology technolog)
    {
        int insert = technologyMapper.insert(technolog);
        if (insert > 0) {
            return R.success();
        } else {
            return R.error("新增失败");
        }
    }

    @Override
    public R<ComplianceTechnology> update(ComplianceTechnology technolog)
    {
        int update = technologyMapper.updateById(technolog);
        if (update > 0) {
            return R.success();
        } else {
            return R.error("新增失败");
        }
    }

    @Override
    public R<Void> deleteByIds(Long[] ids,  LoginUser loginUser)
    {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id列表不能为空");
        }
        List<ComplianceTechnology> technologyList = new ArrayList<>();
        for(Long id : ids)
        {
            ComplianceTechnology item = technologyMapper.selectById(id);
            if(null != item)
            {
                item.setProcessStatus(ProcessStatus.SQBH.getCode());
                technologyList.add(item);
                // 回退合规业务状态
                List<BusinessTechnology> businessTechnologylist = businessTechnologyServer.detailsByTechCode(item.getTechCode());
                if (businessTechnologylist != null && !businessTechnologylist.isEmpty()) {
                    for (BusinessTechnology businessTechnology: businessTechnologylist){
                        ComplianceBusiness complianceBusiness = new ComplianceBusiness();
                        complianceBusiness.setProcessStatus(ProcessStatus.SQBH.getCode());
                        complianceBusinessService.update(complianceBusiness,Wrappers.lambdaQuery(ComplianceBusiness.class)
                                .eq(ComplianceBusiness::getBusinessCode, businessTechnology.getBusinessCode()));
                        //中断采集任务
                        List<TaskHgComplany> hgComplanyList = taskHgComplanyService.getTaskHgByBusineCode(businessTechnology.getBusinessCode(),null);
                        if(hgComplanyList != null && !hgComplanyList.isEmpty()) {
                            try {
                                CompanyInfo companyInfo = icompanyInfoService.getById(hgComplanyList.get(0).getCompanyId());
                                CompanyInfoContext.setCompanyInfo(companyInfo);
                                // 查询任务信息
                                for (TaskHgComplany taskHgComplany:hgComplanyList) {
                                    // 回退任务审批状态
                                    TaskInfo updateTaskInfo = new TaskInfo();
                                    updateTaskInfo.setTaskProcessStatus(ProcessStatus.SQBH.getCode());
                                    iTaskInfoService.update(updateTaskInfo,Wrappers.lambdaQuery(TaskInfo.class)
                                            .eq(TaskInfo::getTaskCode, taskHgComplany.getTaskCode()));
                                    //调用中断任务接口
                                    iTaskInfoService.updateTaskStatus(companyInfo.getId(),taskHgComplany.getTaskCode(),"合规技术删除关闭相关任务",TaskStatusEnum.PAUSE.getStatus(),loginUser);
                                }
                            } finally {
                                CompanyInfoContext.removeCompanyInfo();
                            }
                        }
                    }
                }
            }
        }
        this.updateBatchById(technologyList);
        return R.success();

    }

    @Override
    public Boolean deleteByTechnologyCode(String technology, LoginUser loginUser) {
        Long companyId = loginUser.getCompanyId();
        if (technology == null) return null;
        ComplianceTechnology item = technologyMapper.selectOne(Wrappers.lambdaQuery(ComplianceTechnology.class)
                .eq(companyId != null, ComplianceTechnology::getCompanyId, companyId)
                .eq(ComplianceTechnology::getTechCode, technology)
        );
        if (null == item) return false;
        // 回退技术审批流程状态
        item.setProcessStatus(ProcessStatus.SQBH.getCode());
        technologyMapper.updateById(item);
        // 回退合规业务状态
        List<BusinessTechnology> businessTechnologylist = businessTechnologyServer.detailsByTechCode(item.getTechCode());
        if (businessTechnologylist != null && !businessTechnologylist.isEmpty()) {
            for (BusinessTechnology businessTechnology : businessTechnologylist) {
                //回退技术审批状态
                ComplianceBusiness complianceBusiness = new ComplianceBusiness();
                complianceBusiness.setProcessStatus(ProcessStatus.SQBH.getCode());
                complianceBusinessService.update(complianceBusiness, Wrappers.lambdaQuery(ComplianceBusiness.class)
                        .eq(ComplianceBusiness::getBusinessCode, businessTechnology.getBusinessCode()));
                //中断采集任务
                List<TaskHgComplany> hgComplanyList = taskHgComplanyService.getTaskHgByBusineCode(businessTechnology.getBusinessCode(), null);
                if (hgComplanyList != null && !hgComplanyList.isEmpty()) {
                    try {
                        CompanyInfo companyInfo = icompanyInfoService.getById(hgComplanyList.get(0).getCompanyId());
                        CompanyInfoContext.setCompanyInfo(companyInfo);
                        // 查询任务信息
                        for (TaskHgComplany taskHgComplany : hgComplanyList) {
                            // 回退任务审批状态
                            TaskInfo updateTaskInfo = new TaskInfo();
                            updateTaskInfo.setTaskProcessStatus(ProcessStatus.SQBH.getCode());
                            iTaskInfoService.update(updateTaskInfo, Wrappers.lambdaQuery(TaskInfo.class)
                                    .eq(TaskInfo::getTaskCode, taskHgComplany.getTaskCode()));
                            //调用中断任务接口

                            iTaskInfoService.updateTaskStatus(companyInfo.getId(), taskHgComplany.getTaskCode(), "合规技术删除关闭相关任务", TaskStatusEnum.PAUSE.getStatus(), loginUser);
                        }
                    } finally {
                        CompanyInfoContext.removeCompanyInfo();
                    }

                }
            }
        }


        return true;
    }

    @Override
    public  Boolean isVerificationTaskRun(String technology,Long companyId)
    {
        // 合规技术关联任务数据
       Integer count = taskHgComplanyService.getTaskInfoCount(null, technology, companyId, TaskStatusEnum.PERFORMED.getStatus());
       return count > 0;
    }

    @Override
    public Boolean isUsedTaskStatus(String techCode,Long companyId)
    {
        // 合规业务关联任务数据
        Integer count = taskHgComplanyService.getTaskInfoCount(null, techCode, companyId, null);
        return count > 0;
    }

    @Override
    public String getTaskInfoByBusinessCodeAndCompanyId(String technology, Long companyId) {
        List<TaskInfo> taskInfoList = taskHgComplanyService.getTaskInfoBybusineCodeqAndTechCode(
                null, technology, companyId, TaskStatusEnum.PERFORMED.getStatus()
        );

        if (taskInfoList == null || taskInfoList.isEmpty()) {
            return "";
        }

        StringBuilder taskNameBuilder = new StringBuilder();
        for (TaskInfo taskInfo : taskInfoList) {
            taskNameBuilder.append(taskInfo.getTaskName()).append("任务在进行中,");
        }

        // 删除最后一个多余的逗号
        taskNameBuilder.deleteCharAt(taskNameBuilder.length() - 1);
        return taskNameBuilder.toString();
    }

    @Override
    public R<Boolean> technologyPush(ComplianceTechnology technolog)
    {
        int i = 0;
        ComplianceTechnology finditem = technologyMapper.selectOne(Wrappers.lambdaQuery(ComplianceTechnology.class)
                .eq(ComplianceTechnology::getTechCode, technolog.getTechCode())
                .last("limit 1"));
        if(null == finditem)
        {
            //创建
            technolog.setCreateTime(LocalDateTime.now());
            i = technologyMapper.insert(technolog);
        }
        else
        {
            //更新
            technolog.setId(finditem.getId());
            technolog.setUpdateTime(LocalDateTime.now());
            i = technologyMapper.updateById(technolog);
        }
        if (i > 0) {
            return R.success(true);
        } else {
            return R.error("失败");
        }
    }

    /**
     * 根据异常任务中的taskprocessid列表查询任务当前流程详情
     *
     * @return List<ComplianceTechnologyRes>
     */
    @Override
    public List<ComplianceTechnologyRes> selectProcessByIds(List<Long> processIds, LoginUser currentUser) {
        if (CollectionUtils.isEmpty(processIds)) {
            return Collections.emptyList();
        }

        Set<Long> distinctProcessIds = processIds.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // 1. 查询合规技术数据
        List<ComplianceTechnology> technologyList = technologyMapper.selectList(
                Wrappers.lambdaQuery(ComplianceTechnology.class)
                        .in(ComplianceTechnology::getProcessId, distinctProcessIds)
        );

        if (CollectionUtils.isEmpty(technologyList)) {
            return Collections.emptyList();
        }

        List<ComplianceTechnologyRes> technologyResList = ComplianceTechnologyConverter.INSTANCE.entitiesToResList(technologyList);

        // 3. 异步获取流程节点信息
        Set<Long> existingProcessIds = technologyResList.stream()
                .map(ComplianceTechnologyRes::getProcessId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        if (!existingProcessIds.isEmpty()) {
            CompletableFuture<Map<Long, CurrentNodeVo>> actionButtonFuture = CompletableFuture.supplyAsync(() ->
                    iFlowProcessService.queryActionButtonMap(existingProcessIds, currentUser)
            );

            try {
                Map<Long, CurrentNodeVo> actionButtonMap = actionButtonFuture.get(5, TimeUnit.SECONDS);

                // 设置当前节点信息
                technologyResList.forEach(item -> {
                    if (item.getProcessId() != null) {
                        CurrentNodeVo currentNode = actionButtonMap.get(item.getProcessId());
                        if (currentNode != null) {
                            item.setCurrentNode(currentNode);
                        }
                    }
                });
            } catch (Exception e) {
                log.warn("获取流程节点信息超时或失败，继续返回基础数据", e);
            }
        }

        return technologyResList;
    }

    /**
     * 构建查询参数
     *
     * @param technologDto
     * @return
     */
    private LambdaQueryWrapper<ComplianceTechnology> getQW(ComplianceTechnologyDto technologDto) {
        if (technologDto == null) {
            technologDto = new ComplianceTechnologyDto();
        }
        LambdaQueryWrapper<ComplianceTechnology> lambdaQueryWrapper = Wrappers.lambdaQuery(ComplianceTechnology.class)
                .eq(technologDto.getId() != null, ComplianceTechnology::getId, technologDto.getId())
                .eq(technologDto.getCompanyId() != null, ComplianceTechnology::getCompanyId, technologDto.getCompanyId())
                .eq(technologDto.getTechType() != null, ComplianceTechnology::getTechType, technologDto.getTechType())
                .eq(technologDto.getTechCode() != null, ComplianceTechnology::getTechCode, technologDto.getTechCode())
                .like(technologDto.getRange() != null, ComplianceTechnology::getRange, technologDto.getRange())
                .eq(technologDto.getAptitudeCode() != null, ComplianceTechnology::getAptitudeCode, technologDto.getAptitudeCode())
                .eq(technologDto.getTaskSonCode() != null, ComplianceTechnology::getTaskSonCode, technologDto.getTaskSonCode())
                .eq(technologDto.getStatus() != null, ComplianceTechnology::getProcessStatus, technologDto.getStatus())
                .gt(technologDto.getQueryStartTime() != null, ComplianceTechnology::getCreateTime,technologDto.getQueryStartTime())
                .lt(technologDto.getQueryEndTime() != null, ComplianceTechnology::getCreateTime,technologDto.getQueryEndTime())
                .gt(technologDto.getApprovalTimeStart() != null, ComplianceTechnology::getProstartTime,technologDto.getApprovalTimeStart())
                .lt(technologDto.getApprovalTimeEnd() != null, ComplianceTechnology::getProstartTime,technologDto.getApprovalTimeEnd())
                .orderByAsc(ComplianceTechnology::getProcessStatus)
                .orderByDesc(ComplianceTechnology::getId);
        return lambdaQueryWrapper;
    }
}
