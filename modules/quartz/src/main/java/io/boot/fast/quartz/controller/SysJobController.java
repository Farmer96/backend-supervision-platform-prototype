//package io.boot.fast.quartz.controller;
//
//import io.boot.fast.common.annotation.Log;
//import io.boot.fast.common.constant.Constants;
//import io.boot.fast.framework.web.controller.BaseController;
//import io.boot.fast.common.domain.R;
//import io.boot.fast.common.domain.page.PageResult;
//import io.boot.fast.common.enums.BusinessType;
//import io.boot.fast.common.exception.job.TaskException;
//import io.boot.fast.common.utils.StringUtils;
//import io.boot.fast.common.utils.poi.ExcelUtil;
//import io.boot.fast.quartz.domain.SysJob;
//import io.boot.fast.quartz.service.ISysJobService;
//import io.boot.fast.quartz.util.CronUtils;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import org.quartz.SchedulerException;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
///**
// * 调度任务信息操作处理
// *
// * @author admin
// */
//@RestController
//@RequestMapping("/monitor/job")
//@Api(tags = "任务调度")
//public class SysJobController extends BaseController {
//    @Autowired
//    private ISysJobService jobService;
//
//    /**
//     * 查询定时任务列表
//     */
//    //@PreAuthorize("@ss.hasPermi('monitor:job:list')")
//    @GetMapping("/list")
//    @ApiOperation("查询定时任务列表")
//    public R<PageResult<SysJob>> list(SysJob sysJob) {
//        startPage();
//        List<SysJob> list = jobService.selectJobList(sysJob);
//        return toPage(list);
//    }
//
//    /**
//     * 导出定时任务列表
//     */
//    //@PreAuthorize("@ss.hasPermi('monitor:job:export')")
//    @Log(title = "定时任务", businessType = BusinessType.EXPORT)
//    @GetMapping("/export")
//    @ApiOperation("导出定时任务列表")
//    public R<String> export(SysJob sysJob) {
//        List<SysJob> list = jobService.selectJobList(sysJob);
//        ExcelUtil<SysJob> util = new ExcelUtil<SysJob>(SysJob.class);
//        return util.exportExcel(list, "定时任务");
//    }
//
//    /**
//     * 获取定时任务详细信息
//     */
//    //@PreAuthorize("@ss.hasPermi('monitor:job:query')")
//    @GetMapping(value = "/{jobId}")
//    @ApiOperation("获取定时任务详细信息")
//    public R<SysJob> getInfo(@PathVariable("jobId") Long jobId) {
//        return R.success(jobService.selectJobById(jobId));
//    }
//
//    /**
//     * 新增定时任务
//     */
//    //@PreAuthorize("@ss.hasPermi('monitor:job:add')")
//    @Log(title = "定时任务", businessType = BusinessType.INSERT)
//    @PostMapping
//    @ApiOperation("新增定时任务")
//    public R<?> add(@RequestBody SysJob job) throws SchedulerException, TaskException {
//        if (!CronUtils.isValid(job.getCronExpression())) {
//            return R.error("新增任务'" + job.getJobName() + "'失败，Cron表达式不正确");
//        } else if (StringUtils.containsIgnoreCase(job.getInvokeTarget(), Constants.LOOKUP_RMI)) {
//            return R.error("新增任务'" + job.getJobName() + "'失败，目标字符串不允许'rmi://'调用");
//        } else if (StringUtils.containsIgnoreCase(job.getInvokeTarget(), Constants.LOOKUP_LDAP)) {
//            return R.error("新增任务'" + job.getJobName() + "'失败，目标字符串不允许'ldap://'调用");
//        } else if (StringUtils.containsAnyIgnoreCase(job.getInvokeTarget(), new String[]{Constants.HTTP, Constants.HTTPS})) {
//            return R.error("新增任务'" + job.getJobName() + "'失败，目标字符串不允许'http(s)//'调用");
//        } else if (StringUtils.containsAnyIgnoreCase(job.getInvokeTarget(), Constants.JOB_ERROR_STR)) {
//            return R.error("新增任务'" + job.getJobName() + "'失败，目标字符串存在违规");
//        }
//        job.setCreator(getUsername());
//        job.setCreatorId(getUserId());
//        return toResult(jobService.insertJob(job));
//    }
//
//    /**
//     * 修改定时任务
//     */
//    //@PreAuthorize("@ss.hasPermi('monitor:job:edit')")
//    @Log(title = "定时任务", businessType = BusinessType.UPDATE)
//    @PutMapping
//    @ApiOperation("修改定时任务")
//    public R<?> edit(@RequestBody SysJob job) throws SchedulerException, TaskException {
//        if (!CronUtils.isValid(job.getCronExpression())) {
//            return R.error("修改任务'" + job.getJobName() + "'失败，Cron表达式不正确");
//        } else if (StringUtils.containsIgnoreCase(job.getInvokeTarget(), Constants.LOOKUP_RMI)) {
//            return R.error("修改任务'" + job.getJobName() + "'失败，目标字符串不允许'rmi://'调用");
//        } else if (StringUtils.containsIgnoreCase(job.getInvokeTarget(), Constants.LOOKUP_LDAP)) {
//            return R.error("修改任务'" + job.getJobName() + "'失败，目标字符串不允许'ldap://'调用");
//        } else if (StringUtils.containsAnyIgnoreCase(job.getInvokeTarget(), new String[]{Constants.HTTP, Constants.HTTPS})) {
//            return R.error("修改任务'" + job.getJobName() + "'失败，目标字符串不允许'http(s)//'调用");
//        } else if (StringUtils.containsAnyIgnoreCase(job.getInvokeTarget(), Constants.JOB_ERROR_STR)) {
//            return R.error("修改任务'" + job.getJobName() + "'失败，目标字符串存在违规");
//        }
//        job.setUpdater(getUsername());
//        job.setUpdaterId(getUserId());
//        return toResult(jobService.updateJob(job));
//    }
//
//    /**
//     * 定时任务状态修改
//     */
//    //@PreAuthorize("@ss.hasPermi('monitor:job:changeStatus')")
//    @Log(title = "定时任务", businessType = BusinessType.UPDATE)
//    @PutMapping("/changeStatus")
//    @ApiOperation("定时任务状态修改")
//    public R<?> changeStatus(@RequestBody SysJob job) throws SchedulerException {
//        SysJob newJob = jobService.selectJobById(job.getId());
//        newJob.setStatus(job.getStatus());
//        return toResult(jobService.changeStatus(newJob));
//    }
//
//    /**
//     * 定时任务立即执行一次
//     */
//    //@PreAuthorize("@ss.hasPermi('monitor:job:changeStatus')")
//    @Log(title = "定时任务", businessType = BusinessType.UPDATE)
//    @PutMapping("/run")
//    @ApiOperation("定时任务立即执行一次")
//    public R<?> run(@RequestBody SysJob job) throws SchedulerException {
//        jobService.run(job);
//        return R.success();
//    }
//
//    /**
//     * 删除定时任务
//     */
//    //@PreAuthorize("@ss.hasPermi('monitor:job:remove')")
//    @Log(title = "定时任务", businessType = BusinessType.DELETE)
//    @DeleteMapping("/{jobIds}")
//    @ApiOperation("删除定时任务")
//    public R<?> remove(@PathVariable Long[] jobIds) throws SchedulerException, TaskException {
//        jobService.deleteJobByIds(jobIds);
//        return R.success();
//    }
//}
