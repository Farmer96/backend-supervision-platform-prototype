package io.boot.fast.web.controller.business;

import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.geo.CaPoint;
import io.boot.fast.dao.domain.vo.TraceAndFenceVo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.facade.GeoFacade;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author qq
 */
@RestController
@Api(tags = "轨迹及围栏")
@RequestMapping("/business/geo")
public class GeoController extends BaseController {

    @Resource
    private GeoFacade geoFacade;

    @GetMapping("/record")
    @ApiOperation("日志经纬度及对应围栏")
    @ApiImplicitParam(name = "recordId", value = "日志id", dataTypeClass = Long.class, paramType = "query")
    public R<TraceAndFenceVo> recordGeo(Long recordId) {
        return R.success(geoFacade.recordGeo(recordId));
    }

    @GetMapping("/event")
    @ApiOperation("异常日志经纬度及对应围栏")
    @ApiImplicitParam(name = "errorId", value = "异常日志id", dataTypeClass = Long.class, paramType = "query")
    public R<TraceAndFenceVo> eventGeo(Long errorId) {
        return R.success(geoFacade.eventGeo(errorId));
    }

    @GetMapping("/list-vehicle/geo")
    @ApiOperation("车辆最新轨迹及对应围栏")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "companyId", value = "企业id", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "vin", value = "车辆vin码", dataTypeClass = String.class),
    })
    public R<TraceAndFenceVo> vehicleGeo(Long companyId, String vin) {
        return R.success(geoFacade.vehicleGeo(companyId, vin));
    }
}
