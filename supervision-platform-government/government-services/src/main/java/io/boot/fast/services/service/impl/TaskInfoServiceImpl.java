package io.boot.fast.services.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import io.boot.fast.api.company.model.TaskInfoReq;
import io.boot.fast.api.company.model.req.AnnouncementNoticeReq;
import io.boot.fast.api.government.model.req.AddTaskInfoReq;
import io.boot.fast.api.government.model.req.TaskInfoLogReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.*;
import io.boot.fast.dao.domain.dto.ComplianceBusinessDto;
import io.boot.fast.dao.domain.dto.QueryCompanyInfoDto;
import io.boot.fast.dao.domain.dto.QueryDataDto;
import io.boot.fast.dao.domain.dto.QueryTaskInfoDto;
import io.boot.fast.dao.domain.dto.workflow.NodeApproveDto;
import io.boot.fast.dao.domain.entity.*;
import io.boot.fast.dao.domain.vo.TaskDataStatisticsVo;
import io.boot.fast.dao.domain.vo.TaskStatisticsVo;
import io.boot.fast.dao.domain.vo.workflow.CurrentNodeVo;
import io.boot.fast.dao.mapper.*;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.feign.CompanyInfoContext;
import io.boot.fast.services.feign.client.CompanyTaskInfoClient;
import io.boot.fast.services.feign.client.NoticeCompanyClient;
import io.boot.fast.services.helper.SecurityUtils;
import io.boot.fast.services.service.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TaskInfoServiceImpl extends ServiceImpl<TaskInfoMapper, TaskInfo> implements ITaskInfoService {
    @Autowired
    private TaskInfoMapper taskInfoMapper;
    @Autowired
    private TransactionTemplate transactionTemplate;
    @Autowired
    private ITaskCarInfoService iTaskCarInfoService;
    @Autowired
    private ITaskFenceService iTaskFenceService;
    @Autowired
    private ITaskSonService iTaskSonService;
    @Autowired
    private ITaskFileService iTaskFileService;
    @Autowired
    private ITaskHgComplanyService iTaskHgComplanyService;
    @Autowired
    private IElectronicFenceService iElectronicFenceService;
    @Autowired
    private ICompanyInfoService iCompanyInfoService;
    @Autowired
    private IFlowProcessService iFlowProcessService;
    @Autowired
    private TaskRunCarInfoMapper taskRunCarInfoMapper;
    @Autowired
    private IElectronicFenceService ielectronicFenceService;
    @Autowired
    private ElectronicFenceMapper electronicFenceMapper;
    @Autowired
    private CompanyInfoMapper companyInfoMapper;
    @Autowired
    private ComplianceBusinessMapper complianceBusinessMapper;
    @Autowired
    private IComplianceBusinessService complianceBusinessService;
    @Autowired
    private TaskInfoLogMapper taskInfoLogMapper;
    @Autowired
    private TaskErrorBaseMapper taskErrorBaseMapper;
    @Autowired
    private CompanyTaskInfoClient companyTaskInfoClient;

    @Autowired
    private NoticeCompanyClient noticeCompanyClient;
    @Resource
    private IBaseAreaService iBaseAreaService;

    @Override
    public List<TaskInfo> selectList(QueryTaskInfoDto queryTaskInfoDto) {
        LambdaQueryWrapper<TaskInfo> qw = getQW(queryTaskInfoDto);
        qw.notIn(TaskInfo::getStatus, Arrays.asList(TaskStatusEnum.DRAFT.getStatus(), TaskStatusEnum.APPROVAL.getStatus()));
        List<TaskInfo> list = taskInfoMapper.selectList(qw);
        if (CollectionUtils.isEmpty(list)) {
            return list;
        }
        Set<String> taskIdSet = list.stream().map(TaskInfo::getTaskCode).collect(Collectors.toSet());
        // 批量查询日志记录
        List<TaskInfoLog> allLogs = taskInfoLogMapper.selectList(Wrappers.lambdaQuery(TaskInfoLog.class).in(TaskInfoLog::getTaskCode, taskIdSet));
        // 按taskCode分组日志记录
        Map<String, List<TaskInfoLog>> logsByTaskCode = allLogs.stream().collect(Collectors.groupingBy(TaskInfoLog::getTaskCode));
        list.forEach(taskInfo -> {
            List<TaskInfoLog> taskLogs = logsByTaskCode.getOrDefault(taskInfo.getTaskCode(), Collections.emptyList());
            long interruptionCount = taskLogs.stream().filter(log -> log.getStatus() == 605).count();
            long restartCount = taskLogs.stream().filter(log -> log.getStatus() == 604).count();
            taskInfo.setInterruptionCount((int) interruptionCount);
            taskInfo.setRestartCount((int) restartCount);

            if (Objects.isNull(taskInfo.getTaskEndTime())) {
                //判断任务是否已过期
                Integer taskCycle = taskInfo.getTaskCycle();
                if (Objects.nonNull(taskCycle) && Objects.nonNull(taskInfo.getTaskStartTime())) {
                    taskInfo.setTaskEndTime(taskInfo.getTaskStartTime().plusDays(taskCycle));
                }
            }
        });
        return list;
    }

    @Override
    public TaskInfo detailsByTaskId(Long taskId, LoginUser currentUser) {
        TaskInfo taskInfo = taskInfoMapper.selectById(taskId);
        if (taskInfo == null) {
            return null;
        }
        List<TaskFence> taskFenceList = iTaskFenceService.selectByTaskId(taskId, currentUser.getCompanyId());
        taskInfo.setTaskFenceList(taskFenceList);
        List<TaskSon> taskSonList = iTaskSonService.selectByTaskId(taskId, currentUser.getCompanyId());
        taskInfo.setTaskSonList(taskSonList);
        List<TaskFile> taskFileList = iTaskFileService.getTaskFileByTaskId(taskId, currentUser.getCompanyId());
        taskInfo.setTaskFileList(taskFileList);
        List<TaskHgComplany> taskComplanyList = iTaskHgComplanyService.getTaskFileByTaskId(taskId, currentUser.getCompanyId());
        taskInfo.setTaskHgComplanyList(taskComplanyList);
        if (taskInfo.getTaskProcessId() != null) {
            Set<Long> processIdSet = new HashSet<>(Collections.singletonList(taskInfo.getTaskProcessId()));
            Map<Long, CurrentNodeVo> actionButtonMap = iFlowProcessService.queryActionButtonMap(processIdSet, currentUser);
            if (actionButtonMap.containsKey(taskInfo.getTaskProcessId())) {
                taskInfo.setCurrentNode(actionButtonMap.get(taskInfo.getTaskProcessId()));
            }
//            String returnReason = iFlowProcessService.getReturnReason(taskInfo.getTaskProcessId());
//            taskInfo.setReturnReason(returnReason);
        }
        if (StringUtils.isNotBlank(taskInfo.getTaskHgCompany())) {
            List<String> list = Arrays.asList(taskInfo.getTaskHgCompany().split(","));
            List<Integer> integerList = list.stream()
                    .map(Integer::parseInt)
                    .collect(Collectors.toList());
            List<CompanyInfo> companyInfos = companyInfoMapper.selectList(Wrappers.lambdaQuery(CompanyInfo.class)
                    .in(CompanyInfo::getId, integerList));
            taskInfo.setTaskHgCompany(companyInfos.stream()
                    .map(CompanyInfo::getCompanyName)
                    .collect(Collectors.joining(",")));
            if (StringUtils.isNotBlank(taskInfo.getTaskHgBusinessName())) {
                List<ComplianceBusiness> complianceBusinessList = complianceBusinessMapper.selectList(Wrappers.lambdaQuery(ComplianceBusiness.class)
                        .in(ComplianceBusiness::getBusinessCode, Arrays.asList(taskInfo.getTaskHgBusinessName().split(","))));
                taskInfo.setTaskHgBusinessName(complianceBusinessList.stream()
                        .map(ComplianceBusiness::getBusinessName)
                        .collect(Collectors.joining(",")));
            }

        }
        // 查询流程信息
        if (taskInfo.getTaskProcessId() != null) {
            taskInfo.setFlowProcessVo(iFlowProcessService.queryProcess(taskInfo.getTaskProcessId()));
        }


        List<TaskInfoLog> allLogs = taskInfoLogMapper.selectList(Wrappers.lambdaQuery(TaskInfoLog.class)
                .eq(TaskInfoLog::getTaskCode, taskInfo.getTaskCode())
                .orderByAsc(TaskInfoLog::getCreateTime));
        taskInfo.setTaskInfoLogList(allLogs);
        return taskInfo;
    }

    @Override
    public TaskInfo detailsByTaskCode(String taskCode, LoginUser currentUser) {
        TaskInfo taskInfo = taskInfoMapper.selectOne(Wrappers.lambdaQuery(TaskInfo.class)
                .eq(TaskInfo::getTaskCode, taskCode)
                .eq(TaskInfo::getCompanyId, currentUser.getCompanyId()));
        List<TaskFence> taskFenceList = iTaskFenceService.selectByTaskCode(taskCode, currentUser.getCompanyId());
        taskInfo.setTaskFenceList(taskFenceList);
        List<TaskSon> taskSonList = iTaskSonService.selectByTaskCode(taskCode, currentUser.getCompanyId());
        taskInfo.setTaskSonList(taskSonList);
        List<TaskFile> taskFileList = iTaskFileService.getTaskFileByTaskCode(taskCode, currentUser.getCompanyId());
        taskInfo.setTaskFileList(taskFileList);
        List<TaskHgComplany> taskComplanyList = iTaskHgComplanyService.getTaskHgByTaskCode(taskCode, currentUser.getCompanyId());
        taskInfo.setTaskHgComplanyList(taskComplanyList);
        return taskInfo;
    }

    @Override
    public TaskInfo detailsByTaskCode(String taskCode) {
        return taskInfoMapper.selectOne(Wrappers.lambdaQuery(TaskInfo.class)
                .eq(TaskInfo::getTaskCode, taskCode)
        );
    }

    @Override
    public R<Long> insertAndUpdate(AddTaskInfoReq addTaskInfoReq) {
        log.debug("任务数据添加修改接口,addTaskInfoReq:{}", JSON.toJSONString(addTaskInfoReq));
        TaskInfo taskInfo = taskInfoMapper.selectOne(Wrappers.lambdaQuery(TaskInfo.class)
                .eq(TaskInfo::getTaskCode, addTaskInfoReq.getTaskCode())
                .eq(TaskInfo::getCompanyId, addTaskInfoReq.getCompanyId()));
        //查询围栏ID
//        Set<String> fenceCodeSet = addTaskInfoReq.getTaskFenceList().stream().map(AddTaskFenceReq::getFenceCode).collect(Collectors.toSet());
//        if (CollectionUtils.isNotEmpty(fenceCodeSet)) {
//            Map<String, Long> map = iElectronicFenceService.getFenceIdByFenceCode(addTaskInfoReq.getCompanyId(), fenceCodeSet);
//            fenceCodeSet.removeAll(map.keySet());
//            if (CollectionUtils.isNotEmpty(fenceCodeSet)) {
//                throw new BusinessException("政府端没有查询到企业[" + addTaskInfoReq.getCompanyId() + "]的围栏编码" + fenceCodeSet);
//            }
//            //填充围栏ID
//            addTaskInfoReq.getTaskFenceList().forEach(taskFence -> {
//                taskFence.setFenceId(map.get(taskFence.getFenceCode()));
//            });
//            log.debug("围栏ID填充完成");
//        }
        Long taskId;
        if (taskInfo != null) {
            //更新任务表数据
            taskId = taskInfo.getId();
            String taskCode = taskInfo.getTaskCode();
            TaskInfo updateTaskInfo = new TaskInfo();
            BeanUtils.copyProperties(addTaskInfoReq, updateTaskInfo);
            updateTaskInfo.setId(taskId);
            updateTaskInfo.setUpdateTime(LocalDateTime.now());
            transactionTemplate.executeWithoutResult(status -> {
                taskInfoMapper.updateById(updateTaskInfo);
                iTaskFenceService.insertAndUpdate(taskId, taskCode, addTaskInfoReq.getTaskFenceList());
                iTaskSonService.insertAndUpdate(taskId, taskCode, addTaskInfoReq.getTaskSonList());
                iTaskFileService.insertAndUpdate(taskId, taskCode, addTaskInfoReq.getTaskFileList());
                iTaskHgComplanyService.insertAndUpdate(taskId, taskCode, addTaskInfoReq.getTaskHgComplanyList());
            });
            if (Objects.equals(addTaskInfoReq.getTaskProcessStatus(), FlowProcessStatusEnum.COMPLETE.getStatus())) {
                iElectronicFenceService.insetTaskFence(addTaskInfoReq.getTaskFenceList());
                autoApprovalByBusinesscode(taskInfo.getTaskHgBusinessName());
            }
        } else {
            //新增任务表数据
            taskId = taskInfoMapper.getNewId();
            String taskCode = addTaskInfoReq.getTaskCode();
            TaskInfo addTaskInfo = new TaskInfo();
            BeanUtils.copyProperties(addTaskInfoReq, addTaskInfo);
            addTaskInfo.setId(taskId);
            addTaskInfo.setTaskCode(taskCode);
            addTaskInfo.setCreateTime(LocalDateTime.now());
            transactionTemplate.executeWithoutResult(status ->
            {
                taskInfoMapper.insert(addTaskInfo);
                iTaskFenceService.insertAndUpdate(taskId, taskCode, addTaskInfoReq.getTaskFenceList());
                iTaskSonService.insertAndUpdate(taskId, taskCode, addTaskInfoReq.getTaskSonList());
                iTaskFileService.insertAndUpdate(taskId, taskCode, addTaskInfoReq.getTaskFileList());
                iTaskHgComplanyService.insertAndUpdate(taskId, taskCode, addTaskInfoReq.getTaskHgComplanyList());
            });
        }
        return R.success(taskId);
    }

    // 合规业务自动审批
    private void autoApprovalByBusinesscode(String businesscode) {
        if (StringUtils.isBlank(businesscode)) {
            return;
        }
        // 3. 拆分业务编码
        String[] businessCodeArray = businesscode.split(",");

        // 4. 用于存储符合条件的编码
        List<String> validCodes = new ArrayList<>();

        // 5. 循环处理
        for (String code : businessCodeArray) {
            String trimmedCode = code.trim(); // 去除空格

            // 跳过空字符串
            if (trimmedCode.isEmpty()) {
                continue;
            }
            // 查询 流程数据相关业务
            ComplianceBusinessDto businessDto = new ComplianceBusinessDto();
            businessDto.setBusinessCode(code);
            businessDto.setProcessStatus(ProcessStatus.SQZ.getCode());
            List<ComplianceBusiness> businessList = complianceBusinessService.selectList(businessDto, SecurityUtils.getLoginUser());
            if (CollectionUtils.isNotEmpty(businessList)) {
                // 自动发起审批
                for (ComplianceBusiness business : businessList) {
                    log.info("合规业务开始审批 {}", business);
                    NodeApproveDto nodeApproveDto = new NodeApproveDto();
                    nodeApproveDto.setProcessId(business.getProcessId());
                    nodeApproveDto.setNodeAction(FlowProcessNodeActionEnum.AGREE.getAction());
                    nodeApproveDto.setApprovalOpinion("任务通过自动审批");
                    if (business.getCurrentNode() != null) {
                        nodeApproveDto.setProcessNodeId(business.getCurrentNode().getId());
                    }
                    iFlowProcessService.nodeApprove(nodeApproveDto, SecurityUtils.getLoginUser());
                }
            }
        }
    }

    @Override
    public R<Void> deleteByTaskCode(Long companyId, String taskCode) {
        TaskInfo taskInfo = taskInfoMapper.selectOne(Wrappers.lambdaQuery(TaskInfo.class)
                .eq(TaskInfo::getTaskCode, taskCode)
                .eq(TaskInfo::getCompanyId, companyId)
                .last("limit 1"));
        if (taskInfo == null) {
            return R.error("任务ID不存在");
        }
        if (!TaskStatusEnum.DRAFT.getStatus().equals(taskInfo.getStatus())) {
            return R.error("任务状态是[" + taskInfo.getStatus() + "],无法删除");
        }
        transactionTemplate.executeWithoutResult(status -> {
            taskInfoMapper.update(null, Wrappers.lambdaUpdate(TaskInfo.class)
                    .eq(TaskInfo::getId, taskInfo.getId())
                    .set(TaskInfo::getDeleteFlag, YesOrNoStatus.NO.getCode())
                    .set(TaskInfo::getUpdateTime, LocalDateTime.now()));
            //删除任务围栏表
            iTaskFenceService.deleteByTaskId(taskInfo.getId());
            //删除任务子表
            iTaskSonService.deleteByTaskId(taskInfo.getId());
            //删除文件列表
            iTaskFileService.deleteByTaskId(taskInfo.getId());
            //删除合规支持单位
            iTaskHgComplanyService.deleteByTaskId(taskInfo.getId());
        });
        return R.success();
    }

    @Override
    public TaskInfo selectByCompanyIdAndTaskCode(Long companyId, String taskCode) {
        return taskInfoMapper.selectOne(Wrappers.<TaskInfo>lambdaQuery().eq(TaskInfo::getCompanyId, companyId).eq(TaskInfo::getTaskCode, taskCode));
    }

    /**
     * 构建查询参数
     *
     * @param queryTaskInfoDto
     * @return
     */
    private LambdaQueryWrapper<TaskInfo> getQW(QueryTaskInfoDto queryTaskInfoDto) {
        if (queryTaskInfoDto == null) {
            queryTaskInfoDto = new QueryTaskInfoDto();
        }
        LambdaQueryWrapper<TaskInfo> lambdaQueryWrapper = Wrappers.lambdaQuery(TaskInfo.class)
                .ne(TaskInfo::getDeleteFlag, YesOrNoStatus.NO.getCode())
//                .notIn(TaskInfo::getStatus,Arrays.asList(TaskStatusEnum.DRAFT.getStatus(),TaskStatusEnum.APPROVAL.getStatus()))
                .eq(queryTaskInfoDto.getId() != null, TaskInfo::getId, queryTaskInfoDto.getId())
                .eq(queryTaskInfoDto.getTaskCode() != null, TaskInfo::getTaskCode, queryTaskInfoDto.getTaskCode())
                .eq(queryTaskInfoDto.getTaskType() != null, TaskInfo::getTaskType, queryTaskInfoDto.getTaskType())
                .eq(queryTaskInfoDto.getStatus() != null, TaskInfo::getStatus, queryTaskInfoDto.getStatus())
                .eq(queryTaskInfoDto.getTaskProcessStatus() != null, TaskInfo::getTaskProcessStatus, queryTaskInfoDto.getTaskProcessStatus())
                .ge(queryTaskInfoDto.getCreateTimeStart() != null, TaskInfo::getCreateTime, queryTaskInfoDto.getCreateTimeStart())
                .ge(queryTaskInfoDto.getApprovalTimeStart() != null, TaskInfo::getApprovalTime, queryTaskInfoDto.getApprovalTimeStart())
                .eq(queryTaskInfoDto.getTaskCycle() != null, TaskInfo::getTaskCycle, queryTaskInfoDto.getTaskCycle())
                .le(queryTaskInfoDto.getCreateTimeEnd() != null, TaskInfo::getCreateTime, queryTaskInfoDto.getCreateTimeEnd())
                .le(queryTaskInfoDto.getApprovalTimeEnd() != null, TaskInfo::getApprovalTime, queryTaskInfoDto.getApprovalTimeEnd())
                .orderByAsc(TaskInfo::getTaskProcessStatus) //
                .orderByAsc(TaskInfo::getStatus)        // status 倒序
                .orderByDesc(TaskInfo::getTaskStartTime)  // 任务开始时间 倒序
                .orderByDesc(TaskInfo::getCreateTime);   // createTime时间 倒序
        if (StringUtils.isNotBlank(queryTaskInfoDto.getCompanyType()) || StringUtils.isNotBlank(queryTaskInfoDto.getCompanyName())) {
            List<CompanyInfo> list = iCompanyInfoService.list(Wrappers.lambdaQuery(CompanyInfo.class)
                    .eq(queryTaskInfoDto.getCompanyType() != null,CompanyInfo::getCompanyType,queryTaskInfoDto.getCompanyType())
                    .like(queryTaskInfoDto.getCompanyName() != null,CompanyInfo::getCompanyName,queryTaskInfoDto.getCompanyName()));
            Set<Long> collect = list.stream().map(CompanyInfo::getId).collect(Collectors.toSet());
            if (CollectionUtils.isEmpty(collect)) {
                collect.add(-1L);
            }
            lambdaQueryWrapper.in(TaskInfo::getCompanyId, collect);
        }
        return lambdaQueryWrapper;
    }

    @Override
    public List<TaskInfo> taskApproveList(QueryTaskInfoDto queryTaskInfoDto, LoginUser currentUser) {
        LambdaQueryWrapper<TaskInfo> qw = getQW(queryTaskInfoDto);
        List<TaskInfo> list = taskInfoMapper.selectList(qw);
        //渲染企业数据
        Map<Long, CompanyInfo> companyMap = iCompanyInfoService.getCompanyMap();
        Set<Long> processIdSet = list.stream().map(TaskInfo::getTaskProcessId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, CurrentNodeVo> actionButtonMap = iFlowProcessService.queryActionButtonMap(processIdSet, currentUser);
        Set<Long> taskIdSet = list.stream().map(TaskInfo::getId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, Integer> taskFenceCountMap;
        if (CollectionUtils.isEmpty(taskIdSet)) {
            taskFenceCountMap = new HashMap<>();
        } else {
            List<QueryDataDto> queryDataDtoList = taskInfoMapper.getTaskFenceCountByTaskId(taskIdSet);
            taskFenceCountMap = queryDataDtoList.stream().collect(Collectors.toMap(q -> Long.valueOf(q.getKey()), q -> Integer.valueOf(q.getValueOne()), (t1, t2) -> t1));
        }
        list.forEach(taskInfo -> {
            if (taskInfo.getCompanyId() != null) {
                CompanyInfo companyInfo = companyMap.get(taskInfo.getCompanyId());
                if (companyInfo != null) {
                    taskInfo.setCompanyType(companyInfo.getCompanyType());
                    taskInfo.setCompanyName(companyInfo.getCompanyName());
                }
                if (taskInfo.getTaskProcessId() != null && actionButtonMap.containsKey(taskInfo.getTaskProcessId())) {
                    taskInfo.setCurrentNode(actionButtonMap.get(taskInfo.getTaskProcessId()));
                }
            }
            if (taskInfo.getId() != null) {
                if (taskFenceCountMap.containsKey(taskInfo.getId())) {
                    taskInfo.setFenceCount(taskFenceCountMap.get(taskInfo.getId()));
                }
            }
        });
        return list;
    }

    @Override
    public PageResult<TaskStatisticsVo> queryTaskCompanyList(QueryTaskInfoDto queryTaskInfoDto) {
        LambdaQueryWrapper<TaskInfo> qw = getQW(queryTaskInfoDto);
        qw.notIn(TaskInfo::getStatus, Arrays.asList(TaskStatusEnum.DRAFT.getStatus(), TaskStatusEnum.APPROVAL.getStatus()));
        List<TaskInfo> list = taskInfoMapper.selectList(qw);
        if (list.isEmpty()) {
            return PageResult.of(new ArrayList<>());
        }
        Set<Long> taskIdSet = list.stream().map(TaskInfo::getId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, TaskInfo> taskMap;
        if (CollectionUtils.isEmpty(taskIdSet)) {
            taskMap = new HashMap<>();
        } else {
            List<TaskInfo> taskInfos = taskInfoMapper.selectFenceCarStatisticsByTaskIdSet(taskIdSet);
            taskMap = taskInfos.stream().collect(Collectors.toMap(TaskInfo::getId, t -> t));
        }

        Set<String> taskCodeSet = list.stream().map(TaskInfo::getTaskCode).collect(Collectors.toSet());
        // 批量查询日志记录
        List<TaskInfoLog> allLogs = taskInfoLogMapper.selectList(Wrappers.lambdaQuery(TaskInfoLog.class).in(TaskInfoLog::getTaskCode, taskCodeSet));
        Map<String, List<TaskInfoLog>> logsByTaskCode = allLogs.stream().collect(Collectors.groupingBy(TaskInfoLog::getTaskCode));
        //渲染企业数据
        Map<Long, CompanyInfo> companyMap = iCompanyInfoService.getCompanyMap();

        List<TaskErrorBase> taskErrorBaseList = taskErrorBaseMapper.selectList(
                Wrappers.lambdaQuery(TaskErrorBase.class).in(TaskErrorBase::getTaskCode, taskCodeSet)
        );

        Map<String, Long> taskCodeCountMap = taskErrorBaseList.stream()
                .collect(Collectors.groupingBy(
                        TaskErrorBase::getTaskCode,
                        Collectors.counting()
                ));

        return PageResult.of(list, taskInfo -> {
            List<TaskInfoLog> taskLogs = logsByTaskCode.getOrDefault(taskInfo.getTaskCode(), Collections.emptyList());

            long interruptionCount = taskLogs.stream().filter(log -> log.getStatus() == 605).count();

            long restartCount = taskLogs.stream().filter(log -> log.getStatus() == 604).count();
            TaskStatisticsVo taskStatisticsVo = new TaskStatisticsVo();
            boolean hasError = taskCodeCountMap.getOrDefault(taskInfo.getTaskCode(), 0L) > 0;
            taskStatisticsVo.setTaskStatus(hasError ? "异常" : "正常");
            BeanUtils.copyProperties(taskInfo, taskStatisticsVo);

            taskStatisticsVo.setInterruptionCount((int) interruptionCount);
            taskStatisticsVo.setRestartCount((int) restartCount);
            taskStatisticsVo.setFenceCount(0);
            taskStatisticsVo.setCarCount(0);
            taskStatisticsVo.setFenceUsageRate(0);
            if (taskStatisticsVo.getId() != null) {
                if (taskMap.containsKey(taskInfo.getId())) {
                    TaskInfo statisticsTask = taskMap.get(taskInfo.getId());
                    taskStatisticsVo.setFenceCount(statisticsTask.getFenceCount());
                    taskStatisticsVo.setCarCount(statisticsTask.getCarCount());
                    taskStatisticsVo.setFenceUsageRate(statisticsTask.getFenceUsageRate());
                }
            }
            if (taskStatisticsVo.getCompanyId() != null) {
                if (companyMap.containsKey(taskStatisticsVo.getCompanyId())) {
                    taskStatisticsVo.setCompanyName(companyMap.get(taskStatisticsVo.getCompanyId()).getCompanyName());
                    taskStatisticsVo.setCompanyType(companyMap.get(taskStatisticsVo.getCompanyId()).getCompanyType());
                }
            }
            return taskStatisticsVo;
        });
    }

    @Override
    public TaskDataStatisticsVo queryTaskDataStatistics(String areaCode) {
        TaskDataStatisticsVo taskDataStatisticsVo = new TaskDataStatisticsVo();
        Integer allSumMileage = taskRunCarInfoMapper.getAllSumMileage();
        taskDataStatisticsVo.setSumMileage(allSumMileage);
        //围栏总数
        List<TaskInfo> taskInfoList = taskInfoMapper.selectList(Wrappers.lambdaQuery(TaskInfo.class)
                .eq(TaskInfo::getIsDel, 0)
                .ne(TaskInfo::getStatus, TaskStatusEnum.DRAFT.getStatus()));
        if (CollectionUtils.isEmpty(taskInfoList)) {
            return taskDataStatisticsVo;
        }
        List<Long> taskIdList = taskInfoList.stream().map(TaskInfo::getId).collect(Collectors.toList());
        List<String> taskCodeList = taskInfoList.stream().map(TaskInfo::getTaskCode).collect(Collectors.toList());
        List<BaseArea> allByAreaCode = new ArrayList<>();
        if (StringUtils.isNotBlank(areaCode)) {
            allByAreaCode = iBaseAreaService.getAllByAreaCode(areaCode);
        }
        // 获取任务围栏列表
        List<TaskFence> taskFenceList = iTaskFenceService.list(Wrappers.lambdaQuery(TaskFence.class)
                .in(TaskFence::getTaskId, taskIdList)
                .in(CollectionUtils.isNotEmpty(allByAreaCode), TaskFence::getEareCode, allByAreaCode.stream().map(BaseArea::getAreaCode).collect(Collectors.toList())));
        // 获取任务运行车辆信息，并按taskCode分组
        List<TaskRunCarInfo> taskRunCarInfos = taskRunCarInfoMapper.selectList(Wrappers.lambdaQuery(TaskRunCarInfo.class).in(TaskRunCarInfo::getTaskCode, taskCodeList));
        // 按taskCode分组，建立taskCode到electronicFenceCode的映射关系
        Map<String, Set<String>> taskCodeToFenceCodesMap = taskRunCarInfos.stream()
                .collect(Collectors.groupingBy(
                        TaskRunCarInfo::getTaskCode,
                        Collectors.mapping(TaskRunCarInfo::getElectronicFenceCode, Collectors.toSet())
                ));

        // 建立taskId到taskCode的映射关系，用于后续查找
        Map<Long, String> taskIdToCodeMap = taskInfoList.stream().collect(Collectors.toMap(TaskInfo::getId, TaskInfo::getTaskCode));

        // 设置围栏使用状态
        taskFenceList.forEach(taskFence -> {
            String taskCode = taskIdToCodeMap.get(taskFence.getTaskId());
            if (taskCode != null) {
                Set<String> fenceCodesForTask = taskCodeToFenceCodesMap.get(taskCode);
                if (fenceCodesForTask != null && fenceCodesForTask.contains(taskFence.getFenceCode())) {
                    taskFence.setUseStatus(ElectronicFenceStatusEnum.USABLE.getIntCode());
                } else {
                    taskFence.setUseStatus(ElectronicFenceStatusEnum.NOT_USABLE.getIntCode());
                }
            } else {
                taskFence.setUseStatus(ElectronicFenceStatusEnum.NOT_USABLE.getIntCode());
            }
        });

        long useFenceCount = taskFenceList.stream()
                .filter(taskFence -> Objects.equals(taskFence.getUseStatus(), ElectronicFenceStatusEnum.USABLE.getIntCode()))
                .count();

        long fenceNotUsageCount = taskFenceList.stream()
                .filter(taskFence -> Objects.equals(taskFence.getUseStatus(), ElectronicFenceStatusEnum.NOT_USABLE.getIntCode()))
                .count();
        int fenceCount = taskFenceList.size();

        taskDataStatisticsVo.setFenceUsageCount((int) useFenceCount);

        taskDataStatisticsVo.setFenceNotUsageCount((int) fenceNotUsageCount);
        BigDecimal FenceUsageRatio = new BigDecimal(0);
        if (fenceCount != 0) {
            FenceUsageRatio = new BigDecimal(useFenceCount).multiply(new BigDecimal(100)).divide(new BigDecimal(fenceCount), 2, RoundingMode.DOWN);
        }
        taskDataStatisticsVo.setFenceUsageRatio(FenceUsageRatio);
        int performedTaskCount = SqlHelper.retCount(taskInfoMapper.selectCount(Wrappers.lambdaQuery(TaskInfo.class)
                .eq(TaskInfo::getStatus, TaskStatusEnum.PERFORMED.getStatus())));
        taskDataStatisticsVo.setPerformedTaskCount(performedTaskCount);
        int pauseTaskCount = SqlHelper.retCount(taskInfoMapper.selectCount(Wrappers.lambdaQuery(TaskInfo.class)
                .eq(TaskInfo::getStatus, TaskStatusEnum.PAUSE.getStatus())));
        taskDataStatisticsVo.setPauseTaskCount(pauseTaskCount);
        taskDataStatisticsVo.setTaskCount(performedTaskCount + pauseTaskCount);
        return taskDataStatisticsVo;
    }

    @Override
    public R<Void> updateGovStatus(Long companyId, TaskInfoLogReq taskInfoLogReq) {
        String taskCode = taskInfoLogReq.getTaskCode();
        TaskInfo taskInfo = taskInfoMapper.selectOne(Wrappers.lambdaQuery(TaskInfo.class)
                .eq(companyId != null, TaskInfo::getCompanyId, companyId)
                .eq(TaskInfo::getTaskCode, taskCode)
                .last("limit 1"));
        if (taskInfo == null) {
            return R.error("任务编码[" + taskCode + "]不存在");
        }
        Integer status = taskInfoLogReq.getStatus();
        TaskStatusEnum taskStatusEnum = TaskStatusEnum.getByEnum(status);
        if (taskStatusEnum == null) {
            return R.error("无法识别当前更新状态[" + status + "]");
        }

        Set<Integer> set = new HashSet<>(Arrays.asList(TaskStatusEnum.PERFORMED.getStatus(), TaskStatusEnum.PAUSE.getStatus()));
        if (!set.contains(taskInfo.getStatus())) {
            return R.error("只有状态为[进行中/已暂停]才能进行操作");
        }
        TaskInfo updateTaskInfo = new TaskInfo();
        updateTaskInfo.setId(taskInfo.getId());
        updateTaskInfo.setStatus(status);
        String closeReason = taskInfoLogReq.getInterruptionReason();
        updateTaskInfo.setCloseReason(closeReason);
        updateTaskInfo.setUpdateTime(LocalDateTime.now());
        taskInfoMapper.updateById(updateTaskInfo);
        //记录操作日志
        TaskInfoLog taskInfoLog = new TaskInfoLog();
        BeanUtils.copyProperties(taskInfoLogReq, taskInfoLog);
        taskInfoLogMapper.insert(taskInfoLog);
        return R.success();
    }

    @Override
    public R<Void> updateGovTaskInfo(Long companyId, List<TaskInfoReq> taskInfoReqList) {
        taskInfoReqList.forEach(taskInfoReq -> {
                    TaskInfo taskInfo = taskInfoMapper.selectOne(Wrappers.lambdaQuery(TaskInfo.class)
                            .eq(companyId != null, TaskInfo::getCompanyId, companyId)
                            .eq(TaskInfo::getTaskCode, taskInfoReq.getTaskCode())
                            .last("limit 1"));
                    taskInfo.setTaskEndTime(taskInfoReq.getTaskEndTime());
                    taskInfo.setStatus(taskInfoReq.getStatus());
                    taskInfo.setTaskOverReason(taskInfoReq.getTaskOverReason());
                    taskInfo.setUpdateTime(taskInfoReq.getUpdateTime());
                    taskInfoMapper.updateById(taskInfo);
                }
        );
        return R.success();
    }

    @Override
    public R<Void> updateTaskStatus(Long companyId, String taskCode, String closeReason, Integer status, LoginUser loginUser) {
        TaskInfo taskInfo = taskInfoMapper.selectOne(Wrappers.lambdaQuery(TaskInfo.class)
                .eq(companyId != null, TaskInfo::getCompanyId, companyId)
                .eq(TaskInfo::getTaskCode, taskCode)
                .last("limit 1"));
        if (Objects.isNull(taskInfo)) {
            return R.error("该任务不存在");
        }
        taskInfo.setStatus(status);
        taskInfo.setCloseReason(closeReason);
        LocalDateTime now = LocalDateTime.now();
        taskInfo.setUpdateTime(now);
        taskInfo.setUpdaterId(loginUser.getUserId());
        taskInfo.setUpdater(loginUser.getUsername());
        taskInfoMapper.updateById(taskInfo);
        //记录日志
        TaskInfoLog taskInfoLog = new TaskInfoLog();
        taskInfoLog.setOperator("政府");
        taskInfoLog.setCreator(loginUser.getUsername());
        taskInfoLog.setCreateTime(now);
        taskInfoLog.setTaskCode(taskCode);
        taskInfoLog.setStatus(status);
        taskInfoLog.setInterruptionReason(closeReason);
        taskInfoLogMapper.insert(taskInfoLog);
        //推送到企业端
        try {
            CompanyInfo companyInfo = iCompanyInfoService.getById(companyId);
            CompanyInfoContext.setCompanyInfo(companyInfo);
            TaskInfoLogReq taskInfoLogReq = new TaskInfoLogReq();
            BeanUtils.copyProperties(taskInfoLog, taskInfoLogReq);
            companyTaskInfoClient.updateCompanyTaskStatus(taskInfoLogReq);
            //推送通知
            AnnouncementNoticeReq announcementNoticeReq = new AnnouncementNoticeReq();
            announcementNoticeReq.setCompanyId(companyId.toString());
            if (Objects.equals(status, TaskStatusEnum.PERFORMED.getStatus())) {
                announcementNoticeReq.setTitle("重启任务通知");
                announcementNoticeReq.setContent("通知:，" + now + "，重启了任务:" + taskCode + taskInfo.getTaskName());
            } else {
                announcementNoticeReq.setTitle("暂停任务通知");
                announcementNoticeReq.setContent("通知:，" + now + "，因【" + closeReason + "】，暂停了任务:" + taskCode + taskInfo.getTaskName());
            }
            announcementNoticeReq.setPublishTime(now);
            announcementNoticeReq.setType(2);
            announcementNoticeReq.setBusinessType(NoticeBusinessTypeEnum.TASK.getBusinessType());
            noticeCompanyClient.noticeCompany(announcementNoticeReq);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
        return R.success();
    }
}
