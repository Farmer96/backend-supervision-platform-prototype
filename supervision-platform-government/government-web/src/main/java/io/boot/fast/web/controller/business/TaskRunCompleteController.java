package io.boot.fast.web.controller.business;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;

import io.boot.fast.api.government.model.req.ElectronicFencePushReq;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.dto.TaskRunCompleteDto;
import io.boot.fast.api.government.TaskRunCompleteApi;
import io.boot.fast.api.government.model.TaskRunCompleteReportBody;
import io.boot.fast.dao.domain.entity.TaskRunCompleteInfo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.ITaskRunCompleteService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@RestController
@Api(tags = "处理任务日志信息表")
@RequestMapping("/business/completeRunInfo")
public class TaskRunCompleteController extends BaseController implements TaskRunCompleteApi {
    @Autowired
    private ITaskRunCompleteService iTaskRunCompleteService;

    @GetMapping("/selectList")
    @ApiOperation("处理任务日志信息表列表接口")
    public R<PageResult<TaskRunCompleteInfo>> selectList(TaskRunCompleteDto taskRunInfoDto) {
        startPage();
        List<TaskRunCompleteInfo> list = iTaskRunCompleteService.selectList(taskRunInfoDto);
        for(TaskRunCompleteInfo item : list)
        {
            item.setCompleteStartTime(item.getCreateTime());
        }
        return toPage(list);
    }

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    @GetMapping("/detailsById")
    @ApiOperation("通过id查询详细信息")
    public R<TaskRunCompleteInfo> detailsById(@RequestParam("id") Long id) {
        return R.success(iTaskRunCompleteService.detailsById(id));
    }

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    @Log(title = "处理任务日志信息表", businessType = OperateType.DELETE)
    @ApiOperation("批量删除数据")
    @DeleteMapping("/{ids}")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        return iTaskRunCompleteService.deleteByIds(ids);
    }

    @Override
    @PostMapping("/taskRunCompletePush")
    @ApiOperation("处理任务日志上传接口")
    public R<Boolean> taskRunCompletePush(@RequestBody TaskRunCompleteReportBody taskrunCompletePushReq) {
        TaskRunCompleteInfo taskCompleteInfo = new TaskRunCompleteInfo();

        BeanUtils.copyProperties(taskrunCompletePushReq,taskCompleteInfo);
        taskCompleteInfo.setCreateTime(LocalDateTime.now());
        taskCompleteInfo.setCompanyId(getCompanyId());
        taskCompleteInfo.setCreatorId(getUserId());
        taskCompleteInfo.setCreator(getUsername());
        R<Boolean> electronicFenceR = iTaskRunCompleteService.taskRunCompletePush(taskCompleteInfo);
        return electronicFenceR;
    }

    /**
     * 新增接口
     *
     * @param taskRunInfo 新增数据
     * @return 结果
     */
    @Log(title = "处理任务日志信息表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口")
    @PostMapping("/insert")
    public R<TaskRunCompleteInfo> insert(@RequestBody @Validated({InsertGroup.class}) TaskRunCompleteInfo taskRunInfo) {
        taskRunInfo.setCreateTime(LocalDateTime.now());
        taskRunInfo.setCreatorId(getUserId());
        taskRunInfo.setCreator(getUsername());
        return iTaskRunCompleteService.insert(taskRunInfo);
    }

    /**
     * 修改接口
     *
     * @param taskRunInfo 删除数据
     * @return 结果
     */
    @Log(title = "采集任务日志信息表", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/update")
    public R<TaskRunCompleteInfo> update(@RequestBody @Validated({UpdateGroup.class}) TaskRunCompleteInfo taskRunInfo) {
        taskRunInfo.setUpdateTime(LocalDateTime.now());
        taskRunInfo.setUpdaterId(getUserId());
        taskRunInfo.setUpdater(getUsername());
        return iTaskRunCompleteService.update(taskRunInfo);
    }



}
