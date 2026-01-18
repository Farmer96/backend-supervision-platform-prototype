package io.boot.fast.web.controller.business;


import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.dao.domain.dto.QueryCarManageDto;
import io.boot.fast.dao.domain.vo.*;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.ICarManageService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@Api(tags = "车辆管理统计接口")
@RequestMapping("/business/carManage")
public class CarManageController extends BaseController {

    @Autowired
    private ICarManageService carManageService;

    /**
     * 查询车辆管理列表数据
     *
     * @param queryCarManageDto
     * @return
     */
    @ApiOperation("查询车辆管理列表数据")
    @GetMapping("/queryCarManageList")
    @PreAuthorize("@ss.hasPermi('business:carManage')")
    public R<PageResult<QueryCarManageVo>> queryCarManageList(QueryCarManageDto queryCarManageDto) {
        startPage();
        return R.success(carManageService.queryCarManageList(queryCarManageDto));
    }

    /**
     * 车辆统计
     *
     * @return
     */
    @ApiOperation("车辆统计")
    @GetMapping("/carStatistics")
    @PreAuthorize("@ss.hasPermi('business:carManage')")
    public R<CarStatisticsVo> carStatistics() {
        return R.success(carManageService.carStatistics());
    }

    /**
     * 车辆活跃统计
     *
     * @param dateType 查询类型,0:周,1:月
     */
    @GetMapping("/carActiveStatistics")
    @ApiOperation("车辆活跃统计")
    @PreAuthorize("@ss.hasPermi('business:carManage')")
    @ApiImplicitParam(name = "dateType", value = "查询类型,0:周,1:月", dataTypeClass = String.class, required = false, defaultValue = "0", paramType = "query")
    public R<List<CarActiveStatisticsVo>> carActiveStatistics(@RequestParam(value = "dateType", required = false, defaultValue = "0") Integer dateType) {
        return R.success(carManageService.carActiveStatistics(dateType));
    }

    /**
     * 车辆管理详情
     *
     * @param carVim              车辆vin码
     * @param electronicFenceCode 围栏编码
     * @return
     */
    @GetMapping("/carManageDetails")
    @ApiOperation("车辆管理详情")
    @PreAuthorize("@ss.hasPermi('business:carManage')")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carVim", value = "车辆vin码", dataTypeClass = String.class, required = true, paramType = "query"),
            @ApiImplicitParam(name = "electronicFenceCode", value = "围栏编码", dataTypeClass = String.class, required = false, paramType = "query"),
            @ApiImplicitParam(name = "taskCode", value = "任务编码", dataTypeClass = String.class, required = true, paramType = "query"),
            @ApiImplicitParam(name = "queryTime", value = "查询时间,yyyy-MM-dd HH:mm:ss", dataTypeClass = LocalDateTime.class, required = true, paramType = "query")
    })
    public R<CarManageDetailsVo> carManageDetails(@RequestParam(value = "carVim") String carVim,
                                                  @RequestParam(value = "electronicFenceCode", required = false) String electronicFenceCode,
                                                  @RequestParam(value = "taskCode") String taskCode,
                                                  @RequestParam(value = "queryTime") LocalDateTime queryTime) {
        return R.success(carManageService.carManageDetails(carVim, electronicFenceCode, taskCode, queryTime));
    }


    @GetMapping("/carMangeTasks")
    @ApiOperation("车辆查询采集任务详情")
    @PreAuthorize("@ss.hasPermi('business:carManage')")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carVim", value = "车辆vin码", dataTypeClass = String.class, required = true, paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间 yyyy-MM-dd HH:mm:ss", dataTypeClass = LocalDateTime.class, defaultValue = "", required = false, paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间 yyyy-MM-dd HH:mm:ss", dataTypeClass = LocalDateTime.class, defaultValue = "", required = false, paramType = "query"),
    })
    public R<List<CarManageTasksVo>> carManageTasks(@RequestParam(value = "carVim") String carVim,
                                                    @RequestParam(value = "startTime", required = false, defaultValue = "") LocalDateTime startTime,
                                                    @RequestParam(value = "endTime", required = false, defaultValue = "") LocalDateTime endTime) {
        return R.success(carManageService.carManageTasks(carVim, startTime, endTime));
    }
}
