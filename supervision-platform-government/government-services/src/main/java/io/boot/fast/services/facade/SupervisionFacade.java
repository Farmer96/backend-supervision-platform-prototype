package io.boot.fast.services.facade;

import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.google.common.collect.Lists;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.domain.geo.CaPoint;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.BusinessType;
import io.boot.fast.common.enums.EventAppealStatus;
import io.boot.fast.common.enums.TaskFileType;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.dao.domain.dto.QueryTaskInfoDto;
import io.boot.fast.dao.domain.entity.*;
import io.boot.fast.dao.domain.vo.StatisticsComplianceVo;
import io.boot.fast.dao.mapper.TaskRunCompleteMapper;
import io.boot.fast.dao.mapper.TaskRunDestoryMapper;
import io.boot.fast.dao.mapper.TaskRunOutMapper;
import io.boot.fast.dao.mapper.TaskRunSaveMapper;
import io.boot.fast.dao.mapper.TaskRunShareMapper;
import io.boot.fast.dao.mapper.TaskRunTransMapper;
import io.boot.fast.dao.mapper.TaskRunUseMapper;
import io.boot.fast.services.domain.vo.supervision.ListSupervisionDetailVo;
import io.boot.fast.services.domain.vo.supervision.ListSupervisionRecordVo;
import io.boot.fast.services.helper.DictHelper;
import io.boot.fast.services.service.*;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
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
    private TaskRunTransMapper transInfoMapper; //add hb 20250510
    @Autowired
    private TaskRunSaveMapper taskSaveInfoMapper;
    @Autowired
    private TaskRunCompleteMapper taskCompleteMapper;
    @Autowired
    private TaskRunUseMapper taskUseInfoMapper;
    @Autowired
    private TaskRunShareMapper taskShareMapper;
    @Autowired
    private TaskRunOutMapper taskOutMapper;
    @Autowired
    private TaskRunDestoryMapper taskDestoryMapper;


    /**
     * 采集车辆列表
     *
     * @param taskCode 任务Code
     * @param carType   车辆类型
     * @return 车辆vin
     */
    public PageResult<String> carList(String taskCode, String carType) {
        return PageResult.of(taskRunCarInfoService.selectVinByTaskSonIdAndCarType(taskCode, carType));
//        List<Map<String, Object>> list = taskRunCarInfoService.listMaps(Wrappers.<TaskRunCarInfo>query().select("distinct car_vim")
//                .lambda()
//                .eq(TaskRunCarInfo::getTaskSonId, taskSonId)
//                .isNotNull(TaskRunCarInfo::getCarVim));
//        if (CollectionUtils.isEmpty(list)) {
//            return PageResult.empty(list);
//        }
//        return PageResult.of(list, (map) -> map.get("car_vim").toString());
    }

    /**
     * 采集日志详情
     *
     * @param taskCode 任务Code
     * @param vin       车辆vin
     */
    public ListSupervisionDetailVo listDetail(String taskCode, String vin) {
        ListSupervisionDetailVo result = new ListSupervisionDetailVo();
        // TaskSon taskSon = taskSonService.getById(taskSonId);
        // TaskInfo taskInfo = taskInfoService.getById(taskSon.getTaskId());
        QueryTaskInfoDto testparm = new QueryTaskInfoDto();
        testparm.setTaskCode(taskCode);
        List<TaskInfo> tasklist = taskInfoService.selectList(testparm);
        if(tasklist.isEmpty()) return null;
        TaskInfo taskInfo = tasklist.get(0);
        CarInfo carInfo = carInfoService.selectByVinAndCompanyId(vin, taskInfo.getCompanyId());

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
        int errorCount = 0;// taskErrorBaseService.count(Wrappers.<TaskErrorBase>lambdaQuery().eq(TaskErrorBase::getTaskSonId, taskCode).eq(StringUtils.hasText(vin), TaskErrorBase::getCarVim, vin));
        result.setErrorCount(errorCount);
        return result;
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
            vo.setStartTime(createTime);
            vo.setEndTime(createTime);
            vo.setFenceCode(x.getElectronicFenceCode());
            Integer taskDataDuration = x.getTaskDataDuration();
            if (Objects.nonNull(taskDataDuration)) {
                LocalDateTime time = createTime.minusSeconds(taskDataDuration);
                vo.setStartTime(time);
            }
            vo.setDuration(taskDataDuration);
            vo.setDataTypeCode(x.getTaskDataType());
            vo.setDataType(taskFileTypeMap.get(x.getTaskDataType()));
            vo.setDataSize(x.getTaskDataSize());
            vo.setDataFile(x.getTaskDataFile());
            vo.setMileage(x.getTaskDataMileage() == null ? null : x.getTaskDataMileage().doubleValue());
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

    /**
     * 监管环节
     *
     * @param start 开始时间
     * @param end   结束时间
     */
    public StatisticsComplianceVo statisticsCompliance(Long companyid,String taskCode,LocalDateTime start, LocalDateTime end)
    {
        StatisticsComplianceVo result = new StatisticsComplianceVo();
        List<StatisticsComplianceVo.Count> compliance = Lists.newArrayList();
        List<StatisticsComplianceVo.Count> noncompliance = Lists.newArrayList();
        List<StatisticsComplianceVo.Count> processed = Lists.newArrayList();

        Map<String, Object> fetchMap = taskRunCarInfoService.getMap(Wrappers.<TaskRunCarInfo>query()
                .select("count(*) as total_count,count(task_data_validation) as error_count")
                .lambda()
                .in(TaskRunCarInfo::getTaskCode,taskCode)
                .ge(Objects.nonNull(start), TaskRunCarInfo::getCreateTime, start)
                .le(Objects.nonNull(end), TaskRunCarInfo::getCreateTime, end));
        int totalCount = Integer.parseInt(fetchMap.getOrDefault("total_count", "0").toString());
        int errorCount = Integer.parseInt(fetchMap.getOrDefault("error_count", "0").toString());
        int processedCount = taskErrorBaseService.count(Wrappers.<TaskErrorBase>lambdaQuery()
                .eq(TaskErrorBase::getAppealStatus, EventAppealStatus.SUCCEED.getCode())
                .ge(Objects.nonNull(start), TaskErrorBase::getCreateTime, start)
                .le(Objects.nonNull(end), TaskErrorBase::getCreateTime, end));
        compliance.add(new StatisticsComplianceVo.Count(BusinessType.FETCH.getText(), totalCount - errorCount));
        noncompliance.add(new StatisticsComplianceVo.Count(BusinessType.FETCH.getText(), errorCount));
        processed.add(new StatisticsComplianceVo.Count(BusinessType.FETCH.getText(), processedCount));

        //todo 其他环节日志待定
        Integer processcount = transInfoMapper.queryTransRunCount(companyid,taskCode,start, end); //传输:add hb 20250513 这里异常没有数据
        compliance.add(new StatisticsComplianceVo.Count(BusinessType.PROCESS.getText(), processcount));
        noncompliance.add(new StatisticsComplianceVo.Count(BusinessType.PROCESS.getText(), 0));
        processed.add(new StatisticsComplianceVo.Count(BusinessType.PROCESS.getText(), 0));

        Integer svaeCount = taskSaveInfoMapper.querySaveTaskRunCount(companyid,taskCode,start, end);//存储
        compliance.add(new StatisticsComplianceVo.Count(BusinessType.STORE.getText(), svaeCount));
        noncompliance.add(new StatisticsComplianceVo.Count(BusinessType.STORE.getText(), 0));
        processed.add(new StatisticsComplianceVo.Count(BusinessType.STORE.getText(), 0));

        Integer compCount = taskCompleteMapper.queryCompleteTaskRunCount(companyid,taskCode,start, end);//处理
        compliance.add(new StatisticsComplianceVo.Count(BusinessType.TRANSPORT.getText(), compCount));
        noncompliance.add(new StatisticsComplianceVo.Count(BusinessType.TRANSPORT.getText(), 0));
        processed.add(new StatisticsComplianceVo.Count(BusinessType.TRANSPORT.getText(), 0));

        Integer useCount = taskUseInfoMapper.queryUseTaskRunCount(companyid,taskCode,start, end);//使用
        compliance.add(new StatisticsComplianceVo.Count(BusinessType.USE.getText(), useCount));
        noncompliance.add(new StatisticsComplianceVo.Count(BusinessType.USE.getText(), 0));
        processed.add(new StatisticsComplianceVo.Count(BusinessType.USE.getText(), 0));

        Integer shareCount = taskShareMapper.queryshareTaskRunCount(companyid,taskCode,start, end);//共享
        compliance.add(new StatisticsComplianceVo.Count(BusinessType.SHARE.getText(), shareCount));
        noncompliance.add(new StatisticsComplianceVo.Count(BusinessType.SHARE.getText(), 0));
        processed.add(new StatisticsComplianceVo.Count(BusinessType.SHARE.getText(), 0));

        Integer outcount = taskOutMapper.queryOutTaskRunCount(companyid,taskCode,start,end);//出境
        compliance.add(new StatisticsComplianceVo.Count(BusinessType.OUTBOUND.getText(), outcount));
        noncompliance.add(new StatisticsComplianceVo.Count(BusinessType.OUTBOUND.getText(), 0));
        processed.add(new StatisticsComplianceVo.Count(BusinessType.OUTBOUND.getText(), 0));

        Integer destoryCount = taskDestoryMapper.queryDestoryTaskRunCount(companyid,taskCode,start, end);//销毁
        compliance.add(new StatisticsComplianceVo.Count(BusinessType.DESTROY.getText(), destoryCount));
        noncompliance.add(new StatisticsComplianceVo.Count(BusinessType.DESTROY.getText(), 0));
        processed.add(new StatisticsComplianceVo.Count(BusinessType.DESTROY.getText(), 0));

        result.setCompliance(compliance);
        result.setNoncompliance(noncompliance);
        result.setProcessed(processed);
        return result;
    }
}
