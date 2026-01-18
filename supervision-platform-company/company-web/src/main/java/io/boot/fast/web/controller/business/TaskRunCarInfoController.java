package io.boot.fast.web.controller.business;

import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.entity.TaskRunCarInfo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.ITaskRunCarInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@Api(tags = "采集车辆日志表")
@RequestMapping("/business/taskRunCarInfo")
public class TaskRunCarInfoController extends BaseController {

    @Autowired
    private ITaskRunCarInfoService iTaskRunCarInfoService;

    /**
     * 采集车辆日志表列表
     *
     * @return
     */
    @GetMapping("/selectList")
    @ApiOperation("采集车辆日志表列表接口")
    public R<PageResult<TaskRunCarInfo>> selectList(TaskRunCarInfo taskRunCarInfo) {
        startPage();
        List<TaskRunCarInfo> list = iTaskRunCarInfoService.selectList(taskRunCarInfo);
        for(TaskRunCarInfo item : list)
        {
            item.setTaskStartTIme(item.getCreateTime());
            item.setTaskFileAddr(item.getTaskDataFile());
            if(null != item.getTaskDataSize()){ 
                double tempvalue = new BigDecimal(item.getTaskDataSize() / 1024).setScale(2, RoundingMode.HALF_UP).doubleValue();
                item.setTaskDataSize(tempvalue);
            }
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
    public R<TaskRunCarInfo> detailsById(@RequestParam("id") Long id) {
        return R.success(iTaskRunCarInfoService.detailsById(id));
    }

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    @Log(title = "采集车辆日志表", businessType = OperateType.DELETE)
    @ApiOperation("批量删除数据")
    @DeleteMapping("/{ids}")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        return iTaskRunCarInfoService.deleteByIds(ids);
    }

    /**
     * 新增接口
     *
     * @param taskRunCarInfo 新增数据
     * @return 结果
     */
    @Log(title = "采集车辆日志表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口")
    @PostMapping("/insert")
    public R<TaskRunCarInfo> insert(@RequestBody @Validated({InsertGroup.class}) TaskRunCarInfo taskRunCarInfo) {
        taskRunCarInfo.setCreateTime(LocalDateTime.now());
        taskRunCarInfo.setCreatorId(getUserId());
        taskRunCarInfo.setCreator(getUsername());
        return iTaskRunCarInfoService.insert(taskRunCarInfo);
    }

    /**
     * 修改接口
     *
     * @param taskRunCarInfo 删除数据
     * @return 结果
     */
    @Log(title = "采集车辆日志表", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/update")
    public R<TaskRunCarInfo> update(@RequestBody @Validated({UpdateGroup.class}) TaskRunCarInfo taskRunCarInfo) {
        taskRunCarInfo.setUpdateTime(LocalDateTime.now());
        taskRunCarInfo.setUpdaterId(getUserId());
        taskRunCarInfo.setUpdater(getUsername());
        return iTaskRunCarInfoService.update(taskRunCarInfo);
    }

    /**
     * 校验接口 Todo add hb 20250513
     *
     * @param id 主键ID
     * @return
     */
    @Log(title = "采集车辆日志表校验接口", businessType = OperateType.OTHER)
    @GetMapping("/check")
    @ApiOperation("校验接口")
    public R<Void> check(@RequestParam("id") Long id) {
        return R.success();
    }

    /**
     * 上报接口
     *
     * @param id 主键ID
     * @return
     */
    @Log(title = "采集车辆日志表上报接口", businessType = OperateType.OTHER)
    @GetMapping("/submit")
    @ApiOperation("上报接口")
    public R<TaskRunCarInfo> submit(@RequestParam("id") Long id) {
        return R.success();
    }
}
