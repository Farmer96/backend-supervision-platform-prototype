package io.boot.fast.web.controller.business;

import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.dto.StatisticsDataDto;
import io.boot.fast.dao.domain.entity.TaskSon;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.ITaskSonService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@Api(tags = "任务子表")
@RequestMapping("/business/taskSon")
public class TaskSonController extends BaseController {

    @Autowired
    private ITaskSonService iTaskSonService;

    /**
     * 分页查询任务子表列表
     *
     * @return
     */
    @GetMapping("/selectList")
    @ApiOperation("任务数据列表接口")
    public R<PageResult<TaskSon>> selectList(TaskSon taskSon) {
        startPage();
        List<TaskSon> list = iTaskSonService.selectList(taskSon);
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
    public R<TaskSon> detailsById(@RequestParam("id") Long id) {
        return R.success(iTaskSonService.detailsById(id));
    }

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    @Log(title = "任务子表", businessType = OperateType.DELETE)
    @ApiOperation("批量删除数据")
    @DeleteMapping("/{ids}")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        return iTaskSonService.deleteByIds(ids);
    }

    /**
     * 新增接口
     *
     * @param taskSon 新增数据
     * @return 结果
     */
    @Log(title = "任务子表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口")
    @PostMapping("/insert")
    public R<Void> insert(@RequestBody @Validated({InsertGroup.class}) TaskSon taskSon) {
        taskSon.setCreateTime(LocalDateTime.now());
        taskSon.setCreatorId(getUserId());
        taskSon.setCreator(getUsername());
        return iTaskSonService.insert(taskSon);
    }

    /**
     * 修改接口
     *
     * @param taskSon 删除数据
     * @return 结果
     */
    @Log(title = "任务子表", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/update")
    public R<Void> update(@RequestBody @Validated({UpdateGroup.class}) TaskSon taskSon) {
        taskSon.setUpdateTime(LocalDateTime.now());
        taskSon.setUpdaterId(getUserId());
        taskSon.setUpdater(getUsername());
        return iTaskSonService.update(taskSon);
    }
}
