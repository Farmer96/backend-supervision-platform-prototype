package io.boot.fast.services.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.boot.fast.api.government.model.req.CarInfoReq;
import io.boot.fast.common.constant.ConfigConstants;
import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.YesOrNoStatus;
import io.boot.fast.dao.domain.dto.CarStatisticsDto;
import io.boot.fast.dao.domain.dto.QueryCarCompanyDto;
import io.boot.fast.dao.domain.dto.QueryCarManageDto;
import io.boot.fast.dao.domain.entity.*;
import io.boot.fast.dao.domain.vo.*;
import io.boot.fast.dao.mapper.*;
import io.boot.fast.services.helper.ConfigHelper;
import io.boot.fast.services.helper.DictHelper;
import io.boot.fast.services.service.ICarInfoService;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.IElectronicFenceService;
import io.boot.fast.services.service.ITaskInfoService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CarInfoServiceImpl implements ICarInfoService {

    @Autowired
    private CarInfoMapper carInfoMapper;
    @Autowired
    private IElectronicFenceService iElectronicFenceService;
    @Autowired
    private ITaskInfoService iTaskInfoService;
    @Autowired
    private ICompanyInfoService iCompanyInfoService;
    @Autowired
    private TaskRunCarInfoMapper taskRunCarInfoMapper;
    @Autowired
    private TaskRunTransMapper taskRunTransInfoMapper;
    @Autowired
    private TaskRunSaveMapper taskRunSaveInfoMapper;
    @Autowired
    private TaskRunCompleteMapper taskRunCompleteInfoMapper;
    @Autowired
    private TaskRunUseMapper taskRunUseInfoMapper;
    @Autowired
    private TaskFenceMapper taskFenceMapper;
    @Autowired
    private TaskErrorBaseMapper taskErrorBaseMapper;

    @Override
    public CarInfo selectByVinAndCompanyId(String vin, Long companyId) {
        return carInfoMapper.selectOne(Wrappers.lambdaQuery(CarInfo.class)
                .eq(CarInfo::getCarVin, vin)
                .eq(null != companyId, CarInfo::getCompanyId, companyId));
    }

    @Override
    public R<Long> submitCar(CarInfoReq carInfoReq) {
        CarInfo carInfo = carInfoMapper.selectOne(Wrappers.lambdaQuery(CarInfo.class)
                .eq(CarInfo::getCarVin, carInfoReq.getCarVin())
                .eq(CarInfo::getCompanyId, carInfoReq.getCompanyId()));
        if (carInfo == null) {
            CarInfo addCarInfo = new CarInfo();
            BeanUtils.copyProperties(carInfoReq, addCarInfo);
            addCarInfo.setCreateTime(LocalDateTime.now());
            carInfoMapper.insert(addCarInfo);
        } else {
            CarInfo updateCarInfo = new CarInfo();
            BeanUtils.copyProperties(carInfoReq, updateCarInfo);
            updateCarInfo.setId(carInfo.getId());
            updateCarInfo.setUpdateTime(LocalDateTime.now());
            carInfoMapper.updateById(updateCarInfo);
        }
        carInfo = carInfoMapper.selectOne(Wrappers.lambdaQuery(CarInfo.class)
                .eq(CarInfo::getCarVin, carInfoReq.getCarVin())
                .eq(CarInfo::getCompanyId, carInfoReq.getCompanyId()));
        return R.success(carInfo.getId());
    }

    @Override
    public List<QueryCarManageVo> queryCarManageList(QueryCarManageDto queryCarManageDto) {

        Integer minute = ConfigHelper.parseConfigCache(ConfigConstants.CAR_WORK_MAX_IDLE_MINUTE, ConfigHelper.INTEGER_TRANSFER, 60);

        // 将空闲时间参数传递给Mapper
        queryCarManageDto.setIdleMinute(minute);

        List<QueryCarManageVo> list = carInfoMapper.queryCarManageList(queryCarManageDto);
        //组装围栏名称数据
        Set<String> fenceCodeSet = list.stream().map(QueryCarManageVo::getElectronicFenceCode).filter(StringUtils::isNotBlank).collect(Collectors.toSet());
//        Map<String, ElectronicFence> electronicFenceMap = iElectronicFenceService.queryElectronicFenceByFenceCode(queryCarManageDto.getCompanyId(), fenceCodeSet);
        //组装车辆详情数据
        Set<String> vimSet = list.stream().map(QueryCarManageVo::getCarVim).filter(StringUtils::isNotBlank).collect(Collectors.toSet());
        //查询车辆是否在黑名单中
        Map<String, Boolean> carBlackMap = getCollectStatusByVim(queryCarManageDto.getCompanyId(), vimSet);

        list.forEach(queryCarManageVo -> {
            queryCarManageVo.setUserAgreement(0);

            if (queryCarManageVo.getCreateTime() != null) {
                // 1. 获取活跃日期的yyyy-MM-dd格式
                LocalDate activeDate = queryCarManageVo.getCreateTime().toLocalDate();

                // 2. 查询车辆当天参与的所有任务
                List<String> taskCodes = taskRunCarInfoMapper.selectTaskCodesByCar(queryCarManageVo.getCarVim());

                if (!taskCodes.isEmpty()) {
                    // 3. 查询这些任务对应的所有围栏
                    List<String> allFences = taskFenceMapper.selectFenceCodesByTaskCodes(taskCodes);

                    // 4. 查询车辆当天实际使用的围栏
                    List<String> usedFences = taskRunCarInfoMapper.selectUsedFencesByCar(queryCarManageVo.getCarVim());

                    // 5. 统计围栏使用情况
                    if (allFences != null && !allFences.isEmpty()) {
                        List<String> unusedFences = new ArrayList<>(allFences);
                        unusedFences.removeAll(usedFences);
                        Map<String, List<String>> configFenceList = new HashMap<>();
                        configFenceList.put("used", usedFences);
                        configFenceList.put("unused", unusedFences);
                        queryCarManageVo.setConfigFenceList(configFenceList);
                    } else {
                        Map<String, List<String>> configFenceList = new HashMap<>();
                        configFenceList.put("used", Collections.emptyList());
                        configFenceList.put("unused", Collections.emptyList());
                        queryCarManageVo.setConfigFenceList(configFenceList);
                    }
                }
            }
        });
        return list;
    }

    @Override
    public CarStatisticsVo carStatistics(Long companyId) {
        List<CarStatisticsDto> statisticsDtoList = carInfoMapper.queryCarStatistics(companyId);
        Map<Integer, Integer> map = statisticsDtoList.stream().collect(Collectors.toMap(CarStatisticsDto::getStatus, CarStatisticsDto::getCarCount));
        CarStatisticsVo carStatisticsVo = new CarStatisticsVo();
        Integer conformRuleFenceCount;
        if (map.containsKey(1)) {
            conformRuleFenceCount = map.get(1);
        } else {
            conformRuleFenceCount = 0;
        }
        Integer notConformRuleFenceCount;
        if (map.containsKey(0)) {
            notConformRuleFenceCount = map.get(0);
        } else {
            notConformRuleFenceCount = 0;
        }
        carStatisticsVo.setConformRuleFenceCount(conformRuleFenceCount);
        carStatisticsVo.setNotConformRuleFenceCount(notConformRuleFenceCount);
        carStatisticsVo.setCarCount(conformRuleFenceCount + notConformRuleFenceCount);
        return carStatisticsVo;
    }

    @Override
    public List<CarActiveStatisticsVo> carActiveStatistics(Long companyId, Integer dateType) {
        LocalDateTime queryStartTime;
        if (dateType == null || dateType == 0) {
            queryStartTime = LocalDateTime.now()
                    .plusDays(-6);
        } else {
            queryStartTime = LocalDateTime.now()
                    .plusDays(-29);
        }
        log.debug("查询时间:{}", queryStartTime);
        List<CarActiveStatisticsVo> list = carInfoMapper.carActiveStatistics(companyId, queryStartTime);
        Map<String, Integer> map = list.stream().collect(Collectors.toMap(CarActiveStatisticsVo::getStartTime, CarActiveStatisticsVo::getCarCount));
        List<LocalDate> dayList = getDayList(dateType);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        List<CarActiveStatisticsVo> statisticsVoList = dayList.stream().map(day -> {
            CarActiveStatisticsVo carActiveStatisticsVo = new CarActiveStatisticsVo();
            String format = formatter.format(day);
            carActiveStatisticsVo.setStartTime(format);
            if (map.containsKey(format)) {
                carActiveStatisticsVo.setCarCount(map.get(format));
            } else {
                carActiveStatisticsVo.setCarCount(0);
            }
            return carActiveStatisticsVo;
        }).collect(Collectors.toList());
        return statisticsVoList;
    }

    @Override
    public CarManageDetailsVo carManageDetails(Long companyId, String carVim, String electronicFenceCode, String taskCode, LocalDateTime queryTime) {
        // queryTime 先去掉加上之后查询不到采集统计数据
        CarManageDetailsVo carManageDetailsVo = carInfoMapper.carManageDetailsCollect(companyId, carVim, electronicFenceCode, taskCode, null);
        carManageDetailsVo.setCarVim(carVim);
        TaskInfo taskInfo = iTaskInfoService.selectByCompanyIdAndTaskCode(companyId, taskCode);
        Map<String, String> taskTypeMap = DictHelper.getDictMap(DictTypeConstants.TASK_TYPE);
        if (taskInfo != null) {
            carManageDetailsVo.setTaskName(taskInfo.getTaskName());
            carManageDetailsVo.setTaskTypeLabel(taskTypeMap.get(taskInfo.getTaskType().toString()));
            carManageDetailsVo.setTaskCycle(taskInfo.getTaskCycle());
            carManageDetailsVo.setCityCode(taskInfo.getCityCode());
            carManageDetailsVo.setCityName(taskInfo.getCityName());
        }
        carManageDetailsVo.setTaskDataSize(getDataSize(carManageDetailsVo.getTaskDataSize()));

        carManageDetailsVo.setTransDataSize(getDataSize(carManageDetailsVo.getTransDataSize()));

        carManageDetailsVo.setSaveDataSize(getDataSize(carManageDetailsVo.getSaveDataSize()));

        carManageDetailsVo.setProcessDataSize(getDataSize(carManageDetailsVo.getProcessDataSize()));

        carManageDetailsVo.setUseDataSize(getDataSize(carManageDetailsVo.getUseDataSize()));
        if (null != taskInfo && null != taskInfo.getTaskCycle()) {
            carManageDetailsVo.setStartTime(taskInfo.getTaskStartTime());
            carManageDetailsVo.setEndTime(taskInfo.getTaskEndTime());
        }
        CarInfo carInfo = carInfoMapper.selectOne(Wrappers.lambdaQuery(CarInfo.class)
                .eq(CarInfo::getCarVin, carVim)
                .last("limit 1"));
        if (carInfo != null) {
            carManageDetailsVo.setCarVersionJm(carInfo.getCarVersionJm());
            carManageDetailsVo.setCarVersionJp(carInfo.getCarVersionJp());
            carManageDetailsVo.setCarVersionSf(carInfo.getCarVersionSf());
        }
        return carManageDetailsVo;
    }

    //换算成kb
    private static BigDecimal getDataSize(BigDecimal taskDataSize) {
        return new BigDecimal(taskDataSize.doubleValue() / 1024).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public List<CarManageTasksVo> carManageTasks(Long companyId, String carVim, LocalDateTime startTime, LocalDateTime endTime) {
        List<CarManageTasksVo> carManageTasksVos = carInfoMapper.carManageTaskCollect(companyId, carVim, startTime, endTime);

        carManageTasksVos.forEach(carManageTasksVo -> {
            Map<String, Integer> map = new HashMap<>();

            Integer cjCount = taskErrorBaseMapper.selectCount(Wrappers.lambdaQuery(TaskErrorBase.class)
                    .eq(TaskErrorBase::getCarVim, carVim)
                    .eq(carManageTasksVo.getTaskCode() != null, TaskErrorBase::getTaskCode, carManageTasksVo.getTaskCode())
                    .and(wrapper -> wrapper
                            .ne(TaskErrorBase::getProcessStatus, "100")
                            .or()
                            .isNull(TaskErrorBase::getProcessStatus)
                    )
                    .eq(TaskErrorBase::getCompanyId, companyId)
                    .eq(TaskErrorBase::getTaskSonCode, "1"));
            Integer csCount = taskErrorBaseMapper.selectCount(Wrappers.lambdaQuery(TaskErrorBase.class)
                    .eq(TaskErrorBase::getCarVim, carVim)
                    .eq(carManageTasksVo.getTaskCode() != null, TaskErrorBase::getTaskCode, carManageTasksVo.getTaskCode())
                    .and(wrapper -> wrapper
                            .ne(TaskErrorBase::getProcessStatus, "100")
                            .or()
                            .isNull(TaskErrorBase::getProcessStatus)
                    )
                    .eq(TaskErrorBase::getCompanyId, companyId)
                    .eq(TaskErrorBase::getTaskSonCode, "4"));
            Integer ccCount = taskErrorBaseMapper.selectCount(Wrappers.lambdaQuery(TaskErrorBase.class)
                    .eq(TaskErrorBase::getCarVim, carVim)
                    .eq(carManageTasksVo.getTaskCode() != null, TaskErrorBase::getTaskCode, carManageTasksVo.getTaskCode())
                    .and(wrapper -> wrapper
                            .ne(TaskErrorBase::getProcessStatus, "100")
                            .or()
                            .isNull(TaskErrorBase::getProcessStatus)
                    )
                    .eq(TaskErrorBase::getCompanyId, companyId)
                    .eq(TaskErrorBase::getTaskSonCode, "3"));
            Integer clCount = taskErrorBaseMapper.selectCount(Wrappers.lambdaQuery(TaskErrorBase.class)
                    .eq(TaskErrorBase::getCarVim, carVim)
                    .eq(carManageTasksVo.getTaskCode() != null, TaskErrorBase::getTaskCode, carManageTasksVo.getTaskCode())
                    .and(wrapper -> wrapper
                            .ne(TaskErrorBase::getProcessStatus, "100")
                            .or()
                            .isNull(TaskErrorBase::getProcessStatus)
                    )
                    .eq(TaskErrorBase::getCompanyId, companyId)
                    .eq(TaskErrorBase::getTaskSonCode, "2"));
            Integer syCount = taskErrorBaseMapper.selectCount(Wrappers.lambdaQuery(TaskErrorBase.class)
                    .eq(TaskErrorBase::getCarVim, carVim)
                    .eq(carManageTasksVo.getTaskCode() != null, TaskErrorBase::getTaskCode, carManageTasksVo.getTaskCode())
                    .and(wrapper -> wrapper
                            .ne(TaskErrorBase::getProcessStatus, "100")
                            .or()
                            .isNull(TaskErrorBase::getProcessStatus)
                    )
                    .eq(TaskErrorBase::getCompanyId, companyId)
                    .eq(TaskErrorBase::getTaskSonCode, "5"));
            map.put("Collection", cjCount);
            map.put("Transmission", csCount);
            map.put("Save", ccCount);
            map.put("Process", clCount);
            map.put("Use", syCount);
            carManageTasksVo.setLogsMap(map);
        });
        return carManageTasksVos;
    }

    @Override
    public List<QueryCarCompanyVo> queryCarCompanyList(QueryCarCompanyDto queryCarCompanyDto) {
        List<QueryCarCompanyVo> queryCarCompanyVos = carInfoMapper.queryCarCompanyList(queryCarCompanyDto);
        return queryCarCompanyVos;
    }

    @Override
    public Map<String, Boolean> getCollectStatusByVim(Long companyId, Set<String> carVimSet) {
        if (CollectionUtils.isEmpty(carVimSet)) {
            return new HashMap<>();
        }
        List<CarInfo> carInfos = carInfoMapper.selectList(Wrappers.lambdaQuery(CarInfo.class)
                .in(CarInfo::getCarVin, carVimSet)
                .eq(CarInfo::getCompanyId, companyId)
                .select(CarInfo::getCarVin, CarInfo::getCarType));
        Map<String, Boolean> map = carInfos.stream().collect(Collectors.toMap(CarInfo::getCarVin, x -> {
            Integer collectStatus = x.getCollectStatus();
            if (collectStatus == null) {
                return Boolean.FALSE;
            }
            YesOrNoStatus from = YesOrNoStatus.from(collectStatus);
            return from.isBool();
        }, (t1, t2) -> t1));
        return map;
    }

    @Override
    public void setCollectStatusByVim(Long companyId, Integer collectStatus, Set<String> carVimSet) {
        log.debug("更新车辆的收集状态,carVimSet:{},collectStatus:{}", JSON.toJSONString(carVimSet), collectStatus);
        carInfoMapper.update(null, Wrappers.lambdaUpdate(CarInfo.class)
                .in(CarInfo::getCarVin, carVimSet)
                .eq(CarInfo::getCompanyId, companyId)
                .set(CarInfo::getCollectStatus, collectStatus));
    }

    @Override
    public void setCollectStatus(Long companyId, int collectStatus) {
        log.debug("更新企业下全部车辆的收集状态,collectStatus:{}", collectStatus);
        carInfoMapper.update(null, Wrappers.lambdaUpdate(CarInfo.class)
                .eq(CarInfo::getCompanyId, companyId)
                .set(CarInfo::getCollectStatus, collectStatus));
    }


    /**
     * 获取每一天的时间列表
     *
     * @param dateType 查询类型,0:周,1:月
     * @return
     */
    private static List<LocalDate> getDayList(Integer dateType) {
        List<LocalDate> days = new ArrayList<>();
        LocalDate firstDay;
        LocalDate lastDay;
        if (dateType == null || dateType == 0) {
            //周
            firstDay = LocalDate.now().plusDays(-6);
            lastDay = LocalDate.now();
        } else {
            //月
            firstDay = LocalDate.now().plusDays(-29);
            lastDay = LocalDate.now();
        }
        LocalDate current = firstDay;
        while (!current.isAfter(lastDay)) {
            days.add(current);
            current = current.plusDays(1);
        }
        return days;
    }

}
