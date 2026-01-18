package io.boot.fast.web.controller.business;

import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.dto.TaskRunInfoDto;
import io.boot.fast.dao.domain.entity.TaskRunInfo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.ITaskRunInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@Api(tags = "采集任务日志信息表")
@RequestMapping("/business/taskRunInfo")
public class TaskRunInfoController extends BaseController {

    @Autowired
    private ITaskRunInfoService iTaskRunInfoService;

    /**
     * 采集任务日志信息表列表
     *
     * @return
     */
    @GetMapping("/selectList")
    @ApiOperation("采集任务日志信息表列表接口")
    public R<PageResult<TaskRunInfo>> selectList(TaskRunInfoDto taskRunInfoDto) {
        startPage();
        List<TaskRunInfo> list = iTaskRunInfoService.selectList(taskRunInfoDto);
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
    public R<TaskRunInfo> detailsById(@RequestParam("id") Long id) {
        return R.success(iTaskRunInfoService.detailsById(id));
    }

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    @Log(title = "采集任务日志信息表", businessType = OperateType.DELETE)
    @ApiOperation("批量删除数据")
    @DeleteMapping("/{ids}")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        return iTaskRunInfoService.deleteByIds(ids);
    }

    /**
     * 新增接口
     *
     * @param taskRunInfo 新增数据
     * @return 结果
     */
    @Log(title = "采集任务日志信息表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口")
    @PostMapping("/insert")
    public R<TaskRunInfo> insert(@RequestBody @Validated({InsertGroup.class}) TaskRunInfo taskRunInfo) {
        taskRunInfo.setCreateTime(LocalDateTime.now());
        taskRunInfo.setCreatorId(getUserId());
        taskRunInfo.setCreator(getUsername());
        return iTaskRunInfoService.insert(taskRunInfo);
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
    public R<TaskRunInfo> update(@RequestBody @Validated({UpdateGroup.class}) TaskRunInfo taskRunInfo) {
        taskRunInfo.setUpdateTime(LocalDateTime.now());
        taskRunInfo.setUpdaterId(getUserId());
        taskRunInfo.setUpdater(getUsername());
        return iTaskRunInfoService.update(taskRunInfo);
    }
}
