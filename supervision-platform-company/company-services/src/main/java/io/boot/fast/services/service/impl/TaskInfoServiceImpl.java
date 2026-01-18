package io.boot.fast.services.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.company.model.TaskInfoReq;
import io.boot.fast.api.company.model.req.AnnouncementNoticeReq;
import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.api.company.model.req.EditTaskFenceReq;
import io.boot.fast.api.government.model.req.*;
import io.boot.fast.common.constant.RedisConstants;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.*;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.dao.domain.dto.*;
import io.boot.fast.dao.domain.entity.*;
import io.boot.fast.dao.domain.vo.FenceUsageStatisticsVo;
import io.boot.fast.dao.domain.vo.TaskFencePz;
import io.boot.fast.dao.domain.vo.TaskSumMileageVo;
import io.boot.fast.dao.mapper.*;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.feign.client.FlowProcessClient;
import io.boot.fast.services.feign.client.NoticeGovClient;
import io.boot.fast.services.feign.client.TaskInfoClient;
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
    private TaskRunTransMapper transInfoMapper; //add hb 20250510
    @Autowired
    private TaskRunSaveMapper taskSaveInfoMapper;
    @Autowired
    private TaskRunCompleteMapper taskCompleteMapper;
    @Autowired
    private TaskRunDestoryMapper taskDestoryMapper;
    @Autowired
    private TaskRunUseMapper taskUseInfoMapper;
    @Autowired
    private TaskRunCarInfoMapper taskRunCarInfoMapper;
    @Autowired
    private TaskRunShareMapper taskRunShareMapper;
    @Autowired
    private TaskRunOutMapper taskRunOutMapper;
    @Autowired
    private TaskSonMapper taskSonMapper;

    @Autowired
    private ITaskFenceService iTaskFenceService;
    @Autowired
    private ITaskSonService iTaskSonService;
    @Autowired
    private ITaskFileService iTaskFileService;
    @Autowired
    private ITaskHgComplanyService iTaskHgComplanyService;
    @Autowired
    private TaskInfoClient taskInfoClient;
    @Autowired
    private IElectronicFenceService iElectronicFenceService;
    @Autowired
    private FlowProcessClient flowProcessClient;
    @Autowired
    private IBaseAreaService iBaseAreaService;
    @Autowired
    private TaskInfoLogMapper taskInfoLogMapper;
    @Autowired
    private TaskErrorBaseMapper taskErrorBaseMapper;
    @Autowired
    private ICompanyInfoService iCompanyInfoService;
    @Autowired
    private NoticeGovClient noticeGovClient;
    @Resource
    private TaskTimeoutRedisService taskTimeoutRedisService;

    @Override
    public List<TaskInfo> selectList(QueryTaskInfoDto queryTaskInfoDto) {
        List<TaskInfo> list = taskInfoMapper.selectList(getQW(queryTaskInfoDto));
        if (CollectionUtils.isNotEmpty(list)) {
            Set<String> taskIdSet = list.stream().map(TaskInfo::getTaskCode).collect(Collectors.toSet());
            List<TaskInfo> statisticsByTaskIdSet = taskInfoMapper.selectFenceCarStatisticsByTaskIdSet(taskIdSet);
            Map<String, TaskInfo> statisticsMap = statisticsByTaskIdSet.stream().collect(Collectors.toMap(TaskInfo::getTaskCode, t -> t));


            // 批量查询日志记录
            List<TaskInfoLog> allLogs = taskInfoLogMapper.selectList(Wrappers.lambdaQuery(TaskInfoLog.class)
                    .in(TaskInfoLog::getTaskCode, taskIdSet)
                    .orderByAsc(TaskInfoLog::getCreateTime));

            List<TaskErrorBase> taskErrorBaseList = taskErrorBaseMapper.selectList(
                    Wrappers.lambdaQuery(TaskErrorBase.class).in(TaskErrorBase::getTaskCode, taskIdSet)
            );

            Map<String, Long> taskCodeCountMap = taskErrorBaseList.stream()
                    .collect(Collectors.groupingBy(
                            TaskErrorBase::getTaskCode,
                            Collectors.counting()
                    ));

            // 按taskCode分组日志记录
            Map<String, List<TaskInfoLog>> logsByTaskCode = allLogs.stream().collect(Collectors.groupingBy(TaskInfoLog::getTaskCode));
            list.forEach(taskInfo -> {
                List<TaskInfoLog> taskLogs = logsByTaskCode.getOrDefault(taskInfo.getTaskCode(), Collections.emptyList());
                boolean hasError = taskCodeCountMap.getOrDefault(taskInfo.getTaskCode(), 0L) > 0;
                taskInfo.setTaskStatus(hasError ? "异常" : "正常");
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

                if (statisticsMap.containsKey(taskInfo.getTaskCode())) {
                    TaskInfo statistics = statisticsMap.get(taskInfo.getTaskCode());
                    taskInfo.setCarCount(statistics.getCarCount());
                    taskInfo.setFenceCount(statistics.getFenceCount());
                    taskInfo.setFenceUsageRate(statistics.getFenceUsageRate());
                } else {
                    taskInfo.setCarCount(0);
                    taskInfo.setFenceCount(0);
                    taskInfo.setFenceUsageRate(0);
                }
            });
        }
        return list;
    }

    // 任务过期判断逻辑提取
    private boolean isTaskExpired(TaskInfo taskInfo, Map<String, String> taskCycleMap, LocalDateTime now) {
        Integer taskCycle = taskInfo.getTaskCycle();
        if (taskCycle == null || taskInfo.getTaskStartTime() == null) {
            return false;
        }

        String daysStr = taskCycleMap.get(taskCycle.toString());
        if (daysStr == null) {
            return false;
        }

        try {
            int daysToAdd = Integer.parseInt(daysStr);
            LocalDateTime deadline = taskInfo.getTaskStartTime().plusDays(daysToAdd);
            return now.isAfter(deadline);
        } catch (NumberFormatException e) {
            log.error("Invalid days format in taskCycleMap for taskCycle: {}", taskCycle);
            return false;
        }
    }

    @Override
    public List<TaskFencePz> selectTaskFencePzs(LocalDateTime date) {
        List<TaskFencePz> list = taskInfoMapper.selectTaskFencePzs(date);
        return list;
    }

    @Override
    public TaskInfo detailsByTaskId(Long taskId) {
        TaskInfo taskInfo = taskInfoMapper.selectById(taskId);
        if (taskInfo == null) {
            return null;
        }
        List<TaskFence> taskFenceList = iTaskFenceService.selectByTaskId(taskId);
        List<TaskRunCarInfo> taskRunCarInfos = taskRunCarInfoMapper.selectList(
                Wrappers.lambdaQuery(TaskRunCarInfo.class).eq(TaskRunCarInfo::getTaskCode, taskInfo.getTaskCode()));
        Set<String> electronicFenceCodeSet = taskRunCarInfos.stream().map(TaskRunCarInfo::getElectronicFenceCode).collect(Collectors.toSet());
        taskFenceList.forEach(taskFence -> taskFence.setUseStatus(electronicFenceCodeSet.contains(taskFence.getFenceCode()) ?
                ElectronicFenceStatusEnum.USABLE.getIntCode() : ElectronicFenceStatusEnum.NOT_USABLE.getIntCode()));
        taskInfo.setTaskFenceList(taskFenceList);
        List<TaskSon> taskSonList = iTaskSonService.selectByTaskId(taskId);
        taskInfo.setTaskSonList(taskSonList);
        List<TaskFile> taskFileList = iTaskFileService.getTaskFileByTaskId(taskId);
        taskInfo.setTaskFileList(taskFileList);
        List<TaskHgComplany> taskHgComplany = iTaskHgComplanyService.selectByTaskId(taskId);
        taskInfo.setTaskHgComplanyList(taskHgComplany);
        List<TaskInfoLog> allLogs = taskInfoLogMapper.selectList(Wrappers.lambdaQuery(TaskInfoLog.class)
                .eq(TaskInfoLog::getTaskCode, taskInfo.getTaskCode())
                .orderByAsc(TaskInfoLog::getCreateTime));
        taskInfo.setTaskInfoLogList(allLogs);
        return taskInfo;
    }

    @Override
    public TaskInfo GetByTaskCode(String taskCode) {
        TaskInfo taskInfo = taskInfoMapper.selectOne(Wrappers.lambdaQuery(TaskInfo.class)
                .eq(TaskInfo::getTaskCode, taskCode)
                .last("limit 1"));
        if (taskInfo == null) return null;
        Long taskId = taskInfo.getId();
        TaskInfo resTaskinfo = detailsByTaskId(taskId);
        return resTaskinfo;
    }

    @Override
    public R<TaskInfo> insertAndUpdate(AddTaskInfoDto addTaskInfoDto, LoginUser loginUser) {
        if (Objects.nonNull(addTaskInfoDto.getTaskStartTime()) && Objects.nonNull(addTaskInfoDto.getTaskCycle())) {
            LocalDateTime taskStartTime = addTaskInfoDto.getTaskStartTime();
            LocalDateTime taskEndTime = taskStartTime.plusDays(addTaskInfoDto.getTaskCycle());

            addTaskInfoDto.setTaskEndTime(taskEndTime);
        }

        log.info("任务数据添加修改接口,addTaskInfoDto:{},loginUser:{}", JSON.toJSONString(addTaskInfoDto), JSON.toJSONString(loginUser));
        String taskCode;
        //判断是否包含了采集/处理/传输/存储四个环节
        List<String> taskSonCodeList = addTaskInfoDto.getTaskSonList().stream().map(AddTaskSonDto::getTaskSonCode).collect(Collectors.toList());
        if (Objects.equals(addTaskInfoDto.getTaskType(), TaskType.Caiji.getCode()) && !taskSonCodeList.contains(BusinessType.FETCH.getDictCode())) {
            return R.error("任务内容缺少采集环节");
        }
        if (Objects.equals(addTaskInfoDto.getTaskType(), TaskType.Caiji.getCode()) && !taskSonCodeList.contains(BusinessType.PROCESS.getDictCode())) {
            return R.error("任务内容缺少处理环节");
        }
        if (Objects.equals(addTaskInfoDto.getTaskType(), TaskType.Caiji.getCode()) && !taskSonCodeList.contains(BusinessType.STORE.getDictCode())) {
            return R.error("任务内容缺少存储环节");
        }
        if (Objects.equals(addTaskInfoDto.getTaskType(), TaskType.Caiji.getCode()) && !taskSonCodeList.contains(BusinessType.TRANSPORT.getDictCode())) {
            return R.error("任务内容缺少传输环节");
        }
        if (CollectionUtils.isNotEmpty(addTaskInfoDto.getTaskFenceList())) {
            Set<String> fenceCodeSet = addTaskInfoDto.getTaskFenceList().stream()
                    .map(AddTaskFenceDto::getFenceCode)
                    .collect(Collectors.toSet());
            Map<String, ElectronicFence> electronicFenceMap = new HashMap<>();
            if (CollectionUtils.isNotEmpty(fenceCodeSet)) {
                List<ElectronicFence> electronicFences = iElectronicFenceService.selectListForCodes(fenceCodeSet);
                if (CollectionUtils.isEmpty(electronicFences)) {
                    return R.error("电子围栏码无法找到对应电子围栏信息");
                }
                electronicFenceMap = electronicFences.stream().collect(Collectors.toMap(ElectronicFence::getFenceCode, t -> t));
            }
            LocalDateTime taskStart = addTaskInfoDto.getTaskStartTime();
            LocalDateTime taskEnd = addTaskInfoDto.getTaskEndTime();
            String companyCode = loginUser.getCompanyCode();

            // 2. 使用 Stream 处理
            List<String> invalidFenceList = new ArrayList<>();

            for (AddTaskFenceDto addTaskFenceDto : addTaskInfoDto.getTaskFenceList()) {
                String fenceCode = addTaskFenceDto.getFenceCode();
                if (electronicFenceMap.containsKey(fenceCode)) {
                    ElectronicFence electronicFence = electronicFenceMap.get(fenceCode);
                    // 设置围栏类型
                    addTaskFenceDto.setFenceType(electronicFence.getFenceType());
                    String companyCodesStr = electronicFence.getCompanyCodes();
                    if (companyCodesStr != null && !companyCodesStr.trim().isEmpty()) {
                        Set<String> companyCodeSet = Arrays.stream(companyCodesStr.split(","))
                                .collect(Collectors.toSet());

                        // 只有政府围栏且包含当前企业才需要校验
                        if (electronicFence.getFenceType() == FenceTypeEnum.GOVWL.getIntCode() &&
                                companyCodeSet.contains(companyCode)) {
                            // 合并判断条件
                            if (electronicFence.getFenceStartTime().isAfter(taskStart) ||
                                    electronicFence.getFenceEndTime().isBefore(taskEnd)) {
                                invalidFenceList.add(fenceCode);
                            }
                        }
                    }
                }
            }

            // 检查结果
            if (CollectionUtils.isNotEmpty(invalidFenceList)) {
                String codes = String.join(", ", invalidFenceList);
                return R.error("围栏 " + codes + " 的适用时间与任务周期不符，请修改任务周期");
            }
        }

        if (addTaskInfoDto.getId() != null) {
            //更新任务表数据
            TaskInfo taskInfo = taskInfoMapper.selectById(addTaskInfoDto.getId());
            if (taskInfo == null) {
                return R.error("任务id[" + addTaskInfoDto.getTaskCode() + "]不存在");
            }
            taskCode = taskInfo.getTaskCode();
            TaskInfo updateTaskInfo = new TaskInfo();
            BeanUtils.copyProperties(addTaskInfoDto, updateTaskInfo);
            updateTaskInfo.setUpdater(loginUser.getUsername());
            updateTaskInfo.setUpdaterId(loginUser.getUserId());
            updateTaskInfo.setUpdateTime(LocalDateTime.now());
            updateTaskInfo.setCityCode(getTaskArea(addTaskInfoDto.getTaskFenceList()).get("areaCode"));
            updateTaskInfo.setCityName(getTaskArea(addTaskInfoDto.getTaskFenceList()).get("areaName"));
            Long taskid = addTaskInfoDto.getId();
            try {
                transactionTemplate.executeWithoutResult(status -> {
                    taskInfoMapper.updateById(updateTaskInfo);
                    iTaskFenceService.insertAndUpdate(taskid, taskCode, addTaskInfoDto.getTaskFenceList(), loginUser);
                    iTaskSonService.insertAndUpdate(taskid, taskCode, addTaskInfoDto.getTaskSonList(), loginUser);
                    iTaskFileService.insertAndUpdate(taskid, taskCode, addTaskInfoDto.getTaskFileList(), loginUser);
                    iTaskHgComplanyService.insertAndUpdate(taskid, taskCode, addTaskInfoDto.getTaskHgComplanyList(), loginUser);
                });
            } catch (Exception e) {
                log.error("修改任务数据失败，异常信息:{}", e.getMessage());
                return R.error("修改任务数据失败");
            }
        } else {
            //新增任务表数据
            Long taskId = taskInfoMapper.getNewId();
            taskCode = generateTaskCode(addTaskInfoDto.getTaskType());
            TaskInfo addTaskInfo = new TaskInfo();
            BeanUtils.copyProperties(addTaskInfoDto, addTaskInfo);
            addTaskInfo.setId(taskId);
            addTaskInfo.setTaskCode(taskCode);
            addTaskInfo.setStatus(TaskStatusEnum.DRAFT.getStatus());
            addTaskInfo.setTaskProcessStatus(ProcessStatus.DRAFT.getIntCode());
            addTaskInfo.setCreatorId(loginUser.getUserId());
            addTaskInfo.setCreator(loginUser.getUsername());
            addTaskInfo.setCreateTime(LocalDateTime.now());
            addTaskInfo.setCityCode(getTaskArea(addTaskInfoDto.getTaskFenceList()).get("areaCode"));
            addTaskInfo.setCityName(getTaskArea(addTaskInfoDto.getTaskFenceList()).get("areaName"));
            addTaskInfo.setDeleteFlag(YesOrNoStatus.YES.getCode());
            try {
                transactionTemplate.executeWithoutResult(status -> {
                    taskInfoMapper.insert(addTaskInfo);
                    iTaskFenceService.insertAndUpdate(taskId, taskCode, addTaskInfoDto.getTaskFenceList(), loginUser);
                    iTaskSonService.insertAndUpdate(taskId, taskCode, addTaskInfoDto.getTaskSonList(), loginUser);
                    iTaskFileService.insertAndUpdate(taskId, taskCode, addTaskInfoDto.getTaskFileList(), loginUser);
                    iTaskHgComplanyService.insertAndUpdate(taskId, taskCode, addTaskInfoDto.getTaskHgComplanyList(), loginUser);
                });
            } catch (Exception e) {
                log.error("新增任务数据失败，异常信息:{}", e.getMessage());
                return R.error("新增任务数据失败");
            }
        }
        return R.success(GetByTaskCode(taskCode));
    }

    public Map<String, String> getTaskArea(List<AddTaskFenceDto> taskFenceList) {
        Map<String, String> result = new HashMap<>();

        if (taskFenceList == null || taskFenceList.isEmpty()) {
            return getEmptyResult();
        }

        // 获取所有有效的地级市编码（去除空值和null）
        List<String> validCodes = taskFenceList.stream()
                .map(AddTaskFenceDto::getEareCode)
                .filter(code -> code != null && code.length() == 6)
                .collect(Collectors.toList());

        if (validCodes.isEmpty()) {
            return getEmptyResult();
        }

        // 检查是否所有编码都相同
        boolean allSame = validCodes.stream().allMatch(code -> code.equals(validCodes.get(0)));

        String areaCode;
        String areaName;

        if (allSame) {
            // 编码一致，使用原地级市编码
            areaCode = validCodes.get(0);
            areaName = taskFenceList.stream()
                    .filter(dto -> areaCode.equals(dto.getEareCode()))
                    .map(AddTaskFenceDto::getEareName)
                    .filter(name -> name != null && !name.trim().isEmpty())
                    .findFirst()
                    .orElse("");
            result.put("areaName", areaName);
            result.put("areaCode", areaCode);
        } else {
            // 编码不一致，检查是否为同一个省份
            Set<String> provincePrefixes = validCodes.stream()
                    .map(code -> code.substring(0, 2))
                    .collect(Collectors.toSet());

            if (provincePrefixes.size() == 1) {
                // 同一个省份，返回省份编码
                String provincePrefix = provincePrefixes.iterator().next();
                areaCode = provincePrefix + "0000";
                // 取第一个区域的省份名称（假设命名规范，如"重庆市"）
                areaName = taskFenceList.stream()
                        .filter(dto -> dto.getEareName() != null)
                        .map(dto -> {
                            String name = dto.getEareName();

                            if (name.contains("市") || name.contains("省")) {
                                return name.length() > 3 ? name.substring(0, 3) : name;
                            }
                            return name;
                        })
                        .findFirst()
                        .orElse("");
                result.put("areaName", areaName);
                result.put("areaCode", areaCode);
            }
        }

        return result;
    }

    private Map<String, String> getEmptyResult() {
        Map<String, String> map = new HashMap<>();
        map.put("areaName", "");
        map.put("areaCode", "");
        return map;
    }


    @Override
    public R<Void> deleteByTaskCode(String taskCode) {
        TaskInfo taskInfo = taskInfoMapper.selectOne(Wrappers.lambdaQuery(TaskInfo.class)
                .eq(TaskInfo::getTaskCode, taskCode)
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
                    .set(TaskInfo::getIsDel, DeleteStatus.DELETED.getCode())
                    .set(TaskInfo::getUpdateTime, LocalDateTime.now()));
            //删除任务围栏表
            iTaskFenceService.deleteByTaskId(taskInfo.getId());
            //删除任务子表
            iTaskSonService.deleteByTaskId(taskInfo.getId());
            //删除文件列表
            iTaskFileService.deleteByTaskId(taskInfo.getId());
            //删除合规
            iTaskHgComplanyService.deleteByTaskId(taskInfo.getId());
            // //不能删除本身
            // R<Void> voidR = taskInfoClient.deleteByTaskCode(taskCode);
            // if (!voidR.isSuccess()) {
            //     throw new BusinessException(voidR.getMsg());
            // }
        });
        return R.success();
    }

    @Override
    public R<Void> submitFlow(Long taskId, LoginUser loginUser) {
        log.debug("任务数据提交政府端审批:{}", taskId);
        TaskInfo taskInfo = detailsByTaskId(taskId);
        if (taskInfo == null) {
            return R.error("没有查询到任务数据");
        }
        if (!taskInfo.getStatus().equals(TaskStatusEnum.DRAFT.getStatus())) {
            return R.error("任务数据不是[未初始化]状态,无法提交");
        }
        // 校验围栏时间
        if (CollectionUtils.isNotEmpty(taskInfo.getTaskFenceList())) {
            Set<String> fenceCodeSet = taskInfo.getTaskFenceList().stream()
                    .map(TaskFence::getFenceCode)
                    .collect(Collectors.toSet());
            Map<String, ElectronicFence> electronicFenceMap;
            if (CollectionUtils.isNotEmpty(fenceCodeSet)) {
                List<ElectronicFence> electronicFences = iElectronicFenceService.selectListForCodes(fenceCodeSet);
                if (electronicFences.isEmpty()) {
                    electronicFenceMap = new HashMap<>();
                } else {
                    electronicFenceMap = electronicFences.stream().collect(Collectors.toMap(ElectronicFence::getFenceCode, t -> t));
                }
            } else {
                electronicFenceMap = new HashMap<>();
            }
            LocalDateTime taskStart = taskInfo.getTaskStartTime();
            LocalDateTime taskEnd = taskInfo.getTaskEndTime();
            String companyCode = loginUser.getCompanyCode();

            // 2. 使用 Stream 处理
            List<String> invalidFenceList = new ArrayList<>();

            for (TaskFence addTaskFenceDto : taskInfo.getTaskFenceList()) {
                String fenceCode = addTaskFenceDto.getFenceCode();

                if (electronicFenceMap.containsKey(fenceCode)) {
                    ElectronicFence electronicFence = electronicFenceMap.get(fenceCode);

                    // 设置围栏类型
                    addTaskFenceDto.setFenceType(electronicFence.getFenceType());
                    String companyCodesStr = electronicFence.getCompanyCodes();
                    if (companyCodesStr != null && !companyCodesStr.trim().isEmpty()) {
                        Set<String> companyCodeSet = Arrays.stream(companyCodesStr.split(","))
                                .collect(Collectors.toSet());

                        // 只有政府围栏且包含当前企业才需要校验
                        if (electronicFence.getFenceType() == FenceTypeEnum.GOVWL.getIntCode() &&
                                companyCodeSet.contains(companyCode)) {
                            // 合并判断条件
                            if (electronicFence.getFenceStartTime().isAfter(taskStart) ||
                                    electronicFence.getFenceEndTime().isBefore(taskEnd)) {
                                invalidFenceList.add(fenceCode);
                            }
                        }
                    }
                }
            }

            // 检查结果
            if (!invalidFenceList.isEmpty()) {
                String codes = String.join(", ", invalidFenceList);
                return R.error("围栏 " + codes + " 的适用时间与任务周期不符，请修改任务周期");
            }
        }
        SubmitFlowReq submitFlowReq = new SubmitFlowReq();
        submitFlowReq.setBusinessType(FlowBusinessTypeEnum.TASK.getBusinessType());
        submitFlowReq.setBusinessId(taskInfo.getTaskCode());
        submitFlowReq.setSubmitUserId(loginUser.getUserId());
        submitFlowReq.setSubmitUserName(loginUser.getUsername());
        submitFlowReq.setProcessId(taskInfo.getTaskProcessId());
        log.debug("发起流程入参:{}", JSON.toJSONString(submitFlowReq));
        R<Long> longR = flowProcessClient.submitFlow(submitFlowReq);
        log.debug("发起流程出参:{}", JSON.toJSONString(longR));
        if (!longR.isSuccess()) {
            return R.error(longR.getMsg());
        }
        log.debug("发起流程成功,processId:{}", longR.getData());
        return R.success();
    }

    @Override
    public R<Void> submitFlowTaskCode(String taskCode, LoginUser loginUser) {
        log.debug("任务数据提交政府端审批:{}", taskCode);
        TaskInfo taskInfo = GetByTaskCode(taskCode);
        if (taskInfo == null) {
            return R.error("没有查询到任务数据");
        }
        if (!taskInfo.getStatus().equals(TaskStatusEnum.DRAFT.getStatus())) {
            return R.error("任务数据不是[未初始化]状态,无法提交");
        }
        // 校验围栏时间
        if (CollectionUtils.isNotEmpty(taskInfo.getTaskFenceList())) {
            Set<String> fenceCodeSet = taskInfo.getTaskFenceList().stream()
                    .map(TaskFence::getFenceCode)
                    .collect(Collectors.toSet());
            Map<String, ElectronicFence> electronicFenceMap;
            if (CollectionUtils.isNotEmpty(fenceCodeSet)) {
                List<ElectronicFence> electronicFences = iElectronicFenceService.selectListForCodes(fenceCodeSet);
                if (electronicFences.isEmpty()) {
                    electronicFenceMap = new HashMap<>();
                } else {
                    electronicFenceMap = electronicFences.stream().collect(Collectors.toMap(ElectronicFence::getFenceCode, t -> t));
                }
            } else {
                electronicFenceMap = new HashMap<>();
            }
            LocalDateTime taskStart = taskInfo.getTaskStartTime();
            LocalDateTime taskEnd = taskInfo.getTaskEndTime();
            String companyCode = loginUser.getCompanyCode();

            // 2. 使用 Stream 处理
            List<String> invalidFenceList = new ArrayList<>();

            for (TaskFence addTaskFenceDto : taskInfo.getTaskFenceList()) {
                String fenceCode = addTaskFenceDto.getFenceCode();

                if (electronicFenceMap.containsKey(fenceCode)) {
                    ElectronicFence electronicFence = electronicFenceMap.get(fenceCode);

                    // 设置围栏类型
                    addTaskFenceDto.setFenceType(electronicFence.getFenceType());
                    String companyCodesStr = electronicFence.getCompanyCodes();
                    if (companyCodesStr != null && !companyCodesStr.trim().isEmpty()) {
                        Set<String> companyCodeSet = Arrays.stream(companyCodesStr.split(","))
                                .collect(Collectors.toSet());

                        // 只有政府围栏且包含当前企业才需要校验
                        if (electronicFence.getFenceType() == FenceTypeEnum.GOVWL.getIntCode() &&
                                companyCodeSet.contains(companyCode)) {
                            // 合并判断条件
                            if (electronicFence.getFenceStartTime().isAfter(taskStart) ||
                                    electronicFence.getFenceEndTime().isBefore(taskEnd)) {
                                invalidFenceList.add(fenceCode);
                            }
                        }
                    }
                }
            }

            // 检查结果
            if (!invalidFenceList.isEmpty()) {
                String codes = String.join(", ", invalidFenceList);
                return R.error("围栏 " + codes + " 的适用时间与任务周期不符，请修改任务周期");
            }
        }
        SubmitFlowReq submitFlowReq = new SubmitFlowReq();
        submitFlowReq.setBusinessType(FlowBusinessTypeEnum.TASK.getBusinessType());
        submitFlowReq.setBusinessId(taskInfo.getTaskCode());
        submitFlowReq.setSubmitUserId(loginUser.getUserId());
        submitFlowReq.setProcessId(taskInfo.getTaskProcessId());
        log.debug("发起流程入参:{}", JSON.toJSONString(submitFlowReq));
        R<Long> longR = flowProcessClient.submitFlow(submitFlowReq);
        log.debug("发起流程出参:{}", JSON.toJSONString(longR));
        if (!longR.isSuccess()) {
            return R.error(longR.getMsg());
        }
        log.debug("发起流程成功,processId:{}", longR.getData());
        return R.success();
    }

    @Override
    public R<Void> approveNotify(ApproveNotifyReq approveNotifyReq) {
        log.debug("流程审批回调,approveNotifyReq:{}", JSON.toJSONString(approveNotifyReq));
        TaskInfo taskInfo = taskInfoMapper.selectOne(Wrappers.lambdaQuery(TaskInfo.class)
                .eq(TaskInfo::getTaskCode, approveNotifyReq.getBusinessId())
                .last("limit 1"));
        if (taskInfo == null) {
            throw new BusinessException("没有查询到业务id[" + approveNotifyReq.getBusinessId() + "]的数据");
        }
        TaskInfo updateTaskInfo = new TaskInfo();
        updateTaskInfo.setId(taskInfo.getId());
        updateTaskInfo.setTaskCode(taskInfo.getTaskCode());
        updateTaskInfo.setStatus(taskInfo.getStatus());
        updateTaskInfo.setUpdateTime(LocalDateTime.now());
        updateTaskInfo.setTaskProcessStatus(approveNotifyReq.getFenceProcessStatus());
        FlowProcessStatusEnum flowProcessStatusEnum = FlowProcessStatusEnum.getByStatus(approveNotifyReq.getFenceProcessStatus());
        if (flowProcessStatusEnum == null) {
            throw new BusinessException("无法识别流程状态[" + approveNotifyReq.getFenceProcessStatus() + "]");
        }
        switch (flowProcessStatusEnum) {
            case APPROVAL: {//申请已提交
                updateTaskInfo.setTaskProcessId(approveNotifyReq.getProcessId());
                updateTaskInfo.setStatus(TaskStatusEnum.APPROVAL.getStatus());
                break;
            }
            case RETURN: {//申请驳回
                updateTaskInfo.setStatus(TaskStatusEnum.DRAFT.getStatus());
                updateTaskInfo.setReturnTime(LocalDateTime.now());
                updateTaskInfo.setApprovalTime(LocalDateTime.now());
                updateTaskInfo.setReturnReason(approveNotifyReq.getApprovalOpinion());
                break;
            }
            case COMPLETE: {//申请通过
                // 1. 状态判断，看当前时间比对开始时间
                // 还没到开始时间 待进行状态NOT_PERFORMED 加入redis的开始任务队列StartQueue和超时队列TimeoutQueue进行监控更新状态
                //进入开始时间，没有到结束时间 进行中状态PERFORMED  加入redis的超时队列TimeoutQueue进行监控更新状态
                //过了结束时间 已结束状态END  不加入redis的任何队列
                LocalDateTime now = LocalDateTime.now();
                updateTaskInfo.setApprovalTime(now);
                // 确保任务开始时间不为空（如果为空，设置为当前时间）
                if (Objects.isNull(taskInfo.getTaskStartTime())) {
                    updateTaskInfo.setTaskStartTime(now);
                }
                // 计算结束时间（如果为空且任务周期存在）
                if (Objects.isNull(taskInfo.getTaskEndTime())) {
                    Integer taskCycle = taskInfo.getTaskCycle();
                    LocalDateTime startTime = Objects.nonNull(updateTaskInfo.getTaskStartTime())
                            ? updateTaskInfo.getTaskStartTime()
                            : taskInfo.getTaskStartTime();
                    if (Objects.nonNull(taskCycle) && Objects.nonNull(startTime)) {
                        updateTaskInfo.setTaskEndTime(startTime.plusDays(taskCycle));
                    }
                }
                // 获取最终的任务开始时间和结束时间
                LocalDateTime taskStartTime = Objects.nonNull(updateTaskInfo.getTaskStartTime())
                        ? updateTaskInfo.getTaskStartTime()
                        : taskInfo.getTaskStartTime();
                LocalDateTime taskEndTime = Objects.nonNull(updateTaskInfo.getTaskEndTime())
                        ? updateTaskInfo.getTaskEndTime()
                        : taskInfo.getTaskEndTime();

                // 根据时间判断状态
                if (Objects.isNull(taskStartTime) || now.isBefore(taskStartTime)) {
                    // 情况1：还没到开始时间 - 待进行状态
                    updateTaskInfo.setStatus(TaskStatusEnum.NOT_PERFORMED.getStatus());
                    // 加入redis的开始任务队列和超时队列
                    taskTimeoutRedisService.addTaskToStartQueue(updateTaskInfo);
                    taskTimeoutRedisService.addTaskToTimeoutQueue(updateTaskInfo);
                } else if (Objects.isNull(taskEndTime) || now.isBefore(taskEndTime)) {
                    // 情况2：进入开始时间，没有到结束时间 - 进行中状态
                    updateTaskInfo.setStatus(TaskStatusEnum.PERFORMED.getStatus());
                    // 只加入redis的超时队列
                    taskTimeoutRedisService.addTaskToTimeoutQueue(updateTaskInfo);
                } else {
                    // 情况3：过了结束时间 - 已结束状态
                    updateTaskInfo.setStatus(TaskStatusEnum.END.getStatus());
                    // 不加入redis的任何队列
                }

                //修改围栏状态
                List<TaskFence> taskFences = iTaskFenceService.list(Wrappers.lambdaQuery(TaskFence.class).eq(TaskFence::getTaskCode, taskInfo.getTaskCode()));
                iElectronicFenceService.insetTaskFence(taskFences);
                break;
            }
            default: {
                throw new BusinessException("无法处理该流程状态");
            }
        }
        transactionTemplate.executeWithoutResult(status -> {
            taskInfoMapper.updateById(updateTaskInfo);
            iTaskFenceService.taskApprovedUpdateVerifyStatus(taskInfo.getId());
        });
        try {
            taskPush(taskInfo.getId());
        } catch (RuntimeException e) {
            log.error("将任务数据发送到政府端报错:", e);
        }
        return R.success();
    }

    @Override
    public R<Void> editTaskFence(List<EditTaskFenceReq> editTaskFenceReqList) {
        log.debug("修改任务围栏表:{}", JSON.toJSONString(editTaskFenceReqList));
        Map<String, List<EditTaskFenceReq>> map = editTaskFenceReqList.stream().collect(Collectors.groupingBy(EditTaskFenceReq::getTaskCode));
        Map<Long, List<EditTaskFenceReq>> resultMap = new HashMap<>();
        List<TaskInfo> list = taskInfoMapper.selectList(Wrappers.lambdaQuery(TaskInfo.class)
                .in(TaskInfo::getTaskCode, map.keySet())
                .select(TaskInfo::getId, TaskInfo::getTaskCode));
        Map<String, Long> collect = list.stream().collect(Collectors.toMap(TaskInfo::getTaskCode, TaskInfo::getId));
        map.forEach((k, v) -> {
            if (collect.containsKey(k)) {
                resultMap.put(collect.get(k), v);
            } else {
                throw new BusinessException("任务编码[" + k + "]不存在");
            }
        });
        iTaskFenceService.editTaskFence(resultMap);
        resultMap.keySet().forEach(k -> {
            taskPush(k);
        });
        return R.success();
    }

    /**
     * 将企业端数据发送到政府端
     *
     * @param taskId
     */
    public void taskPush(Long taskId) {
        TaskInfo taskInfo = detailsByTaskId(taskId);
        AddTaskInfoReq addTaskInfoReq = new AddTaskInfoReq();
        BeanUtils.copyProperties(taskInfo, addTaskInfoReq);
        if (CollectionUtils.isNotEmpty(taskInfo.getTaskFenceList())) {
            List<AddTaskFenceReq> list = taskInfo.getTaskFenceList().stream().map(taskFence -> {
                AddTaskFenceReq addTaskFenceReq = new AddTaskFenceReq();
                BeanUtils.copyProperties(taskFence, addTaskFenceReq);
                return addTaskFenceReq;
            }).collect(Collectors.toList());
            addTaskInfoReq.setTaskFenceList(list);
        } else {
            addTaskInfoReq.setTaskFenceList(new ArrayList<>());
        }
        if (CollectionUtils.isNotEmpty(taskInfo.getTaskSonList())) {
            List<AddTaskSonReq> list = taskInfo.getTaskSonList().stream().map(taskSon -> {
                AddTaskSonReq addTaskSonReq = new AddTaskSonReq();
                BeanUtils.copyProperties(taskSon, addTaskSonReq);
                return addTaskSonReq;
            }).collect(Collectors.toList());
            addTaskInfoReq.setTaskSonList(list);
        } else {
            addTaskInfoReq.setTaskSonList(new ArrayList<>());
        }
        if (CollectionUtils.isNotEmpty(taskInfo.getTaskFileList())) {
            List<AddTaskFileReq> list = taskInfo.getTaskFileList().stream().map(taskFile -> {
                AddTaskFileReq addTaskFileReq = new AddTaskFileReq();
                BeanUtils.copyProperties(taskFile, addTaskFileReq);
                return addTaskFileReq;
            }).collect(Collectors.toList());
            addTaskInfoReq.setTaskFileList(list);
        } else {
            addTaskInfoReq.setTaskFileList(new ArrayList<>());
        }
        if (CollectionUtils.isNotEmpty(taskInfo.getTaskHgComplanyList())) {
            List<AddTaskHgComplanyReq> list = taskInfo.getTaskHgComplanyList().stream().map(taskhgcomp -> {
                AddTaskHgComplanyReq addTaskHgCompReq = new AddTaskHgComplanyReq();
                BeanUtils.copyProperties(taskhgcomp, addTaskHgCompReq);
                return addTaskHgCompReq;
            }).collect(Collectors.toList());
            addTaskInfoReq.setTaskHgComplanyList(list);
        } else {
            addTaskInfoReq.setTaskHgComplanyList(new ArrayList<>());
        }
        log.debug("任务提交政府端审批请求:{}", JSON.toJSONString(addTaskInfoReq));
        R<Long> longR = taskInfoClient.submitTask(addTaskInfoReq);
        log.debug("任务提交政府端响应:{}", JSON.toJSONString(longR));
        if (longR.isSuccess()) {
            log.info("任务提交到政府端成功");
        } else {
            log.info("任务提交到政府端失败:{}", JSON.toJSONString(longR));
        }
    }

    @Override
    public List<TaskInfo> selectByElectronicFenceCode(String electronicFenceCode) {
        if (StringUtils.isEmpty(electronicFenceCode)) {
            return null;
        }
        Set<Long> set = iTaskFenceService.getTaskIdsByFenceCode(electronicFenceCode);
        if (CollectionUtils.isEmpty(set)) {
            return null;
        }
        List<TaskInfo> list = taskInfoMapper.selectBatchIds(set);
        return list;
    }

    /**
     * 根据任务ID获取任务编码
     *
     * @param taskId
     * @return
     */
    public String getNewTaskCode(Long taskId) {
        StringBuilder append = new StringBuilder(RedisConstants.ELECTRONIC_TASK_KEY_START).append(String.format("%06d", taskId));
        return append.toString();
    }

    /**
     * 生成任务编码
     *
     * @param taskType 任务类型：CJ-采集任务，HH-混合任务
     * @return 符合规范的任务编码
     */
    public String generateTaskCode(Integer taskType) {
        String taskTypeCode = taskType.equals(TaskType.Caiji.getCode()) ? "CJ" : "HH";

        // 调用数据库函数生成编码
        return taskInfoMapper.generateTaskCode(taskTypeCode);
    }

    //统计接口
    @Override
    public TaskSumMileageVo taskSumMileage(String areaCode) {
        TaskSumMileageVo taskSumMileageVo = new TaskSumMileageVo();
        List<StatisticsDataDto> areaSumMileageList = taskInfoMapper.topAreaSumMileage(areaCode);
        int sum = areaSumMileageList.stream().map(StatisticsDataDto::getValueOne).filter(StringUtils::isNotBlank).map(Integer::valueOf).mapToInt(Integer::intValue).sum();
        taskSumMileageVo.setSumMileage(sum);
        taskSumMileageVo.setAreaSumMileageList(areaSumMileageList);
        return taskSumMileageVo;
    }

    //任务围栏完成率
    @Override
    public FenceUsageStatisticsVo fenceUsageStatistics(String areaCode) {
        FenceUsageStatisticsVo fenceUsageStatisticsVo = new FenceUsageStatisticsVo();

        // 获取区域代码列表
        List<String> areaCodeList = new ArrayList<>();
        if (Objects.nonNull(areaCode)) {
            List<BaseArea> allByAreaCode = iBaseAreaService.getAllByAreaCode(areaCode);
            areaCodeList = CollectionUtils.isEmpty(allByAreaCode) ? Collections.singletonList(areaCode)
                    : allByAreaCode.stream().map(BaseArea::getAreaCode).collect(Collectors.toList());
        }

        List<TaskInfo> taskInfoList = taskInfoMapper.selectList(Wrappers.lambdaQuery(TaskInfo.class)
                .eq(TaskInfo::getIsDel, 0)
                .ne(TaskInfo::getStatus, TaskStatusEnum.DRAFT.getStatus()));
        if (CollectionUtils.isEmpty(taskInfoList)) {
            return fenceUsageStatisticsVo;
        }
        List<Long> taskIdList = taskInfoList.stream().map(TaskInfo::getId).collect(Collectors.toList());
        List<String> taskCodeList = taskInfoList.stream().map(TaskInfo::getTaskCode).collect(Collectors.toList());

        // 获取任务围栏列表
        List<TaskFence> taskFenceList = iTaskFenceService.list(Wrappers.lambdaQuery(TaskFence.class)
                .in(TaskFence::getTaskId, taskIdList)
                .in(CollectionUtils.isNotEmpty(areaCodeList), TaskFence::getEareCode, areaCodeList));

        // 获取任务运行车辆信息，并按taskCode分组
        List<TaskRunCarInfo> taskRunCarInfos = taskRunCarInfoMapper.selectList(Wrappers.lambdaQuery(TaskRunCarInfo.class)
                .in(TaskRunCarInfo::getTaskCode, taskCodeList));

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

        fenceUsageStatisticsVo.setFenceUsageCount((int) useFenceCount);
        fenceUsageStatisticsVo.setFenceCount(taskFenceList.size());
        fenceUsageStatisticsVo.setFenceNotUsageCount((int) fenceNotUsageCount);
        fenceUsageStatisticsVo.setFenceUsageRatio(BigDecimal.ZERO);
        if (CollectionUtils.isNotEmpty(taskFenceList)) {
            BigDecimal ratio = new BigDecimal(useFenceCount).multiply(new BigDecimal(100)).divide(new BigDecimal(fenceUsageStatisticsVo.getFenceCount()), 2, RoundingMode.DOWN);
            fenceUsageStatisticsVo.setFenceUsageRatio(ratio);
        }
        return fenceUsageStatisticsVo;
    }

    //获取任务子项的数量
    private List<StatisticsDataDto> GetSonTaskCount(LocalDateTime start, LocalDateTime end) {
        List<StatisticsDataDto> resList = new ArrayList<>();
        TaskSon tempson = new TaskSon();
        List<TaskSon> templist = taskSonMapper.queryTaskStatisticsList(tempson, start, end);
        int count1 = 0;
        int count2 = 0;
        int count3 = 0;
        int count4 = 0;
        int count5 = 0;
        int count6 = 0;
        int count7 = 0;
        int count8 = 0;
        int countEnd1 = 0;
        int countEnd2 = 0;
        int countEnd3 = 0;
        int countEnd4 = 0;
        int countEnd5 = 0;
        int countEnd6 = 0;
        int countEnd7 = 0;
        int countEnd8 = 0;
        for (TaskSon item : templist) {
            if (item.getTaskSonCode().equals("1")) {
                count1++;
                if (item.getTaskProcessStatus() != null && item.getTaskProcessStatus().equals(TaskStatusEnum.END.getStatus()))
                    countEnd1++;
            }
            if (item.getTaskSonCode().equals("2")) {
                count2++;
                if (item.getTaskProcessStatus() != null && item.getTaskProcessStatus().equals(TaskStatusEnum.END.getStatus()))
                    countEnd2++;
            }

            if (item.getTaskSonCode().equals("3")) {
                count3++;
                if (item.getTaskProcessStatus() != null && item.getTaskProcessStatus().equals(TaskStatusEnum.END.getStatus()))
                    countEnd3++;
            }

            if (item.getTaskSonCode().equals("4")) {
                count4++;
                if (item.getTaskProcessStatus() != null && item.getTaskProcessStatus().equals(TaskStatusEnum.END.getStatus()))
                    countEnd4++;
            }

            if (item.getTaskSonCode().equals("5")) {
                count5++;
                if (item.getTaskProcessStatus() != null && item.getTaskProcessStatus().equals(TaskStatusEnum.END.getStatus()))
                    countEnd5++;
            }

            if (item.getTaskSonCode().equals("6")) {
                count6++;
                if (item.getTaskProcessStatus() != null && item.getTaskProcessStatus().equals(TaskStatusEnum.END.getStatus()))
                    countEnd6++;
            }

            if (item.getTaskSonCode().equals("7")) {
                count7++;
                if (item.getTaskProcessStatus() != null && item.getTaskProcessStatus().equals(TaskStatusEnum.END.getStatus()))
                    countEnd7++;
            }

            if (item.getTaskSonCode().equals("8")) {
                count8++;
                if (item.getTaskProcessStatus() != null && item.getTaskProcessStatus().equals(TaskStatusEnum.END.getStatus()))
                    countEnd8++;
            }

        }

        StatisticsDataDto vo1 = new StatisticsDataDto();
        vo1.setKey("采集");
        vo1.setValueOne(String.valueOf(countEnd1));
        vo1.setValueTwo(String.valueOf(count1));
        resList.add(vo1);

        StatisticsDataDto vo2 = new StatisticsDataDto();
        vo2.setKey("处理");
        vo2.setValueTwo(String.valueOf(count2));
        vo2.setValueOne(String.valueOf(countEnd2));
        resList.add(vo2);

        StatisticsDataDto vo3 = new StatisticsDataDto();
        vo3.setKey("存储");
        vo3.setValueTwo(String.valueOf(count3));
        vo3.setValueOne(String.valueOf(countEnd3));
        resList.add(vo3);

        StatisticsDataDto vo4 = new StatisticsDataDto();
        vo4.setKey("传输");
        vo4.setValueTwo(String.valueOf(count4));
        vo4.setValueOne(String.valueOf(countEnd4));
        resList.add(vo4);

        StatisticsDataDto vo5 = new StatisticsDataDto();
        vo5.setKey("使用");
        vo5.setValueTwo(String.valueOf(count5));
        vo5.setValueOne(String.valueOf(countEnd5));
        resList.add(vo5);

        StatisticsDataDto vo6 = new StatisticsDataDto();
        vo6.setKey("共享");
        vo6.setValueTwo(String.valueOf(count6));
        vo6.setValueOne(String.valueOf(countEnd6));
        resList.add(vo6);

        StatisticsDataDto vo7 = new StatisticsDataDto();
        vo7.setKey("出境");
        vo7.setValueTwo(String.valueOf(count7));
        vo7.setValueOne(String.valueOf(countEnd7));
        resList.add(vo7);

        StatisticsDataDto vo8 = new StatisticsDataDto();
        vo8.setKey("销毁");
        vo8.setValueTwo(String.valueOf(count8));
        vo8.setValueOne(String.valueOf(countEnd8));
        resList.add(vo8);
        return resList;
    }

    /**
     * 任务记录统计,key:子任务类型,valueOne:任务环节数量,valueTwo:完成数
     *
     * @param start 开始时间
     * @param end   结束时间
     * @return
     */
    @Override
    public List<StatisticsDataDto> queryTaskStatisticsList(LocalDateTime start, LocalDateTime end) {
        /*
        SysDictDataDto dictData = new SysDictDataDto();
        dictData.setDictType("business_type");
        List<SysDictData> dictDataList = iSysDictDataService.selectDictDataList(dictData);
        List<StatisticsDataDto> taskSonCountList = taskInfoMapper.queryTaskSonCountList(start, end);
        Map<Integer,Integer> resList = iTaskSonService.GetTaskSonCodeNum(start, end);
        Map<String, String> taskSonCountMap = taskSonCountList.stream().collect(Collectors.toMap(StatisticsDataDto::getKey, StatisticsDataDto::getValueOne));
        List<StatisticsDataDto> collect = dictDataList.stream().map(sysDictData -> {
            //子任务对应的日志记录条数
            StatisticsDataDto sd = new StatisticsDataDto();
            sd.setKey(sysDictData.getDictLabel());
            sd.setValueOne("0");
            sd.setValueTwo("0");
            //采集
            if (sysDictData.getDictValue().equals(String.valueOf(BusinessType.FETCH.getCode()))) {
                Integer count = taskRunCarInfoMapper.queryCarRunInfoCount(start, end);
                sd.setValueTwo(count.toString());
            }
            else if (sysDictData.getDictValue().equals(String.valueOf(BusinessType.PROCESS.getCode()))) {
                Integer count = taskCompleteMapper.queryCompleteTaskRunCount(start, end);
                sd.setValueTwo(count.toString());
            }
            else if (sysDictData.getDictValue().equals(String.valueOf(BusinessType.STORE.getCode())))
            {
                Integer count = taskSaveInfoMapper.querySaveTaskRunCount(start, end);
                sd.setValueTwo(count.toString());
            }
            else if (sysDictData.getDictValue().equals(String.valueOf(BusinessType.TRANSPORT.getCode())))
            {
                Integer count = taskUseInfoMapper.queryUseTaskRunCount(start, end);
                sd.setValueTwo(count.toString());
            }
            else if (sysDictData.getDictValue().equals(String.valueOf(BusinessType.USE.getCode())))
            {
                Integer count = taskRunShareMapper.queryshareTaskRunCount(start, end);
                sd.setValueTwo(count.toString());
            }
            else if (sysDictData.getDictValue().equals(String.valueOf(BusinessType.SHARE.getCode())))
            {
                Integer count = taskRunShareMapper.queryshareTaskRunCount(start, end);
                sd.setValueTwo(count.toString());
            }
            else if (sysDictData.getDictValue().equals(String.valueOf(BusinessType.OUTBOUND.getCode())))
            {
                Integer count = taskRunOutMapper.queryOutTaskRunCount(start, end);
                sd.setValueTwo(count.toString());
            }
            else if (sysDictData.getDictValue().equals(String.valueOf(BusinessType.DESTROY.getCode())))
            {
                Integer count = taskDestoryMapper.queryDestoryTaskRunCount(start, end);
                sd.setValueTwo(count.toString());
            }
            if(taskSonCountMap.containsKey(sysDictData.getDictValue())) {
                sd.setValueOne(taskSonCountMap.get(sysDictData.getDictValue()));
                Integer num = resList.get(7); if(null != num) { sd.setValueOne(Integer.toString(num)); }
            }
            return sd;
        }).collect(Collectors.toList());
        return collect;
         */
        return GetSonTaskCount(start, end);
    }

    //中断或重启任务接口
    public R<Void> updateStatus(String taskCode, Integer status, String closeReason, LoginUser loginUser) {
        TaskInfo taskInfo = taskInfoMapper.selectOne(Wrappers.lambdaQuery(TaskInfo.class)
                .eq(TaskInfo::getTaskCode, taskCode)
                .last("limit 1"));
        if (taskInfo == null) {
            return R.error("任务编码[" + taskCode + "]不存在");
        }
        TaskStatusEnum taskStatusEnum = TaskStatusEnum.getByEnum(status);
        if (taskStatusEnum == null) {
            return R.error("无法识别当前更新状态[" + status + "]");
        }
        if(Objects.equals(YesOrNoStatus.YES.getCode(),taskInfo.getLastClose())){
            return R.error("任务已被政府限制执行，暂无法开启");
        }
        Set<Integer> set = new HashSet<>(Arrays.asList(TaskStatusEnum.PERFORMED.getStatus(), TaskStatusEnum.PAUSE.getStatus()));
        if (!set.contains(taskInfo.getStatus())) {
            return R.error("只有状态为[进行中/已暂停]才能进行操作");
        }
        TaskInfo updateTaskInfo = new TaskInfo();
        updateTaskInfo.setId(taskInfo.getId());
        updateTaskInfo.setStatus(status);
        updateTaskInfo.setCloseReason(closeReason);
        TaskInfoLog taskInfoLog = new TaskInfoLog();
        if (loginUser != null) {
            updateTaskInfo.setUpdaterId(loginUser.getUserId());
            updateTaskInfo.setUpdater(loginUser.getUsername());
            taskInfoLog.setCreator(loginUser.getUsername());
            CompanyInfo companyInfo = iCompanyInfoService.getCompanyInfo();
            taskInfoLog.setOperator(companyInfo.getCompanyName());
        }
        LocalDateTime now = LocalDateTime.now();
        updateTaskInfo.setUpdateTime(now);

        List<TaskFence> taskFences = iTaskFenceService.selectByTaskId(taskInfo.getId());
        if (Objects.equals(status, TaskStatusEnum.PERFORMED.getStatus())) {
            taskFences.forEach(taskFence -> taskFence.setStatus(Short.valueOf("1")));
        } else {
            taskFences.forEach(taskFence -> taskFence.setStatus(Short.valueOf("0")));
        }
        iTaskFenceService.updateBatchById(taskFences);

        transactionTemplate.executeWithoutResult(transactionStatus -> {
            taskInfoMapper.updateById(updateTaskInfo);
            //记录操作日志
            taskInfoLog.setCreateTime(now);
            taskInfoLog.setInterruptionReason(closeReason);
            taskInfoLog.setTaskCode(taskCode);
            taskInfoLog.setStatus(status);
            taskInfoLogMapper.insert(taskInfoLog);

            TaskInfoLogReq taskInfoLogReq = new TaskInfoLogReq();
            BeanUtils.copyProperties(taskInfoLog, taskInfoLogReq);
            log.debug("中断或重启任务接口同步到政府端请求,taskCode:{},status:{}", taskCode, status);
            R<Void> voidR = taskInfoClient.updateGovStatus(taskInfoLogReq);

            AnnouncementNoticeReq announcementNoticeReq = new AnnouncementNoticeReq();
            announcementNoticeReq.setType(2);
            announcementNoticeReq.setBusinessType(NoticeBusinessTypeEnum.TASK.getBusinessType());
            if (Objects.equals(status, TaskStatusEnum.PERFORMED.getStatus())) {
                announcementNoticeReq.setTitle("重启任务通知");
                announcementNoticeReq.setContent("通知:，" + now + "，重启了任务:" + taskCode + taskInfo.getTaskName());
            } else {
                announcementNoticeReq.setTitle("暂停任务通知");
                announcementNoticeReq.setContent("通知:，" + now + "，因【" + closeReason + "】，暂停了任务:" + taskCode + taskInfo.getTaskName());
            }
            announcementNoticeReq.setPublishTime(now);
            noticeGovClient.noticeGovernment(announcementNoticeReq);
            log.debug("中断或重启任务接口同步到政府端响应,taskCode:{},status:{}", taskCode, status);
            if (voidR.isSuccess()) {
                log.debug("中断或重启任务接口同步到政府端成功");
            } else {
                log.debug("中断或重启任务接口同步到政府端失败");
                throw new RuntimeException("中断或重启任务接口同步到政府端失败:" + voidR.getMsg());
            }


        });
        return R.success();
    }

    @Override
    public R<Void> updateGovTaskInfo(List<TaskInfoReq> taskInfoReqList) {
        R<Void> voidR = taskInfoClient.updateGovTaskInfo(taskInfoReqList);
        if (voidR.isSuccess()) {
            log.debug("同步更新政府端任务信息成功");
        } else {
            log.debug("同步更新政府端任务信息失败");
            throw new RuntimeException("同步更新政府端任务信息失败:" + voidR.getMsg());
        }
        return R.success();
    }

    @Override
    public R<Void> updateCompanyTaskStatus(TaskInfoLogReq taskInfoLogReq) {
        String taskCode = taskInfoLogReq.getTaskCode();
        TaskInfo taskInfo = taskInfoMapper.selectOne(Wrappers.lambdaQuery(TaskInfo.class)
                .eq(TaskInfo::getTaskCode, taskCode)
                .last("limit 1"));
        if (taskInfo == null) {
            return R.error("任务编码[" + taskCode + "]不存在");
        }
        TaskInfo updateTaskInfo = new TaskInfo();
        updateTaskInfo.setId(taskInfo.getId());
        Integer status = taskInfoLogReq.getStatus();
        updateTaskInfo.setStatus(status);
        String interruptionReason = taskInfoLogReq.getInterruptionReason();
        updateTaskInfo.setCloseReason(interruptionReason);
        updateTaskInfo.setUpdateTime(taskInfoLogReq.getCreateTime());
        if(TaskStatusEnum.PERFORMED.getStatus().equals(status)){
            updateTaskInfo.setLastClose(YesOrNoStatus.NO.getCode());
        }
        if(TaskStatusEnum.PAUSE.getStatus().equals(status)){
            updateTaskInfo.setLastClose(YesOrNoStatus.YES.getCode());
            updateTaskInfo.setLastCloseTime(LocalDateTime.now());
        }
        taskInfoMapper.updateById(updateTaskInfo);
        //开启或关闭任务内围栏
        List<TaskFence> taskFences = iTaskFenceService.selectByTaskId(taskInfo.getId());
        if (Objects.equals(taskInfoLogReq.getStatus(), TaskStatusEnum.PERFORMED.getStatus())) {
            taskFences.forEach(taskFence -> taskFence.setStatus(Short.valueOf("1")));
        } else {
            taskFences.forEach(taskFence -> taskFence.setStatus(Short.valueOf("0")));
        }
        iTaskFenceService.updateBatchById(taskFences);
        //记录操作日志
        TaskInfoLog taskInfoLog = new TaskInfoLog();
        BeanUtils.copyProperties(taskInfoLogReq, taskInfoLog);
        taskInfoLogMapper.insert(taskInfoLog);
        return R.success();
    }

    //任务记录统计接口

    //提交审批接口

    //回调接口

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
                .eq(queryTaskInfoDto.getId() != null, TaskInfo::getId, queryTaskInfoDto.getId())
                .eq(queryTaskInfoDto.getTaskType() != null, TaskInfo::getTaskType, queryTaskInfoDto.getTaskType())
                .eq(queryTaskInfoDto.getTaskCode() != null, TaskInfo::getTaskCode, queryTaskInfoDto.getTaskCode())
                .eq(queryTaskInfoDto.getStatus() != null, TaskInfo::getStatus, queryTaskInfoDto.getStatus())
                .eq(queryTaskInfoDto.getTaskProcessStatus() != null, TaskInfo::getTaskProcessStatus, queryTaskInfoDto.getTaskProcessStatus())
                .ge(queryTaskInfoDto.getCreateTimeStart() != null, TaskInfo::getCreateTime, queryTaskInfoDto.getCreateTimeStart())
                .le(queryTaskInfoDto.getCreateTimeEnd() != null, TaskInfo::getCreateTime, queryTaskInfoDto.getCreateTimeEnd())
                .eq(queryTaskInfoDto.getTaskCycle() != null, TaskInfo::getTaskCycle, queryTaskInfoDto.getTaskCycle())
                .eq(queryTaskInfoDto.getCityCode() != null, TaskInfo::getCityCode, queryTaskInfoDto.getCityCode())
                .eq(TaskInfo::getIsDel, DeleteStatus.ACTIVE.getCode())
                .orderByDesc(TaskInfo::getCreateTime)  // createTime 倒序
                .orderByAsc(TaskInfo::getTaskProcessStatus) //
                .orderByAsc(TaskInfo::getStatus);   // status 倒序

        if (queryTaskInfoDto.getDraftStatusFlag() == null || queryTaskInfoDto.getDraftStatusFlag().equals(0)) {
            lambdaQueryWrapper.ne(TaskInfo::getStatus, TaskStatusEnum.DRAFT.getStatus());
            lambdaQueryWrapper.ne(TaskInfo::getTaskProcessStatus, ProcessStatus.DRAFT.getCode());

        } else {
            lambdaQueryWrapper.and(wrapper ->
                    wrapper.eq(TaskInfo::getStatus,  TaskStatusEnum.DRAFT.getStatus())
                            .or()
                            .eq(TaskInfo::getTaskProcessStatus, ProcessStatus.DRAFT.getCode())
            );
        }
        return lambdaQueryWrapper;
    }

}
