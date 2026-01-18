package io.boot.fast.web.controller.business;

import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.geo.CaPoint;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.dao.domain.dto.SupervisionListParam;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.domain.vo.supervision.*;
import io.boot.fast.services.facade.SupervisionFacade;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * @author qq
 */
@RestController
@RequestMapping("/business/supervision")
@Api(tags = "监管报表")
public class SupervisionController extends BaseController {

    @Resource
    private SupervisionFacade supervisionFacade;

    @GetMapping("/overview")
    @ApiOperation("记录统计")
    @PreAuthorize("@ss.hasPermi('business:supervision')")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "start", value = "开始时间 yyyy-MM-dd HH:mm:ss", dataTypeClass = LocalDateTime.class, paramType = "query"),
            @ApiImplicitParam(name = "end", value = "结束时间 yyyy-MM-dd HH:mm:ss", dataTypeClass = LocalDateTime.class, paramType = "query"),
    })
    public R<StatisticsOverviewVo> statisticsOverview(LocalDateTime start, LocalDateTime end) {
        return R.success(supervisionFacade.statisticsOverview(start, end));
    }

    @GetMapping("/compliance")
    @ApiOperation("监管环节")
    @PreAuthorize("@ss.hasPermi('business:supervision')")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "start", value = "开始时间 yyyy-MM-dd HH:mm:ss", dataTypeClass = LocalDateTime.class, paramType = "query"),
            @ApiImplicitParam(name = "end", value = "结束时间 yyyy-MM-dd HH:mm:ss", dataTypeClass = LocalDateTime.class, paramType = "query"),
    })
    public R<StatisticsComplianceVo> statisticsCompliance(LocalDateTime start, LocalDateTime end) {
        return R.success(supervisionFacade.statisticsCompliance(start, end));
    }

    @GetMapping("/process")
    @ApiOperation("处理记录")
    @PreAuthorize("@ss.hasPermi('business:supervision')")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "businessType", value = "处理环节，business_type字典", dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "start", value = "开始时间 yyyy-MM-dd HH:mm:ss", dataTypeClass = LocalDateTime.class, paramType = "query"),
            @ApiImplicitParam(name = "end", value = "结束时间 yyyy-MM-dd HH:mm:ss", dataTypeClass = LocalDateTime.class, paramType = "query"),
    })
    public R<Map<String, Object>> statisticsProcess(String businessType, LocalDateTime start, LocalDateTime end) {
        return R.success(supervisionFacade.statisticsProcess(businessType, start, end));
    }

    @GetMapping("/process-new")
    @ApiOperation("异常处理情况")
    @PreAuthorize("@ss.hasPermi('business:supervision')")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "businessType", value = "处理环节，business_type字典", dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "dateType", value = "时间维度，0:周,1:月", dataTypeClass = String.class, allowableValues = "0,1", paramType = "query"),
    })
    public R<StatisticsProcessNewVo> statisticsProcessNew(String businessType, String dateType) {
        return R.success(supervisionFacade.statisticsProcessNew(businessType, dateType));
    }

    @GetMapping("/list")
    @ApiOperation("监管一级列表")
    @PreAuthorize("@ss.hasPermi('business:supervision')")
    public R<PageResult<ListSupervisionGroupByVo>> list(SupervisionListParam param) {
        startPage();
        return R.success(supervisionFacade.listSupervision(param));
    }

    @GetMapping("/listByCode")
    @ApiOperation("监管二级列表")
    @PreAuthorize("@ss.hasPermi('business:supervision')")
    public R<PageResult<ListSupervisionVo>> listByCode(SupervisionListParam param) {
        startPage();
        return R.success(supervisionFacade.listSupervisionByCode(param));
    }

    @GetMapping("/getCarVimByTaskCode")
    @ApiOperation("根据任务查询车辆")
    @PreAuthorize("@ss.hasPermi('business:supervision')")
    public R<List<Map<String,Object>>> getCarVimByTaskCode(String taskCode) {
        return R.success(supervisionFacade.getCarVimByTaskCode(taskCode));
    }

    @GetMapping("/list/{taskCode}/car")
    @ApiOperation("监管列表-车辆列表")
    @PreAuthorize("@ss.hasPermi('business:supervision')")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "taskCode", value = "任务子类id", dataTypeClass = Long.class, paramType = "path", required = true),
            @ApiImplicitParam(name = "carType", value = "车辆类型（保留参数，暂时无用）", dataTypeClass = String.class, paramType = "query"),
    })
    public R<PageResult<String>> carList(@PathVariable("taskCode") String taskCode, String carType) {
        startPage();
        return R.success(supervisionFacade.carList(taskCode, carType));
    }

    @GetMapping("/list/{taskCode}/detail")
    @ApiOperation("监管列表-日志详情")
    @PreAuthorize("@ss.hasPermi('business:supervision')")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "taskCode", value = "任务Code", dataTypeClass = Long.class, paramType = "path", required = true),
            @ApiImplicitParam(name = "vin", value = "车架号", dataTypeClass = String.class, paramType = "query", required = true),
    })
    public R<ListSupervisionDetailVo> listDetail(@PathVariable("taskCode") String taskCode, @RequestParam String vin) {
        return R.success(supervisionFacade.listDetail(taskCode, vin));
    }

    @GetMapping("/list/{taskCode}/record")
    @ApiOperation("监管列表-采集日志-任务号")
    @PreAuthorize("@ss.hasPermi('business:supervision')")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "taskCode", value = "任务Code", dataTypeClass = Long.class, paramType = "path", required = true),
            @ApiImplicitParam(name = "vin", value = "车架号", dataTypeClass = String.class, paramType = "query"),
    })
    public R<PageResult<ListSupervisionRecordVo>> recordList(@PathVariable("taskCode") String taskCode, String vin) {
        startPage();
        //这里进行修改，只查询采集日志的数据
        return R.success(supervisionFacade.recordListByID(taskCode));
    }

    @GetMapping("/list/record/geo")
    @ApiOperation("监管列表-日志列表-轨迹")
    @PreAuthorize("@ss.hasPermi('business:supervision')")
    @ApiImplicitParam(name = "recordId", value = "日志id", dataTypeClass = Long.class, paramType = "query")
    public R<List<CaPoint>> recordGeo(Long recordId) {
        return R.success(supervisionFacade.recordGeo(recordId));
    }
}
