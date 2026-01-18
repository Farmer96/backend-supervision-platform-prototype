package io.boot.fast.web.controller.business;

import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.geo.CaPoint;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.dao.domain.vo.StatisticsComplianceVo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.domain.vo.supervision.ListSupervisionDetailVo;
import io.boot.fast.services.domain.vo.supervision.ListSupervisionRecordVo;
import io.boot.fast.services.facade.SupervisionFacade;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author qq
 */
@RestController
@RequestMapping("/business/supervision")
@Api(tags = "监管报表")
public class SupervisionController extends BaseController {

    @Resource
    private SupervisionFacade supervisionFacade;

    @GetMapping("/list/{taskCode}/car")
    @ApiOperation("监管列表-车辆列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "taskCode", value = "任务Code", dataTypeClass = Long.class, paramType = "path", required = true),
            @ApiImplicitParam(name = "carType", value = "车辆类型（保留参数，暂时无用）", dataTypeClass = String.class, paramType = "query"),
    })
    public R<PageResult<String>> carList(@PathVariable("taskCode") String taskCode, String carType) {
        startPage();
        return R.success(supervisionFacade.carList(taskCode, carType));
    }

    @GetMapping("/list/{taskCode}/detail")
    @ApiOperation("监管列表-日志详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "taskCode", value = "任务Code", dataTypeClass = Long.class, paramType = "path", required = true),
            @ApiImplicitParam(name = "vin", value = "车架号", dataTypeClass = String.class, paramType = "query"),
    })
    public R<ListSupervisionDetailVo> listDetail(@PathVariable("taskCode") String taskCode, String vin) {
        return R.success(supervisionFacade.listDetail(taskCode, vin));
    }

    @GetMapping("/list/{taskCode}/record")
    @ApiOperation("监管列表-日志列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "taskCode", value = "任务子类id", dataTypeClass = Long.class, paramType = "path", required = true),
            @ApiImplicitParam(name = "vin", value = "车架号", dataTypeClass = String.class, paramType = "query"),
    })
    public R<PageResult<ListSupervisionRecordVo>> recordList(@PathVariable("taskCode") String taskCode, String vin) {
        startPage();
        return R.success(supervisionFacade.recordList(taskCode, vin));
    }

    @GetMapping("/list/record/geo")
    @ApiOperation("监管列表-日志列表-轨迹")
    @ApiImplicitParam(name = "recordId", value = "日志id", dataTypeClass = Long.class, paramType = "query")
    public R<List<CaPoint>> recordGeo(Long recordId) {
        return R.success(supervisionFacade.recordGeo(recordId));
    }

    @GetMapping("/compliance")
    @ApiOperation("监管环节")
    @ApiImplicitParams({
            @ApiImplicitParam(name="companyid",value="公司ID",dataTypeClass = Long.class,paramType = "query"),
            @ApiImplicitParam(name="taskCode",value="任务编码",dataTypeClass = String.class,paramType = "query"),
            @ApiImplicitParam(name = "start", value = "开始时间 yyyy-MM-dd HH:mm:ss", dataTypeClass = LocalDateTime.class, paramType = "query"),
            @ApiImplicitParam(name = "end", value = "结束时间 yyyy-MM-dd HH:mm:ss", dataTypeClass = LocalDateTime.class, paramType = "query"),
    })
    public R<StatisticsComplianceVo> statisticsCompliance(Long companyid,String taskCode,LocalDateTime start, LocalDateTime end) {
        return R.success(supervisionFacade.statisticsCompliance(companyid,taskCode,start, end));
    }
}
