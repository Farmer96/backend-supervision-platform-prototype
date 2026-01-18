package io.boot.fast.web.controller.business;

import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.entity.TaskErrorBase;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.ITaskErrorBaseService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@Api(tags = "异常数据表")
@RequestMapping("/business/taskErrorBase")
public class TaskErrorBaseController extends BaseController {

    @Autowired
    private ITaskErrorBaseService iTaskErrorBaseService;

    /**
     * 异常数据表列表
     *
     * @return
     */
    @GetMapping("/selectList")
    @ApiOperation("异常数据表列表接口")
    public R<PageResult<TaskErrorBase>> selectList(TaskErrorBase taskErrorBase) {
        startPage();
        List<TaskErrorBase> list = iTaskErrorBaseService.selectList(taskErrorBase);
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
    public R<TaskErrorBase> detailsById(@RequestParam("id") Long id) {
        return R.success(iTaskErrorBaseService.detailsById(id));
    }

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    @Log(title = "异常数据表", businessType = OperateType.DELETE)
    @ApiOperation("批量删除数据")
    @DeleteMapping("/{ids}")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        return iTaskErrorBaseService.deleteByIds(ids);
    }

    /**
     * 新增接口
     *
     * @param taskErrorBase 新增数据
     * @return 结果
     */
    @Log(title = "异常数据表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口")
    @PostMapping("/insert")
    public R<TaskErrorBase> insert(@RequestBody @Validated({InsertGroup.class}) TaskErrorBase taskErrorBase) {
        taskErrorBase.setCreateTime(LocalDateTime.now());
        taskErrorBase.setCreatorId(getUserId());
        taskErrorBase.setCreator(getUsername());
        return iTaskErrorBaseService.insert(taskErrorBase);
    }

    /**
     * 修改接口
     *
     * @param taskErrorBase 删除数据
     * @return 结果
     */
    @Log(title = "异常数据表", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/update")
    public R<TaskErrorBase> update(@RequestBody @Validated({UpdateGroup.class}) TaskErrorBase taskErrorBase) {
        taskErrorBase.setUpdateTime(LocalDateTime.now());
        taskErrorBase.setUpdaterId(getUserId());
        taskErrorBase.setUpdater(getUsername());
        return iTaskErrorBaseService.update(taskErrorBase);
    }
}
