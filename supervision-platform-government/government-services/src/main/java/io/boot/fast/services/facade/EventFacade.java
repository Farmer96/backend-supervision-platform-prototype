package io.boot.fast.services.facade;

import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import io.boot.fast.api.company.model.TaskErrorAppealNotifyBody;
import io.boot.fast.api.government.model.res.TaskErrorInfoRes;
import io.boot.fast.api.government.model.res.TaskErrorReviewLogRes;
import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.geo.CaPoint;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.*;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.dao.domain.dto.EventListDto;
import io.boot.fast.dao.domain.dto.EventListParam;
import io.boot.fast.dao.domain.dto.EventStatisticsDto;
import io.boot.fast.dao.domain.entity.*;
import io.boot.fast.dao.domain.vo.EventTaskErrorVo;
import io.boot.fast.dao.domain.vo.workflow.CurrentNodeVo;
import io.boot.fast.dao.mapper.TaskRunCarInfoMapper;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.domain.vo.event.EvenDetailVo;
import io.boot.fast.services.domain.vo.event.EventCountVo;
import io.boot.fast.services.domain.vo.event.EventListVo;
import io.boot.fast.services.domain.vo.event.StatisticsEventVo;
import io.boot.fast.services.feign.CompanyInfoContext;
import io.boot.fast.services.feign.client.TaskErrorAppealNotifyClient;
import io.boot.fast.services.feign.client.TaskErrorBaseClientGovern;
import io.boot.fast.services.helper.DictHelper;
import io.boot.fast.services.helper.SecurityUtils;
import io.boot.fast.services.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * @author qq
 */
@Slf4j
@Service
public class EventFacade {

    @Resource
    private ICompanyInfoService companyInfoService;

    @Resource
    private ITaskErrorBaseService taskErrorBaseService;

    @Resource
    private ITaskRunCarInfoService taskRunCarInfoService;

    @Resource
    private ITaskInfoService taskInfoService;

    @Resource
    private ITaskSonService taskSonService;

    @Resource
    private IElectronicFenceService electronicFenceService;

    @Resource
    private IBaseAreaService baseAreaService;

    @Resource
    private TaskErrorAppealNotifyClient taskErrorAppealNotifyClient;

    @Resource
    private IFlowProcessService flowProcessService;

    @Resource
    private ICarInfoService carInfoService;

    @Resource
    private TaskRunCarInfoMapper taskRunCarInfoMapper;

    @Resource
    private TaskOperationService taskOperationService;

    @Resource
    private TaskErrorBaseClientGovern taskErrorBaseClientGovern;

    @Resource
    private ITaskErrorInfoService taskErrorInfoService;

    @Resource
    private IFlowProcessService iFlowProcessService;

    @Resource
    private ITaskErrorInfoService iTaskErrorInfoService;

    @Resource
    private TaskBusinessInfoService taskBusinessInfoService;

    /**
     * 异常统计
     */
    public EventCountVo countEvent() {
        Map<String, Object> map = taskErrorBaseService.getMap(Wrappers.<TaskErrorBase>query().select("count(*) count_total," +
                "count(case when appeal_status='" + EventAppealStatus.SUCCEED.getCode() + "' then 1 end) count_succeed," +
                "count(case when appeal_status='" + EventAppealStatus.FAILED.getCode() + "' then 1 end) count_failed," +
                "count(case when appeal_status='" + EventAppealStatus.SUBMIT.getCode() + "' then 1 end) count_submit," +
                "count(case when appeal_status='" + EventAppealStatus.WAITING.getCode() + "' then 1 end) count_waiting")
        );
        int countTotal = Integer.parseInt(map.getOrDefault("count_total", "0").toString());
        int countSucceed = Integer.parseInt(map.getOrDefault("count_succeed", "0").toString());
        int countFailed = Integer.parseInt(map.getOrDefault("count_failed", "0").toString());
        int countSubmit = Integer.parseInt(map.getOrDefault("count_submit", "0").toString());
        int countWaiting = Integer.parseInt(map.getOrDefault("count_waiting", "0").toString());
        EventCountVo result = new EventCountVo();
        result.setTotal(countTotal);
        result.setProcessed(countSucceed);
        result.setRejected(countFailed);
        result.setSubmit(countSubmit);
        result.setWaiting(countWaiting);
        return result;
    }

    /**
     * 异常记录
     *
     * @param year 年份
     */
    public StatisticsEventVo statisticsEvent(Integer year) {
        if (Objects.isNull(year)) {
            year = LocalDate.now().getYear();
        }
        LocalDateTime startTime = LocalDateTime.of(year, 1, 1, 0, 0, 0);
        LocalDateTime endTime = LocalDateTime.of(year, 12, 31, 23, 59, 59);

        List<EventStatisticsDto> statisticsList = taskErrorBaseService.statisticsEventByMonth(startTime, endTime);
        List<StatisticsEventVo.Count> total = Lists.newArrayList();
        List<StatisticsEventVo.Count> appealed = Lists.newArrayList();
        List<StatisticsEventVo.Count> processed = Lists.newArrayList();
        for (EventStatisticsDto dto : statisticsList) {
            String item = dto.getItem();
            item = item.startsWith("0") ? item.substring(1) : item;
            item = item + "月";
            total.add(new StatisticsEventVo.Count(item, dto.getTotal()));
            appealed.add(new StatisticsEventVo.Count(item, dto.getAppealed()));
            processed.add(new StatisticsEventVo.Count(item, dto.getProcessed()));
        }
        return new StatisticsEventVo(total, appealed, processed);
    }

    private void GetErrorTaskInfo(String taskCode, Long complayid, EventListVo vo) {
        if (null != taskCode) return;
        TaskInfo taskinfo = taskInfoService.selectByCompanyIdAndTaskCode(complayid, taskCode);
        if (null == taskinfo) return;
        vo.setTaskName(taskinfo.getTaskName());
        vo.setTaskType(taskinfo.getTaskType().toString());
        vo.setTaskStatus(taskinfo.getStatus().toString());
    }

    /**
     * 异常列表
     */
    public PageResult<EventListVo> listEvent(EventListParam param, LoginUser currentUser) {
        List<EventListDto> list = taskErrorBaseService.listEvent(param);
        if (CollectionUtils.isEmpty(list)) {
            return PageResult.empty(list);
        }
        Map<String, String> companyTypeMap = DictHelper.getDictMap(DictTypeConstants.COMPANY_TYPE);
        Map<String, String> taskTypeMap = DictHelper.getDictMap(DictTypeConstants.TASK_TYPE);
        Map<String, String> businessTypeMap = DictHelper.getDictMap(DictTypeConstants.BUSINESS_TYPE);
        Map<String, String> taskStatusMap = DictHelper.getDictMap(DictTypeConstants.TASK_STATUS);
        Map<String, String> appealMap = DictHelper.getDictMap(DictTypeConstants.EVENT_APPEAL_STATUS);
        Set<Long> processIdSet = list.stream().map(EventListDto::getFlowProcessId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, CurrentNodeVo> actionButtonMap = iFlowProcessService.queryActionButtonMap(processIdSet, currentUser);
        List<TaskErrorInfo> taskErrorInfoList = Optional.ofNullable(iTaskErrorInfoService.list()).orElseGet(ArrayList::new);
        Map<String, List<TaskErrorInfoRes>> taskErrorInfoMap = taskErrorInfoList.stream()
                .filter(Objects::nonNull)
                .filter(info -> org.apache.commons.lang3.StringUtils.isNotBlank(info.getTaskErrorCode()))
                .collect(Collectors.groupingBy(
                        TaskErrorInfo::getTaskErrorCode,
                        LinkedHashMap::new,
                        Collectors.mapping(info -> {
                            TaskErrorInfoRes res = new TaskErrorInfoRes();
                            BeanUtils.copyProperties(info, res);
                            return res;
                        }, Collectors.toList())
                ));
        return PageResult.of(list, x -> {
            EventListVo vo = new EventListVo();
            BeanUtils.copyProperties(x, vo);
            vo.setCompanyTypeText(companyTypeMap.get(x.getCompanyType()));
            vo.setTaskTypeText(taskTypeMap.get(x.getTaskType()));
            vo.setBusinessTypeText(businessTypeMap.get(x.getBusinessType()));
            vo.setTaskStatusText(taskStatusMap.get(x.getTaskStatus()));
            vo.setAppealStatusText(appealMap.get(x.getAppealStatus()));
            GetErrorTaskInfo(x.getTaskCode(), x.getCompanyId(), vo);
            List<TaskErrorInfoRes> resList = new ArrayList<>();
            String errorCode = x.getErrorCode();
            String taskErrorTypeText = "";
            if (StringUtils.hasText(errorCode)) {
                List<String> taskErrorCodeList = Arrays.asList(errorCode.split(","));
                resList = taskErrorCodeList.stream().filter(code -> Objects.nonNull(taskErrorInfoMap.get(code))).flatMap(code -> taskErrorInfoMap.get(code).stream()).collect(Collectors.toList());
                taskErrorTypeText = resList.stream().map(TaskErrorInfoRes::getTaskErrorTypeText).distinct().collect(Collectors.joining(","));
            }
            if (x.getFlowProcessId() != null && actionButtonMap.containsKey(x.getFlowProcessId())) {
                vo.setCurrentNode(actionButtonMap.get(x.getFlowProcessId()));
            }
            vo.setTaskErrorInfoResList(resList);
            vo.setErrorTypeText(taskErrorTypeText);
            String statusCode = vo.getProcessStatus();
            if (statusCode == null || statusCode.equals(ErrorHandleStatus.WCL.getDictCode())) {
                vo.setProcessStatus("未处理");
            } else if (statusCode.equals(ErrorHandleStatus.YCL.getDictCode())) {
                vo.setProcessStatus("已完成");
            } else {
                vo.setProcessStatus("处理中");
            }
            return vo;
        });
    }

    /**
     * 异常原因详情
     *
     * @param id 异常日志id
     */
    public EvenDetailVo detailEvent(Long id) {
        TaskErrorBase taskErrorBase = taskErrorBaseService.getById(id);
        if (null == taskErrorBase) {
            return null;
        }
        EvenDetailVo result = new EvenDetailVo();

        String errorCodes = Arrays.stream(taskErrorBase.getTaskErrorCode().split(",")).map(x -> x.substring(0, 2)).collect(Collectors.joining(","));
        result.setErrorCode(DictHelper.getDictLabel(DictTypeConstants.TASK_LOG_ERROR_TYPE, errorCodes));
        result.setErrorText(taskErrorBase.getTaskErrorText());

        CarInfo carInfo = carInfoService.selectByVinAndCompanyId(taskErrorBase.getCarVim(), taskErrorBase.getCompanyId());
        if (null != taskErrorBase.getTaskCode()) {
            TaskInfo taskInfo = taskInfoService.selectByCompanyIdAndTaskCode(taskErrorBase.getCompanyId(), taskErrorBase.getTaskCode());
            ElectronicFence electronicFence = new ElectronicFence();
            BaseArea baseArea = baseAreaService.getByAreaCode(Objects.nonNull(electronicFence.getFenceCityCode()) ? electronicFence.getFenceCityCode() : taskInfo.getCityCode());
            List<ElectronicFence> fenceList = electronicFenceService.list(Wrappers.<ElectronicFence>lambdaQuery()
                    .eq(ElectronicFence::getFenceCode, taskErrorBase.getElectronicFenceCode()));
            if (!CollectionUtils.isEmpty(fenceList)) {
                electronicFence = fenceList.get(0);
            }
            result.setId(taskErrorBase.getId());
            result.setTaskName(taskInfo.getTaskName());
            Integer taskType = taskInfo.getTaskType();
            if (Objects.nonNull(taskType)) {
                result.setTaskType(taskType.toString());
                result.setTaskTypeText(DictHelper.getDictLabel(DictTypeConstants.TASK_TYPE, taskType.toString()));
            }
            result.setBusinessType(taskErrorBase.getTaskSonCode());
            result.setExceptionCode(taskErrorBase.getExceptionCode());
            result.setBusinessTypeText(DictHelper.getDictLabel(DictTypeConstants.BUSINESS_TYPE, taskErrorBase.getTaskSonCode()));
            result.setFenceName(electronicFence.getFenceName());
            result.setFenceCode(electronicFence.getFenceCode());
            result.setVin(taskErrorBase.getCarVim());

            Integer taskCycle = taskInfo.getTaskCycle();
            if (Objects.nonNull(taskCycle)) {
                result.setTaskCycle(taskCycle.toString());
                result.setTaskCycleText(taskCycle + "天");
            }
            LocalDateTime createTime = taskErrorBase.getCreateTime();
            result.setCreateTime(createTime);
            if (Objects.nonNull(baseArea)) {
                result.setArea(baseArea.concatAddress());
            }
        }

        Map<String, Object> taskBusinessDataSize = taskBusinessInfoService.getTaskBusinessDataSize(taskErrorBase.getTaskRunCarInfoId(), taskErrorBase.getTaskSonCode(), taskErrorBase.getCompanyId());

        if (Objects.nonNull(carInfo)) {
            result.setPzAlgorithm(carInfo.getCarVersionJp());
            result.setTmAlgorithm(carInfo.getCarVersionSf());
            result.setJmAlgorithm(carInfo.getCarVersionJm());
        }
        result.setDataType(taskBusinessDataSize.getOrDefault("dataType", "").toString());
        result.setDataTypeText(taskBusinessDataSize.getOrDefault("dataTypeText", "").toString());
        result.setDataSize(Double.valueOf(taskBusinessDataSize.getOrDefault("dataSize", "0").toString()));
        result.setMileage(Double.valueOf(taskBusinessDataSize.getOrDefault("mileage", "0").toString()));
        result.setDuration(Integer.valueOf(taskBusinessDataSize.getOrDefault("duration", "0").toString()));
        LocalDateTime createTime = taskErrorBase.getCreateTime();
        if (Objects.nonNull(result.getDuration())) {
            LocalDateTime time = createTime.minusMinutes(result.getDuration());
            result.setEndTime(time);
        }
        result.setExceptionCategory(taskErrorBase.getExceptionCategory());
        result.setAppealStatus(taskErrorBase.getAppealStatus());
        result.setAppealStatusText(DictHelper.getDictLabel(DictTypeConstants.EVENT_APPEAL_STATUS, taskErrorBase.getAppealStatus()));
        result.setAppealDesc(taskErrorBase.getAppealDesc());
        result.setAppealRemark(taskErrorBase.getAppealRemark());
        result.setAppealTime(taskErrorBase.getAppealTime());
        result.setAttach(taskErrorBase.getAttach());

        Long flowProcessId = taskErrorBase.getFlowProcessId();
        if (Objects.nonNull(flowProcessId)) {
            Set<Long> processIdSet = Sets.newHashSet(flowProcessId);
            Map<Long, CurrentNodeVo> actionButtonMap = flowProcessService.queryActionButtonMap(processIdSet, SecurityUtils.getLoginUser());
            if (actionButtonMap.containsKey(flowProcessId)) {
                result.setCurrentNode(actionButtonMap.get(flowProcessId));
            }
        }
        result.setFlowProcessId(flowProcessId);

        // 6. 电子围栏信息
        if (Objects.nonNull(taskBusinessDataSize.get("fenceCode"))) {
            ElectronicFence electronicFence = new ElectronicFence();
            List<ElectronicFence> fenceList = electronicFenceService.list(Wrappers.<ElectronicFence>lambdaQuery().eq(ElectronicFence::getFenceCode, taskBusinessDataSize.get("fenceCode").toString()));
            if (!CollectionUtils.isEmpty(fenceList)) {
                electronicFence = fenceList.get(0);
            }
            result.setFenceName(electronicFence.getFenceName());
            result.setFenceCode(electronicFence.getFenceCode());
        }

        // 查询审批日志列表
        CompanyInfo companyInfo = companyInfoService.getById(taskErrorBase.getCompanyId());
        try {
            CompanyInfoContext.setCompanyInfo(companyInfo);
            R<List<TaskErrorReviewLogRes>> listR = taskErrorBaseClientGovern.getLogListById(Long.valueOf(taskErrorBase.getDataId()));
            if (listR.isSuccess() && listR.getData() != null) {
                result.setLogResList(listR.getData());
            }
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }

        String taskErrorTypeText = "";
        List<TaskErrorInfoRes> resList = new ArrayList<>();
        if (StringUtils.hasText(taskErrorBase.getTaskErrorCode())) {
            List<TaskErrorInfo> taskErrorInfoList = Optional.ofNullable(iTaskErrorInfoService.list()).orElseGet(ArrayList::new);
            Map<String, List<TaskErrorInfoRes>> taskErrorInfoMap = taskErrorInfoList.stream()
                    .filter(Objects::nonNull)
                    .filter(info -> org.apache.commons.lang3.StringUtils.isNotBlank(info.getTaskErrorCode()))
                    .collect(Collectors.groupingBy(
                            TaskErrorInfo::getTaskErrorCode,
                            LinkedHashMap::new,
                            Collectors.mapping(info -> {
                                TaskErrorInfoRes res = new TaskErrorInfoRes();
                                BeanUtils.copyProperties(info, res);
                                return res;
                            }, Collectors.toList())
                    ));
            List<String> taskErrorCodeList = Arrays.asList(taskErrorBase.getTaskErrorCode().split(","));
            resList = taskErrorCodeList.stream().filter(code -> Objects.nonNull(taskErrorInfoMap.get(code))).flatMap(code -> taskErrorInfoMap.get(code).stream()).collect(Collectors.toList());
            taskErrorTypeText = resList.stream().map(TaskErrorInfoRes::getTaskErrorTypeText).distinct().collect(Collectors.joining(","));
        }
        result.setTaskErrorInfoResList(resList);
        result.setErrorTypeText(taskErrorTypeText);
        result.setStatus(StringUtils.hasText(taskErrorBase.getStatus())?taskErrorBase.getStatus():"0");
        result.setStatusText(DictHelper.getDictLabel(DictTypeConstants.EVENT_STATUS, taskErrorBase.getStatus()));
        return result;
    }


    /**
     * 异常原因详情
     *
     * @param taskErrorCode 异常日志id
     */
    public EvenDetailVo detailEventByErrorCode(String taskErrorCode) {
        TaskErrorBase taskErrorBase = taskErrorBaseService.detailsByErrorCode(taskErrorCode);
        if (null == taskErrorBase) {
            return null;
        }
        EvenDetailVo result = new EvenDetailVo();

        String errorCodes = Arrays.stream(taskErrorBase.getTaskErrorCode().split(",")).map(x -> x.substring(0, 2)).collect(Collectors.joining(","));
        result.setErrorCode(DictHelper.getDictLabel(DictTypeConstants.TASK_LOG_ERROR_TYPE, errorCodes));
        result.setErrorText(taskErrorBase.getTaskErrorText());

        CarInfo carInfo = carInfoService.selectByVinAndCompanyId(taskErrorBase.getCarVim(), taskErrorBase.getCompanyId());
        if (null != taskErrorBase.getTaskCode()) {
            TaskInfo taskInfo = taskInfoService.selectByCompanyIdAndTaskCode(taskErrorBase.getCompanyId(), taskErrorBase.getTaskCode());
            ElectronicFence electronicFence = new ElectronicFence();
            BaseArea baseArea = baseAreaService.getByAreaCode(Objects.nonNull(electronicFence.getFenceCityCode()) ? electronicFence.getFenceCityCode() : taskInfo.getCityCode());
            List<ElectronicFence> fenceList = electronicFenceService.list(Wrappers.<ElectronicFence>lambdaQuery()
                    .eq(ElectronicFence::getFenceCode, taskErrorBase.getElectronicFenceCode()));
            if (!CollectionUtils.isEmpty(fenceList)) {
                electronicFence = fenceList.get(0);
            }
            result.setId(taskErrorBase.getId());
            result.setTaskName(taskInfo.getTaskName());
            Integer taskType = taskInfo.getTaskType();
            if (Objects.nonNull(taskType)) {
                result.setTaskType(taskType.toString());
                result.setTaskTypeText(DictHelper.getDictLabel(DictTypeConstants.TASK_TYPE, taskType.toString()));
            }
            result.setBusinessType(taskErrorBase.getTaskSonCode());
            result.setExceptionCode(taskErrorBase.getExceptionCode());
            result.setBusinessTypeText(DictHelper.getDictLabel(DictTypeConstants.BUSINESS_TYPE, taskErrorBase.getTaskSonCode()));
            result.setFenceName(electronicFence.getFenceName());
            result.setFenceCode(electronicFence.getFenceCode());
            result.setVin(taskErrorBase.getCarVim());

            Integer taskCycle = taskInfo.getTaskCycle();
            if (Objects.nonNull(taskCycle)) {
                result.setTaskCycle(taskCycle.toString());
                result.setTaskCycleText(taskCycle + "天");
            }
            LocalDateTime createTime = taskErrorBase.getCreateTime();
            result.setCreateTime(createTime);
            if (Objects.nonNull(baseArea)) {
                result.setArea(baseArea.concatAddress());
            }
        }

        List<TaskRunCarInfo> taskRunList = taskRunCarInfoMapper.selectList(Wrappers.lambdaQuery(TaskRunCarInfo.class)
                .eq(TaskRunCarInfo::getId, taskErrorBase.getTaskRunCarInfoId())
                .eq(TaskRunCarInfo::getCompanyId, taskErrorBase.getCompanyId())
        );
        TaskRunCarInfo taskRunCarInfo = new TaskRunCarInfo();
        if (null != taskRunList && !taskRunList.isEmpty()) taskRunCarInfo = taskRunList.get(0);
        if (Objects.nonNull(carInfo)) {
            result.setPzAlgorithm(carInfo.getCarVersionJp());
            result.setTmAlgorithm(carInfo.getCarVersionSf());
            result.setJmAlgorithm(carInfo.getCarVersionJm());
        }
        result.setDataType(taskRunCarInfo.getTaskDataType());
        result.setDataTypeText(DictHelper.getDictLabel(DictTypeConstants.TASK_FILE_TYPE, taskRunCarInfo.getTaskDataType()));
        if (null != taskRunCarInfo.getTaskDataSize()) {
            double resvalue = new BigDecimal(taskRunCarInfo.getTaskDataSize() / 1024).setScale(2, RoundingMode.HALF_UP).doubleValue();
            result.setDataSize(resvalue);
        }
        result.setDataFile(taskRunCarInfo.getTaskDataFile());
        Integer taskDataMileage = taskRunCarInfo.getTaskDataMileage();
        if (Objects.nonNull(taskDataMileage)) {
            result.setMileage(taskDataMileage.doubleValue() / 1000);
        }

        //todo 时间待定
        // result.setStartTime(createTime);
        // result.setEndTime(createTime);
        // Integer taskDataDuration = taskRunCarInfo.getTaskDataDuration();
        // if (Objects.nonNull(taskDataDuration)) {
        //     LocalDateTime time = createTime.minusMinutes(taskDataDuration);
        //     result.setStartTime(time);
        // }
        // result.setDuration(taskDataDuration);

        result.setExceptionCategory(taskErrorBase.getExceptionCategory());
        result.setAppealStatus(taskErrorBase.getAppealStatus());
        result.setAppealStatusText(DictHelper.getDictLabel(DictTypeConstants.EVENT_APPEAL_STATUS, taskErrorBase.getAppealStatus()));
        result.setAppealDesc(taskErrorBase.getAppealDesc());
        result.setAppealRemark(taskErrorBase.getAppealRemark());
        result.setAppealTime(taskErrorBase.getAppealTime());
        result.setAttach(taskErrorBase.getAttach());

        Long flowProcessId = taskErrorBase.getFlowProcessId();
        if (Objects.nonNull(flowProcessId)) {
            Set<Long> processIdSet = Sets.newHashSet(flowProcessId);
            Map<Long, CurrentNodeVo> actionButtonMap = flowProcessService.queryActionButtonMap(processIdSet, SecurityUtils.getLoginUser());
            if (actionButtonMap.containsKey(flowProcessId)) {
                result.setCurrentNode(actionButtonMap.get(flowProcessId));
            }
        }
        result.setFlowProcessId(flowProcessId);

        // 6. 电子围栏信息
        ElectronicFence electronicFence = new ElectronicFence();
        List<ElectronicFence> fenceList = electronicFenceService.list(Wrappers.<ElectronicFence>lambdaQuery().eq(ElectronicFence::getFenceCode, taskRunCarInfo.getElectronicFenceCode()));
        if (!CollectionUtils.isEmpty(fenceList)) {
            electronicFence = fenceList.get(0);
        }
        result.setFenceName(electronicFence.getFenceName());
        result.setFenceCode(electronicFence.getFenceCode());

        // 查询审批日志列表
        CompanyInfo companyInfo = companyInfoService.getById(taskErrorBase.getCompanyId());
        try {
            CompanyInfoContext.setCompanyInfo(companyInfo);
            R<List<TaskErrorReviewLogRes>> listR = taskErrorBaseClientGovern.getLogListById(Long.valueOf(taskErrorBase.getDataId()));
            if (listR.isSuccess() && listR.getData() != null) {
                result.setLogResList(listR.getData());
            }
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
        List<TaskErrorInfo> taskErrorInfoList = Optional.ofNullable(iTaskErrorInfoService.list()).orElseGet(ArrayList::new);
        Map<String, List<TaskErrorInfoRes>> taskErrorInfoMap = taskErrorInfoList.stream()
                .filter(Objects::nonNull)
                .filter(info -> org.apache.commons.lang3.StringUtils.isNotBlank(info.getTaskErrorCode()))
                .collect(Collectors.groupingBy(
                        TaskErrorInfo::getTaskErrorCode,
                        LinkedHashMap::new,
                        Collectors.mapping(info -> {
                            TaskErrorInfoRes res = new TaskErrorInfoRes();
                            BeanUtils.copyProperties(info, res);
                            return res;
                        }, Collectors.toList())
                ));
        //异常详情
        String taskErrorTypeText = "";
        List<TaskErrorInfoRes> resList = new ArrayList<>();
        if (org.springframework.util.StringUtils.hasText(taskErrorBase.getTaskErrorCode())) {
            List<String> taskErrorCodeList = Arrays.asList(taskErrorBase.getTaskErrorCode().split(","));
            resList = taskErrorCodeList.stream().filter(code -> Objects.nonNull(taskErrorInfoMap.get(code))).flatMap(code -> taskErrorInfoMap.get(code).stream()).collect(Collectors.toList());
            taskErrorTypeText = resList.stream().map(TaskErrorInfoRes::getTaskErrorTypeText).distinct().collect(Collectors.joining(","));
        }
        result.setTaskErrorInfoResList(resList);
        result.setErrorTypeText(taskErrorTypeText);
        return result;
    }

//    /**
//     * 申述通过
//     */
//    public void agreeAppeal(Long id) {
//        approval(id, true, null);
//    }
//
//    /**
//     * 申述驳回
//     */
//    public void rejectAppeal(Long id, String reason) {
//        approval(id, false, reason);
//    }

    /**
     * 申诉审批
     *
     * @param companyId 企业id
     * @param dataId    企业异常日志id
     * @param result    通过/驳回
     * @param reason    驳回原因
     */
    public void approval(Long companyId, String dataId, boolean result, String reason) {
        TaskErrorBase taskErrorBase = taskErrorBaseService.selectByCompanyIdAndDataId(companyId, dataId);
        if (Objects.isNull(taskErrorBase)) {
            throw new BusinessException("日志不存在");
        }
//        if (!EventAppealStatus.SUBMIT.getCode().equals(taskErrorBase.getAppealStatus())) {
//            throw new BusinessException("日志无需审批");
//        }
        EventAppealStatus status = result ? EventAppealStatus.SUCCEED : EventAppealStatus.FAILED;
        LocalDateTime now = LocalDateTime.now();
        taskErrorBase.setAppealTime(now);
        taskErrorBase.setApprovalTime(now);
        taskErrorBase.setAppealStatus(status.getCode());
        taskErrorBase.setAppealRemark(reason);
        taskErrorBase.setFlowProcessStatus(result ? FlowProcessStatusEnum.COMPLETE.getStatus() : FlowProcessStatusEnum.RETURN.getStatus());
        taskErrorBase.setTaskStatus(result ? "1" : "0");
        taskErrorBase.setStatus(EventStatus.NORMAL_NEW.getCode());
        taskErrorBase.setProcessStatus(ErrorHandleStatus.YCL.getDictCode());
        //todo:申诉成功之后的字段处理
        if (Objects.equals(taskErrorBase.getTaskStatus(), "1")) {
            taskOperationService.updateErrorByTaskId(taskErrorBase.getTaskRunCarInfoId(), taskErrorBase.getTaskSonCode());
        }
        taskErrorBaseService.updateById(taskErrorBase);

        CompletableFuture.runAsync(() -> {
            CompanyInfo companyInfo = companyInfoService.getById(taskErrorBase.getCompanyId());
            try {
                CompanyInfoContext.setCompanyInfo(companyInfo);
                taskErrorAppealNotifyClient.appealNotify(new TaskErrorAppealNotifyBody(taskErrorBase.getDataId(), status.getCode(), reason));
            } finally {
                CompanyInfoContext.removeCompanyInfo();
            }
        });
    }

    public R<List<EventTaskErrorVo>> getTaskErrorTextList() {
        return R.success(taskErrorBaseService.getTaskErrorTextList());
    }

    /**
     * 异常日志轨迹
     */
    public List<CaPoint> geoEvent(Long id) {
        TaskErrorBase taskErrorBase = taskErrorBaseService.getById(id);
        if (Objects.isNull(taskErrorBase)) {
            throw new BusinessException("日志不存在");
        }
        TaskRunCarInfo taskRunCarInfo = taskRunCarInfoService.getById(taskErrorBase.getTaskRunCarInfoId());
        if (Objects.isNull(taskRunCarInfo)) {
            throw new BusinessException("日志不存在");
        }
        if (!TaskFileType.GEO.getCode().equals(taskRunCarInfo.getTaskDataType())) {
            return Collections.emptyList();
        }
        String taskDataFile = taskRunCarInfo.getTaskDataFile();
        if (!StringUtils.hasText(taskDataFile)) {
            return Collections.emptyList();
        }
        try {
            String jsonData = FileUtil.readString(new URL(taskDataFile), StandardCharsets.UTF_8);
            JSONObject jsonObject = JSON.parseObject(jsonData);
            JSONArray points = jsonObject.getJSONArray("points");
            return points.toJavaList(CaPoint.class);
        } catch (Exception e) {
            log.error("解析服务器json文件失败，url={}", taskDataFile, e);
            return Collections.emptyList();
        }
    }
}
