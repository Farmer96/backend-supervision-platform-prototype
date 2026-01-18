package io.boot.fast.web.controller.business;

import io.boot.fast.api.government.TaskErrorFeedbackApi;
import io.boot.fast.api.government.model.res.TaskErrorFeedbackRes;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.entity.TaskErrorBase;
import io.boot.fast.dao.domain.entity.TaskErrorFeedback;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.domain.vo.event.EventListVo;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.ITaskErrorBaseService;
import io.boot.fast.services.service.ITaskErrorFeedbackService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@Api(tags = "问题反馈表")
@RequestMapping("/business/taskErrorFeedback")
public class TaskErrorFeedbackController extends BaseController implements TaskErrorFeedbackApi {
    @Autowired
    private ITaskErrorFeedbackService taskErrorFeedbackService;

    @Autowired
    private ITaskErrorBaseService iTaskErrorBaseService;

    @Autowired
    private ICompanyInfoService iCompanyInfoService;

    @PostMapping("/problemFeedback")
    @ApiOperation("问题反馈")
    @PreAuthorize("@ss.hasPermi('business:taskErrorFeedback')")
    public R<?> problemFeedback(@RequestBody TaskErrorFeedbackRes res) {
        TaskErrorFeedback taskErrorFeedback = new TaskErrorFeedback();
        BeanUtils.copyProperties(res, taskErrorFeedback);
        taskErrorFeedback.setCreateTime(LocalDateTime.now());
        taskErrorFeedback.setUpdateTime(LocalDateTime.now());
        taskErrorFeedback.setFeedbackStatus("反馈成功");
        taskErrorFeedback.setReportStatus(0);
        taskErrorFeedback.setProcessStatus(0);
        CompanyInfo companyInfo = iCompanyInfoService.getCompanyInfo();
        taskErrorFeedback.setCompanyId(companyInfo.getId());
        taskErrorFeedback.setCompanyName(companyInfo.getCompanyName());
        TaskErrorBase taskErrorBase = iTaskErrorBaseService.getById(res.getTaskErrorId());
        taskErrorBase.setIsFeedBack(res.getExceptionType());
        iTaskErrorBaseService.update(taskErrorBase);

        taskErrorFeedbackService.insert(taskErrorFeedback);
        return R.success();
    }

    /**
     * 问题反馈列表查询
     */
    @Override
    @PostMapping("/list")
    @ApiOperation("问题反馈列表查询")
    public R<PageResult<TaskErrorFeedbackRes>> list(TaskErrorFeedbackRes res) {
        startPage();
        List<TaskErrorFeedbackRes> list = taskErrorFeedbackService.selectList(res);
        return toPage(list);
    }

    /**
     * 根据ID查询详情
     */
    @Override
    @GetMapping("/detailsById")
    @ApiOperation("根据ID查询详情")
    public R<TaskErrorFeedbackRes> detailsById(@RequestParam("id") Long id) {
        TaskErrorFeedback taskErrorFeedback = taskErrorFeedbackService.detailsById(id);
        TaskErrorFeedbackRes res = new TaskErrorFeedbackRes();
        BeanUtils.copyProperties(taskErrorFeedback, res);
        return R.success();
    }

    /**
     * 新增问题反馈
     */
    @Log(title = "问题反馈管理", businessType = OperateType.INSERT)
    @PostMapping("/add")
    @ApiOperation("新增问题反馈")
    @PreAuthorize("@ss.hasPermi('business:taskErrorFeedback')")
    public R<TaskErrorFeedbackRes> add(@RequestBody @Validated({InsertGroup.class}) TaskErrorFeedbackRes taskErrorFeedbackRes) {
        TaskErrorFeedback taskErrorFeedback = new TaskErrorFeedback();
        BeanUtils.copyProperties(taskErrorFeedbackRes, taskErrorFeedback);
        taskErrorFeedback.setCreateTime(LocalDateTime.now());
        taskErrorFeedback.setCreatorId(getUserId());
        taskErrorFeedback.setCreator(getUsername());
        return taskErrorFeedbackService.insert(taskErrorFeedback);
    }

    /**
     * 修改问题反馈
     */
    @Override
    @Log(title = "问题反馈管理", businessType = OperateType.UPDATE)
    @PostMapping("/update")
    @ApiOperation("修改问题反馈")
    public R<TaskErrorFeedbackRes> update(@RequestBody @Validated({UpdateGroup.class}) TaskErrorFeedbackRes taskErrorFeedbackRes) {
        TaskErrorFeedback taskErrorFeedback = new TaskErrorFeedback();
        BeanUtils.copyProperties(taskErrorFeedbackRes, taskErrorFeedback);
        taskErrorFeedback.setUpdateTime(LocalDateTime.now());
        taskErrorFeedback.setUpdaterId(getUserId());
        taskErrorFeedback.setUpdater(getUsername());
        return taskErrorFeedbackService.update(taskErrorFeedback);
    }

    /**
     * 批量删除问题反馈
     */
    @Log(title = "问题反馈管理", businessType = OperateType.DELETE)
    @DeleteMapping("/{ids}")
    @ApiOperation("批量删除问题反馈")
    @PreAuthorize("@ss.hasPermi('business:taskErrorFeedback')")
    public R<Void> delete(@PathVariable("ids") Long[] ids) {
        return taskErrorFeedbackService.deleteByIds(ids);
    }

}
