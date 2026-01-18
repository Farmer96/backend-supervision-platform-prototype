package io.boot.fast.web.controller.business;


import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.dao.domain.entity.CarInfoLog;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.ICarInfoLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@Api(tags = "车辆采集日志表")
@RequestMapping("/business/carinfolog")
public class CarInfoLogController extends BaseController{

    @Resource
    private ICarInfoLogService carInfoLogService;

    /**
     * 新增车辆注册日志
     */
    @Log(title = "新增车辆注册日志", businessType = OperateType.INSERT)
    @PostMapping("/insertCarLog")
    @ApiOperation("新增车辆注册日志")
    public R<CarInfoLog> insertCarLog(@RequestBody @Validated CarInfoLog carInfo) {
        return carInfoLogService.insert(carInfo);
    }

    /**
     * 修改车注册日志
     */
    @Log(title = "修改车注册日志", businessType = OperateType.UPDATE)
    @PostMapping("/updateCarLog")
    @ApiOperation("修改车注册日志")
    public R<CarInfoLog> updateCarLog(@RequestBody @Validated CarInfoLog carInfo) {
        return carInfoLogService.update(carInfo);
    }

    /**
     * 车辆列表
     */
    @GetMapping("/getCarLoginfo")
    @ApiOperation("获取车辆日志列表")
    @PreAuthorize("@ss.hasPermi('business:getCarLoginfo')")
    public R<PageResult<CarInfoLog>> getCarinfo(String vin) {
        startPage();
        List<CarInfoLog> list = carInfoLogService.getCarInfo(vin);
        return toPage(list);
    }
}
