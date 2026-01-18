package io.boot.fast.web.controller.business;

import io.boot.fast.common.constant.ConfigConstants;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.geo.CaPoint;
import io.boot.fast.services.domain.vo.dashboard.*;
import io.boot.fast.services.facade.DashboardFacade;
import io.boot.fast.services.helper.ConfigHelper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.boot.convert.DurationStyle;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * @author qq
 */
@RestController
@RequestMapping("/business/dashboard")
@Api(tags = "大屏")
@PreAuthorize("@ss.hasPermi('business:dashboard')")
public class DashboardController {

    @Resource
    private DashboardFacade dashboardFacade;

    @GetMapping("/statistics-resource")
    @ApiOperation("平台资源")
    public R<ResourceVo> resource() {
        LocalDateTime time = ConfigHelper.parseConfigCache(ConfigConstants.GOVERNMENT_DASHBOARD_RESOURCE_DURATION, s -> LocalDateTime.now().minus(DurationStyle.detectAndParse(s)), null);
        return R.success(dashboardFacade.resourceStatistics(time));
    }

    @GetMapping("/statistics-business")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "areaCode", value = "区域编码", dataTypeClass = String.class)
    }
    )
    @ApiOperation("业务统计")
    public R<BusinessStatisticsVo> business(
            @RequestParam(value = "areaCode", required = false) String areaCode
    ) {
        return R.success(dashboardFacade.businessStatistics(areaCode));
    }

    @GetMapping("/list-company")
    @ApiOperation("企业信息")
    public R<List<CompanyVo>> company() {
        return R.success(dashboardFacade.listCompany());
    }

    @GetMapping("/overview")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "areaCode", value = "区域编码", dataTypeClass = String.class)
    })
    @ApiOperation("统计里程数据")
    public R<StatisticsVo> overview(@RequestParam(value = "areaCode", required = false) String areaCode) {
        LocalDateTime time = ConfigHelper.parseConfigCache(ConfigConstants.GOVERNMENT_DASHBOARD_OVERVIEW_DURATION, s -> LocalDateTime.now().minus(DurationStyle.detectAndParse(s)), null);
        return R.success(dashboardFacade.overview(time, areaCode));
    }

    @GetMapping("/list-todo")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "areaCode", value = "区域编码", dataTypeClass = String.class)
    })
    @ApiOperation("待办事项")
    public R<List<TodoVo>> todo(@RequestParam(value = "areaCode", required = false) String areaCode) {
        return R.success(dashboardFacade.listTodo(areaCode));
    }

    @GetMapping("/list-event")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "areaCode", value = "区域编码", dataTypeClass = String.class)
    })
    @ApiOperation("事件列表")
    public R<List<EventVo>> event(@RequestParam(value = "areaCode", required = false) String areaCode) {
        return R.success(dashboardFacade.listEvent(areaCode));
    }

    @GetMapping("/statistics-supervision")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "areaCode", value = "区域编码", dataTypeClass = String.class)
    })
    @ApiOperation("监管统计")
    public R<SupervisionStatisticsVo> supervision(@RequestParam(value = "areaCode", required = false) String areaCode) {
        return R.success(dashboardFacade.supervisionStatistics(areaCode));
    }

    @GetMapping("/list-fence")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "areaCode", value = "区域编码", dataTypeClass = String.class)
    })
    @ApiOperation("围栏列表")
    public R<List<FenceVo>> fence(@RequestParam(value = "areaCode", required = false) String areaCode) {
        return R.success(dashboardFacade.listFence(areaCode));
    }

    @GetMapping("/list-fence/detail")
    @ApiOperation("围栏详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "companyId", value = "企业id", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "fenceId", value = "围栏id", dataTypeClass = Long.class),
    })
    public R<FenceDetailVo> fenceDetail(Long companyId, Long fenceId) {
        return R.success(dashboardFacade.fenceDetail(companyId, fenceId));
    }


    @GetMapping("/list-vehicle")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "areaCode", value = "区域编码", dataTypeClass = String.class)
    })
    @ApiOperation("车辆信息")
    public R<List<VehicleVo>> vehicle(@RequestParam(value = "areaCode", required = false) String areaCode) {
        return R.success(dashboardFacade.listVehicle(areaCode));
    }

    @GetMapping("/list-vehicle/geo")
    @ApiOperation("车辆轨迹")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "companyId", value = "企业id", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "vin", value = "车辆vin码", dataTypeClass = String.class),
            @ApiImplicitParam(name = "areaCode", value = "区域编码", dataTypeClass = String.class)
    })
    public R<List<CaPoint>> vehicleGeo(Long companyId, String vin, String areaCode) {
        return R.success(dashboardFacade.vehicleGeo(companyId, vin, areaCode));
    }

    @GetMapping("/heat-map/vehicle")
    @ApiOperation("车辆热力图")
    @ApiImplicitParam(name = "areaCode", value = "区域编码", dataTypeClass = String.class, required = true)
    public R<Map<String, Integer>> vehicleHeatMap(@RequestParam String areaCode) {
        return R.success(dashboardFacade.vehicleHeatMap(areaCode));
    }

    @GetMapping("/eara-map/vehicle")
    @ApiOperation("大区域中所有小区域的热力图")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "areaCode", value = "区域编码", dataTypeClass = String.class, required = true),
            @ApiImplicitParam(name = "startTime", value = "开始时间", dataTypeClass = LocalDateTime.class, required = false),
            @ApiImplicitParam(name = "endTime", value = "结束时间", dataTypeClass = LocalDateTime.class, required = false),
    })
    public R<Map<String, EareVo>> vehicleHeatMapPlus(String areaCode, LocalDateTime startTime, LocalDateTime endTime) {
        return R.success(dashboardFacade.vechicleEareMap(areaCode, startTime, endTime));
    }

    @GetMapping("/eara-map/city-carlist")
    @ApiOperation("区域车辆位置图")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "areaCode", value = "区域编码", dataTypeClass = String.class),
    })
    public R<Map<String, List<CityCarLocation>>> mapCityCarPos(@RequestParam String areaCode) {
        if (null == areaCode || areaCode.isEmpty()) {
            return R.error("areaCode 不能为空");
        }
        return R.success(dashboardFacade.mapCityCarPos(areaCode));
    }
}
