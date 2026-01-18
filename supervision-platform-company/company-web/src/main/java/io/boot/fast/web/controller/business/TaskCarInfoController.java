package io.boot.fast.web.controller.business;

import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.entity.TaskCarInfo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.ITaskCarInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@Api(tags = "任务车辆表")
@RequestMapping("/business/taskCarInfo")
public class TaskCarInfoController extends BaseController {

    @Autowired
    private ITaskCarInfoService iTaskCarInfoService;

    /**
     * 分页查询任务子表列表
     *
     * @return
     */
    @GetMapping("/selectList")
    @ApiOperation("任务数据列表接口")
    @PreAuthorize("@ss.hasPermi('business:taskCarInfo')")
    public R<PageResult<TaskCarInfo>> selectList(TaskCarInfo taskCarInfo) {
        startPage();
        List<TaskCarInfo> list = iTaskCarInfoService.selectList(taskCarInfo);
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
    @PreAuthorize("@ss.hasPermi('business:taskCarInfo')")
    public R<TaskCarInfo> detailsById(@RequestParam("id") Long id) {
        return R.success(iTaskCarInfoService.detailsById(id));
    }

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    @Log(title = "任务车辆表", businessType = OperateType.DELETE)
    @ApiOperation("批量删除数据")
    @PreAuthorize("@ss.hasPermi('business:taskCarInfo')")
    @DeleteMapping("/{ids}")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        return iTaskCarInfoService.deleteByIds(ids);
    }

    /**
     * 新增接口
     *
     * @param taskCarInfo 新增数据
     * @return 结果
     */
    @Log(title = "任务车辆表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口")
    @PostMapping("/insert")
    @PreAuthorize("@ss.hasPermi('business:taskCarInfo')")
    public R<Void> insert(@RequestBody  @Validated({InsertGroup.class}) TaskCarInfo taskCarInfo) {
        taskCarInfo.setCreateTime(LocalDateTime.now());
        taskCarInfo.setCreatorId(getUserId());
        taskCarInfo.setCreator(getUsername());
        return iTaskCarInfoService.insert(taskCarInfo);
    }

    /**
     * 修改接口
     *
     * @param taskCarInfo 删除数据
     * @return 结果
     */
    @Log(title = "任务车辆表", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/update")
    @PreAuthorize("@ss.hasPermi('business:taskCarInfo')")
    public R<Void> update(@RequestBody @Validated({UpdateGroup.class}) TaskCarInfo taskCarInfo) {
        taskCarInfo.setUpdateTime(LocalDateTime.now());
        taskCarInfo.setUpdaterId(getUserId());
        taskCarInfo.setUpdater(getUsername());
        return iTaskCarInfoService.update(taskCarInfo);
    }
}
