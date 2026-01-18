package io.boot.fast.services.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.government.model.req.AddTaskHgComplanyReq;
import io.boot.fast.common.enums.FlowProcessNodeActionEnum;
import io.boot.fast.common.enums.FlowProcessStatusEnum;
import io.boot.fast.common.enums.ProcessStatus;
import io.boot.fast.dao.domain.dto.ComplianceBusinessDto;
import io.boot.fast.dao.domain.dto.ComplianceTechnologyDto;
import io.boot.fast.dao.domain.dto.workflow.NodeApproveDto;
import io.boot.fast.dao.domain.entity.ComplianceBusiness;
import io.boot.fast.dao.domain.entity.ComplianceTechnology;
import io.boot.fast.dao.domain.entity.TaskHgComplany;
import io.boot.fast.dao.domain.entity.TaskInfo;
import io.boot.fast.dao.mapper.TaskHgComplanyMapper;
import io.boot.fast.services.helper.SecurityUtils;
import io.boot.fast.services.service.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TaskHgComplanyServiceImpl extends ServiceImpl<TaskHgComplanyMapper, TaskHgComplany> implements ITaskHgComplanyService{

    @Autowired
    private TaskHgComplanyMapper taskHgComplanyMapper;
    @Autowired
    private TransactionTemplate transactionTemplate;

    @Autowired
    IComplianceTechnologyService iComplianceTechnologyService;

    @Autowired
    IComplianceBusinessService iComplianceBusinessService;

    @Autowired
    IFlowCustomProcessService iFlowCustomProcessService;

    @Autowired
    private IFlowProcessService iFlowProcessService;

    @Autowired
    private ITaskInfoService iTaskInfoService;

    @Override
    public List<TaskHgComplany> getTaskFileByTaskId(Long taskId,Long complayId)
    {
        List<TaskHgComplany> reslist = taskHgComplanyMapper.selectList(Wrappers.lambdaQuery(TaskHgComplany.class)
                .eq(taskId != null, TaskHgComplany::getTaskId, taskId)
                .eq(complayId != null, TaskHgComplany::getCompanyId, complayId).orderByAsc(TaskHgComplany::getId));
        return reslist;
    }

    @Override
    public void deleteByTaskId(Long taskId)
    {

    }

    @Override
    public List<TaskHgComplany> getTaskHgByTaskCode(String taskCode,Long complayId)
    {
        List<TaskHgComplany> reslist = taskHgComplanyMapper.selectList(Wrappers.lambdaQuery(TaskHgComplany.class)
                .eq(taskCode != null, TaskHgComplany::getTaskCode, taskCode)
                .eq(complayId != null, TaskHgComplany::getCompanyId, complayId));
        return reslist;
    }

    @Override
    public String verificationTechByTaskCode(String taskCode, Long complayId) {
        // 1. 参数校验
        if (taskCode == null || complayId == null) {
            return "";
        }

        // 2. 查询关联列表
        List<TaskHgComplany> reslist = taskHgComplanyMapper.selectList(
                Wrappers.lambdaQuery(TaskHgComplany.class)
                        .eq(TaskHgComplany::getTaskCode, taskCode)
                        .eq(TaskHgComplany::getCompanyId, complayId)
        );

        // 3. 使用 Stream 处理循环逻辑
        return reslist.stream()
                .map(hgComplany -> {
                    // 调用服务查询详情 (这里还是 N+1，但代码更简洁)
                    return iComplianceTechnologyService.detailsByTechCode(hgComplany.getComplanyTechCode(), SecurityUtils.getLoginUser());
                })
                .filter(Objects::nonNull) // 过滤掉查询结果为 null 的情况
                .filter(technology -> FlowProcessStatusEnum.RETURN.getStatus().equals(technology.getProcessStatus()))
                .map(ComplianceTechnology::getTechCode)
                .collect(Collectors.joining(",")); // 自动拼接，无需手动处理逗号
    }

    @Override
    public String verificationTechByBusineCode(String taskCode, Long complayId) {
        // 1. 参数校验
        if (taskCode == null || complayId == null) {
            return "";
        }

        // 2. 获取任务详情
        TaskInfo taskInfo = iTaskInfoService.detailsByTaskCode(taskCode);
        if (taskInfo == null || StringUtils.isBlank(taskInfo.getTaskHgBusinessName())) {
            return "";
        }

        // 3. 拆分业务编码
        String[] businessCodeArray = taskInfo.getTaskHgBusinessName().split(",");

        // 4. 用于存储符合条件的编码
        List<String> validCodes = new ArrayList<>();

        // 5. 循环处理
        for (String code : businessCodeArray) {
            String trimmedCode = code.trim(); // 去除空格

            // 跳过空字符串
            if (trimmedCode.isEmpty()) {
                continue;
            }

            // 调用服务查询详情 (N+1 问题依然存在，但这是当前约束下的最优解)
            ComplianceBusiness business = iComplianceBusinessService.detailsByBusinessCode(trimmedCode, SecurityUtils.getLoginUser());

            // 非空判断 + 状态判断
            if (business != null) {
                // 注意：这里假设是比较状态码。请根据实际字段调整。
                // 原代码直接拿对象和状态码 equals 是错误的。
                if (FlowProcessStatusEnum.RETURN.getStatus().equals(business.getProcessStatus())) {
                    validCodes.add(business.getBusinessCode());
                }
            }
        }

        // 6. 拼接结果
        // 使用 StringJoiner 或者直接用 StringUtils.join (如果项目中有 commons-lang3)
        // 这里展示不依赖第三方工具的写法：
        if (validCodes.isEmpty()) {
            return "";
        }

        // 使用逗号拼接
        return String.join(",", validCodes);
    }

    @Override
    public List<TaskHgComplany> getTaskHgByBusineCode(String busineCode,Long complayId)
    {
        List<TaskHgComplany> reslist = taskHgComplanyMapper.selectList(Wrappers.lambdaQuery(TaskHgComplany.class)
                .eq(busineCode != null, TaskHgComplany::getComplanyBusineCode, busineCode)
                .eq(complayId != null, TaskHgComplany::getCompanyId, complayId));
        return reslist;
    }

    @Override
    public Integer getTaskInfoCount(String busineCode, String techCode, Long companyId, Integer status)
    {
        return taskHgComplanyMapper.getTaskInfoCount(busineCode, techCode, companyId, status);
    }

    @Override
    public List<TaskInfo> getTaskInfoBybusineCodeqAndTechCode(String busineCode, String techCode, Long companyId, Integer status)
    {
        return taskHgComplanyMapper.getTaskInfoBybusineCodeqAndTechCode(busineCode, techCode, companyId, status);
    }

    /**
     * 批量保存和更新任务合规单位表数据
     *
     * @param taskId       围栏编码
     * @param taskFileList 需要保存的合规单位表数据表
     * @return
     */
    @Override
    public void insertAndUpdate(Long taskId, String taskCode, List<AddTaskHgComplanyReq> taskComplanyList)
    {
        log.debug("批量保存和更新任务子类表数据,taskId:{},taskSonList:{}", taskId, JSON.toJSONString(taskComplanyList));
        if (CollectionUtils.isEmpty(taskComplanyList)) {
            taskComplanyList = new ArrayList<>();
        }
        List<TaskHgComplany> addList = taskComplanyList.stream().map(addTaskSonReq -> {
            TaskHgComplany addTaskComplany = new TaskHgComplany();
            BeanUtils.copyProperties(addTaskSonReq, addTaskComplany);
            addTaskComplany.setTaskId(taskId);
            addTaskComplany.setTaskCode(taskCode);
            addTaskComplany.setCreateTime(LocalDateTime.now());
            // 查询 流程数据 技术数据
            ComplianceTechnologyDto technologyDto = new ComplianceTechnologyDto();
            technologyDto.setTechCode(addTaskSonReq.getComplanyTechCode());
            technologyDto.setProcessStatus(ProcessStatus.SQZ.getCode());
            List<ComplianceTechnology> reslist = iComplianceTechnologyService.selectList(technologyDto, SecurityUtils.getLoginUser());
            if (SecurityUtils.getLoginUser().getUser() != null) {
                if (CollectionUtils.isNotEmpty(reslist)) {
                    // 自动发起审批
                    for (ComplianceTechnology technology: reslist){
                        log.info("合规技术开始审批 {}", technology);
                        NodeApproveDto nodeApproveDto = new NodeApproveDto();
                        nodeApproveDto.setProcessId(technology.getProcessId());
                        nodeApproveDto.setNodeAction(FlowProcessNodeActionEnum.AGREE.getAction());
                        nodeApproveDto.setApprovalOpinion("任务通过自动审批");
                        if (technology.getCurrentNode() != null) {
                            nodeApproveDto.setProcessNodeId(technology.getCurrentNode().getId());
                        }
                        iFlowProcessService.nodeApprove(nodeApproveDto, SecurityUtils.getLoginUser());
                    }
                }
            }
            return addTaskComplany;
        }).collect(Collectors.toList());
        //开始将三部分数据入库
        transactionTemplate.executeWithoutResult(status -> {
            taskHgComplanyMapper.delete(Wrappers.lambdaQuery(TaskHgComplany.class)
                    .eq(TaskHgComplany::getTaskCode, taskCode));
            if (CollectionUtils.isNotEmpty(addList)) {
                this.saveBatch(addList);
            }
        });
    }
}

