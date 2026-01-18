package io.boot.fast.web.controller.business;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;

import io.boot.fast.api.government.TaskRunTransApi;
import io.boot.fast.api.government.model.TaskRunCompleteReportBody;
import io.boot.fast.api.government.model.TaskRunTransReportBody;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.dto.TaskRunTransDto;
import io.boot.fast.dao.domain.entity.TaskRunTransInfo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.ITaskRunTransService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@RestController
@Api(tags = "传输任务日志信息表")
@RequestMapping("/business/transRunInfo")
public class TaskRunTransController extends BaseController implements TaskRunTransApi{


    @Autowired
    private ITaskRunTransService iTaskRunTransService;

    @GetMapping("/selectList")
    @ApiOperation("传输任务日志信息表列表接口")
    public R<PageResult<TaskRunTransInfo>> selectList(TaskRunTransDto taskRunInfoDto) {
        startPage();
        List<TaskRunTransInfo> list = iTaskRunTransService.selectList(taskRunInfoDto);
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
    public R<TaskRunTransInfo> detailsById(@RequestParam("id") Long id) {
        return R.success(iTaskRunTransService.detailsById(id));
    }

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    @Log(title = "传输任务日志信息表", businessType = OperateType.DELETE)
    @ApiOperation("批量删除数据")
    @DeleteMapping("/{ids}")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        return iTaskRunTransService.deleteByIds(ids);
    }

    @Override
    @PostMapping("/taskRunTransPush")
    @ApiOperation("传输任务日志上传接口")
    public R<Boolean> taskRunTransPush(@RequestBody TaskRunTransReportBody taskrunTransPushReq) {
        TaskRunTransInfo taskCompleteInfo = new TaskRunTransInfo();

        BeanUtils.copyProperties(taskrunTransPushReq,taskCompleteInfo);
        taskCompleteInfo.setCreateTime(LocalDateTime.now());
        taskCompleteInfo.setCompanyId(getCompanyId());
        taskCompleteInfo.setCreatorId(getUserId());
        taskCompleteInfo.setCreator(getUsername());
        R<Boolean> electronicFenceR = iTaskRunTransService.taskRunCompletePush(taskCompleteInfo);
        return electronicFenceR;
    }

    /**
     * 新增接口
     *
     * @param taskRunInfo 新增数据
     * @return 结果
     */
    @Log(title = "传输任务日志信息表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口")
    @PostMapping("/insert")
    public R<TaskRunTransInfo> insert(@RequestBody @Validated({InsertGroup.class}) TaskRunTransInfo taskRunInfo) {
        taskRunInfo.setCreateTime(LocalDateTime.now());
        taskRunInfo.setCreatorId(getUserId());
        taskRunInfo.setCreator(getUsername());
        return iTaskRunTransService.insert(taskRunInfo);
    }

    /**
     * 修改接口
     *
     * @param taskRunInfo 删除数据
     * @return 结果
     */
    @Log(title = "传输任务日志信息表", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/update")
    public R<TaskRunTransInfo> update(@RequestBody @Validated({UpdateGroup.class}) TaskRunTransInfo taskRunInfo) {
        taskRunInfo.setUpdateTime(LocalDateTime.now());
        taskRunInfo.setUpdaterId(getUserId());
        taskRunInfo.setUpdater(getUsername());
        return iTaskRunTransService.update(taskRunInfo);
    }

}
