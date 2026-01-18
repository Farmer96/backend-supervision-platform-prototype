package io.boot.fast.services.facade;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import io.boot.fast.api.government.model.req.CompanyInfoReq;
import io.boot.fast.api.government.model.res.CompanyListRes;
import io.boot.fast.common.constant.ConfigConstants;
import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.AptitudeApprovalStatus;
import io.boot.fast.common.enums.CompanyType;
import io.boot.fast.common.enums.FenceTypeEnum;
import io.boot.fast.common.enums.YesOrNoStatus;
import io.boot.fast.dao.domain.dto.*;
import io.boot.fast.dao.domain.entity.*;
import io.boot.fast.dao.mapper.*;
import io.boot.fast.services.domain.vo.CityMapVo;
import io.boot.fast.services.domain.vo.EareVo;
import io.boot.fast.services.domain.vo.basearea.AreaVo;
import io.boot.fast.services.domain.vo.dashboard.*;
import io.boot.fast.services.feign.client.CompanyInfoClient;
import io.boot.fast.services.helper.ConfigHelper;
import io.boot.fast.services.helper.DictHelper;
import io.boot.fast.services.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author qq
 */
@Service
@Slf4j
public class DashboardFacade {

    @Resource
    private ICompanyInfoService companyInfoService;

    @Resource
    private ICompanyAptitudeService companyAptitudeService;

    @Resource
    private IElectronicFenceService electronicFenceService;

    @Resource
    private ITaskFenceService taskFenceService;

    @Resource
    private ITaskInfoService taskInfoService;

    @Resource
    private ITaskSonService taskSonService;

    @Resource
    private ITaskCarInfoService taskCarInfoService;

    @Resource
    private ITaskRunCarInfoService taskRunCarInfoService;

    @Resource
    private TaskRunCarInfoMapper taskRunCarInfoMapper;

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
    private ICarInfoService carInfoService;


    @Resource
    private IElectronicFenceService fenceService;

    @Resource
    private IBaseAreaService baseAreaService;

    @Resource
    private ITaskErrorInfoService iTaskErrorInfoService;

    @Autowired
    private TaskRunTransMapper taskRunTransMapper;

    @Autowired
    private TaskRunSaveMapper taskRunSaveMapper;

    @Resource
    private CompanyInfoClient companyInfoClient;

    @Resource
    private ICooperativeEnterpriseApplyService iCooperativeEnterpriseApplyService;

    @Resource
    private TaskRunUseMapper taskRunUseMapper;

    @Resource
    private TaskRunDestoryMapper taskRunDestoryMapper;

    @Resource
    private TaskRunCompleteMapper taskRunCompleteMapper;

    @Resource
    private TaskRunShareMapper taskRunShareMapper;

    @Resource
    private TaskRunOutMapper taskRunOutMapper;

    /**
     * 电子围栏
     */
    public FenceStatisticsVo fenceStatistics(DashboardBaseParam param) {
        //电子围栏不筛选时间
        if (Objects.isNull(param.getLevel())) {
            param.setLevel(0);
        }
        if (null != param.getAreaCode() && !param.getAreaCode().isEmpty()) {
            List<BaseArea> arealist = baseAreaService.getAllByAreaCode(param.getAreaCode());

            if (CollectionUtils.isNotEmpty(arealist) && arealist.size() > 2) {
                List<String> sarealist = arealist.stream().map(BaseArea::getAreaCode).collect(Collectors.toList());
                param.setChildrenAreaCodes(sarealist);
            }

            if (CollectionUtils.isEmpty(param.getChildrenAreaCodes())) {
                List<String> sarealist = new ArrayList<>();
                sarealist.add(param.getAreaCode());
                param.setChildrenAreaCodes(sarealist);
            }
        }

        Set<Long> fenceIds = Sets.newHashSet();
        BigDecimal area = BigDecimal.ZERO;
        BigDecimal mileage = BigDecimal.ZERO;
        Integer statusCount = 0;
        List<ElectronicFence> fenceList = fenceService.list(Wrappers.<ElectronicFence>lambdaQuery().eq(ElectronicFence::getFenceType, FenceTypeEnum.MYSELWL.getIntCode()).in(CollectionUtils.isNotEmpty(param.getChildrenAreaCodes()), ElectronicFence::getFenceCityCode, param.getChildrenAreaCodes()));
        if (CollectionUtils.isEmpty(fenceList)) {
            return new FenceStatisticsVo(0, 0, 0d, 0d);
        } else {
            for (ElectronicFence fence : fenceList) {
                fenceIds.add(fence.getId());
                BigDecimal fenceArea = fence.getFenceArea();
                if (Objects.nonNull(fenceArea)) {
                    area = area.add(fenceArea);
                }
                BigDecimal fenceMileage = fence.getMileage();
                if (Objects.nonNull(fenceArea)) {
                    mileage = mileage.add(fenceMileage);
                }
                if (Objects.nonNull(fence.getUsableFlag())) {
                    if (fence.getUsableFlag().equals(1)) statusCount++;
                }
            }
        }
        List<String> fenceCodeList = fenceList.stream().map(ElectronicFence::getFenceCode).collect(Collectors.toList());
        int total = fenceIds.size();
        //围栏使用率
        int used = 0;

        List<TaskRunCarInfo> taskRunCarInfos = taskRunCarInfoMapper.selectList(Wrappers.lambdaQuery(TaskRunCarInfo.class).in(TaskRunCarInfo::getElectronicFenceCode, fenceCodeList));
        Set<String> electronicFenceCodeSet = taskRunCarInfos.stream().map(TaskRunCarInfo::getElectronicFenceCode).collect(Collectors.toSet());
        used = electronicFenceCodeSet.size();

        FenceStatisticsVo resfence = new FenceStatisticsVo(total, used, area.setScale(2, RoundingMode.HALF_UP).doubleValue(), mileage.setScale(2, RoundingMode.HALF_UP).doubleValue());
        resfence.setEnableCount(statusCount);
        return resfence;
    }

    /**
     * 城市分布ok
     */
    public Map<String, List<CityStatisticsVo>> cityStatistics(DashboardBaseParam param) {
        //大屏车辆信息接口,没有时间默认为一个月,没有区域默认为全国
        if (null == param.getStartDate() && null == param.getEndDate()) {
            LocalDateTime nowdate = LocalDateTime.now();
            LocalDateTime starttime = nowdate.minusYears(1);
            param.setStartDate(starttime);
            param.setEndDate(nowdate);
        }
        //通过时间查找有数据的地区

        if (Objects.isNull(param.getLevel())) {
            param.setLevel(0);
        }
        Map<String, List<CityStatisticsVo>> result = new HashMap<>();
        if (Objects.isNull(param.getAreaCode()) || param.getAreaCode().isEmpty()) {
            List<TaskRunCarInfo> list = taskRunCarInfoService.list();
            Set<String> fenceCodeList = list.stream().map(TaskRunCarInfo::getElectronicFenceCode).collect(Collectors.toSet());
            List<ElectronicFence> fenceList = fenceService.list(Wrappers.<ElectronicFence>lambdaQuery().eq(ElectronicFence::getFenceType, FenceTypeEnum.MYSELWL.getIntCode()).in(CollectionUtils.isNotEmpty(fenceCodeList), ElectronicFence::getFenceCode, fenceCodeList));
            Set<String> cityCodeList = fenceList.stream().map(ElectronicFence::getFenceCityCode).collect(Collectors.toSet());
            //选择全国
            List<BaseArea> earelist = baseAreaService.getControlAllAreaCode();
            if (earelist.isEmpty()) return result;
            for (String areaCode : cityCodeList) {
                param.setAreaCode(areaCode);
                result.putAll(taskRunCarInfoService.cityStatistics(param));
            }
        } else {
            result = taskRunCarInfoService.cityStatistics(param);
        }
        return result;
    }

    private void GetCarToFenceName(List<TaskRunCarInfoStatisticsDto> list, CarListVo vo) {
        int count = this.electronicFenceService.count();
        StringBuilder strNames = new StringBuilder();
        for (TaskRunCarInfoStatisticsDto item : list) {
            // if(null == item.getVin() || null == vo.getCarVin()) continue;
            if (Objects.isNull(item.getVin()) || Objects.isNull(vo.getCarVin())) continue;
            if (item.getVin().equals(vo.getCarVin())) {
                if (strNames.length() > 0) strNames.append(",");
                strNames.append(item.getFenceName());
            }
        }
        vo.setFenceCount(count);
        vo.setFence(strNames.toString());
    }

    /**
     * 车辆信息
     */
    public List<CarListVo> carList(DashboardBaseParam param) {
        //大屏车辆信息接口,没有时间默认为一个月,没有区域默认为全国
        param.setLevel(0);
        if (null != param.getAreaCode() && !param.getAreaCode().isEmpty()) {
            List<BaseArea> tmplist = baseAreaService.getAllByAreaCode(param.getAreaCode());
            if (null != tmplist && tmplist.size() < 2) param.setLevel(3);
            else if (null != tmplist && tmplist.size() > 2) {
                List<String> arealist = new ArrayList<>();
                for (BaseArea item : tmplist) arealist.add(item.getAreaCode());
                param.setChildrenAreaCodes(arealist);
            }
            if (CollectionUtils.isEmpty(param.getChildrenAreaCodes())) {
                List<String> arealist = new ArrayList<>();
                arealist.add(param.getAreaCode());
                param.setChildrenAreaCodes(arealist);
            }
        }

        List<TaskRunCarInfoStatisticsDto> carFenceList = taskRunCarInfoService.carFenceStatistics(param);
        if (CollectionUtils.isEmpty(carFenceList)) {
            return Lists.newArrayList();
        }
        //获取大屏的车辆对应的围栏信息详情
        List<TaskRunCarInfoStatisticsDto> carFenceInfoList = taskRunCarInfoService.carFenceDataList(param);
        if (carFenceInfoList.isEmpty()) {
            return Lists.newArrayList();
        }
        Set<String> carVimSet = Sets.newHashSet();
        carFenceList.forEach(carFence -> {
            carVimSet.add(carFence.getVin());
        });
        List<CarInfo> carInfoList = carInfoService.list(Wrappers.<CarInfo>lambdaQuery().in(CarInfo::getCarVin, carVimSet));
        Map<String, CarInfo> carMap = carInfoList.stream().collect(Collectors.toMap(CarInfo::getCarVin, Function.identity()));
        CompanyInfo companyInfo = companyInfoService.getCompanyInfo();
        Integer minute = ConfigHelper.parseConfigCache(ConfigConstants.CAR_WORK_MAX_IDLE_MINUTE, ConfigHelper.INTEGER_TRANSFER, 60);
        LocalDateTime idleDeadline = LocalDateTime.now().minusMinutes(minute);

        List<CarListVo> result = Lists.newArrayList();
        for (TaskRunCarInfoStatisticsDto dto : carFenceList) {
            String vin = dto.getVin();
            LocalDateTime createTime = dto.getCreateTime();
            YesOrNoStatus workEnum = YesOrNoStatus.fromBool(Objects.nonNull(createTime) && createTime.isAfter(idleDeadline));
            YesOrNoStatus eventEnum = YesOrNoStatus.fromBool(dto.getErrorCount() == 0);
            if (!workEnum.getFetchText().equals("采集中") && !eventEnum.getComplianceText().equals("异常")) {
                continue;
            }
            CarListVo vo = new CarListVo();
            vo.build(carMap.get(vin)).build(companyInfo);
            if (vin != null && null != carMap.get(vin)) vo.setCarType(carMap.get(vin).getCarType());
            if (Objects.nonNull(dto.getSumMileage())) {
                vo.setMileage(dto.getSumMileage().setScale(2, RoundingMode.HALF_UP).doubleValue());
            } else {
                vo.setMileage(0d);
            }
            GetCarToFenceName(carFenceInfoList, vo);
            vo.setWorkStatus(workEnum.getFetchText());
            vo.setCarStatus(eventEnum.getNormalText());
            vo.setStoreLocation("长安合规云S4"); //TODO
            vo.setErrorCount(dto.getErrorCount());
            vo.setCarVin(vin);
            result.add(vo);
        }
        return result;
    }

    /**
     * 企业资质
     */
    public CompanyOverviewVo companyOverview() {
        CompanyOverviewVo result = new CompanyOverviewVo();
        List<CompanyAptitude> aptitudeList = companyAptitudeService.list();
        int expiredApt = 0;
        int noncomplianceApt = 0;
        if (CollectionUtils.isNotEmpty(aptitudeList)) {
            Map<String, String> aptTypeMap = DictHelper.getDictMap(DictTypeConstants.APTITUDE_TYPE);
            List<CompanyOverviewVo.Aptitude> list = Lists.newArrayList();
            for (CompanyAptitude aptitude : aptitudeList) {
                String aptitudeApprovalStatus = aptitude.getAptitudeApprovalStatus();
                if (AptitudeApprovalStatus.FAILED.getCode().equals(aptitudeApprovalStatus)) {
                    noncomplianceApt++;
                }
                boolean expired = false;
                if (Objects.nonNull(aptitude.getAptitudeStartTime())) {
                    if (new Date().before(aptitude.getAptitudeStartTime())) {
                        expired = true;
                    }
                }
                if (Objects.nonNull(aptitude.getAptitudeEndTime())) {
                    if (new Date().after(aptitude.getAptitudeEndTime())) {
                        expired = true;
                    }
                }
                if (expired) {
                    expiredApt++;
                }
                if (AptitudeApprovalStatus.SUCCEED.getCode().equals(aptitudeApprovalStatus)) {
                    CompanyOverviewVo.Aptitude apt = new CompanyOverviewVo.Aptitude();
                    apt.setAptitude(aptitude.getAptitudeType());
                    apt.setAptitudeFileName(aptitude.getAptitudeFileName());
                    apt.setAptitudeText(aptTypeMap.get(aptitude.getAptitudeType()));
                    apt.setAptitudeInfo(aptitude.getAptitudeInfo());
                    list.add(apt);
                }
            }
            result.setAptitudes(list);
        }
        //todo 异常判断待定
        if (expiredApt > 0 || noncomplianceApt > 0) {
            result.setStatus(YesOrNoStatus.NO.getStringCode());
            result.setStatusText(YesOrNoStatus.NO.getNormalText());
        } else {
            result.setStatus(YesOrNoStatus.YES.getStringCode());
            result.setStatusText(YesOrNoStatus.YES.getNormalText());
        }
        CompanyInfo companyInfo = companyInfoService.getCompanyInfo();
        result.setCompanyScore(companyInfo.getCompanyScore());
        CompanyInfoReq req = new CompanyInfoReq();
        req.setCompanyType(CompanyType.SERVICE.getCode());
        req.setCooperativeCompanyCode(companyInfoService.getCompanyInfo().getCompanyCode());
        R<PageResult<CompanyListRes>> pageResultR = companyInfoClient.pageCompanyList(req);
        List<CompanyListRes> list = pageResultR.getData().getList();
        LocalDateTime now = LocalDateTime.now();

        List<CooperativeEnterpriseApply> applies = iCooperativeEnterpriseApplyService.list(
                Wrappers.lambdaQuery(CooperativeEnterpriseApply.class)
                        .le(CooperativeEnterpriseApply::getStarttime, now)
                        .ge(CooperativeEnterpriseApply::getEndtime, now)
        );
        List<Long> serviceIds = applies.stream().map(CooperativeEnterpriseApply::getServiceCompanyId).collect(Collectors.toList());
        List<CompanyListRes> resList = list.stream().filter(obj -> serviceIds.contains(obj.getId())).collect(Collectors.toList());
        result.setCompanyList(resList);
        return result;
    }

    /**
     * 业务统计
     */
    public double businessStatistics(DashboardBaseParam param, int type) {
        Double sumFetch = 0d;
        if (1 == type) {
            sumFetch = taskRunCarInfoMapper.DashboardFacadeValueCj(param);
        } else if (2 == type) {
            sumFetch = taskRunCarInfoMapper.DashboardFacadeValueCl(param);
        } else if (3 == type) {
            sumFetch = taskRunCarInfoMapper.DashboardFacadeValueCs(param);
        } else if (4 == type) {
            sumFetch = taskRunCarInfoMapper.DashboardFacadeValueCc(param);
        } else if (5 == type) {
            sumFetch = taskRunCarInfoMapper.DashboardFacadeValueSy(param);
        } else if (6 == type) {
            sumFetch = taskRunCarInfoMapper.DashboardFacadeValueGx(param);
        } else if (7 == type) {
            sumFetch = taskRunCarInfoMapper.DashboardFacadeValueOut(param);
        } else if (8 == type) {
            sumFetch = taskRunCarInfoMapper.DashboardFacadeValueXh(param);
        }
        double resvalue = 0.0;
        if (null != sumFetch)
            resvalue = new BigDecimal(sumFetch / 1024).setScale(2, RoundingMode.HALF_UP).doubleValue();
        return resvalue;
    }

    private void GetCarOverViewInfo(DashboardBaseParam param, Integer curMoon, Integer curYear, Integer curDay, BusinessOverviewVo result) {
        param.setStartDate(null);
        param.setEndDate(null);
        // 获取累积车辆数
        Integer yearCarCount = taskRunCarInfoMapper.GetFenceCarCount(param);
        result.setYearCarNum(yearCarCount != null ? yearCarCount : 0);

        SupervisionListParam supervisionListParam = new SupervisionListParam();
        supervisionListParam.setAreaCode(param.getAreaCode());
        supervisionListParam.setStartTime(param.getStartDate());
        supervisionListParam.setEndTime(param.getEndDate());
        supervisionListParam.setExecuteStatus("0");
        supervisionListParam.setLevel(param.getLevel());


        result.setYearNoncompliance((int) getErrorCarCount(supervisionListParam));
        result.setYearCompliance(result.getYearCarNum() - result.getYearNoncompliance());

        // 根据日期类型处理不同粒度的数据
        int dateType = param.getDateType();
        if (dateType == 2 || dateType == 3) {
            // 获取月度车辆数
            Integer monthCarCount = getMonthCarCount(param, curMoon, curYear);
            result.setMoonCarNum(monthCarCount);
            supervisionListParam.setStartTime(param.getStartDate());
            supervisionListParam.setEndTime(param.getEndDate());
            result.setMoonNoncompliance((int) getErrorCarCount(supervisionListParam));
            result.setMoonCompliance(monthCarCount - result.getMoonNoncompliance());

        }

        if (dateType == 3) {
            // 获取日度车辆数
            param.setStartDate(LocalDateTime.of(curYear, curMoon, curDay, 0, 0));
            param.setEndDate(LocalDateTime.of(curYear, curMoon, curDay, 23, 59));

            Integer dayCarCount = taskRunCarInfoMapper.GetFenceCarCount(param);
            result.setDayCarNum(dayCarCount != null ? dayCarCount : 0);

            supervisionListParam.setStartTime(param.getStartDate());
            supervisionListParam.setEndTime(param.getEndDate());

            result.setDayNoncompliance((int) getErrorCarCount(supervisionListParam));
            result.setDayCompliance(result.getDayCarNum() - result.getDayNoncompliance());
        }
    }

    private long getErrorCarCount(SupervisionListParam supervisionListParam) {
        List<ListSupervisionDto> list = taskRunCarInfoService.GetAllSonTaskDataEx(supervisionListParam);

        return list.stream().filter(obj -> obj.getTaskStatus().equals("异常")).map(ListSupervisionDto::getCarVim).distinct().count();
    }

    private Integer getMonthCarCount(DashboardBaseParam param, Integer curMoon, Integer curYear) {
        // 设置月度查询范围
        param.setStartDate(LocalDateTime.of(curYear, curMoon, 1, 0, 0));

        YearMonth yearMonth = YearMonth.of(curYear, curMoon);
        int lastDayOfMonth = yearMonth.lengthOfMonth();
        param.setEndDate(LocalDateTime.of(curYear, curMoon, lastDayOfMonth, 23, 59));

        // 获取月度车辆数
        Integer monthCarCount = taskRunCarInfoMapper.GetFenceCarCount(param);
        return monthCarCount != null ? monthCarCount : 0;
    }

    private void GetMileageOverViewInfo(DashboardBaseParam param, Integer curMoon, Integer curYear, Integer curDay, BusinessOverviewVo result) {
        // 设置年度查询范围
        param.setStartDate(null);
        param.setEndDate(null);
        // 获取年度里程
        Integer yearMileage = taskRunCarInfoMapper.GetFenceUseMileage(param);
        result.setYearMileage(yearMileage != null ? yearMileage : 0);

        // 根据日期类型处理不同粒度的数据
        int dateType = param.getDateType();
        if (dateType == 2 || dateType == 3) {
            // 获取月度里程
            Integer monthMileage = getMonthMileage(param, curMoon, curYear);
            result.setMoonMileage(monthMileage);
        }

        if (dateType == 3) {
            // 获取日度里程
            param.setStartDate(LocalDateTime.of(curYear, curMoon, curDay, 0, 0));
            param.setEndDate(LocalDateTime.of(curYear, curMoon, curDay, 23, 59));

            Integer dayMileage = taskRunCarInfoMapper.GetFenceUseMileage(param);
            result.setDayMileage(dayMileage != null ? dayMileage : 0);
        }
    }

    private Integer getMonthMileage(DashboardBaseParam param, Integer curMoon, Integer curYear) {
        // 设置月度查询范围
        param.setStartDate(LocalDateTime.of(curYear, curMoon, 1, 0, 0));

        YearMonth yearMonth = YearMonth.of(curYear, curMoon);
        int lastDayOfMonth = yearMonth.lengthOfMonth();
        param.setEndDate(LocalDateTime.of(curYear, curMoon, lastDayOfMonth, 23, 59));

        // 获取月度里程
        Integer monthMileage = taskRunCarInfoMapper.GetFenceUseMileage(param);
        return monthMileage != null ? monthMileage : 0;
    }

    private void GetErrorScore(CompanyOverviewVo vo) {
        TaskErrorBase query = new TaskErrorBase();
        query.setStatus("0");
        query.setAppealStatus("0");
        TaskErrorInfo query1 = new TaskErrorInfo();
        query1.setStatus(0);
        List<TaskErrorInfo> errorlist = iTaskErrorInfoService.selectList(query1);
        if (null == errorlist || errorlist.size() < 1) return;
        Map<String, TaskErrorInfo> tmpMap = new HashMap<>();
        for (TaskErrorInfo item : errorlist) {
            tmpMap.put(item.getTaskErrorCode(), item);
        }
        double errorCount = 100;
        List<TaskErrorBase> tmpList = taskErrorBaseService.selectList(query);
        for (TaskErrorBase item : tmpList) {
            String errorCode = item.getTaskErrorCode();
            if (null == errorCode) continue;
            String[] fruits = errorCode.split(",");
            if (null != fruits) {
                for (String str : fruits) {
                    TaskErrorInfo finditem = tmpMap.get(str);
                    if (null == finditem) continue;
                    errorCount -= finditem.getTaskErrorCount();
                }
            } else {
                TaskErrorInfo finditem = tmpMap.get(errorCode);
                if (null == finditem) continue;
                errorCount -= finditem.getTaskErrorCount();
            }
        }
        Double tempvalue = BigDecimal.valueOf(errorCount).setScale(2, RoundingMode.HALF_UP).doubleValue();
        vo.setCompanyScore(tempvalue);
    }

    /**
     * 业务概况
     */
    public BusinessOverviewVo businessOverview(DashboardBaseParam param) {

        BusinessOverviewVo result = new BusinessOverviewVo();
        int curMoon = 1;
        int curYear = 1;
        int curDay = 1;
        if (null != param.getStartDate()) {
            curMoon = param.getStartDate().getMonth().getValue();
            curYear = param.getStartDate().getYear();
            curDay = param.getStartDate().getDayOfMonth();
        }

        param.setLevel(0);
        if (null != param.getAreaCode() && !param.getAreaCode().isEmpty()) {
            List<BaseArea> tmplist = baseAreaService.getAllByAreaCode(param.getAreaCode());
            if (tmplist.size() < 2) {
                param.setLevel(3);
            } else {
                List<String> collect = tmplist.stream().map(BaseArea::getAreaCode).collect(Collectors.toList());
                param.setChildrenAreaCodes(collect);
            }
        }

        // 1. 合并业务统计查询 - 从8次查询减少到1次
        Map<String, Object> businessStats = taskRunCarInfoMapper.businessStatisticsBatch(param);
        if (businessStats != null) {
            result.setSumFetch(getDoubleValue(businessStats.get("sumfetch")));
            result.setSumProcess(getDoubleValue(businessStats.get("sumprocess")));
            result.setSumTransport(getDoubleValue(businessStats.get("sumtransport")));
            result.setSumStore(getDoubleValue(businessStats.get("sumstore")));
            result.setSumUse(getDoubleValue(businessStats.get("sumuse")));
            result.setSumShare(getDoubleValue(businessStats.get("sumshare")));
            result.setSumOutbound(getDoubleValue(businessStats.get("sumoutbound")));
            result.setSumDestroy(getDoubleValue(businessStats.get("sumdestroy")));
        }

        // 2. 获取车辆和里程概览信息
        GetCarOverViewInfo(param, curMoon, curYear, curDay, result);
        GetMileageOverViewInfo(param, curMoon, curYear, curDay, result);

        // 3. 合并错误统计查询 - 从8次查询减少到1次
        Map<String, Object> errorStats = taskRunCarInfoMapper.queryAllRunErrorCount(param);
        if (errorStats != null) {
            Integer runErrorCount = getIntegerValue(errorStats.get("carerrorcount"));
            Integer saveRunErrorCount = getIntegerValue(errorStats.get("saveerrorcount"));
            Integer useErrorCount = getIntegerValue(errorStats.get("useerrorcount"));
            Integer completeErrorCount = getIntegerValue(errorStats.get("completeerrorcount"));
            Integer shareErrorCount = getIntegerValue(errorStats.get("shareerrorcount"));
            Integer outErrorCount = getIntegerValue(errorStats.get("outerrorcount"));
            Integer destoryErrorCount = getIntegerValue(errorStats.get("destoryerrorcount"));
            Integer transRunErrorCount = getIntegerValue(errorStats.get("transerrorcount"));

            int cloudEnvTotal = saveRunErrorCount + useErrorCount + completeErrorCount +
                    shareErrorCount + outErrorCount + destoryErrorCount;

            YesOrNoStatus carEnv = YesOrNoStatus.fromBool(Objects.equals(runErrorCount, 0));
            YesOrNoStatus cloudEnv = YesOrNoStatus.fromBool(Objects.equals(cloudEnvTotal, 0));
            YesOrNoStatus transportEnv = YesOrNoStatus.fromBool(Objects.equals(transRunErrorCount, 0));

            result.setCarEnv(new BusinessOverviewVo.EnvVo(runErrorCount, carEnv.getStringCode(), carEnv.getComplianceText()));
            result.setCloudEnv(new BusinessOverviewVo.EnvVo(cloudEnvTotal, cloudEnv.getStringCode(), cloudEnv.getComplianceText()));
            result.setTransportEnv(new BusinessOverviewVo.EnvVo(transRunErrorCount, transportEnv.getStringCode(), transportEnv.getComplianceText()));
        }

        return result;
    }

    // 辅助方法
    private Double getDoubleValue(Object value) {
        if (value == null) {
            return 0.0;
        }
        if (value instanceof BigDecimal) {
            return ((BigDecimal) value).setScale(2, RoundingMode.HALF_UP).doubleValue();
        }
        if (value instanceof Double) {
            return BigDecimal.valueOf((Double) value).setScale(2, RoundingMode.HALF_UP).doubleValue();
        }
        return 0.0;
    }

    private Integer getIntegerValue(Object value) {
        if (value == null) {
            return 0;
        }
        if (value instanceof Long) {
            return ((Long) value).intValue();
        }
        if (value instanceof Integer) {
            return (Integer) value;
        }
        if (value instanceof BigDecimal) {
            return ((BigDecimal) value).intValue();
        }
        return 0;
    }

    /**
     * 城市选择
     */
    public List<AreaVo> availableCity() {
        List<TaskFence> taskFenceList = taskFenceService.list();
        if (CollectionUtils.isEmpty(taskFenceList)) {
            return Collections.emptyList();
        }
        List<Long> fenceIdList = taskFenceList.stream().map(TaskFence::getFenceId).distinct().collect(Collectors.toList());
        List<ElectronicFence> fenceList = fenceService.list(Wrappers.<ElectronicFence>lambdaQuery().in(ElectronicFence::getId, fenceIdList));
        List<String> provinceCodes = fenceList.stream().map(x -> {
            String fenceCityCode = x.getFenceCityCode();
            return StringUtils.hasText(fenceCityCode) && fenceCityCode.length() > 2 ? fenceCityCode.substring(0, 2) + "0000" : "";
        }).filter(StringUtils::hasText).distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(provinceCodes)) {
            return Collections.emptyList();
        }
        List<BaseArea> areas = baseAreaService.list(Wrappers.<BaseArea>lambdaQuery().in(BaseArea::getAreaCode, provinceCodes));
        return areas.stream().map(x -> new AreaVo(x.getAreaCode(), x.getAreaName())).collect(Collectors.toList());
    }

    /*
     * 区域车辆热力图
     */
    public Map<String, EareVo> vechicleEareMap(DashboardBaseParam param) {
        return taskRunCarInfoService.vechicleEareMap(param);
    }

    /**
     * 城市地图
     */
    public Map<String, EareVo> mapCity(DashboardBaseParam param) {
        if (param.getAreaCode().isEmpty()) {
            return null;
        }
        //大屏车辆信息接口,没有时间默认为一个年,没有区域默认为全国
        if (null == param.getStartDate() && null == param.getEndDate()) {
            LocalDateTime nowdate = LocalDateTime.now();
            LocalDateTime starttime = nowdate.minusYears(1);
            param.setStartDate(starttime);
            param.setEndDate(nowdate);
        }
        //时间段内的采集任务数据
        List<TaskRunCarInfo> runLogList = taskRunCarInfoMapper.selectList(Wrappers.lambdaQuery(TaskRunCarInfo.class).ge(TaskRunCarInfo::getCreateTime, param.getStartDate()).lt(TaskRunCarInfo::getCreateTime, param.getEndDate()));
        if (runLogList.isEmpty()) {
            return null;
        }
        //对车辆和围栏进行单独的分组统计
        Map<String, TaskRunCarInfo> objfence = new HashMap<>();
        for (TaskRunCarInfo item : runLogList) {
            objfence.put(item.getElectronicFenceCode(), item);
        }
        if (objfence.isEmpty()) {
            return null;
        }
        int index = 0;
        String[] fenceCodelist = new String[objfence.size()];
        for (Map.Entry<String, TaskRunCarInfo> entry : objfence.entrySet()) {
            fenceCodelist[index] = entry.getKey();
            index++;
        }
        List<ElectronicFence> fencelist = electronicFenceService.selectListForCodes(fenceCodelist);
        if (fencelist.isEmpty()) {
            return null;
        }
        //获取当前区域下的所有子区域
        List<String> earelist = baseAreaService.getAllByAreaCode(param.getAreaCode()).stream().map(BaseArea::getAreaCode).collect(Collectors.toList());
        Map<String, List<String>> earMapFenceData = new HashMap<>();
        if (earelist.size() > 0) {
            //找到所有区域的所有围栏数据
            for (ElectronicFence item : fencelist) {
                boolean bfind = earelist.contains(item.getFenceCityCode());
                if (bfind) {
                    List<String> resList = earMapFenceData.get(item.getFenceCityCode());
                    if (null == resList) {
                        resList = new ArrayList<>();
                        resList.add(item.getFenceCode());
                        earMapFenceData.put(item.getFenceCityCode(), resList);
                    } else {
                        resList.add(item.getFenceCode());
                    }
                }
                ;
            }
        }
        if (earMapFenceData.isEmpty()) {
            return null;
        }
        Map<String, EareVo> resMapData = new HashMap<>();
        for (Map.Entry<String, List<String>> entry : earMapFenceData.entrySet()) {
            EareVo newitem = GetEareCodToData(entry.getKey(), runLogList, entry.getValue());
            if (newitem != null && newitem.getCarCount() + newitem.getUsefenceCount() > 0) {
                newitem.setFenceCount(fencelist.size());
                BaseArea eareitem = baseAreaService.getByAreaCode(entry.getKey());
                newitem.setEareName(eareitem.getAreaName());
                resMapData.put(entry.getKey(), newitem);
            }
        }
        return resMapData;
    }


    private EareVo GetEareCodToData(String eareName, List<TaskRunCarInfo> list, List<String> fences) {
        EareVo resItem = new EareVo();
        do {
            if (fences.isEmpty()) break;
            List<TaskRunCarInfo> resdata = new ArrayList<>();
            for (String item : fences) {
                for (TaskRunCarInfo item1 : list) {
                    if (item1.getElectronicFenceCode().equals(item)) {
                        resdata.add(item1);
                    }
                }
            }
            if (resdata.isEmpty()) break;
            Map<String, String> carList = new HashMap<>();
            for (TaskRunCarInfo item1 : resdata) {
                carList.put(item1.getCarVim(), null);
            }
            resItem.setCarCount(carList.size());
            resItem.setEareCode(eareName);
            resItem.setUsefenceCount(resdata.size());
        } while (false);
        return resItem;
    }

    //默认
    private void processParams(DashboardBaseParam param) {
        param.formatTime();
        if (StringUtils.hasText(param.getAreaCode())) {
            param.setChildrenAreaCodes(getAllChildAreaCode(param.getAreaCode()));
        } else {
            param.setChildrenAreaCodes(null);
        }
    }


    private List<String> getAllChildAreaCode(String areaCode) {
        return baseAreaService.getAllByAreaCode(areaCode).stream().map(BaseArea::getAreaCode).collect(Collectors.toList());
    }

    //车辆区域位置图
    public Map<String, List<CityCarLocation>> mapCityCarPos(DashboardBaseParam param) {
        return taskRunCarInfoService.GetCityCarPos(param);
    }

    public Map<String, CityMapVo> newCityMap(DashboardBaseParam param) {
        if (null == param.getStartDate() && null == param.getEndDate()) {
            LocalDateTime nowdate = LocalDateTime.now();
            LocalDateTime starttime = nowdate.minusYears(1);
            param.setStartDate(starttime);
            param.setEndDate(nowdate);
        }

        if (Objects.isNull(param.getLevel())) {
            param.setLevel(0);
        }
        if (null != param.getAreaCode() && !param.getAreaCode().isEmpty()) {
            List<BaseArea> arealist = baseAreaService.getAllByAreaCode(param.getAreaCode());

            if (CollectionUtils.isNotEmpty(arealist) && arealist.size() > 2) {
                List<String> sarealist = arealist.stream().map(BaseArea::getAreaCode).collect(Collectors.toList());
                param.setChildrenAreaCodes(sarealist);
            }

            if (CollectionUtils.isEmpty(param.getChildrenAreaCodes())) {
                List<String> sarealist = new ArrayList<>();
                sarealist.add(param.getAreaCode());
                param.setChildrenAreaCodes(sarealist);
            }
        }

        List<ElectronicFence> fenceList = fenceService.list(Wrappers.<ElectronicFence>lambdaQuery()
                .eq(ElectronicFence::getFenceType, FenceTypeEnum.MYSELWL.getIntCode())
                .in(CollectionUtils.isNotEmpty(param.getChildrenAreaCodes()), ElectronicFence::getFenceCityCode, param.getChildrenAreaCodes())
                .ge(Objects.nonNull(param.getStartDate()), ElectronicFence::getCreateTime, param.getStartDate())
                .le(Objects.nonNull(param.getEndDate()), ElectronicFence::getCreateTime, param.getEndDate()));
        Map<String, CityMapVo> map = new HashMap<>();
        fenceList.forEach(electronicFence -> {
            String cityCode = electronicFence.getFenceCityCode();
            if (Objects.equals(param.getLevel(), 3)) {
                CityMapVo cityVo = map.computeIfAbsent(cityCode, k -> new CityMapVo());
                cityVo.setAreaCode(cityCode);
                cityVo.setAreaName(electronicFence.getFenceCityName());
                cityVo.setFenceCount(cityVo.getFenceCount() + 1);  // 直接递增计数
                return;
            }

            BaseArea baseArea = baseAreaService.getAreaDataByCode(cityCode);
            if (baseArea != null) {
                String parentCode = baseArea.getRootPath().substring(0, 6);
                CityMapVo parentVo = map.computeIfAbsent(parentCode, k -> new CityMapVo());
                parentVo.setAreaCode(parentCode);
                parentVo.setAreaName(baseArea.getProvince());
                parentVo.setFenceCount(parentVo.getFenceCount() + 1);  // 直接递增父级计数
            }
        });
        List<TaskRunCarInfoDto> taskRunCarInfoDtos = taskRunCarInfoMapper.GetFenceCar(param);
        taskRunCarInfoDtos.forEach(taskRunCarInfoDto -> {
            String cityCode = taskRunCarInfoDto.getAreaCode();
            if (Objects.equals(param.getLevel(), 3)) {
                // 使用 computeIfAbsent 自动处理初始化，无需额外 put
                CityMapVo cityVo = map.computeIfAbsent(cityCode, k -> new CityMapVo());
                cityVo.setAreaCode(cityCode);
                cityVo.setAreaName(taskRunCarInfoDto.getAreaName());
                cityVo.setCarCount(cityVo.getCarCount() + 1);  // 直接递增计数
                return;
            }

            BaseArea baseArea = baseAreaService.getAreaDataByCode(cityCode);
            if (baseArea != null) {
                String parentCode = baseArea.getRootPath().substring(0, 6);
                CityMapVo parentVo = map.computeIfAbsent(parentCode, k -> new CityMapVo());
                parentVo.setAreaCode(parentCode);
                parentVo.setAreaName(baseArea.getProvince());
                parentVo.setCarCount(parentVo.getCarCount() + 1);  // 直接递增父级计数
            }
        });
        return map;
    }

    public List<Map<Integer, String>> cityHaveData(DashboardBaseParam param) {
        if (null == param.getStartDate() && null == param.getEndDate()) {
            LocalDateTime nowdate = LocalDateTime.now();
            LocalDateTime starttime = nowdate.minusYears(1);
            param.setStartDate(starttime);
            param.setEndDate(nowdate);
        }
        List<ElectronicFence> fenceList = fenceService.list(Wrappers.<ElectronicFence>lambdaQuery()
                .eq(ElectronicFence::getFenceType, FenceTypeEnum.MYSELWL.getIntCode())
                .ge(Objects.nonNull(param.getStartDate()), ElectronicFence::getCreateTime, param.getStartDate())
                .le(Objects.nonNull(param.getEndDate()), ElectronicFence::getCreateTime, param.getEndDate()));
        Set<String> cityCodeSet = fenceList.stream().map(ElectronicFence::getFenceCityCode).collect(Collectors.toSet());
        Map<Integer, String> map = new HashMap<>();
        cityCodeSet.forEach(code -> {
            BaseArea baseArea = baseAreaService.getAreaDataByCode(code);
            if (baseArea != null) {
                map.put(Integer.valueOf(baseArea.getRootPath().substring(0, 6)), baseArea.getProvince());
            }
        });
        return map.entrySet().stream().map(entry -> {
            Map<Integer, String> newMap = new HashMap<>();
            newMap.put(entry.getKey(), entry.getValue());
            return newMap;
        }).collect(Collectors.toList());
    }
}
