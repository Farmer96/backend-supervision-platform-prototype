package io.boot.fast.web.controller.business;

import io.boot.fast.common.constant.ConfigConstants;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.DashboardBaseParam;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.domain.vo.CityMapVo;
import io.boot.fast.services.domain.vo.EareVo;
import io.boot.fast.services.domain.vo.basearea.AreaVo;
import io.boot.fast.services.domain.vo.dashboard.*;
import io.boot.fast.services.facade.DashboardFacade;
import io.boot.fast.services.helper.ConfigHelper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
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
@RestController()
@RequestMapping("/business/dashboard")
@Api(tags = "大屏")
@PreAuthorize("@ss.hasPermi('business:dashboard')")
public class DashboardController extends BaseController {

    @Resource
    private DashboardFacade dashboardFacade;

    @ApiOperation("电子围栏")
    @GetMapping("/statistics-fence")
    public R<FenceStatisticsVo> fenceStatistics(DashboardBaseParam param) {
        return R.success(dashboardFacade.fenceStatistics(param));
    }

    @ApiOperation("城市分布")
    @GetMapping("/statistics-city")
    public R<Map<String, List<CityStatisticsVo>>> cityStatistics(DashboardBaseParam param) {
        return R.success(dashboardFacade.cityStatistics(param));
    }

    @ApiOperation("车辆信息")
    @GetMapping("/list-car")
    public R<List<CarListVo>> carList(DashboardBaseParam param) {
        return R.success(dashboardFacade.carList(param));
    }

    @ApiOperation("企业资质")
    @GetMapping("/overview-company")
    public R<CompanyOverviewVo> companyOverview() {
        return R.success(dashboardFacade.companyOverview());
    }

    @ApiOperation("业务概况")
    @GetMapping("/business-company")
    public R<BusinessOverviewVo> businessOverview(DashboardBaseParam param) {
        return R.success(dashboardFacade.businessOverview(param));
    }

    @ApiOperation("城市选择")
    @GetMapping("/city-select")
    public R<List<AreaVo>> availableCity(){
        return R.success(dashboardFacade.availableCity());
    }

    @ApiOperation("城市地图")
    @GetMapping("/city-map")
    public R<Map<String, EareVo>> mapCity(DashboardBaseParam param) {
        if(null == param.getAreaCode() || param.getAreaCode().length() < 2) { param.setAreaCode("500000"); }
        return R.success(dashboardFacade.mapCity(param));
    }

    @ApiOperation("城市地图")
    @GetMapping("/newCityMap")
    public R<Map<String, CityMapVo>> newCityMap(DashboardBaseParam param) {
        return R.success(dashboardFacade.newCityMap(param));
    }

    @ApiOperation("获取有数据的城市")
    @GetMapping("/cityHaveData")
    public R<List<Map<Integer,String>>> cityHaveData(DashboardBaseParam param) {
        return R.success(dashboardFacade.cityHaveData(param));
    }

    @GetMapping("/eara-map/vehicle")
    @ApiOperation("大区域中所有小区域的热力图")
    public R<Map<String, EareVo>> vehicleHeatMapPlus(DashboardBaseParam param) {
        if(null == param.getAreaCode() || param.getAreaCode().length() < 2) { param.setAreaCode("500000"); }
        return R.success(dashboardFacade.vechicleEareMap(param));
    }

    @GetMapping("/eara-map/city-carlist")
    @ApiOperation("区域车辆位置图")
    public R<Map<String,List<CityCarLocation>>> mapCityCarPos(DashboardBaseParam param)
    {
        if(null == param.getAreaCode() || param.getAreaCode().length() < 2) { param.setAreaCode("500000"); }
        return R.success(dashboardFacade.mapCityCarPos(param));
    }

    
}
