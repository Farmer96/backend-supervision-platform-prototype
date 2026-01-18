package io.boot.fast.web.controller.business;

import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.entity.TaskFence;
import io.boot.fast.file.domain.FileVo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.ITaskFenceService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@Api(tags = "任务围栏表")
@RequestMapping("/business/taskFence")
public class TaskFenceController extends BaseController {

    @Autowired
    private ITaskFenceService iTaskFenceService;

    /**
     * 分页查询任务子表列表
     *
     * @return
     */
    @GetMapping("/selectList")
    @ApiOperation("任务数据列表接口")
    public R<PageResult<TaskFence>> selectList(TaskFence taskFence) {
        startPage();
        List<TaskFence> list = iTaskFenceService.selectList(taskFence);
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
    public R<TaskFence> detailsById(@RequestParam("id") Long id) {
        return R.success(iTaskFenceService.detailsById(id));
    }

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    @Log(title = "任务围栏表", businessType = OperateType.DELETE)
    @ApiOperation("批量删除数据")
    @DeleteMapping("/{ids}")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        return iTaskFenceService.deleteByIds(ids);
    }

    /**
     * 新增接口
     *
     * @param taskFence 新增数据
     * @return 结果
     */
    @Log(title = "任务围栏表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口")
    @PostMapping("/insert")
    public R<Void> insert(@RequestBody  @Validated({InsertGroup.class}) TaskFence taskFence) {
        taskFence.setCreateTime(LocalDateTime.now());
        taskFence.setCreatorId(getUserId());
        taskFence.setCreator(getUsername());
        return iTaskFenceService.insert(taskFence);
    }

    /**
     * 修改接口
     *
     * @param taskFence 删除数据
     * @return 结果
     */
    @Log(title = "任务围栏表", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/update")
    public R<Void> update(@RequestBody @Validated({UpdateGroup.class}) TaskFence taskFence) {
        taskFence.setUpdateTime(LocalDateTime.now());
        taskFence.setUpdaterId(getUserId());
        taskFence.setUpdater(getUsername());
        return iTaskFenceService.update(taskFence);
    }

    /**
     * 导出接口
     *
     * @param taskFence 条件数据
     * @return 结果
     */
    @Log(title = "任务围栏表", businessType = OperateType.EXPORT)
    @ApiOperation("导出接口")
    @PostMapping("/export")
    public R<FileVo> export(@RequestBody TaskFence taskFence) {
        if (taskFence.getTaskId() == null) {
            return R.error("任务ID不能为空");
        }
        if (StringUtils.isBlank(taskFence.getFileType())) {
            return R.error("导出文件类型不能为空");
        }
        return iTaskFenceService.export(taskFence, null, null);
    }
}
