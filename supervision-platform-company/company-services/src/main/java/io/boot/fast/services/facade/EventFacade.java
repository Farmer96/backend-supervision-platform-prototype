package io.boot.fast.services.facade;

import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.google.common.collect.Lists;
import io.boot.fast.api.company.model.TaskErrorAppealNotifyBody;
import io.boot.fast.api.government.model.TaskErrorBaseAppealBody;
import io.boot.fast.api.government.model.res.TaskErrorInfoRes;
import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.geo.CaPoint;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.*;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.dao.domain.dto.EventListDto;
import io.boot.fast.dao.domain.dto.EventListParam;
import io.boot.fast.dao.domain.dto.TimeCountDto;
import io.boot.fast.dao.domain.entity.*;
import io.boot.fast.dao.domain.vo.EventTaskErrorVo;
import io.boot.fast.services.domain.vo.event.EvenDetailVo;
import io.boot.fast.services.domain.vo.event.EventCountVo;
import io.boot.fast.services.domain.vo.event.EventListVo;
import io.boot.fast.services.domain.vo.event.StatisticsEventVo;
import io.boot.fast.services.feign.client.TaskErrorBaseClient;
import io.boot.fast.services.feign.client.TaskErrorInfoClient;
import io.boot.fast.services.helper.DictHelper;
import io.boot.fast.services.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author qq
 */
@Slf4j
@Service
public class EventFacade {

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
    private TaskErrorBaseClient taskErrorBaseClient;

    @Resource
    private ITaskErrorReviewLogService taskErrorReviewLogService;

    @Resource
    private ICarInfoService carInfoService;


    @Resource
    private TaskOperationService taskOperationService;

    @Resource
    private ITaskErrorReviewService taskErrorReviewService;

    @Resource
    private ICompanyInfoService companyInfoService;

    @Resource
    private TaskErrorInfoClient taskErrorInfoClient;

    @Resource
    private ITaskErrorInfoService iTaskErrorInfoService;

    @Resource
    private TaskBusinessInfoService taskBusinessInfoService;

    /**
     * 异常数量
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
        int countWaiting = countTotal - countSucceed - countFailed - countSubmit;
        EventCountVo result = new EventCountVo();
        result.setTotal(countTotal);
        result.setProcessed(countSucceed);
        result.setRejected(countFailed);
        result.setSubmit(countSubmit);
        result.setWaiting(countWaiting);
        return result;
    }

    /**
     * 异常统计
     *
     * @param dateType 时间维度 0：周 1：月
     */
    public StatisticsEventVo statisticsEvent(String dateType) {
        LocalDate startDate = LocalDate.now().minusDays(6);
        if ("1".equals(dateType)) {
            startDate = LocalDate.now().minusMonths(1);
        }

        List<TimeCountDto> totalList = taskErrorBaseService.countProcessed(null, startDate, null);
        List<TimeCountDto> processedList = taskErrorBaseService.countProcessedNew(startDate);
//        List<TimeCountDto> processedList = taskErrorBaseService.countProcessed(null, startDate, Lists.newArrayList(EventAppealStatus.SUCCEED.getCode(), EventAppealStatus.SUBMIT.getCode()));
        List<TimeCountDto> rejectedList = taskErrorBaseService.countProcessed(null, startDate, Lists.newArrayList(EventAppealStatus.FAILED.getCode()));

        StatisticsEventVo result = new StatisticsEventVo();
        List<StatisticsEventVo.Count> total = totalList.stream().map(x -> new StatisticsEventVo.Count(x.getCountTime(), x.getCountNumber())).collect(Collectors.toList());
        List<StatisticsEventVo.Count> processed = processedList.stream().map(x -> new StatisticsEventVo.Count(x.getCountTime(), x.getCountNumber())).collect(Collectors.toList());
        List<StatisticsEventVo.Count> rejected = rejectedList.stream().map(x -> new StatisticsEventVo.Count(x.getCountTime(), x.getCountNumber())).collect(Collectors.toList());
        result.setTotal(total);
        result.setProcessed(processed);
        result.setRejected(rejected);
        return result;
    }

    public R<List<EventTaskErrorVo>> getTaskErrorTextList() {
        return R.success(taskErrorBaseService.getTaskErrorTextList());
    }

    /**
     * 异常详情
     */
    public PageResult<EventListVo> listEvent(EventListParam param) {
        List<EventListDto> list = taskErrorBaseService.listEvent(param);
        if (CollectionUtils.isEmpty(list)) {
            return PageResult.empty(list);
        }
        Map<String, String> taskTypeMap = DictHelper.getDictMap(DictTypeConstants.TASK_TYPE);
        Map<String, String> businessTypeMap = DictHelper.getDictMap(DictTypeConstants.BUSINESS_TYPE);
        Map<String, String> dataTypeMap = DictHelper.getDictMap(DictTypeConstants.TASK_FILE_TYPE);
        Map<String, String> reportStatusMap = DictHelper.getDictMap(DictTypeConstants.EVENT_REPORT_STATUS);
        Map<String, String> statusMap = DictHelper.getDictMap(DictTypeConstants.EVENT_STATUS);
        Map<String, String> appealMap = DictHelper.getDictMap(DictTypeConstants.EVENT_APPEAL_STATUS);
        List<TaskErrorInfo> taskErrorInfoList = Optional.ofNullable(iTaskErrorInfoService.list()).orElseGet(ArrayList::new);
        Map<String, List<TaskErrorInfoRes>> taskErrorInfoMap = taskErrorInfoList.stream()
                .filter(Objects::nonNull)
                .filter(info -> StringUtils.hasText(info.getTaskErrorCode()))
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
            vo.setId(x.getId());
            vo.setTaskName(x.getTaskName());
            vo.setTaskCode(x.getTaskCode());
            vo.setTaskType(x.getTaskType());
            vo.setTaskTypeText(taskTypeMap.get(x.getTaskType()));
            vo.setBusinessType(x.getBusinessType());
            vo.setBusinessTypeText(businessTypeMap.get(x.getBusinessType()));
            vo.setVin(x.getVin());
            switch (x.getBusinessType()) {
                case "1":
                    vo.setDataType(x.getDataType());
                    break;
                case "2":
                    vo.setDataType(x.getDataType2());
                    break;
                case "3":
                    vo.setDataType(x.getDataType3());
                    break;
                case "4":
                    vo.setDataType(x.getDataType4());
                    break;
                case "5":
                    vo.setDataType(x.getDataType5());
                    break;
                case "6":
                    vo.setDataType(x.getDataType6());
                    break;
                case "7":
                    vo.setDataType(x.getDataType7());
                    break;
                case "8":
                    vo.setDataType(x.getDataType8());
                    break;
            }
            vo.setDataTypeText(dataTypeMap.get(vo.getDataType()));
            vo.setCreateTime(x.getCreateTime());
            vo.setReportStatus(x.getReportStatus());
            vo.setReportStatusText(reportStatusMap.get(x.getReportStatus()));
            vo.setStatus(x.getStatus());
            vo.setStatusText(statusMap.get(x.getStatus()));
            String errorCode = x.getErrorCode();
            vo.setErrorCode(errorCode);
            vo.setErrorText(x.getErrorText());
            vo.setAppealStatus(x.getAppealStatus());
            vo.setAppealStatusText(appealMap.get(x.getAppealStatus()));
            List<TaskErrorInfoRes> resList = new ArrayList<>();
            String taskErrorTypeText = "";
            if (StringUtils.hasText(x.getTaskErrorCode())) {
                List<String> taskErrorCodeList = Arrays.asList(x.getTaskErrorCode().split(","));
                resList = taskErrorCodeList.stream().filter(code -> Objects.nonNull(taskErrorInfoMap.get(code))).flatMap(code -> taskErrorInfoMap.get(code).stream()).collect(Collectors.toList());
                taskErrorTypeText = resList.stream().map(TaskErrorInfoRes::getTaskErrorTypeText).distinct().collect(Collectors.joining(","));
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


    public List<EventListVo> getList(EventListParam param) {
        List<EventListDto> list = taskErrorBaseService.listEvent(param);
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }
        Map<String, String> taskTypeMap = DictHelper.getDictMap(DictTypeConstants.TASK_TYPE);
        Map<String, String> businessTypeMap = DictHelper.getDictMap(DictTypeConstants.BUSINESS_TYPE);
        Map<String, String> dataTypeMap = DictHelper.getDictMap(DictTypeConstants.TASK_FILE_TYPE);
        Map<String, String> reportStatusMap = DictHelper.getDictMap(DictTypeConstants.EVENT_REPORT_STATUS);
        Map<String, String> statusMap = DictHelper.getDictMap(DictTypeConstants.EVENT_STATUS);
        Map<String, String> appealMap = DictHelper.getDictMap(DictTypeConstants.EVENT_APPEAL_STATUS);
        Map<String, String> errorTypeMap = DictHelper.getDictMap(DictTypeConstants.TASK_LOG_ERROR_TYPE);
        List<EventListVo> eventListVos = new ArrayList<>();
        list.forEach(x -> {
            EventListVo vo = new EventListVo();
            BeanUtils.copyProperties(x, vo);
            vo.setId(x.getId());
            vo.setTaskName(x.getTaskName());
            vo.setTaskCode(x.getTaskCode());
            vo.setTaskType(x.getTaskType());
            vo.setTaskTypeText(taskTypeMap.get(x.getTaskType()));
            vo.setBusinessType(x.getBusinessType());
            vo.setBusinessTypeText(businessTypeMap.get(x.getBusinessType()));
            vo.setVin(x.getVin());
            vo.setDataType(x.getDataType());
            vo.setDataTypeText(dataTypeMap.get(x.getDataType()));
            vo.setCreateTime(x.getCreateTime());
            vo.setReportStatus(x.getReportStatus());
            vo.setReportStatusText(reportStatusMap.get(x.getReportStatus()));
            vo.setStatus(x.getStatus());
            vo.setStatusText(statusMap.get(x.getStatus()));
            String errorCode = x.getErrorCode();
            vo.setErrorCode(errorCode);
            vo.setErrorText(x.getErrorText());
            if (null != errorCode && errorCode.length() > 2) {
                String[] strList1 = errorCode.split(",");
                List<String> templist1 = new ArrayList<>();
                if (strList1.length < 1) {
                    templist1.add(errorCode);
                } else {
                    Collections.addAll(templist1, strList1);
                }
                StringBuilder strErrorText = new StringBuilder();
                StringBuilder strErrorCode = new StringBuilder();
                for (String str : templist1) {
                    if (null == str) continue;
                    if (str.isEmpty()) continue;
                    String strTempCode = str.substring(0, 2);
                    String strError = errorTypeMap.get(strTempCode);
                    if (null != strError) {
                        if (strErrorText.length() > 1) {
                            strErrorText.append(",");
                            strErrorText.append(strError);
                            strErrorCode.append(",");
                        } else {
                            strErrorText.append(strError);
                        }
                        strErrorCode.append(strTempCode);
                    }
                }
                vo.setErrorTypeCode(strErrorCode.toString());
                vo.setErrorTypeText(strErrorText.toString());
            }
            vo.setAppealStatus(x.getAppealStatus());
            vo.setAppealStatusText(appealMap.get(x.getAppealStatus()));
            eventListVos.add(vo);
        });
        return eventListVos;
    }

    /**
     * 异常原因详情
     *
     * @param id 异常日志id
     */
    public EvenDetailVo detailEvent(Long id) {
        TaskErrorBase taskErrorBase = taskErrorBaseService.getById(id);
        if (null == taskErrorBase || Objects.isNull(taskErrorBase.getTaskCode())) {
            return new EvenDetailVo();
        }

        EvenDetailVo result = new EvenDetailVo();

        // 1. 基础信息
        result.setId(taskErrorBase.getId());
        result.setBusinessType(taskErrorBase.getTaskSonCode());
        result.setExceptionCode(taskErrorBase.getExceptionCode());
        result.setStatus(taskErrorBase.getStatus());
        result.setAppealStatus(taskErrorBase.getAppealStatus());
        result.setExceptionCategory(taskErrorBase.getExceptionCategory());
        result.setVin(taskErrorBase.getCarVim());


        // 2. 错误相关信息
        result.setBusinessTypeText(DictHelper.getDictLabel(DictTypeConstants.BUSINESS_TYPE, taskErrorBase.getTaskSonCode()));
        result.setStatusText(DictHelper.getDictLabel(DictTypeConstants.EVENT_STATUS, taskErrorBase.getStatus()));
        result.setAppealStatusText(DictHelper.getDictLabel(DictTypeConstants.EVENT_APPEAL_STATUS, taskErrorBase.getAppealStatus()));

        String taskErrorCode = taskErrorBase.getTaskErrorCode();
        result.setErrorCode(taskErrorCode);
        result.setErrorText(taskErrorBase.getTaskErrorText());


        // 3. 申诉相关信息
        result.setAppealDesc(taskErrorBase.getAppealDesc());
        result.setAppealRemark(taskErrorBase.getAppealRemark());
        result.setAppealTime(taskErrorBase.getAppealTime());
        result.setApprovalTime(taskErrorBase.getApprovalTime());
        result.setAttach(taskErrorBase.getAttach());

        // 4. 时间信息
        LocalDateTime createTime = taskErrorBase.getCreateTime();
        result.setCreateTime(createTime);
        result.setStartTime(createTime);
        result.setEndTime(createTime);

        // 5. 车辆运行信息
        Map<String, Object> taskBusinessDataSize = taskBusinessInfoService.getTaskBusinessDataSize(taskErrorBase.getTaskRunCarInfoId(), taskErrorBase.getTaskSonCode());
        result.setDataType(taskBusinessDataSize.getOrDefault("dataType", "").toString());
        result.setDataTypeText(taskBusinessDataSize.getOrDefault("dataTypeText", "").toString());
        result.setDataFile(taskBusinessDataSize.getOrDefault("dataFile", "").toString());
        result.setDataSize(Double.valueOf(taskBusinessDataSize.getOrDefault("dataSize", "0").toString()));
        result.setMileage(Double.valueOf(taskBusinessDataSize.getOrDefault("mileage", "0").toString()));
        result.setDuration(Integer.valueOf(taskBusinessDataSize.getOrDefault("duration", "0").toString()));
        if (Objects.nonNull(result.getDuration())) {
            LocalDateTime time = createTime.minusMinutes(result.getDuration());
            result.setEndTime(time);
        }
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


        // 7. 任务信息
        if (null != taskErrorBase.getTaskCode()) {
            TaskInfo taskInfo = taskInfoService.GetByTaskCode(taskErrorBase.getTaskCode());
            if (null != taskInfo) {
                BaseArea baseArea = baseAreaService.getByAreaCode(taskInfo.getCityCode());
                result.setTaskName(taskInfo.getTaskName());
                Integer taskType = taskInfo.getTaskType();
                if (Objects.nonNull(taskType)) {
                    result.setTaskType(taskType.toString());
                    result.setTaskTypeText(DictHelper.getDictLabel(DictTypeConstants.TASK_TYPE, taskType.toString()));
                }

                Integer taskCycle = taskInfo.getTaskCycle();
                if (Objects.nonNull(taskCycle)) {
                    result.setTaskCycle(taskCycle.toString());
                    result.setTaskCycleText(taskCycle + "天");
                }

                if (Objects.nonNull(baseArea)) {
                    result.setArea(baseArea.concatAddress());
                }
            }
        }

        // 8. 车辆信息
        CarInfo carInfo = carInfoService.selectCarInfoByVin(taskErrorBase.getCarVim());
        if (Objects.nonNull(carInfo)) {
            result.setPzAlgorithm(carInfo.getCarVersionJp());
            result.setTmAlgorithm(carInfo.getCarVersionSf());
            result.setJmAlgorithm(carInfo.getCarVersionJm());
        }

        // 9. 审批日志
        List<TaskErrorReviewLog> logList = taskErrorReviewLogService.selectList(id);
        result.setAppealLogList(logList);
        List<TaskErrorInfo> taskErrorInfoList = Optional.ofNullable(iTaskErrorInfoService.list()).orElseGet(ArrayList::new);
        Map<String, List<TaskErrorInfoRes>> taskErrorInfoMap = taskErrorInfoList.stream()
                .filter(Objects::nonNull)
                .filter(info -> StringUtils.hasText(info.getTaskErrorCode()))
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
        List<TaskErrorInfoRes> resList = new ArrayList<>();
        String taskErrorTypeText = "";
        if (StringUtils.hasText(taskErrorBase.getTaskErrorCode())) {
            List<String> taskErrorCodeList = Arrays.asList(taskErrorBase.getTaskErrorCode().split(","));
            resList = taskErrorCodeList.stream().filter(code -> Objects.nonNull(taskErrorInfoMap.get(code))).flatMap(code -> taskErrorInfoMap.get(code).stream()).collect(Collectors.toList());
            taskErrorTypeText = resList.stream().map(TaskErrorInfoRes::getTaskErrorTypeText).distinct().collect(Collectors.joining(","));
        }
        result.setTaskErrorInfoResList(resList);
        result.setErrorTypeText(taskErrorTypeText);

        return result;
    }

    /**
     * 异常申诉
     */
    public Boolean appealEvent(Long id, String appealDesc, String attach, String source) {
        TaskErrorBase taskErrorBase = taskErrorBaseService.getById(id);
        if (Objects.isNull(taskErrorBase)) {
            throw new BusinessException("日志不存在");
        }
        if (EventAppealStatus.SUBMIT.getCode().equals(taskErrorBase.getAppealStatus())) {
            throw new BusinessException("日志已提交申诉");
        }
        if (EventAppealStatus.SUCCEED.getCode().equals(taskErrorBase.getAppealStatus())) {
            throw new BusinessException("日志已申诉");
        }
        R<Boolean> appeal = taskErrorBaseClient.appeal(
                new TaskErrorBaseAppealBody(id.toString(), appealDesc, attach, taskErrorBase.getTaskSonCode()));
        if (appeal.isSuccess()) {
            taskErrorBase.setAppealDesc(appealDesc);
            taskErrorBase.setAppealSource(source);
            taskErrorBase.setAttach(attach);
            taskErrorBase.setAppealTime(LocalDateTime.now());
            taskErrorBase.setAppealStatus(EventAppealStatus.SUBMIT.getCode());
            //只要申诉就把这个状态置为处理中
            taskErrorBase.setExceptionCategory(ExceptionCategory.YCSS.getDictCode());
            taskErrorBase.setProcessStatus(ErrorHandleStatus.CLZ.getDictCode());
            taskErrorBaseService.updateById(taskErrorBase);

            // 查询预警审查数据是否存在
            TaskErrorReview taskErrorReview = taskErrorReviewService.detailsByTaskErrorId(id);
            if (taskErrorReview != null) {
                // 修改预警审查为已申诉
                taskErrorReview.setProcessStatus(ErrorHandleStatus.YSS.getCode());
                taskErrorReviewService.updateById(taskErrorReview);
            }

            //记录日志
            TaskErrorReviewLog log = new TaskErrorReviewLog();
            log.setTaskErrorId(taskErrorBase.getId());
            log.setCompanyId(taskErrorBase.getCompanyId());
            log.setCompanyName(taskErrorBase.getCompanyName());
            log.setFileUrl(attach);
            CompanyInfo companyInfo = companyInfoService.getCompanyInfo();
            if (companyInfo.getCompanyName().equals(source)) {
                log.setLogType(TaskErrorReviewLogTypeEnum.APPEAL_COMPANY.getCode());
                log.setRemarks("企业发起申诉");
            } else {
                log.setLogType(TaskErrorReviewLogTypeEnum.APPEAL_SUPPORT_UNIT.getCode());
                log.setRemarks("合规服务商发起申诉");
            }

            log.setCorrectiveMeasure(appealDesc);
            log.setRouteNode(source);

            log.setCreateTime(LocalDateTime.now());
            taskErrorReviewLogService.save(log);
            return true;
        }

        return false;
    }

    /**
     * 申诉结果通知
     */
    public Boolean appealNotify(TaskErrorAppealNotifyBody body) {
        String appealStatus = body.getAppealStatus();
        if (!EventAppealStatus.SUCCEED.getCode().equals(appealStatus) && !EventAppealStatus.FAILED.getCode().equals(appealStatus)) {
            log.warn("异常申述通知丢弃数据，原因：通知状态{}非最终状态", appealStatus);
            return true;
        }
        TaskErrorBase taskErrorBase = taskErrorBaseService.getById(Long.parseLong(body.getDataId()));
        if (Objects.isNull(taskErrorBase)) {
            throw new BusinessException("日志不存在");
        }
        if (taskErrorBase.getProcessStatus().equals(ErrorHandleStatus.YCL.getDictCode())) {
            log.warn("流程已完结，状态为 {}", taskErrorBase.getProcessStatus());
            return true;
        }
        taskErrorBase.setAppealStatus(body.getAppealStatus());
        taskErrorBase.setAppealRemark(body.getAppealRemark());
        LocalDateTime now = LocalDateTime.now();
        taskErrorBase.setUpdateTime(now);
        taskErrorBase.setApprovalTime(now);
        if (EventAppealStatus.SUCCEED.getCode().equals(appealStatus)) {
            taskErrorBase.setStatus(EventStatus.NORMAL_NEW.getCode());
            taskErrorBase.setTaskStatus(EventAppealStatus.SUCCEED.getCode());
            taskErrorBase.setProcessStatus(ErrorHandleStatus.YCL.getDictCode());
            taskErrorBase.setApprovalTime(now);
        }
        taskErrorBaseService.updateById(taskErrorBase);
        //记录日志
        TaskErrorReviewLog log = new TaskErrorReviewLog();
        log.setTaskErrorId(taskErrorBase.getId());
        log.setCompanyId(taskErrorBase.getCompanyId());
        log.setCompanyName(taskErrorBase.getCompanyName());

        if (body.getAppealStatus().equals(EventAppealStatus.SUCCEED.getCode())) {
            log.setLogType(TaskErrorReviewLogTypeEnum.COMPLETE_APPEAL_GOVERN.getCode());
            log.setReviewResult(EventAppealStatus.SUCCEED.getText());
        } else {
            log.setLogType(TaskErrorReviewLogTypeEnum.RETURN_APPEAL_GOVERN.getCode());
            log.setReviewResult(EventAppealStatus.FAILED.getText());
        }

        log.setRejectReason(body.getAppealRemark());
        log.setRouteNode("政府");
        log.setRemarks("政府申诉审批");
        log.setCreateTime(LocalDateTime.now());
        taskErrorReviewLogService.save(log);
        return true;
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
