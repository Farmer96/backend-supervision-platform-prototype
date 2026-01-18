package io.boot.fast.services.facade;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.stream.StreamUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import io.boot.fast.common.constant.ConfigConstants;
import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.domain.geo.CaPoint;
import io.boot.fast.common.enums.*;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.dao.domain.dto.DashboardVehicleDto;
import io.boot.fast.dao.domain.dto.QueryCompanyInfoDto;
import io.boot.fast.dao.domain.dto.SupervisionStatisticsDto;
import io.boot.fast.dao.domain.entity.*;
import io.boot.fast.dao.domain.vo.QueryCityCarPos;
import io.boot.fast.dao.mapper.ElectronicFenceMapper;
import io.boot.fast.dao.mapper.TaskRunCarInfoMapper;
import io.boot.fast.services.domain.vo.dashboard.*;
import io.boot.fast.services.feign.client.CarListClient;
import io.boot.fast.services.helper.ConfigHelper;
import io.boot.fast.services.helper.DictHelper;
import io.boot.fast.services.helper.GeoHelper;
import io.boot.fast.services.service.*;
import io.boot.fast.services.service.impl.CompanyInfoServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.convert.DurationStyle;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author qq
 */
@Slf4j
@Service
public class DashboardFacade {

    @Resource
    private ICompanyInfoService companyInfoService;

    @Resource
    private ITaskFenceService taskFenceService;

    @Resource
    private ITaskRunInfoService taskRunInfoService;

    @Resource
    private ITaskRunCarInfoService taskRunCarInfoService;

    @Resource
    private ITaskRunCompleteService taskCompleteInfoService;

    @Resource
    private ITaskRunTransService taskTransInfoService;

    @Resource
    private ITaskRunSaveService taskSaveInfoService;

    @Resource
    private ITaskRunUseService taskUseInfoService;

    @Resource
    private ITaskRunShareService taskShareService;

    @Resource
    private ITaskRunOutService taskOutService;

    @Resource
    private ITaskRunDestoryService taskDestoryService;

    @Resource
    private ITaskErrorBaseService taskErrorBaseService;

    @Resource
    private IElectronicFenceService electronicFenceService;

    @Resource
    private IElectronicFenceFileService electronicFenceFileService;

    @Resource
    private CarListClient carListClient;

    @Resource
    private IFlowProcessService flowProcessService;

    @Resource
    private IBaseAreaService baseAreaService;

    @Resource
    private TaskRunCarInfoMapper taskRunCarInfoMapper;

    @Resource
    private ElectronicFenceMapper electronicFenceMapper;

    @Resource
    private CompanyInfoServiceImpl companyInfoServiceImpl;

    @Resource
    private ICarInfoService iCarInfoService;

    @Resource
    private ITaskErrorInfoService iTaskErrorInfoService;

    @Autowired
    private ISysDictDataService iSysDictDataService;

    /**
     * 平台资源
     */
    public ResourceVo resourceStatistics(LocalDateTime last) {
        boolean statisticsLast = Objects.nonNull(last);
        ResourceVo result = new ResourceVo();
        List<CompanyInfo> list = companyInfoService.list(Wrappers.lambdaQuery(CompanyInfo.class)
                .eq(CompanyInfo::getIsDel, DeleteStatus.ACTIVE.getIntCode()));
        int carCompanyTotal = 0;
        int carCompanyLast = 0;
        int serviceCompanyTotal = 0;
        int serviceCompanyLast = 0;
        for (CompanyInfo companyInfo : list) {
            String companyType = companyInfo.getCompanyType();
            LocalDateTime createTime = companyInfo.getCreateTime();
            boolean isLast = Objects.isNull(createTime) || (statisticsLast && createTime.isBefore(last));
            if (CompanyType.CAR.getCode().equals(companyType)) {
                carCompanyTotal += 1;
                if (isLast) {
                    carCompanyLast += 1;
                }
            } else if (CompanyType.SERVICE.getCode().equals(companyType)) {
                serviceCompanyTotal += 1;
                if (isLast) {
                    serviceCompanyLast += 1;
                }
            }
        }
        int totalCars = taskRunCarInfoService.count(Wrappers.<TaskRunCarInfo>query().select("distinct (company_id,car_vim)"));
        int lastCars = 0;
        if (statisticsLast) {
            lastCars = taskRunCarInfoService.count(Wrappers.<TaskRunCarInfo>query().select("distinct (company_id,car_vim)").lambda().le(TaskRunCarInfo::getCreateTime, last));
        }
        return result.buildCarCompany(carCompanyTotal, carCompanyLast).buildServiceCompany(serviceCompanyTotal, serviceCompanyLast).buildVehicles(totalCars, lastCars);
    }

    /**
     * 业务统计
     */
    public BusinessStatisticsVo businessStatistics(String areaCode) {
        BusinessStatisticsVo result = new BusinessStatisticsVo();
        // Map<String, Object> sizeMap = taskRunCarInfoService.getMap(Wrappers.<TaskRunCarInfo>query().select("sum(task_data_size) as sum_task_data_size"));
        Map<String, Object> sizeMap = taskRunCarInfoService.sumTaskDataSize(areaCode);
        double sumFetch = 0d;
        Object sumFetchObj = Objects.isNull(sizeMap) ? null : sizeMap.get("sum_task_data_size");
        if (Objects.nonNull(sumFetchObj)) {
            sumFetch = new BigDecimal(sumFetchObj.toString()).setScale(2, RoundingMode.HALF_UP).doubleValue();
            sumFetch = new BigDecimal(sumFetch / 1024).setScale(2, RoundingMode.HALF_UP).doubleValue();
        }
        result.setSumFetch(sumFetch);
        sumFetch = 0d;
        //Map<String, Object> sizeMap1 =  taskCompleteInfoService.getMap(Wrappers.<TaskRunCompleteInfo>query().select("sum(complete_data_size) as sum_task_data_size "));
        Map<String, Object> sizeMap1 = taskCompleteInfoService.sumCompleteDataSize(areaCode);
        Object sumFetchObj1 = Objects.isNull(sizeMap1) ? null : sizeMap1.get("sum_task_data_size");
        if (Objects.nonNull(sumFetchObj1)) {
            sumFetch = new BigDecimal(sumFetchObj1.toString()).setScale(2, RoundingMode.HALF_UP).doubleValue();
            sumFetch = new BigDecimal(sumFetch / 1024).setScale(2, RoundingMode.HALF_UP).doubleValue();
        }
        result.setSumProcess(sumFetch);
        sumFetch = 0d;
        //Map<String, Object> sizeMap2 =  taskTransInfoService.getMap(Wrappers.<TaskRunTransInfo>query().select("sum(trans_data_size) as sum_task_data_size "));
        Map<String, Object> sizeMap2 = taskTransInfoService.sumTransDataSize(areaCode);
        Object sumFetchObj2 = Objects.isNull(sizeMap2) ? null : sizeMap2.get("sum_task_data_size");
        if (Objects.nonNull(sumFetchObj2)) {
            sumFetch = new BigDecimal(sumFetchObj2.toString()).setScale(2, RoundingMode.HALF_UP).doubleValue();
            sumFetch = new BigDecimal(sumFetch / 1024).setScale(2, RoundingMode.HALF_UP).doubleValue();
        }
        result.setSumTransport(sumFetch);
        sumFetch = 0d;
        //Map<String, Object> sizeMap3 =  taskSaveInfoService.getMap(Wrappers.<TaskRunSaveInfo>query().select("sum(storage_data_size) as sum_task_data_size "));
        Map<String, Object> sizeMap3 = taskSaveInfoService.sumStorageDataSize(areaCode);
        Object sumFetchObj3 = Objects.isNull(sizeMap3) ? null : sizeMap3.get("sum_task_data_size");
        if (Objects.nonNull(sumFetchObj3)) {
            sumFetch = new BigDecimal(sumFetchObj3.toString()).setScale(2, RoundingMode.HALF_UP).doubleValue();
            sumFetch = new BigDecimal(sumFetch / 1024).setScale(2, RoundingMode.HALF_UP).doubleValue();
        }
        result.setSumStore(sumFetch);
        sumFetch = 0d;
        //Map<String, Object> sizeMap4 =  taskUseInfoService.getMap(Wrappers.<TaskRunUseInfo>query().select("sum(file_data_size) as sum_task_data_size "));
        Map<String, Object> sizeMap4 = taskUseInfoService.sumFileDataSize(areaCode);
        Object sumFetchObj4 = Objects.isNull(sizeMap4) ? null : sizeMap4.get("sum_task_data_size");
        if (Objects.nonNull(sumFetchObj4)) {
            sumFetch = new BigDecimal(sumFetchObj4.toString()).setScale(2, RoundingMode.HALF_UP).doubleValue();
            sumFetch = new BigDecimal(sumFetch / 1024).setScale(2, RoundingMode.HALF_UP).doubleValue();
        }
        result.setSumUse(sumFetch);
        sumFetch = 0d;
        // Map<String, Object> sizeMap5 =  taskShareService.getMap(Wrappers.<TaskRunShareInfo>query().select("sum(share_data_size) as sum_task_data_size "));
        Map<String, Object> sizeMap5 = taskShareService.sumShareDataSize(areaCode);
        Object sumFetchObj5 = Objects.isNull(sizeMap5) ? null : sizeMap5.get("sum_task_data_size");
        if (Objects.nonNull(sumFetchObj5)) {
            sumFetch = new BigDecimal(sumFetchObj5.toString()).setScale(2, RoundingMode.HALF_UP).doubleValue();
            sumFetch = new BigDecimal(sumFetch / 1024).setScale(2, RoundingMode.HALF_UP).doubleValue();
        }
        result.setSumShare(sumFetch);
        sumFetch = 0d;
        // Map<String, Object> sizeMap6 =  taskOutService.getMap(Wrappers.<TaskRunOutInfo>query().select("sum(out_data_size) as sum_task_data_size "));
        Map<String, Object> sizeMap6 = taskOutService.sumOutDataSize(areaCode);
        Object sumFetchObj6 = Objects.isNull(sizeMap6) ? null : sizeMap6.get("sum_task_data_size");
        if (Objects.nonNull(sumFetchObj6)) {
            sumFetch = new BigDecimal(sumFetchObj6.toString()).setScale(2, RoundingMode.HALF_UP).doubleValue();
            sumFetch = new BigDecimal(sumFetch / 1024).setScale(2, RoundingMode.HALF_UP).doubleValue();
        }
        result.setSumOutbound(sumFetch);
        sumFetch = 0d;
        //Map<String, Object> sizeMap7 =  taskDestoryService.getMap(Wrappers.<TaskRunDestoryInfo>query().select("sum(destory_data_size) as sum_task_data_size "));
        Map<String, Object> sizeMap7 = taskDestoryService.sumDestoryDataSize(areaCode);
        Object sumFetchObj7 = Objects.isNull(sizeMap7) ? null : sizeMap7.get("sum_task_data_size");
        if (Objects.nonNull(sumFetchObj7)) {
            sumFetch = new BigDecimal(sumFetchObj7.toString()).setScale(2, RoundingMode.HALF_UP).doubleValue();
            sumFetch = new BigDecimal(sumFetch / 1024).setScale(2, RoundingMode.HALF_UP).doubleValue();
        }
        result.setSumDestroy(sumFetch);
        return result;
    }


    /**
     * 企业信息
     */
    public List<CompanyVo> listCompany() {
        List<CompanyInfo> list = companyInfoService.list(Wrappers.lambdaQuery(CompanyInfo.class)
                .eq(CompanyInfo::getIsDel, DeleteStatus.ACTIVE.getIntCode()));
        if (CollectionUtils.isEmpty(list)) {
            return Lists.newArrayList();
        }
        Map<String, String> companyTypeMap = DictHelper.getDictMap(DictTypeConstants.COMPANY_TYPE);
        Map<String, String> companyStatusMap = DictHelper.getDictMap(DictTypeConstants.COMPANY_STATUS);
        return StreamUtil.of(list).map(x -> {
            CompanyVo vo = new CompanyVo();
            vo.setId(x.getId());
            vo.setName(x.getCompanyName());
            vo.setScore(x.getCompanyScore());
            vo.setCompanyType(x.getCompanyType());
            vo.setType(companyTypeMap.get(x.getCompanyType()));
            vo.setStatus(ComplianceStatus.ZC.getText());
            vo.setStatusCode("1");
            // 查询异常数据
            LambdaQueryWrapper<TaskErrorBase> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(TaskErrorBase::getIsDel, DeleteStatus.ACTIVE.getCode());
            wrapper.eq(TaskErrorBase::getAppealStatus, "0");
            wrapper.eq(TaskErrorBase::getProcessStatus, "0");
            wrapper.eq(TaskErrorBase::getCompanyId, x.getId());
            int count = taskErrorBaseService.count(wrapper);
            if (count > 0) {
                vo.setStatus(ComplianceStatus.YC.getText());
                vo.setStatusCode("0");
            }
            return vo;
        }).collect(Collectors.toList());
    }

    /**
     * 统计数据
     */
    public StatisticsVo overview(LocalDateTime last, String areaCode) {
        StatisticsVo result = new StatisticsVo();

        Map<String, Object> resultMap = taskRunCarInfoService.countMileageAndCar(last, areaCode);
        Object mileageObj = resultMap.get("sum_task_data_mileage");
        double mileage = 0d;
        if (Objects.nonNull(mileageObj)) {
            mileage = new BigDecimal(mileageObj.toString()).setScale(2, RoundingMode.HALF_UP).doubleValue();
        }
        result.setMileageCount(mileage);
        // 统计企业围栏
        Integer fencecount = electronicFenceService.count(Wrappers.<ElectronicFence>lambdaQuery()
                .eq(StringUtils.hasText(areaCode), ElectronicFence::getFenceCityCode, areaCode)
                .eq(ElectronicFence::getIsDel, DeleteStatus.ACTIVE.getIntCode())
                .eq(ElectronicFence::getFenceType, FenceTypeEnum.MYSELWL.getIntCode()));
        result.setFenceCount(fencecount == null ? 0 : fencecount);
        result.setVehicleCount(Integer.parseInt(resultMap.get("count_car").toString()));
        return result;
    }

    /**
     * 待办事项
     */
    public List<TodoVo> listTodo(String areaCode) {
        LocalDateTime last = ConfigHelper.parseConfigCache(ConfigConstants.GOVERNMENT_DASHBOARD_TODO_DURATION, s -> LocalDateTime.now().minus(DurationStyle.detectAndParse(s)), null);
        boolean statisticsLast = Objects.nonNull(last);
        List<FlowProcess> list = flowProcessService.list(Wrappers.<FlowProcess>lambdaQuery()
                .eq(FlowProcess::getWorkflowStatus, FlowProcessStatusEnum.APPROVAL.getStatus())
                .eq(FlowProcess::getIsDel, DeleteStatus.ACTIVE.getCode())
                .ge(statisticsLast, FlowProcess::getCreateTime, last)
                .orderByDesc(FlowProcess::getCreateTime));
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }
        Map<String, String> flowBusinessTypeMap = DictHelper.getDictMap(DictTypeConstants.FLOW_BUSINESS_TYPE);
        Map<String, String> processStatusMap = DictHelper.getDictMap(DictTypeConstants.PROCESS_STATUS);
        List<TodoVo> todoVoList = list.stream().map(x -> {
            TodoVo vo = new TodoVo();
            vo.setBusiness(flowBusinessTypeMap.get(x.getBusinessType()));
            vo.setBusinessType(x.getBusinessType());
            Integer workflowStatus = x.getWorkflowStatus();
            if (Objects.nonNull(workflowStatus)) {
                vo.setApplyStatusCode(workflowStatus.toString());
                vo.setApplyStatus(processStatusMap.get(workflowStatus.toString()));
            }
            vo.setApplyTime(x.getSubmitTime());
            return vo;
        }).collect(Collectors.toList());

        // 定义优先级映射
        Map<String, Integer> priorityMap = new HashMap<>();
        priorityMap.put("task", 0);
        priorityMap.put("company", 1);
        priorityMap.put("tech", 2);
        priorityMap.put("hgbusiness", 3);
        priorityMap.put("zzbusiness", 3);
        priorityMap.put("qyjs", 4);
        priorityMap.put("qybz", 5);
        priorityMap.put("training", 6);
        priorityMap.put("subject", 7);
        // 排序
        todoVoList = sortBusinessData(todoVoList, priorityMap);
        return todoVoList;
    }

    // 过滤并排序方法
    public List<TodoVo> sortBusinessData(List<TodoVo> dataList, Map<String, Integer> priorityMap) {
        // 1. 过滤数据：只保留在priorityMap中存在的businessType
        List<TodoVo> filteredList = new ArrayList<>();
        for (TodoVo record : dataList) {
            String businessType = record.getBusinessType();
            if (priorityMap.containsKey(businessType)) {
                filteredList.add(record);
            }
        }

        // 2. 排序
        filteredList.sort((o1, o2) -> {
            String type1 = o1.getBusinessType();
            String type2 = o2.getBusinessType();

            // 按优先级排序（数值升序）
            int priority1 = priorityMap.get(type1);
            int priority2 = priorityMap.get(type2);

            if (priority1 != priority2) {
                return Integer.compare(priority1, priority2);
            }

            // 相同优先级按申请时间降序
            LocalDateTime time1 = o1.getApplyTime();
            LocalDateTime time2 = o2.getApplyTime();

            return time2.compareTo(time1); // 降序排序
        });

        return filteredList;
    }


    /**
     * 事件列表
     */
    public List<EventVo> listEvent(String areaCode) {
        LocalDateTime last = ConfigHelper.parseConfigCache(ConfigConstants.GOVERNMENT_DASHBOARD_EVENT_DURATION, s -> LocalDateTime.now().minus(DurationStyle.detectAndParse(s)), null);
        List<TaskErrorBase> list = taskErrorBaseService.listEventByAreaCode(last, areaCode);
        if (CollectionUtils.isEmpty(list)) {
            return Lists.newArrayList();
        }
        Map<Long, CompanyInfo> companyMap = companyInfoService.getCompanyMap();
        Map<String, String> errorTypeMap = DictHelper.getDictMap(DictTypeConstants.TASK_LOG_ERROR_TYPE);
        Map<String, String> businessTypeMap = DictHelper.getDictMap(DictTypeConstants.BUSINESS_TYPE);
        return list.stream().map(x -> {
            EventVo vo = new EventVo();
            vo.setId(x.getId());

            vo.setTaskName(x.getTaskName());
            String taskErrorCode = x.getTaskErrorCode();
            if (StringUtils.hasText(taskErrorCode)) {
                try {
                    String errorType = Arrays.stream(taskErrorCode.split(",")).map(s -> errorTypeMap.get(s.substring(0, 2))).filter(StringUtils::hasText).collect(Collectors.joining(","));
                    vo.setEventName(errorType);
                } catch (Exception ignore) {
                }
            }
            vo.setReason(x.getTaskErrorText());
            //通过或驳回为已处理
            EventProcessStatus processStatus;
            String appealStatus = x.getAppealStatus();
            if (EventAppealStatus.SUCCEED.getCode().equals(appealStatus) || EventAppealStatus.FAILED.getCode().equals(appealStatus)) {
                processStatus = EventProcessStatus.PROCESSED;
            } else {
                processStatus = EventProcessStatus.INITIAL;
            }
            vo.setStatusCode(processStatus.getCode());
            vo.setStatus(processStatus.getText());
            vo.setStage(businessTypeMap.get(x.getTaskSonCode()));
            vo.setCompany(companyMap.getOrDefault(x.getCompanyId(), new CompanyInfo()).getCompanyName());
            return vo;
        }).collect(Collectors.toList());
    }

    /**
     * 监管统计
     */
    public SupervisionStatisticsVo supervisionStatistics(String areaCode) {
        Integer year = ConfigHelper.parseConfigCache(ConfigConstants.GOVERNMENT_DASHBOARD_SUPERVISION_YEAR, ConfigHelper.INTEGER_TRANSFER, 4);
        LocalDateTime last = LocalDateTime.now().minusYears(year).withDayOfYear(1).with(LocalTime.MIN);
        List<SupervisionStatisticsDto> list = taskRunCarInfoService.supervisionStatisticsByYear(last, areaCode);
        List<SupervisionStatisticsVo.Count> compliance = Lists.newArrayList();
        List<SupervisionStatisticsVo.Count> noncompliance = Lists.newArrayList();
        for (SupervisionStatisticsDto dto : list) {
            SupervisionStatisticsVo.Count complianceCount = new SupervisionStatisticsVo.Count(dto.getItem(), dto.getTotal() - dto.getNoncompliance());
            SupervisionStatisticsVo.Count noncomplianceCount = new SupervisionStatisticsVo.Count(dto.getItem(), dto.getNoncompliance());
            compliance.add(complianceCount);
            noncompliance.add(noncomplianceCount);
        }
        return new SupervisionStatisticsVo(compliance, noncompliance);
    }

    /**
     * 围栏列表
     */
    public List<FenceVo> listFence(String areaCode) {
        LocalDateTime last = ConfigHelper.parseConfigCache(ConfigConstants.GOVERNMENT_DASHBOARD_FENCE_DURATION, s -> LocalDateTime.now().minus(DurationStyle.detectAndParse(s)), null);

        boolean statisticsLast = Objects.nonNull(last);
        List<ElectronicFence> fenceList = electronicFenceService.list(Wrappers.<ElectronicFence>lambdaQuery()
                .eq(ElectronicFence::getFenceType, Integer.valueOf(FenceTypeEnum.GOVWL.getCode()))
                .eq(areaCode != null, ElectronicFence::getFenceCityCode, areaCode)
                .eq(ElectronicFence::getIsDel, DeleteStatus.ACTIVE.getIntCode())
                .ge(statisticsLast, ElectronicFence::getCreateTime, last));
        if (CollectionUtils.isEmpty(fenceList)) {
            return Lists.newArrayList();
        }
//        QueryCompanyInfoDto companyInfoDto = new QueryCompanyInfoDto();
//        List<CompanyInfo> companyInfoList = companyInfoServiceImpl.queryCompanyList(companyInfoDto);
        List<FenceVo> outList = new ArrayList<>();
        for (ElectronicFence item : fenceList) {
            FenceVo vo = new FenceVo();
            vo.setId(item.getId());
            vo.setName(item.getFenceName());
            vo.setArea(Objects.nonNull(item.getFenceArea()) ? item.getFenceArea().doubleValue() : null);
            vo.setMileage(item.getMileage());
            vo.setApprovalTime(item.getCreateTime());
            vo.setCreateTime(item.getCreateTime());
            if (item.getFenceStartTime() != null) {
                vo.setCreateTime(item.getFenceStartTime());
            }
            if (!Objects.isNull(item.getFenceProcessStatus()) && 255 == item.getFenceProcessStatus()) {
                vo.setApprovalTime(item.getCreateTime());//流程状态255为不需要审批
                vo.setFenceType(item.getFenceType().toString());
                vo.setFenceIsComplete("否");
            } else {
                vo.setFenceType(item.getFenceType().toString());
                vo.setFenceIsComplete("是");
            }
            YesOrNoStatus status = YesOrNoStatus.from(item.getUsableFlag());
            vo.setStatusCode(status.getStringCode());
            vo.setStatus(status.getSwitchText());
            vo.setCompanyId(item.getCompanyId());
            vo.setUsageStatus(2);
            if (Objects.equals(item.getStatus(), ElectronicFenceStatusEnum.NOT_USABLE.getIntCode())) {
                vo.setUsageStatus(0);
            } else if (Objects.equals(item.getStatus(), ElectronicFenceStatusEnum.USABLE.getIntCode())) {
                vo.setUsageStatus(1);
            }
            outList.add(vo);
        }
        return outList;
    }

    /**
     * 围栏详情
     */
    public FenceDetailVo fenceDetail(Long companyId, Long fenceId) {
        LocalDateTime last = ConfigHelper.parseConfigCache(ConfigConstants.GOVERNMENT_DASHBOARD_CAR_DURATION, s -> LocalDateTime.now().minus(DurationStyle.detectAndParse(s)), null);
        boolean statisticsLast = Objects.nonNull(last);
        List<ElectronicFence> fenceList = electronicFenceService.list(Wrappers.<ElectronicFence>lambdaQuery()
                //.eq(ElectronicFence::getCompanyId, companyId)
                .eq(ElectronicFence::getIsDel, DeleteStatus.ACTIVE.getIntCode())
                .eq(ElectronicFence::getId, fenceId));
        if (CollectionUtils.isEmpty(fenceList)) {
            throw new BusinessException("围栏不存在");
        }
        ElectronicFence fence = fenceList.get(0);
        String fenceCode = fence.getFenceCode();
        List<ElectronicFenceFile> fileList = electronicFenceFileService.list(Wrappers.<ElectronicFenceFile>lambdaQuery()
                //.eq(ElectronicFenceFile::getCompanyId, companyId)
                .eq(ElectronicFenceFile::getFenceCode, fenceCode));
        FenceDetailVo result = new FenceDetailVo();
        result.setCode(fenceCode);
        result.setName(fence.getFenceName());
        BigDecimal fenceArea = fence.getFenceArea();
        result.setArea(Objects.nonNull(fenceArea) ? fenceArea.doubleValue() : null);
        if (CollectionUtils.isEmpty(fileList)) {
            result.setBoarder(Collections.emptyList());
            result.setFence(Collections.emptyList());
        } else {
            List<List<CaPoint>> fencePointList = Lists.newArrayList();
            for (ElectronicFenceFile fenceFile : fileList) {
                String fenceAreaPoint = fenceFile.getFenceAreaPoint();
                if (StringUtils.hasText(fenceAreaPoint)) {
                    List<CaPoint> points = JSON.parseArray(fenceAreaPoint, CaPoint.class);
                    fencePointList.add(points.stream().map(CaPoint::convert2WGS84).collect(Collectors.toList()));
                } else if (StringUtils.hasText(fenceFile.getFenceFileAddr())) {
                    List<List<CaPoint>> fences = GeoHelper.parseFence(fenceFile.getFenceFileAddr(), true);
                    if (!CollectionUtils.isEmpty(fences)) {
                        fencePointList.addAll(fences);
                    }
                }
            }
            result.setFence(fencePointList);
            result.setBoarder(fencePointList.stream().map(JSON::toJSONString).collect(Collectors.toList()));
        }
        int carCount = taskRunCarInfoService.count(Wrappers.<TaskRunCarInfo>query()
                .select("distinct(company_id,car_vim)")
                .lambda()
                .ge(statisticsLast, TaskRunCarInfo::getCreateTime, last));
        result.setCars(carCount);
        return result;
    }

    /**
     * 车辆信息
     */
    public List<VehicleVo> listVehicle(String areaCode) {
        LocalDateTime last = ConfigHelper.parseConfigCache(ConfigConstants.GOVERNMENT_DASHBOARD_CAR_DURATION, s -> LocalDateTime.now().minus(DurationStyle.detectAndParse(s)), null);
        Map<Long, CompanyInfo> companyMap = companyInfoService.getCompanyMap();
        if (CollectionUtils.isEmpty(companyMap)) {
            return Collections.emptyList();
        }
        List<DashboardVehicleDto> list = taskRunCarInfoService.selectDashboardVehicle(last, areaCode);
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }

        Integer minute = ConfigHelper.parseConfigCache(ConfigConstants.CAR_WORK_MAX_IDLE_MINUTE, ConfigHelper.INTEGER_TRANSFER, 60);
        LocalDateTime idleDeadline = LocalDateTime.now().minusMinutes(minute);
        List<VehicleVo> result = new ArrayList<>();
        for (DashboardVehicleDto dto : list) {
            VehicleVo vo = new VehicleVo();
            long companyId = dto.getCompanyId();
            vo.setCompanyId(companyId);
            vo.setCompany(companyMap.getOrDefault(companyId, new CompanyInfo()).getCompanyName());
            vo.setVin(dto.getCarVim());
            CarInfo carinfo = iCarInfoService.selectByVinAndCompanyId(dto.getCarVim(), null);
            if (null != carinfo)
                vo.setModel(carinfo.getCarType());
            LocalDateTime createTime = dto.getMaxCreateTime();
            YesOrNoStatus workEnum = YesOrNoStatus.fromBool(Objects.nonNull(createTime) && createTime.isAfter(idleDeadline));
            vo.setWorkStatusCode(workEnum.getStringCode());
            vo.setWorkStatus(workEnum.getFetchText());
            Integer errorCount = dto.getErrorCount();
            YesOrNoStatus complianceStatus = YesOrNoStatus.fromBool(Objects.nonNull(errorCount) && errorCount == 0);
            vo.setComplianceStatusCode(complianceStatus.getStringCode());
            vo.setComplianceStatus(complianceStatus.getComplianceText());
            result.add(vo);
        }
        return result;
    }


    /**
     * 车辆轨迹
     */
    public List<CaPoint> vehicleGeo(Long companyId, String vin, String areaCode) {
        TaskRunCarInfo one = taskRunCarInfoService.getOne(Wrappers.<TaskRunCarInfo>lambdaQuery()
                .eq(TaskRunCarInfo::getCompanyId, companyId)
                .eq(TaskRunCarInfo::getCarVim, vin)
                .eq(TaskRunCarInfo::getTaskDataType, TaskFileType.GEO.getCode())
                .orderByDesc(TaskRunCarInfo::getCreateTime)
                .last("limit 1"));
        if (Objects.isNull(one)) {
            return Collections.emptyList();
        }
        String taskDataFile = one.getTaskDataFile();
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
     * 车辆热力图
     */
    public Map<String, Integer> vehicleHeatMap(String areaCode) {
        if (!StringUtils.hasText(areaCode)) {
            return Maps.newHashMap();
        }
        Map<String, Integer> map = taskRunCarInfoService.vehicleHeatMap(areaCode);
        if (map.containsKey(areaCode)) {
            Integer sp = map.remove(areaCode);
            //翻译
            BaseArea baseArea = baseAreaService.getByAreaCode(areaCode);
            if (Objects.nonNull(baseArea)) {
                map.put(baseArea.getAreaName(), sp);
            }
        }
        return map;
    }

    /*
     * 区域热力图围栏和车辆数据
     */
    public Map<String, EareVo> vechicleEareMap(String areaCode, LocalDateTime stime, LocalDateTime etime) {
        return taskRunCarInfoService.vechicleEareMap(stime, etime, areaCode);
    }

    //
    public Map<String, List<CityCarLocation>> mapCityCarPos(String areaCode) {
        List<QueryCityCarPos> reslist = taskRunCarInfoMapper.getCityCarPos(areaCode);
        if (null == reslist || reslist.isEmpty()) return null;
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
}
