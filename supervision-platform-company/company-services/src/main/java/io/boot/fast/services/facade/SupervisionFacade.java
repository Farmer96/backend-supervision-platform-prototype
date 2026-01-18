package io.boot.fast.services.facade;

import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.google.common.collect.Lists;
import io.boot.fast.api.government.model.res.TaskErrorInfoRes;
import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.domain.geo.CaPoint;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.BusinessType;
import io.boot.fast.common.enums.EventAppealStatus;
import io.boot.fast.common.enums.TaskFileType;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.dao.domain.dto.ListSupervisionDto;
import io.boot.fast.dao.domain.dto.ListSupervisionGroupByDto;
import io.boot.fast.dao.domain.dto.QueryTaskInfoDto;
import io.boot.fast.dao.domain.dto.SupervisionListParam;
import io.boot.fast.dao.domain.entity.*;
import io.boot.fast.dao.mapper.BaseAreaMapper;
import io.boot.fast.dao.mapper.TaskRunCarInfoMapper;
import io.boot.fast.dao.mapper.TaskRunCompleteMapper;
import io.boot.fast.services.domain.vo.supervision.*;
import io.boot.fast.services.feign.client.TaskErrorInfoClient;
import io.boot.fast.services.helper.DictHelper;
import io.boot.fast.services.service.*;
import io.boot.fast.services.service.impl.ElectronicFenceServiceImpl;
import io.boot.fast.services.service.impl.TaskFenceServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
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
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author qq
 */
@Service
@Slf4j
public class SupervisionFacade {

    @Resource
    private ITaskRunCarInfoService taskRunCarInfoService;

    @Resource
    private ITaskRunUseService taskRunUseService;

    @Resource
    private ITaskRunCompleteService taskCompleteService;

    @Resource
    private ITaskRunTransService taskTransService;

    @Resource
    private ITaskRunSaveService taskSaveService;

    @Resource
    private ITaskRunDestoryService taskDestoryService;

    @Resource
    private ITaskRunShareService taskShareService;

    @Resource
    private ITaskRunOutService taskOutService;

    @Resource
    private ITaskInfoService taskinfoService;

    @Resource
    private ITaskErrorBaseService taskErrorBaseService;

    @Resource
    private IBaseAreaService baseAreaService;

    @Resource
    private ITaskSonService taskSonService;

    @Resource
    private ITaskInfoService taskInfoService;

    @Resource
    private ICarInfoService carInfoService;

    @Autowired
    private ITaskRunTransService transService; //add hb 20250510
    @Autowired
    private ITaskRunSaveService taskSaveInfoMapper;
    @Autowired
    private ITaskRunCompleteService taskCompleteMapper;
    @Autowired
    private ITaskRunDestoryService taskDestoryMapper;
    @Autowired
    private ITaskRunUseService taskUseInfoMapper;
    @Autowired
    private ITaskRunShareService taskShareMapper;
    @Autowired
    private ITaskRunOutService taskOutMapper;
    @Autowired
    private BaseAreaMapper baseAreaMapper;
    @Autowired
    private ElectronicFenceServiceImpl electronicFence;
    @Autowired
    private TaskFenceServiceImpl taskfenceselect;
    @Autowired
    private TaskRunCompleteMapper taskRunCompleteInfoMapper;
    @Resource
    private TaskErrorInfoClient taskErrorInfoClient;

    @Autowired
    private TaskRunCarInfoMapper taskRunCarInfoMapper; //add hb 20250510
    @Resource
    private ITaskErrorInfoService iTaskErrorInfoService;
    /**
     * 记录统计
     */
    public StatisticsOverviewVo statisticsOverview(LocalDateTime start, LocalDateTime end) {
        StatisticsOverviewVo result = new StatisticsOverviewVo();
        int fetchCount = taskRunCarInfoService.count(Wrappers.lambdaQuery(TaskRunCarInfo.class)
                .ge(Objects.nonNull(start), TaskRunCarInfo::getCreateTime, start).le(Objects.nonNull(end), TaskRunCarInfo::getCreateTime, end));
        int fetchCount2 = taskErrorBaseService.count(Wrappers.lambdaQuery(TaskErrorBase.class)
                .eq(TaskErrorBase::getTaskSonCode, "1")
                .isNull(TaskErrorBase::getTaskRunCarInfoId)
                .ge(Objects.nonNull(start), TaskErrorBase::getCreateTime, start).le(Objects.nonNull(end), TaskErrorBase::getCreateTime, end));
        result.setCountFetch(fetchCount + fetchCount2); //采集
        int uselogcoun = taskRunUseService.count(Wrappers.lambdaQuery(TaskRunUseInfo.class)
                .ge(Objects.nonNull(start), TaskRunUseInfo::getCreateTime, start).le(Objects.nonNull(end), TaskRunUseInfo::getCreateTime, end));
        result.setCountUse(uselogcoun);
        int completelogCount = taskCompleteService.count(Wrappers.lambdaQuery(TaskRunCompleteInfo.class)
                .ge(Objects.nonNull(start), TaskRunCompleteInfo::getCreateTime, start).le(Objects.nonNull(end), TaskRunCompleteInfo::getCreateTime, end));
        result.setCountProcess(completelogCount);
        int transCount = taskTransService.count(Wrappers.lambdaQuery(TaskRunTransInfo.class)
                .ge(Objects.nonNull(start), TaskRunTransInfo::getCreateTime, start).le(Objects.nonNull(end), TaskRunTransInfo::getCreateTime, end));
        result.setCountTransport(transCount);
        int saveCount = taskSaveService.count(Wrappers.lambdaQuery(TaskRunSaveInfo.class)
                .ge(Objects.nonNull(start), TaskRunSaveInfo::getCreateTime, start).le(Objects.nonNull(end), TaskRunSaveInfo::getCreateTime, end));
        result.setCountStore(saveCount);
        int destorycount = taskDestoryService.count(Wrappers.lambdaQuery(TaskRunDestoryInfo.class)
                .ge(Objects.nonNull(start), TaskRunDestoryInfo::getCreateTime, start).le(Objects.nonNull(end), TaskRunDestoryInfo::getCreateTime, end));
        result.setCountDestroy(destorycount);
        int outCount = taskOutService.count(Wrappers.lambdaQuery(TaskRunOutInfo.class)
                .ge(Objects.nonNull(start), TaskRunOutInfo::getCreateTime, start).le(Objects.nonNull(end), TaskRunOutInfo::getCreateTime, end));
        result.setCountOutbound(outCount);
        int shareCount = taskShareService.count(Wrappers.lambdaQuery(TaskRunShareInfo.class)
                .ge(Objects.nonNull(start), TaskRunShareInfo::getCreateTime, start).le(Objects.nonNull(end), TaskRunShareInfo::getCreateTime, end));
        result.setCountShare(shareCount);
        //todo 其他环节日志待定
        return result;
    }

    /**
     * 监管环节
     *
     * @param start 开始时间
     * @param end   结束时间
     */
    public StatisticsComplianceVo statisticsCompliance(LocalDateTime start, LocalDateTime end) {
        StatisticsComplianceVo result = new StatisticsComplianceVo();

        // 使用优化后的SQL查询
        List<Map<String, Object>> summaryList = taskRunCarInfoMapper.statisticsComplianceSummary(start, end);
        List<StatisticsComplianceVo.Count> compliance = Lists.newArrayList();
        List<StatisticsComplianceVo.Count> noncompliance = Lists.newArrayList();
        List<StatisticsComplianceVo.Count> processed = Lists.newArrayList();

        Map<String, String> businessTypeOrder = new LinkedHashMap<>();
        businessTypeOrder.put("1", "采集");
        businessTypeOrder.put("2", "处理");
        businessTypeOrder.put("3", "存储");
        businessTypeOrder.put("4", "传输");
        businessTypeOrder.put("5", "使用");
        businessTypeOrder.put("6", "共享");
        businessTypeOrder.put("7", "出境");
        businessTypeOrder.put("8", "销毁");
        // 确保按顺序输出
        for (Map.Entry<String, String> entry : businessTypeOrder.entrySet()) {
            String businessType = entry.getKey();
            String businessTypeText = entry.getValue();

            // 查找对应的统计结果
            Map<String, Object> stats = summaryList.stream()
                    .filter(map -> businessType.equals(map.get("businesstype")))
                    .findFirst()
                    .orElse(createEmptyStats(businessType, businessTypeText));

            int normalCount = ((Number) stats.getOrDefault("normalcount", 0)).intValue();
            int errorCount = ((Number) stats.getOrDefault("errorcount", 0)).intValue();
            int processedCount = ((Number) stats.getOrDefault("processedcount", 0)).intValue();

            compliance.add(new StatisticsComplianceVo.Count(businessTypeText, normalCount));
            noncompliance.add(new StatisticsComplianceVo.Count(businessTypeText, errorCount));
            processed.add(new StatisticsComplianceVo.Count(businessTypeText, processedCount));
        }

        result.setCompliance(compliance);
        result.setNoncompliance(noncompliance);
        result.setProcessed(processed);
        return result;
    }

    private Map<String, Object> createEmptyStats(String businessType, String businessTypeText) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("businesstype", businessType);
        stats.put("businesstypetext", businessTypeText);
        stats.put("normalcount", 0);
        stats.put("errorcount", 0);
        stats.put("processedcount", 0);
        stats.put("totalcount", 0);
        return stats;
    }

    /**
     * 处理记录
     *
     * @param businessType 业务类型code {@link io.boot.fast.common.enums.BusinessType}
     * @param end          结束时间
     * @param start        开始时间
     */
    public Map<String, Object> statisticsProcess(String businessType, LocalDateTime start, LocalDateTime end) {
        List<Map<String, Object>> summaryList = taskRunCarInfoMapper.statisticsComplianceSummary(start, end);
        Map<String, Object> result = new HashMap<>();
        result.put("processedcount", 0);
        result.put("errorcount", 0);
        if (CollectionUtils.isEmpty(summaryList)) {
            return result;
        }
        return summaryList.stream()
                .filter(map -> businessType.equals(map.get("businesstype")))
                .findFirst()
                .orElse(result);
    }

    public StatisticsProcessNewVo statisticsProcessNew(String businessType, String dateType) {
        boolean selectBusiness = StringUtils.hasText(businessType);
        LocalDate startDate = LocalDate.now().minusDays(6);
        if ("1".equals(dateType)) {
            startDate = LocalDate.now().minusMonths(1).plusDays(1);
        }
        List<Long> taskSonIds = new ArrayList<>();
        if (selectBusiness) {
            List<TaskSon> taskSonList = taskSonService.list(Wrappers.<TaskSon>lambdaQuery().eq(TaskSon::getTaskCode, businessType));
            taskSonIds = taskSonList.stream().map(TaskSon::getId).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(taskSonIds)) {
                return new StatisticsProcessNewVo(0, 0);
            }
        }
        Map<String, Object> map = taskErrorBaseService.getMap(Wrappers.<TaskErrorBase>query()
                .select("count(*) total_count,count(case when appeal_status='" + EventAppealStatus.SUCCEED.getCode() + "' then 1 end) processed_count")
                .lambda()
                .ge(TaskErrorBase::getCreateTime, startDate)
                .in(!CollectionUtils.isEmpty(taskSonIds), TaskErrorBase::getTaskCode, taskSonIds)
        );
        int totalCount = Integer.parseInt(map.getOrDefault("total_count", "0").toString());
        int processedCount = Integer.parseInt(map.getOrDefault("processed_count", "0").toString());
        return new StatisticsProcessNewVo(processedCount, totalCount - processedCount);
    }

    private LocalDateTime GetEndTime(LocalDateTime startime, String type, String useTimesec) {
        LocalDateTime endtime = startime;
        do {
            //处理和采集
            if (type.equals("1") || type.equals("2")) {
                int sec = 1;
                if (null != useTimesec) {
                    sec = Integer.valueOf(useTimesec);
                }
                endtime = startime.plus(sec, ChronoUnit.SECONDS);
            }
        } while (false);
        return endtime;
    }

    private void GetCarError(ListSupervisionDto inItem, ListSupervisionVo resitem) {
        if (null == inItem.getErrorCode()) return;
        TaskErrorBase query = new TaskErrorBase();
        if (null != inItem.getBusinessType())
            query.setTaskSonCode(inItem.getBusinessType());
        if (null != inItem.getId())
            query.setTaskRunCarInfoId(inItem.getId());
        List<TaskErrorBase> templist = taskErrorBaseService.selectList(query);
        if (null == templist) return;
        if (templist.isEmpty()) return;
        //TaskErroCode.TASKERROR1.getDictCode();
        resitem.setErrorTypeCode(inItem.getErrorCode());
        //resitem.setErrorTypeText(inItem.getEr);
    }

    /**
     * 监管列表2级列表
     */
    public PageResult<ListSupervisionVo> listSupervisionByCode(SupervisionListParam param) {
        List<ListSupervisionDto> list = taskRunCarInfoService.GetAllSonTaskDataEx(param);
        if (list.isEmpty()) {
            return PageResult.of(Collections.emptyList());
        }
        Map<String, String> businessMap = DictHelper.getDictMap(DictTypeConstants.BUSINESS_TYPE);
//        list.sort((t1,t2)->t2.getTaskStartTime().compareTo(t1.getTaskStartTime()));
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
        List<ListSupervisionVo> voList = new ArrayList<>();
        return PageResult.of(list, x -> {
            ListSupervisionVo vo = new ListSupervisionVo();
            vo.setTableid(x.getId());
            vo.setAreaName(x.getAreaName());
            vo.setTaskName(x.getTaskName());
            vo.setTaskCode(x.getTaskCode());
            vo.setStatus(x.getStatus());
            vo.setBusinessType(x.getBusinessType());
            vo.setBusinessTypeText(businessMap.get(x.getBusinessType()));
            vo.setVin(x.getCarVim());
            vo.setUseTimesec(x.getUseTimesec());
            vo.setTaskExecute(x.getErrorCount());
            vo.setExecuteStartTime(x.getTaskStartTime());
            vo.setErrorTypeCode(x.getErrorCode());
            vo.setErrorTypeText(x.getErrorText());
            vo.setTaskStatus(x.getTaskStatus());
            vo.setEventType(x.getEventType());
            vo.setExecuteEndTime(GetEndTime(x.getTaskStartTime(), x.getBusinessType(), x.getUseTimesec()));
            List<TaskErrorInfoRes> resList = new ArrayList<>();
            if (StringUtils.hasText(x.getErrorCode())) {
                List<String> taskErrorCodeList = Arrays.asList(x.getErrorCode().split(","));
                resList = taskErrorCodeList.stream().filter(code -> Objects.nonNull(taskErrorInfoMap.get(code))).flatMap(code -> taskErrorInfoMap.get(code).stream()).collect(Collectors.toList());
            }
            vo.setTaskErrorInfoResList(resList);
            return vo;
        });
    }

    /**
     * 监管一级列表
     */
    public PageResult<ListSupervisionGroupByVo> listSupervision(SupervisionListParam param) {
        List<ListSupervisionGroupByDto> list = taskRunCarInfoService.GetAllSonTaskDataExGroupBy(param);
        if (list.isEmpty()) {
            return PageResult.of(Collections.emptyList());
        }
//        Map<String, String> businessMap = DictHelper.getDictMap(DictTypeConstants.BUSINESS_TYPE);
//        list.sort((t1,t2)->t2.getTaskStartTime().compareTo(t1.getTaskStartTime()));
        return PageResult.of(list, x -> {
            ListSupervisionGroupByVo vo = new ListSupervisionGroupByVo();
            vo.setTableid(x.getId());
            vo.setAreaName(x.getAreaName());
            vo.setTaskName(x.getTaskName());
            vo.setStatus(x.getStatus());
            vo.setTaskCode(x.getTaskCode());
            if(null != x.getTaskDataSize()){
                double tempvalue = new BigDecimal(x.getTaskDataSize() / 1024).setScale(2, RoundingMode.HALF_UP).doubleValue();
                vo.setTaskDataSize(tempvalue);
            }
            vo.setBusinessType(x.getBusinessType());
//            vo.setBusinessTypeText(businessMap.get(x.getBusinessType()));
            vo.setBusinessTypeText(x.getBusinessTypeText());
            vo.setVin(x.getCarVim());
            vo.setTotalUseTime(x.getTotalUseTime());
            vo.setTaskExecute(x.getErrorCount());
            vo.setExecuteStartTime(x.getTaskStartTime());
            vo.setErrorTypeCode(x.getErrorCode());
            vo.setErrorTypeText(x.getErrorText());
            vo.setTaskStatus(x.getTaskStatus());
            vo.setEventType(x.getEventType());
            vo.setRecordCount(x.getRecordCount());
            vo.setHandleErrorCount(x.getHandleErrorCount());
//            vo.setExecuteEndTime(GetEndTime(x.getTaskStartTime(), x.getBusinessType(), x.getUseTimesec()));
            return vo;
        });
    }

    /**
     * 采集车辆列表
     *
     * @param taskSonId 任务子类id
     * @param carType   车辆类型
     * @return 车辆vin
     */
    public PageResult<String> carList(String taskCode, String carType) {
        return PageResult.of(taskRunCarInfoService.selectVinByTaskSonIdAndCarType(taskCode, carType));
    }

    /**
     * 采集日志详情
     *
     * @param taskSonId 任务子类id
     * @param vin       车辆vin
     */
    public ListSupervisionDetailVo listDetail(String taskCode, String vin) {
        ListSupervisionDetailVo result = new ListSupervisionDetailVo();
        // TaskSon taskSon = taskSonService.getById(taskCode);
        // TaskInfo taskInfo = taskInfoService.getById(taskSon.getTaskId());
        QueryTaskInfoDto testparm = new QueryTaskInfoDto();
        testparm.setTaskCode(taskCode);
        List<TaskInfo> tasklist = taskInfoService.selectList(testparm);
        if (tasklist.isEmpty()) return null;
        TaskInfo taskInfo = tasklist.get(0);
        CarInfo carInfo = carInfoService.selectCarInfoByVin(vin);


        result.setTaskName(taskInfo.getTaskName());
        result.setTaskType(DictHelper.getDictLabel(DictTypeConstants.TASK_TYPE, taskInfo.getTaskType() + ""));
        result.setBusinessType(DictHelper.getDictLabel(DictTypeConstants.BUSINESS_TYPE, taskCode));
        result.setVin(vin);
//        result.setFenceName();
        Integer taskCycle = taskInfo.getTaskCycle();
        result.setTaskCycle(Objects.nonNull(taskCycle) ? taskCycle + "天" : null);
        LocalDateTime taskStartTime = taskInfo.getTaskStartTime();
        result.setStartTime(taskStartTime);
        if (Objects.nonNull(taskStartTime) && Objects.nonNull(taskCycle)) {
            LocalDateTime taskEndTime = taskStartTime.plusDays(taskCycle);
            result.setEndTime(taskEndTime);
        }
        String cityCode = taskInfo.getCityCode();
        BaseArea baseArea = baseAreaService.getByAreaCode(cityCode);
        if (Objects.nonNull(baseArea)) {
            result.setArea(baseArea.concatAddress());
        }
        if (Objects.nonNull(carInfo)) {
            result.setPzAlgorithm(carInfo.getCarVersionJp());
            result.setTmAlgorithm(carInfo.getCarVersionSf());
            result.setJmAlgorithm(carInfo.getCarVersionJm());
        }

        if (BusinessType.FETCH.getStringCode().equals(taskCode)) {
            Map<String, Object> map = taskRunCarInfoService.getMap(Wrappers.<TaskRunCarInfo>query()
                    .select("sum(task_data_size) as task_data_size,sum(task_data_mileage) as task_data_mileage")
                    .lambda()
                    .eq(TaskRunCarInfo::getTaskCode, taskCode)
                    .eq(StringUtils.hasText(vin), TaskRunCarInfo::getCarVim, vin));
            Object taskDataSize = map.get("task_data_size");
            if (Objects.nonNull(taskDataSize)) {
                result.setDataSize(Double.parseDouble(taskDataSize.toString()));
            }
            Object taskDataMileage = map.get("task_data_mileage");
            if (Objects.nonNull(taskDataMileage)) {
                result.setMileage(Double.parseDouble(taskDataMileage.toString()));
            }
        }//todo 其他业务类型待定

//        result.setDataFile();
        int errorCount = taskErrorBaseService.count(Wrappers.<TaskErrorBase>lambdaQuery().eq(TaskErrorBase::getTaskSonCode, taskCode).eq(StringUtils.hasText(vin), TaskErrorBase::getCarVim, vin));
        result.setErrorCount(errorCount);
        return result;
    }

    public PageResult<ListSupervisionRecordVo> recordListByID(String taskCode) {
        List<TaskRunCarInfo> list = taskRunCarInfoService.list(Wrappers.<TaskRunCarInfo>lambdaQuery()
                .eq(TaskRunCarInfo::getTaskCode, taskCode)
                .orderByDesc(TaskRunCarInfo::getId));
        if (CollectionUtils.isEmpty(list)) {
            return PageResult.empty(list);
        }
        Map<String, String> taskFileTypeMap = DictHelper.getDictMap(DictTypeConstants.TASK_FILE_TYPE);
        Map<String, String> errorMap = DictHelper.getDictMap(DictTypeConstants.TASK_DATA_VALIDATION);
        Map<String, String> errorTypeMap = DictHelper.getDictMap(DictTypeConstants.TASK_LOG_ERROR_TYPE);
        return PageResult.of(list, x -> {
            ListSupervisionRecordVo vo = new ListSupervisionRecordVo();
            vo.setRecordId(x.getId());
            //todo 时间待定
            LocalDateTime createTime = x.getCreateTime();
            vo.setTaskStartTIme(createTime);
            vo.setEndTime(createTime);
            vo.setElectronicFenceCode(x.getElectronicFenceCode());
            Integer taskDataDuration = x.getTaskDataDuration();
            if (Objects.nonNull(taskDataDuration)) {
                LocalDateTime time = createTime.minusSeconds(taskDataDuration);
                vo.setTaskStartTIme(time);
            }
            vo.setCarVim(x.getCarVim());
            vo.setCarType(x.getCarType());
            vo.setTaskCode(x.getTaskCode());
            vo.setTaskDataDuration(taskDataDuration);
            vo.setDataTypeCode(x.getTaskDataType());
            vo.setDataType(taskFileTypeMap.get(x.getTaskDataType()));
            vo.setTaskDataSize(x.getTaskDataSize());
            vo.setTaskFileAddr(x.getTaskDataFile());
            vo.setTaskFileName(x.getTaskFileName());
            vo.setTaskFileType(x.getTaskFileType());
            vo.setTaskContent(x.getTaskContent());
            vo.setTaskCoordinate(x.getTaskCoordinate());
            vo.setTaskUserName(x.getTaskUserName());
            vo.setTaskDataMileage(x.getTaskDataMileage() == null ? null : x.getTaskDataMileage().doubleValue());
            String errorCode = x.getTaskDataValidation();
            vo.setStatusCode(errorCode);
            if (StringUtils.hasText(errorCode)) {
                try {
                    StringBuilder sb1 = new StringBuilder();
                    StringBuilder sb2 = new StringBuilder();
                    StringBuilder sb3 = new StringBuilder();
                    for (String ec : errorCode.split(",")) {
                        if (ec.length() < 2) {
                            continue;
                        }
                        String typeCode = ec.substring(0, 2);
                        sb1.append(typeCode).append(",");
                        sb2.append(errorTypeMap.get(typeCode)).append(",");
                        sb3.append(errorMap.get(ec)).append(",");
                    }
                    vo.setErrorTypeCode(sb1.deleteCharAt(sb1.lastIndexOf(",")).toString());
                    vo.setErrorTypeText(sb2.deleteCharAt(sb2.lastIndexOf(",")).toString());
                    vo.setStatus(sb3.deleteCharAt(sb3.lastIndexOf(",")).toString());
                } catch (Exception ignore) {
                }
            }
            return vo;
        });
    }

    /**
     * 采集日志列表
     *
     * @param taskSonId 任务子类id
     * @param vin       车辆vin
     */
    public PageResult<ListSupervisionRecordVo> recordList(String taskCode, String vin) {
        List<TaskRunCarInfo> list = taskRunCarInfoService.list(Wrappers.<TaskRunCarInfo>lambdaQuery()
                .eq(TaskRunCarInfo::getTaskCode, taskCode)
                .eq(StringUtils.hasText(vin), TaskRunCarInfo::getCarVim, vin)
                .orderByDesc(TaskRunCarInfo::getId));
        if (CollectionUtils.isEmpty(list)) {
            return PageResult.empty(list);
        }
        Map<String, String> taskFileTypeMap = DictHelper.getDictMap(DictTypeConstants.TASK_FILE_TYPE);
        Map<String, String> errorMap = DictHelper.getDictMap(DictTypeConstants.TASK_DATA_VALIDATION);
        Map<String, String> errorTypeMap = DictHelper.getDictMap(DictTypeConstants.TASK_LOG_ERROR_TYPE);
        return PageResult.of(list, x -> {
            ListSupervisionRecordVo vo = new ListSupervisionRecordVo();
            vo.setRecordId(x.getId());
            //todo 时间待定
            LocalDateTime createTime = x.getCreateTime();
            vo.setTaskStartTIme(createTime);
            vo.setEndTime(createTime);
            vo.setElectronicFenceCode(x.getElectronicFenceCode());
            Integer taskDataDuration = x.getTaskDataDuration();
            if (Objects.nonNull(taskDataDuration)) {
                LocalDateTime time = createTime.minusSeconds(taskDataDuration);
                vo.setTaskStartTIme(time);
            }
            vo.setCarVim(x.getCarVim());
            vo.setCarType(x.getCarType());
            vo.setTaskCode(x.getTaskCode());
            vo.setTaskDataDuration(taskDataDuration);
            vo.setDataTypeCode(x.getTaskDataType());
            vo.setDataType(taskFileTypeMap.get(x.getTaskDataType()));
            vo.setTaskDataSize(x.getTaskDataSize());
            vo.setTaskFileAddr(x.getTaskDataFile());
            vo.setTaskFileName(x.getTaskDataFile());
            vo.setTaskFileType(x.getTaskFileType());
            vo.setTaskContent(x.getTaskContent());
            vo.setTaskCoordinate(x.getTaskCoordinate());
            vo.setTaskUserName(x.getTaskUserName());
            vo.setTaskDataMileage(x.getTaskDataMileage() == null ? null : x.getTaskDataMileage().doubleValue());
            String errorCode = x.getTaskDataValidation();
            vo.setStatusCode(errorCode);
            if (StringUtils.hasText(errorCode)) {
                try {
                    StringBuilder sb1 = new StringBuilder();
                    StringBuilder sb2 = new StringBuilder();
                    StringBuilder sb3 = new StringBuilder();
                    for (String ec : errorCode.split(",")) {
                        if (ec.length() < 2) {
                            continue;
                        }
                        String typeCode = ec.substring(0, 2);
                        sb1.append(typeCode).append(",");
                        sb2.append(errorTypeMap.get(typeCode)).append(",");
                        sb3.append(errorMap.get(ec)).append(",");
                    }
                    vo.setErrorTypeCode(sb1.deleteCharAt(sb1.lastIndexOf(",")).toString());
                    vo.setErrorTypeText(sb2.deleteCharAt(sb2.lastIndexOf(",")).toString());
                    vo.setStatus(sb3.deleteCharAt(sb3.lastIndexOf(",")).toString());
                } catch (Exception ignore) {
                }
            }
            return vo;
        });
    }

    public List<CaPoint> recordGeo(Long recordId) {
        TaskRunCarInfo taskRunCarInfo = taskRunCarInfoService.getById(recordId);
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


    public List<Map<String, Object>> getCarVimByTaskCode(String taskCode) {
        return taskRunCarInfoService.getCarVimByTaskCode(taskCode);
    }
}
