//package io.boot.fast.quartz.controller;
//
//import io.boot.fast.common.annotation.Log;
//import io.boot.fast.framework.web.controller.BaseController;
//import io.boot.fast.common.domain.R;
//import io.boot.fast.common.domain.page.PageResult;
//import io.boot.fast.common.enums.BusinessType;
//import io.boot.fast.common.utils.poi.ExcelUtil;
//import io.boot.fast.quartz.domain.SysJobLog;
//import io.boot.fast.quartz.service.ISysJobLogService;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
///**
// * 调度日志操作处理
// *
// * @author admin
// */
//@RestController
//@RequestMapping("/monitor/jobLog")
//@Api(tags = "任务调度日志")
//public class SysJobLogController extends BaseController {
//    @Autowired
//    private ISysJobLogService jobLogService;
//
//    /**
//     * 查询定时任务调度日志列表
//     */
//    //@PreAuthorize("@ss.hasPermi('monitor:job:list')")
//    @GetMapping("/list")
//    @ApiOperation("查询定时任务调度日志列表")
//    public R<PageResult<SysJobLog>> list(SysJobLog sysJobLog) {
//        startPage();
//        List<SysJobLog> list = jobLogService.selectJobLogList(sysJobLog);
//        return toPage(list);
//    }
//
//    /**
//     * 导出定时任务调度日志列表
//     */
//    //@PreAuthorize("@ss.hasPermi('monitor:job:export')")
//    @Log(title = "任务调度日志", businessType = BusinessType.EXPORT)
//    @GetMapping("/export")
//    @ApiOperation("导出定时任务调度日志列表")
//    public R<String> export(SysJobLog sysJobLog) {
//        List<SysJobLog> list = jobLogService.selectJobLogList(sysJobLog);
//        ExcelUtil<SysJobLog> util = new ExcelUtil<SysJobLog>(SysJobLog.class);
//        return util.exportExcel(list, "调度日志");
//    }
//
//    /**
//     * 根据调度编号获取详细信息
//     */
//    //@PreAuthorize("@ss.hasPermi('monitor:job:query')")
//    @GetMapping(value = "/{configId}")
//    @ApiOperation("根据调度编号获取详细信息")
//    public R<SysJobLog> getInfo(@PathVariable Long jobLogId) {
//        return R.success(jobLogService.selectJobLogById(jobLogId));
//    }
//
//
//    /**
//     * 删除定时任务调度日志
//     */
//    //@PreAuthorize("@ss.hasPermi('monitor:job:remove')")
//    @Log(title = "定时任务调度日志", businessType = BusinessType.DELETE)
//    @DeleteMapping("/{jobLogIds}")
//    @ApiOperation("删除定时任务调度日志")
//    public R<?> remove(@PathVariable Long[] jobLogIds) {
//        return toResult(jobLogService.deleteJobLogByIds(jobLogIds));
//    }
//
//    /**
//     * 清空定时任务调度日志
//     */
//    //@PreAuthorize("@ss.hasPermi('monitor:job:remove')")
//    @Log(title = "调度日志", businessType = BusinessType.CLEAN)
//    @DeleteMapping("/clean")
//    @ApiOperation("清空定时任务调度日志")
//    public R<?> clean() {
//        jobLogService.cleanJobLog();
//        return R.success();
//    }
//}
