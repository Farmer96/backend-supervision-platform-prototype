package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Maps;
import io.boot.fast.api.government.model.res.TaskErrorBaseRes;
import io.boot.fast.api.government.model.res.TaskErrorInfoRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.BusinessType;
import io.boot.fast.common.enums.ErrorHandleStatus;
import io.boot.fast.dao.domain.dto.*;
import io.boot.fast.dao.domain.entity.BaseArea;
import io.boot.fast.dao.domain.entity.TaskErrorBase;
import io.boot.fast.dao.domain.entity.TaskErrorInfo;
import io.boot.fast.dao.domain.entity.TaskRunCarInfo;
import io.boot.fast.dao.domain.vo.QueryCityCarPos;
import io.boot.fast.dao.mapper.TaskRunCarInfoMapper;
import io.boot.fast.services.domain.vo.EareVo;
import io.boot.fast.services.domain.vo.dashboard.CityCarLocation;
import io.boot.fast.services.domain.vo.dashboard.CityStatisticsVo;
import io.boot.fast.services.feign.client.TaskErrorInfoClient;
import io.boot.fast.services.service.IBaseAreaService;
import io.boot.fast.services.service.ITaskErrorBaseService;
import io.boot.fast.services.service.ITaskErrorInfoService;
import io.boot.fast.services.service.ITaskRunCarInfoService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
    @Resource
    private TaskErrorInfoClient taskErrorInfoClient;
    @Resource
    private ITaskErrorBaseService taskErrorBaseService;
    @Resource
    private ITaskErrorInfoService iTaskErrorInfoService;

    @Override
    public List<TaskRunCarInfo> selectList(TaskRunCarInfo taskRunCarInfo) {
        List<TaskRunCarInfo> list = taskRunCarInfoMapper.selectList(getQW(taskRunCarInfo));
        if (CollectionUtils.isEmpty(list)) {
            return list;
        }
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
                item.setEndTime(item.getCreateTime().plusSeconds(item.getTaskDataDuration()));
            }
            List<TaskErrorBase> taskErrorBases = errorMap.get(item.getId());
            if (CollectionUtils.isNotEmpty(taskErrorBases)) {
                boolean allProcessed = checkAllProcessed(taskErrorBases);
                if (allProcessed) {
                    item.setTaskStatus("异常已处理");
                } else {
                    item.setTaskStatus("异常");
                }
            } else {
                item.setTaskStatus("正常");
            }
            item.setReason(item.getTaskDataValidation());
            //异常详情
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
    public Map<String, List<CityStatisticsVo>> cityStatistics(DashboardBaseParam param) {
        Map<String, List<CityStatisticsVo>> result = Maps.newHashMap();
        List<TaskRunCarInfoCityStatisticsDto> list = taskRunCarInfoMapper.cityStatistics(param);
        if (null == list || list.isEmpty()) return result;
        List<CityStatisticsVo> tmplist = new ArrayList<>();
        String strCity = "";
        for (TaskRunCarInfoCityStatisticsDto item : list) {
            CityStatisticsVo newitem = new CityStatisticsVo();
            newitem.setCars(item.getCountCars());
            newitem.setMileage(item.getSumMileage().doubleValue());
            newitem.setCounty(item.getCounty());
            newitem.setAreaCode(item.getCity());
            tmplist.add(newitem);
        }
        BaseArea iter = iBaseAreaService.getByAreaCode(param.getAreaCode());
        if (iter != null)
            if (Objects.equals(param.getLevel(), 2))
                strCity = iter.getAreaName();
            else
                strCity = iter.getProvince();
        result.put(strCity, tmplist);
        return result;
    }

    @Override
    public List<TaskRunCarInfoStatisticsDto> carFenceStatistics(DashboardBaseParam param) {
        return taskRunCarInfoMapper.carFenceStatistics(param);
    }

    @Override
    public List<ListSupervisionDto> listSupervision(SupervisionListParam param) {
        //todo 其他业务环节待定
        return taskRunCarInfoMapper.listSupervision(param);
    }

    @Override
    public List<TaskRunCarInfoDto> listSupervisionEx(SupervisionListParam param) {
        return taskRunCarInfoMapper.listSupervisionEx(param);
    }

    @Override
    public List<String> selectVinByTaskSonIdAndCarType(String taskCode, String carType) {
        return taskRunCarInfoMapper.selectVinByTaskSonIdAndCarType(taskCode, carType);
    }

    @Override
    public CarBusinessDto carBusinessStatistics(DashboardBaseParam param) {
        return taskRunCarInfoMapper.carBusinessStatistics(param);
    }

    @Override //统计日活，月活,年度车辆累计
    public CarBusinessDto carBusinessStatisticsEx(DashboardBaseParam param) {
        CarBusinessDto curItem = new CarBusinessDto();
        LocalDateTime nowdate = LocalDateTime.now();
        LocalDateTime startTime = LocalDateTime.of(nowdate.getYear(), nowdate.getMonth(), nowdate.getDayOfMonth(),
                0, 0, 0);

        LocalDateTime endTime = LocalDateTime.of(nowdate.getYear(), nowdate.getMonth(), nowdate.getDayOfMonth(), 23, 59, 59);
        List<TaskRunCarInfo> resList1 = taskRunCarInfoMapper.selectList(Wrappers.lambdaQuery(TaskRunCarInfo.class)
                .ge(TaskRunCarInfo::getCreateTime, startTime)
                .lt(TaskRunCarInfo::getCreateTime, endTime));
        Map<String, String> obj1 = new HashMap<>();
        int sumDayMileage = 0;
        for (TaskRunCarInfo item : resList1) {
            obj1.put(item.getCarVim(), null);
            sumDayMileage += item.getTaskDataMileage();
        }
        curItem.setDayCarNum(obj1.size());
        curItem.setDayMileage(sumDayMileage);

        LocalDateTime starttime1 = endTime.minusMonths(1);
        List<TaskRunCarInfo> resList2 = taskRunCarInfoMapper.selectList(
                Wrappers.lambdaQuery(TaskRunCarInfo.class).ge(TaskRunCarInfo::getCreateTime, starttime1)
                        .lt(TaskRunCarInfo::getCreateTime, endTime)
        );
        int moonMileage = 0;
        Map<String, String> obj2 = new HashMap<>();
        for (TaskRunCarInfo item : resList2) {
            obj2.put(item.getCarVim(), null);
            moonMileage += item.getTaskDataMileage();
        }
        curItem.setMoonCarNum(obj2.size());
        curItem.setMoonMileage(moonMileage);
        LocalDateTime starttime2 = LocalDateTime.of(nowdate.getYear() - 1, nowdate.getMonth(), nowdate.getDayOfMonth(),
                0, 0, 0);
        List<TaskRunCarInfo> resList3 = taskRunCarInfoMapper.selectList(Wrappers.lambdaQuery(TaskRunCarInfo.class)
                .ge(TaskRunCarInfo::getCreateTime, starttime2)
                .lt(TaskRunCarInfo::getCreateTime, nowdate));
        Map<String, String> obj3 = new HashMap<>();
        for (TaskRunCarInfo item : resList3) {
            obj3.put(item.getCarVim(), null);
        }
        curItem.setYearCarNum(obj3.size());
        return curItem;
    }

    @Override //车辆区域位置图
    public Map<String, List<CityCarLocation>> GetCityCarPos(DashboardBaseParam param) {
        List<QueryCityCarPos> reslist = taskRunCarInfoMapper.getCityCarPos(param);
        if (reslist.isEmpty()) return null;
        Map<String, List<CityCarLocation>> resMap = new HashMap<>();
        for (QueryCityCarPos item : reslist) {
            List<CityCarLocation> templist = resMap.get(item.getCarVim());
            if (null == templist) {
                templist = new ArrayList<>();
                resMap.put(item.getCarVim(), templist);
            }
            CityCarLocation newitem = new CityCarLocation();
            newitem.setLocationPos(item.getLocationPos());
            newitem.setTime(item.getTime());
            templist.add(newitem);
        }
        return resMap;
    }

    @Override
    public List<Map<String, Object>> getCarVimByTaskCode(String taskCode) {
        return taskRunCarInfoMapper.getCarVimByTaskCode(taskCode);
    }

    @Override
    public Integer getErrorCount() {
        return taskRunCarInfoMapper.getErrorCount();
    }

    /**
     * 大屏车辆获取围栏数据
     *
     * @param param
     * @return
     */
    @Override
    public List<TaskRunCarInfoStatisticsDto> carFenceDataList(DashboardBaseParam param) {
        List<TaskRunCarInfoStatisticsDto> reslist = taskRunCarInfoMapper.getFenceDataForDp(param);
        return reslist;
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
                .eq(taskRunCarInfo.getTaskCode() != null, TaskRunCarInfo::getTaskCode, taskRunCarInfo.getTaskCode())
                .eq(StringUtils.isNotBlank(taskRunCarInfo.getTaskDataType()), TaskRunCarInfo::getTaskDataType, taskRunCarInfo.getTaskDataType())
                .eq(StringUtils.isNotBlank(taskRunCarInfo.getCarVim()), TaskRunCarInfo::getCarVim, taskRunCarInfo.getCarVim())
                .eq(StringUtils.isNotBlank(taskRunCarInfo.getElectronicFenceCode()), TaskRunCarInfo::getElectronicFenceCode, taskRunCarInfo.getElectronicFenceCode())
                .ge(taskRunCarInfo.getQueryTime() != null, TaskRunCarInfo::getCreateTime, taskRunCarInfo.getQueryTime())
                .orderByDesc(TaskRunCarInfo::getId);
        return lambdaQueryWrapper;
    }

    @Override
    public List<ListSupervisionDto> GetAllSonTaskDataEx(SupervisionListParam param) {
        return taskRunCarInfoMapper.GetAllSonTaskDataEx(param);
    }

    @Override
    public List<ListSupervisionGroupByDto> GetAllSonTaskDataExGroupBy(SupervisionListParam param) {
        return taskRunCarInfoMapper.GetAllSonTaskDataExGroupBy(param);
    }

    @Override
    public Map<String, EareVo> vechicleEareMap(DashboardBaseParam param) {
        Map<String, EareVo> resmap = new HashMap<>();
        do {
            //获取二级区域
            List<BaseArea> eares = iBaseAreaService.getAllByAreaCode(param.getAreaCode());
            if (eares.isEmpty()) break;
            for (BaseArea area : eares) {
                List<HeateCountDto> reslist = taskRunCarInfoMapper.vehicleHeatCount(param.getStartDate(), param.getEndDate(), area.getAreaCode());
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
}
