package io.boot.fast.web.controller.business;

import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.geo.CaPoint;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.dao.domain.dto.EventListParam;
import io.boot.fast.dao.domain.vo.EventTaskErrorVo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.domain.vo.event.EvenDetailVo;
import io.boot.fast.services.domain.vo.event.EventCountVo;
import io.boot.fast.services.domain.vo.event.EventListVo;
import io.boot.fast.services.domain.vo.event.StatisticsEventVo;
import io.boot.fast.services.facade.EventFacade;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author qq
 */
@RestController
@RequestMapping("/business/event")
@Api(tags = "异常事件")
public class EventController extends BaseController {

    @Resource
    private EventFacade eventFacade;


    @GetMapping("/count")
    @ApiOperation("异常统计")
    @PreAuthorize("@ss.hasPermi('business:event')")
    public R<EventCountVo> countEvent() {
        return R.success(eventFacade.countEvent());
    }

    @GetMapping("/statistics")
    @ApiOperation("异常记录")
    @PreAuthorize("@ss.hasPermi('business:event')")
    @ApiImplicitParam(name = "year", value = "年份", dataTypeClass = Integer.class, paramType = "query")
    public R<StatisticsEventVo> statisticsEvent(Integer year) {
        return R.success(eventFacade.statisticsEvent(year));
    }

    @GetMapping("/list")
    @ApiOperation("异常列表")
    @PreAuthorize("@ss.hasPermi('business:event')")
    public R<PageResult<EventListVo>> listEvent(EventListParam param) {
        startPage();
        return R.success(eventFacade.listEvent(param,getLoginUser()));
    }

    @GetMapping("/detail")
    @ApiOperation("异常详情")
    @PreAuthorize("@ss.hasPermi('business:event')")
    @ApiImplicitParam(name = "id", value = "日志id", dataTypeClass = Long.class, paramType = "query")
    public R<EvenDetailVo> detailEvent(Long id) {
        return R.success(eventFacade.detailEvent(id));
    }

    @GetMapping("/detailByErrorCode")
    @ApiOperation("根据code获取异常详情")
    @PreAuthorize("@ss.hasPermi('business:event')")
    @ApiImplicitParam(name = "taskErrorCode", value = "日志taskErrorCode", dataTypeClass = String.class, paramType = "query")
    public R<EvenDetailVo> detailEvent(String taskErrorCode) {
        return R.success(eventFacade.detailEventByErrorCode(taskErrorCode));
    }

    @GetMapping("/geo")
    @ApiOperation("异常日志轨迹")
    @ApiImplicitParam(name = "id", value = "日志id", dataTypeClass = Long.class, paramType = "query")
    public R<List<CaPoint>> geoEvent(Long id) {
        return R.success(eventFacade.geoEvent(id));
    }

    @GetMapping("/getTaskErrorTextList")
    @ApiOperation("获取异常原因列表去重数据")
    @PreAuthorize("@ss.hasPermi('business:event')")
    public R<List<EventTaskErrorVo>> getTaskErrorTextList() {
        return eventFacade.getTaskErrorTextList();
    }

//    @PostMapping("/appeal/agree")
//    @ApiOperation("申述通过")
//    @ApiImplicitParam(name = "id", value = "日志id", dataTypeClass = Long.class, paramType = "query")
//    public R<?> agree(Long id) {
//        eventFacade.agreeAppeal(id);
//        return R.success();
//    }
//
//    @PostMapping("/appeal/reject")
//    @ApiOperation("申述驳回")
//    @ApiImplicitParams({
//            @ApiImplicitParam(name = "id", value = "日志id", dataTypeClass = Long.class, paramType = "query"),
//            @ApiImplicitParam(name = "reason", value = "驳回原因", dataTypeClass = String.class, paramType = "query"),
//    })
//    public R<?> reject(Long id, String reason) {
//        eventFacade.rejectAppeal(id, reason);
//        return R.success();
//    }

}
