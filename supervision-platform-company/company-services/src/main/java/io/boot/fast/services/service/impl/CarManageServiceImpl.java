package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.boot.fast.common.constant.ConfigConstants;
import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.dao.domain.dto.CarStatisticsDto;
import io.boot.fast.dao.domain.dto.QueryCarManageDto;
import io.boot.fast.dao.domain.entity.CarInfo;
import io.boot.fast.dao.domain.entity.SysDictData;
import io.boot.fast.dao.domain.entity.TaskErrorBase;
import io.boot.fast.dao.domain.entity.TaskInfo;
import io.boot.fast.dao.domain.vo.*;
import io.boot.fast.dao.mapper.*;
import io.boot.fast.services.helper.ConfigHelper;
import io.boot.fast.services.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CarManageServiceImpl implements ICarManageService {

    @Autowired
    private CarManageMapper carManageMapper;
    @Autowired
    private IElectronicFenceService iElectronicFenceService;
    @Autowired
    private ITaskInfoService iTaskInfoService;
    @Autowired
    private ISysDictDataService iSysDictDataService;
    @Autowired
    private ICarInfoService iCarInfoService;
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
    public PageResult<QueryCarManageVo> queryCarManageList(QueryCarManageDto queryCarManageDto) {

        Integer minute = ConfigHelper.parseConfigCache(ConfigConstants.CAR_WORK_MAX_IDLE_MINUTE, ConfigHelper.INTEGER_TRANSFER, 60);

        // 将空闲时间参数传递给Mapper
        queryCarManageDto.setIdleMinute(minute);

        List<QueryCarManageVo> list = carManageMapper.queryCarManageList(queryCarManageDto);


        list.forEach(queryCarManageVo -> {
            if (queryCarManageVo.getCreateTime() != null) {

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


        return PageResult.of(list);
    }

    @Override
    public CarStatisticsVo carStatistics() {
        List<CarStatisticsDto> statisticsDtoList = carManageMapper.queryCarStatistics();
        Map<Integer, Integer> map = statisticsDtoList.stream().collect(Collectors.toMap(CarStatisticsDto::getStatus, CarStatisticsDto::getCarCount));
        CarStatisticsVo carStatisticsVo = new CarStatisticsVo();
        Integer conformRuleFenceCount;
        conformRuleFenceCount = map.getOrDefault(1, 0);
        Integer notConformRuleFenceCount;
        notConformRuleFenceCount = map.getOrDefault(0, 0);
        carStatisticsVo.setConformRuleFenceCount(conformRuleFenceCount);
        carStatisticsVo.setNotConformRuleFenceCount(notConformRuleFenceCount);
        carStatisticsVo.setCarCount(conformRuleFenceCount + notConformRuleFenceCount);
        return carStatisticsVo;
    }

    /**
     * 车辆活跃统计
     *
     * @param dateType 查询类型,0:周,1:月
     */
    @Override
    public List<CarActiveStatisticsVo> carActiveStatistics(Integer dateType) {
        LocalDateTime queryStartTime;
        if (dateType == null || dateType == 0) {
            queryStartTime = LocalDateTime.now().plusDays(-6);
        } else {
            queryStartTime = LocalDateTime.now().plusDays(-29);
        }
        log.debug("查询时间:{}", queryStartTime);
        List<CarActiveStatisticsVo> list = carManageMapper.carActiveStatistics(queryStartTime);
        Map<String, Integer> map = list.stream().collect(Collectors.toMap(CarActiveStatisticsVo::getStartTime, CarActiveStatisticsVo::getCarCount));
        List<LocalDate> dayList = getDayList(dateType);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return dayList.stream().map(day -> {
            CarActiveStatisticsVo carActiveStatisticsVo = new CarActiveStatisticsVo();
            String format = formatter.format(day);
            carActiveStatisticsVo.setStartTime(format);
            carActiveStatisticsVo.setCarCount(map.getOrDefault(format, 0));
            return carActiveStatisticsVo;
        }).collect(Collectors.toList());
    }

    /**
     * @param carVim              车辆vin码
     * @param electronicFenceCode 围栏编码
     * @return
     */
    @Override
    public CarManageDetailsVo carManageDetails(String carVim, String electronicFenceCode, String taskCode, LocalDateTime queryTime) {
        CarManageDetailsVo carManageDetailsVo = carManageMapper.carManageDetailsCollect(carVim, electronicFenceCode, taskCode, queryTime);
        carManageDetailsVo.setCarVim(carVim);
        carManageDetailsVo.setElectronicFenceCode(electronicFenceCode);
        TaskInfo taskInfo = iTaskInfoService.GetByTaskCode(taskCode);
        Map<Integer, SysDictData> taskTypeMap = iSysDictDataService.getDictLabelMap(DictTypeConstants.TASK_TYPE);
        if (taskInfo != null) {
            carManageDetailsVo.setTaskName(taskInfo.getTaskName());
            carManageDetailsVo.setTaskTypeLabel(taskTypeMap.containsKey(taskInfo.getTaskType()) ? taskTypeMap.get(taskInfo.getTaskType()).getDictLabel() : null);
            carManageDetailsVo.setTaskCycle(taskInfo.getTaskCycle());
            carManageDetailsVo.setCityCode(taskInfo.getCityCode());
            carManageDetailsVo.setCityName(taskInfo.getCityName());
            carManageDetailsVo.setStartTime(taskInfo.getTaskStartTime());
            carManageDetailsVo.setEndTime(taskInfo.getTaskEndTime());
        }
        CarInfo carInfo = iCarInfoService.selectCarInfoByVin(carVim);
        if (carInfo != null) {
            carManageDetailsVo.setCarVersionJm(carInfo.getCarVersionJm());
            carManageDetailsVo.setCarVersionJp(carInfo.getCarVersionJp());
            carManageDetailsVo.setCarVersionSf(carInfo.getCarVersionSf());
        }
        carManageDetailsVo.setTaskDataSize(getDataSize(carManageDetailsVo.getTaskDataSize()));

        carManageDetailsVo.setTransDataSize(getDataSize(carManageDetailsVo.getTransDataSize()));

        carManageDetailsVo.setSaveDataSize(getDataSize(carManageDetailsVo.getSaveDataSize()));

        carManageDetailsVo.setProcessDataSize(getDataSize(carManageDetailsVo.getProcessDataSize()));

        carManageDetailsVo.setUseDataSize(getDataSize(carManageDetailsVo.getUseDataSize()));
        if (null != taskInfo && null != taskInfo.getTaskCycle()) {
            int days = taskInfo.getTaskCycle();
            if (carManageDetailsVo.getStartTime() != null)
                carManageDetailsVo.setEndTime(carManageDetailsVo.getStartTime().plusDays(days));
        }
        return carManageDetailsVo;
    }

    //换算成kb
    private static BigDecimal getDataSize(BigDecimal taskDataSize) {
        return new BigDecimal(taskDataSize.doubleValue() / 1024).setScale(2, RoundingMode.HALF_UP);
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

    /**
     * 查询车辆任务列表
     *
     * @param carVim    车辆vin码
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return
     */
    public List<CarManageTasksVo> carManageTasks(String carVim, LocalDateTime startTime, LocalDateTime endTime) {
        List<CarManageTasksVo> carManageTasksVos = carManageMapper.carManageTaskCollect(carVim, startTime, endTime);
        if (CollectionUtils.isEmpty(carManageTasksVos)) {
            return carManageTasksVos;
        }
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
                    .eq(TaskErrorBase::getTaskSonCode, "1"));
            Integer csCount = taskErrorBaseMapper.selectCount(Wrappers.lambdaQuery(TaskErrorBase.class)
                    .eq(TaskErrorBase::getCarVim, carVim)
                    .eq(carManageTasksVo.getTaskCode() != null, TaskErrorBase::getTaskCode, carManageTasksVo.getTaskCode())
                    .and(wrapper -> wrapper
                            .ne(TaskErrorBase::getProcessStatus, "100")
                            .or()
                            .isNull(TaskErrorBase::getProcessStatus)
                    )
                    .eq(TaskErrorBase::getTaskSonCode, "4"));
            Integer ccCount = taskErrorBaseMapper.selectCount(Wrappers.lambdaQuery(TaskErrorBase.class)
                    .eq(TaskErrorBase::getCarVim, carVim)
                    .eq(carManageTasksVo.getTaskCode() != null, TaskErrorBase::getTaskCode, carManageTasksVo.getTaskCode())
                    .and(wrapper -> wrapper
                            .ne(TaskErrorBase::getProcessStatus, "100")
                            .or()
                            .isNull(TaskErrorBase::getProcessStatus)
                    )
                    .eq(TaskErrorBase::getTaskSonCode, "3"));
            Integer clCount =  taskErrorBaseMapper.selectCount(Wrappers.lambdaQuery(TaskErrorBase.class)
                    .eq(TaskErrorBase::getCarVim, carVim)
                    .eq(carManageTasksVo.getTaskCode() != null, TaskErrorBase::getTaskCode, carManageTasksVo.getTaskCode())
                    .and(wrapper -> wrapper
                            .ne(TaskErrorBase::getProcessStatus, "100")
                            .or()
                            .isNull(TaskErrorBase::getProcessStatus)
                    )
                    .eq(TaskErrorBase::getTaskSonCode, "2"));
            Integer syCount =  taskErrorBaseMapper.selectCount(Wrappers.lambdaQuery(TaskErrorBase.class)
                    .eq(TaskErrorBase::getCarVim, carVim)
                    .eq(carManageTasksVo.getTaskCode() != null, TaskErrorBase::getTaskCode, carManageTasksVo.getTaskCode())
                    .and(wrapper -> wrapper
                            .ne(TaskErrorBase::getProcessStatus, "100")
                            .or()
                            .isNull(TaskErrorBase::getProcessStatus)
                    )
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

}
