package io.boot.fast.web.controller.business;

import io.boot.fast.api.government.GovCarInfoApi;
import io.boot.fast.api.government.model.req.CarInfoReq;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.enums.YesOrNoStatus;
import io.boot.fast.dao.domain.dto.QueryCarCompanyDto;
import io.boot.fast.dao.domain.dto.QueryCarManageDto;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.vo.*;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.feign.CompanyInfoContext;
import io.boot.fast.services.feign.client.CarListClient;
import io.boot.fast.services.service.ICarInfoService;
import io.boot.fast.services.service.ICompanyInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RestController
@Api(tags = "车辆信息表")
@RequestMapping("/business/carInfo")
public class CarInfoController extends BaseController implements GovCarInfoApi {

    @Autowired
    private ICarInfoService icarInfoService;
    @Autowired
    private CarListClient carListClient;
    @Autowired
    private ICompanyInfoService icompanyInfoService;


    @Override
    @Log(title = "提交车辆信息", businessType = OperateType.INSERT)
    @PostMapping("/submitCar")
    @ApiOperation("提交车辆信息")
    public R<Long> submitCar(@RequestBody @Valid CarInfoReq carInfoReq) {
        carInfoReq.setCompanyId(getCompanyId());
        return icarInfoService.submitCar(carInfoReq);
    }

    @Override
    @GetMapping("/setGovCollectStatusByVim")
    @ApiOperation("更新车辆的收集状态-内部调用")
    public R<Void> setGovCollectStatusByVim(@RequestParam("collectStatus") Integer collectStatus, @RequestParam("carVimList") String... carVimList) {
        Long companyId = getCompanyId();
        Set<String> carVimSet = new HashSet<>(Arrays.asList(carVimList));
        if (CollectionUtils.isEmpty(carVimSet)) {
            return R.success();
        }
        icarInfoService.setCollectStatusByVim(companyId, collectStatus, carVimSet);
        return R.success();
    }

    /**
     * 查询车辆管理列表数据
     *
     * @param queryCarManageDto
     * @return
     */
    @ApiOperation("查询车辆管理列表数据")
    @GetMapping("/queryCarManageList")
    @PreAuthorize("@ss.hasPermi('business:carInfo')")
    public R<PageResult<QueryCarManageVo>> queryCarManageList(QueryCarManageDto queryCarManageDto) {
        startPage();
        List<QueryCarManageVo> list = icarInfoService.queryCarManageList(queryCarManageDto);
        return toPage(list);
    }

    /**
     * 车辆统计
     *
     * @return
     */
    @ApiOperation("车辆统计")
    @ApiImplicitParam(name = "companyId", value = "企业ID", dataTypeClass = Long.class, required = false, paramType = "query")
    @GetMapping("/carStatistics")
    @PreAuthorize("@ss.hasPermi('business:carInfo')")
    public R<CarStatisticsVo> carStatistics(@RequestParam(value = "companyId", required = false) Long companyId) {
        return R.success(icarInfoService.carStatistics(companyId));
    }

    /**
     * 车辆活跃统计
     *
     * @param dateType 查询类型,0:周,1:月
     */
    @GetMapping("/carActiveStatistics")
    @PreAuthorize("@ss.hasPermi('business:carInfo')")
    @ApiOperation("车辆活跃统计")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "companyId", value = "企业ID", dataTypeClass = Long.class, required = false, paramType = "query"),
            @ApiImplicitParam(name = "dateType", value = "查询类型,0:周,1:月", dataTypeClass = String.class, required = false, defaultValue = "0", paramType = "query")
    })
    public R<List<CarActiveStatisticsVo>> carActiveStatistics(@RequestParam(value = "companyId", required = false) Long companyId,
                                                              @RequestParam(value = "dateType", required = false, defaultValue = "0") Integer dateType) {
        return R.success(icarInfoService.carActiveStatistics(companyId, dateType));
    }

    /**
     * 车辆管理详情
     *
     * @param carVim              车辆vin码
     * @param electronicFenceCode 围栏编码
     * @return
     */
    @GetMapping("/carManageDetails")
    @PreAuthorize("@ss.hasPermi('business:carInfo')")
    @ApiOperation("车辆管理详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "companyId", value = "企业ID", dataTypeClass = Long.class, required = true, paramType = "query"),
            @ApiImplicitParam(name = "carVim", value = "车辆vin码", dataTypeClass = String.class, required = true, paramType = "query"),
            @ApiImplicitParam(name = "electronicFenceCode", value = "围栏编码", dataTypeClass = String.class, required = true, paramType = "query"),
            @ApiImplicitParam(name = "taskCode", value = "任务Code", dataTypeClass = Long.class, required = true, paramType = "query"),
            @ApiImplicitParam(name = "queryTime", value = "查询时间,yyyy-MM-dd HH:mm:ss", dataTypeClass = LocalDateTime.class, required = true, paramType = "query")
    })
    public R<CarManageDetailsVo> carManageDetails(@RequestParam(value = "companyId") Long companyId,
                                                  @RequestParam(value = "carVim") String carVim,
                                                  @RequestParam(value = "electronicFenceCode",required = false) String electronicFenceCode,
                                                  @RequestParam(value = "taskCode") String taskCode,
                                                  @RequestParam(value = "queryTime") LocalDateTime queryTime) {
        return R.success(icarInfoService.carManageDetails(companyId, carVim, electronicFenceCode, taskCode, queryTime));
    }


    @GetMapping("/carMangeTasks")
    @ApiOperation("车辆查询采集任务详情")
    @PreAuthorize("@ss.hasPermi('business:carInfo')")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "companyId", value = "企业ID", dataTypeClass = Long.class, required = true, paramType = "query"),
            @ApiImplicitParam(name = "carVim", value = "车辆vin码", dataTypeClass = String.class, required = true, paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间 yyyy-MM-dd HH:mm:ss", dataTypeClass = LocalDateTime.class, defaultValue = "", required = false, paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间 yyyy-MM-dd HH:mm:ss", dataTypeClass = LocalDateTime.class, defaultValue = "", required = false, paramType = "query"),
    })
    public R<List<CarManageTasksVo>> carManageTasks(@RequestParam(value = "companyId") Long companyId,
                                                    @RequestParam(value = "carVim") String carVim,
                                                    @RequestParam(value = "startTime", required = false, defaultValue = "") LocalDateTime startTime,
                                                    @RequestParam(value = "endTime", required = false, defaultValue = "") LocalDateTime endTime) {
        return R.success(icarInfoService.carManageTasks(companyId, carVim, startTime, endTime));
    }

    /**
     * 查询所有企业的车辆数据
     *
     * @return
     */
    @GetMapping("/queryCarCompanyList")
    @ApiOperation("查询所有企业的车辆数据")
    @PreAuthorize("@ss.hasPermi('business:carInfo')")
    public R<PageResult<QueryCarCompanyVo>> queryCarCompanyList(QueryCarCompanyDto queryCarCompanyDto) {
        startPage();
        List<QueryCarCompanyVo> list = icarInfoService.queryCarCompanyList(queryCarCompanyDto);
        return toPage(list);
    }

    @Log(title = "车辆采集开启", businessType = OperateType.INSERT)
    @GetMapping("/carCollectOpen/{companyId}")
    @ApiOperation("车辆采集开启")
    @PreAuthorize("@ss.hasPermi('business:carInfo')")
    public R<Void> carCollectOpen(@PathVariable("companyId") Long companyId, @RequestParam("carVimList") String... carVimList) {
        try {
            CompanyInfo companyInfo = icompanyInfoService.getById(companyId);
            Set<String> carVimSet = new HashSet<>(Arrays.asList(carVimList));
            icarInfoService.setCollectStatusByVim(companyId, YesOrNoStatus.YES.getCode(), carVimSet);
            CompanyInfoContext.setCompanyInfo(companyInfo);
            R<Void> voidR = carListClient.setCollectStatusByGov(YesOrNoStatus.YES.getCode(), carVimList);
            return voidR;
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    @Log(title = "车辆采集关闭", businessType = OperateType.DELETE)
    @GetMapping("/carCollectClose/{companyId}")
    @ApiOperation("车辆采集关闭")
    @PreAuthorize("@ss.hasPermi('business:carInfo')")
    public R<Void> carCollectClose(@PathVariable("companyId") Long companyId, @RequestParam("carVimList") String... carVimList) {
        try {
            CompanyInfo companyInfo = icompanyInfoService.getById(companyId);
            Set<String> carVimSet = new HashSet<>(Arrays.asList(carVimList));
            icarInfoService.setCollectStatusByVim(companyId, YesOrNoStatus.NO.getCode(), carVimSet);
            CompanyInfoContext.setCompanyInfo(companyInfo);
            R<Void> voidR = carListClient.setCollectStatusByGov(YesOrNoStatus.NO.getCode(), carVimList);
            return voidR;
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }
}
