package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Maps;
import io.boot.fast.api.government.model.res.TaskErrorBaseRes;
import io.boot.fast.api.government.model.res.TaskErrorInfoRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.BusinessType;
import io.boot.fast.common.enums.ErrorHandleStatus;
import io.boot.fast.common.utils.DateUtil;
import io.boot.fast.dao.domain.dto.DashboardVehicleDto;
import io.boot.fast.dao.domain.dto.HeatMapDto;
import io.boot.fast.dao.domain.dto.HeateCountDto;
import io.boot.fast.dao.domain.dto.SupervisionStatisticsDto;
import io.boot.fast.dao.domain.entity.BaseArea;
import io.boot.fast.dao.domain.entity.TaskErrorBase;
import io.boot.fast.dao.domain.entity.TaskErrorInfo;
import io.boot.fast.dao.domain.entity.TaskRunCarInfo;
import io.boot.fast.dao.mapper.TaskRunCarInfoMapper;
import io.boot.fast.services.domain.vo.dashboard.EareVo;
import io.boot.fast.services.service.IBaseAreaService;
import io.boot.fast.services.service.ITaskErrorBaseService;
import io.boot.fast.services.service.ITaskErrorInfoService;
import io.boot.fast.services.service.ITaskRunCarInfoService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TaskRunCarInfoServiceImpl extends ServiceImpl<TaskRunCarInfoMapper, TaskRunCarInfo> implements ITaskRunCarInfoService {

    @Autowired
    private TaskRunCarInfoMapper taskRunCarInfoMapper;
    @Autowired
    private IBaseAreaService iBaseAreaService;
    @Autowired
    private ITaskErrorInfoService iTaskErrorInfoService;
    @Resource
    private ITaskErrorBaseService taskErrorBaseService;

    @Override
    public List<TaskRunCarInfo> selectList(TaskRunCarInfo taskRunCarInfo) {
        List<TaskRunCarInfo> list = taskRunCarInfoMapper.selectList(getQW(taskRunCarInfo));

        List<TaskErrorBase> taskErrorBaseList = taskErrorBaseService.list(Wrappers.lambdaQuery(TaskErrorBase.class).eq(TaskErrorBase::getTaskSonCode, BusinessType.FETCH.getDictCode()));
        Map<Long, List<TaskErrorBase>> errorMap = taskErrorBaseList.stream().filter(obj -> Objects.nonNull(obj.getTaskRunCarInfoId()))
                .collect(Collectors.groupingBy(TaskErrorBase::getTaskRunCarInfoId));
        Map<String, TaskErrorBase> exceptionCodeMap = taskErrorBaseList.stream()
                .filter(Objects::nonNull)
                .filter(obj -> StringUtils.isNotBlank(obj.getExceptionCode()))
                .collect(Collectors.toMap(
                        TaskErrorBase::getExceptionCode,
                        Function.identity(),
                        (existing, replacement) -> existing, // 处理重复key：保留第一个
                        LinkedHashMap::new));
        List<TaskErrorInfo> taskErrorInfoList = Optional.ofNullable(iTaskErrorInfoService.list()).orElseGet(ArrayList::new);
        // 创建TaskErrorInfo的映射（按errorCode分组）
        Map<String, List<TaskErrorInfoRes>> errorInfoMap = taskErrorInfoList.stream()
                .filter(Objects::nonNull)
                .filter(info -> StringUtils.isNotBlank(info.getTaskErrorCode()))
                .collect(Collectors.groupingBy(
                        TaskErrorInfo::getTaskErrorCode,
                        LinkedHashMap::new,
                        Collectors.mapping(info -> {
                            TaskErrorInfoRes res = new TaskErrorInfoRes();
                            BeanUtils.copyProperties(info, res);
                            return res;
                        }, Collectors.toList())
                ));
        list.forEach(item -> {
            if (item.getCreateTime() != null && item.getTaskDataDuration() != null) {
                item.setEndTime(item.getCreateTime().plusMinutes(item.getTaskDataDuration()));
            }
            item.setReason(item.getTaskDataValidation());
            List<TaskErrorBase> taskErrorBases = errorMap.get(Long.valueOf(item.getDataId()));
            if (!CollectionUtils.isEmpty(taskErrorBases)) {
                boolean allProcessed = checkAllProcessed(taskErrorBases);
                if (allProcessed) {
                    item.setTaskStatus("异常已处理");
                } else {
                    item.setTaskStatus("异常");
                }
            } else {
                item.setTaskStatus("正常");
            }
            // 设置异常详情 - 处理多个错误码
            String errorCodeStr = item.getErrorTypeCode();
            if (StringUtils.isNotBlank(errorCodeStr)) {
                List<TaskErrorInfoRes> matchedList = Arrays.stream(errorCodeStr.split(","))
                        .map(String::trim)
                        .map(errorInfoMap::get)
                        .filter(Objects::nonNull)
                        .flatMap(List::stream)
                        .collect(Collectors.toList());

                item.setTaskErrorInfoResList(matchedList);
            }
            List<TaskErrorBaseRes> taskErrorBaseResList = new ArrayList<>();

            String exceptionCodes = item.getExceptionCodes();
            if (StringUtils.isNotBlank(exceptionCodes)) {
                List<String> exceptionCodeList = Arrays.asList(exceptionCodes.split(","));
                exceptionCodeList.forEach(exceptionCode -> {
                    TaskErrorBase taskErrorBase = exceptionCodeMap.get(exceptionCode);
                    if (Objects.nonNull(taskErrorBase)) {
                        TaskErrorBaseRes taskErrorBaseRes = new TaskErrorBaseRes();

                        taskErrorBaseRes.setExceptionCode(taskErrorBase.getExceptionCode());
                        taskErrorBaseRes.setExceptionCategory(taskErrorBase.getExceptionCategory());
                        String processStatus = taskErrorBase.getProcessStatus();
                        if (Objects.isNull(processStatus) || processStatus.equals(ErrorHandleStatus.WCL.getDictCode())) {
                            taskErrorBaseRes.setProcessStatus("未处理");
                        } else if (processStatus.equals(ErrorHandleStatus.YCL.getDictCode())) {
                            taskErrorBaseRes.setProcessStatus("已完成");
                        } else {
                            taskErrorBaseRes.setProcessStatus("处理中");
                        }
                        taskErrorBaseRes.setBusinessType(taskErrorBase.getTaskSonCode());
                        taskErrorBaseRes.setTaskErrorText(taskErrorBase.getTaskErrorText());
                        taskErrorBaseResList.add(taskErrorBaseRes);
                    }
                });

            }
            item.setTaskErrorBaseResList(taskErrorBaseResList);
        });
        return list;
    }

    private boolean checkAllProcessed(List<TaskErrorBase> taskErrorBases) {
        return taskErrorBases.stream()
                // 处理status为null的情况
                .allMatch(error -> {
                    String status = error.getProcessStatus();
                    return "100".equals(status);
                });
    }

    @Override
    public TaskRunCarInfo detailsById(Long id) {
        TaskRunCarInfo taskRunCarInfo = taskRunCarInfoMapper.selectById(id);
        return taskRunCarInfo;
    }

    @Override
    public R<TaskRunCarInfo> insert(TaskRunCarInfo taskRunCarInfo) {
        int i = taskRunCarInfoMapper.insert(taskRunCarInfo);
        if (i > 0) {
            return R.success(detailsById(taskRunCarInfo.getId()));
        } else {
            return R.error("插入失败");
        }
    }

    @Override
    public R<TaskRunCarInfo> update(TaskRunCarInfo taskRunCarInfo) {
        int i = taskRunCarInfoMapper.updateById(taskRunCarInfo);
        if (i > 0) {
            return R.success(detailsById(taskRunCarInfo.getId()));
        } else {
            return R.error("更新失败");
        }
    }

    @Override
    public R<Void> deleteByIds(Long[] ids) {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id不能为空");
        }
        int i = taskRunCarInfoMapper.deleteBatchIds(Arrays.asList(ids));
        if (i > 0) {
            return R.success();
        } else {
            return R.error("删除失败");
        }
    }

    @Override
    public List<DashboardVehicleDto> selectDashboardVehicle(LocalDateTime last, String areaCode) {
        return taskRunCarInfoMapper.selectDashboardVehicle(last, areaCode);
    }

    @Override
    public Map<String, Object> countMileageAndCar(LocalDateTime last, String areaCode) {
        return taskRunCarInfoMapper.countMileageAndCar(last, areaCode);
    }

    @Override
    public TaskRunCarInfo selectByCompanyIdAndDataId(Long companyId, String dataId) {
        return taskRunCarInfoMapper.selectOne(Wrappers.<TaskRunCarInfo>lambdaQuery().eq(TaskRunCarInfo::getCompanyId, companyId).eq(TaskRunCarInfo::getDataId, dataId));
    }

    @Override
    public List<SupervisionStatisticsDto> supervisionStatisticsByYear(LocalDateTime last, String areaCode) {
        Date startTime = DateUtil.toDate(last);
        return taskRunCarInfoMapper.supervisionStatisticsByYear(startTime, areaCode);
    }

    @Override
    public List<String> selectVinByTaskSonIdAndCarType(String taskCode, String carType) {
        return taskRunCarInfoMapper.selectVinByTaskSonIdAndCarType(taskCode, carType);
    }

    @Override
    public Map<String, Object> sumTaskDataSize(String areaCode) {
        return taskRunCarInfoMapper.sumTaskDataSize(areaCode);
    }

    @Override
    public Map<String, Integer> vehicleHeatMap(String areaCode) {
        List<HeatMapDto> list = taskRunCarInfoMapper.vehicleHeatMap(areaCode);
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyMap();
        }
        Map<String, Integer> result = Maps.newHashMap();
        for (HeatMapDto dto : list) {
            String city = dto.getCity();
            String county = dto.getCounty();
            String key;
            if (StringUtils.isBlank(city) && StringUtils.isBlank(county)) {
                key = areaCode;
            } else if (StringUtils.isNotBlank(city)) {
                key = city;
            } else {
                key = county;
            }
            if (result.containsKey(key)) {
                result.put(key, result.get(key) + dto.getCountNumber());
            } else {
                result.put(key, dto.getCountNumber());
            }
        }
        return result;
    }

    @Override
    public Map<String, EareVo> vechicleEareMap(LocalDateTime stime, LocalDateTime etime, String eareCode) {
        Map<String, EareVo> resmap = new HashMap<>();
        do {
            //获取二级区域
            List<BaseArea> eares = iBaseAreaService.getAllByAreaCode(eareCode);
            if (eares.isEmpty()) break;
            for (BaseArea area : eares) {
                List<HeateCountDto> reslist = taskRunCarInfoMapper.vehicleHeatCount(stime, etime, area.getAreaCode());
                if (reslist.isEmpty()) continue;
                EareVo newitem = new EareVo();
                for (HeateCountDto item1 : reslist) {
                    if (item1.getStype().equals(1))
                        newitem.setUsefenceCount(item1.getCount());
                    if (item1.getStype().equals(2))
                        newitem.setFenceCount(item1.getCount());
                    if (item1.getStype().equals(3))
                        newitem.setCarCount(item1.getCount());
                }
                newitem.setEareCode(area.getAreaCode());
                resmap.put(area.getAreaCode(), newitem);
            }
        } while (false);
        return resmap;
    }

    /**
     * 构建查询参数
     *
     * @param taskRunCarInfo
     * @return
     */
    private LambdaQueryWrapper<TaskRunCarInfo> getQW(TaskRunCarInfo taskRunCarInfo) {
        if (taskRunCarInfo == null) {
            taskRunCarInfo = new TaskRunCarInfo();
        }
        LambdaQueryWrapper<TaskRunCarInfo> lambdaQueryWrapper = Wrappers.lambdaQuery(TaskRunCarInfo.class)
                .eq(taskRunCarInfo.getId() != null, TaskRunCarInfo::getId, taskRunCarInfo.getId())
                .eq(taskRunCarInfo.getCompanyId() != null, TaskRunCarInfo::getCompanyId, taskRunCarInfo.getCompanyId())
                .eq(StringUtils.isNotBlank(taskRunCarInfo.getTaskType()), TaskRunCarInfo::getTaskType, taskRunCarInfo.getTaskType())
                .eq(StringUtils.isNotBlank(taskRunCarInfo.getTaskDataType()), TaskRunCarInfo::getTaskDataType, taskRunCarInfo.getTaskDataType())
                .eq(taskRunCarInfo.getTaskId() != null, TaskRunCarInfo::getTaskId, taskRunCarInfo.getTaskId())
                .eq(taskRunCarInfo.getTaskCode() != null, TaskRunCarInfo::getTaskCode, taskRunCarInfo.getTaskCode())
                .eq(taskRunCarInfo.getCarVim() != null, TaskRunCarInfo::getCarVim, taskRunCarInfo.getCarVim())
                .eq(StringUtils.isNotBlank(taskRunCarInfo.getCarVim()), TaskRunCarInfo::getCarVim, taskRunCarInfo.getCarVim())
                .orderByDesc(TaskRunCarInfo::getId);
        return lambdaQueryWrapper;
    }
}
