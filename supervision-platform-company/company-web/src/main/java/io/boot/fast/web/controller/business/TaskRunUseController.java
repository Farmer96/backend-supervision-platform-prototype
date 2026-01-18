package io.boot.fast.web.controller.business;

import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.dto.TaskRunUseDto;
import io.boot.fast.dao.domain.entity.TaskRunUseInfo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.ITaskRunUseService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@Api(tags = "使用任务日志信息表")
@RequestMapping("/business/taskRunUseInfo")
public class TaskRunUseController extends BaseController {

    @Autowired
    private ITaskRunUseService iTaskRunUseInfoService;

    /**
     * 使用任务日志信息表列表
     *
     * @return
     * @TaskRunTransDto
     */
    @GetMapping("/selectList")
    @ApiOperation("使用任务日志信息表列表接口")
    public R<PageResult<TaskRunUseInfo>> selectList(TaskRunUseDto useRunInfoDto) {
        startPage();
        List<TaskRunUseInfo> list = iTaskRunUseInfoService.selectList(useRunInfoDto);
        if (CollectionUtils.isEmpty(list)) {
            return R.success(PageResult.of(list));
        }
        for (TaskRunUseInfo item : list) {
            double resvalue = 0.0;
            resvalue = new BigDecimal(item.getFileDataSize() / 1024).setScale(2, RoundingMode.HALF_UP).doubleValue();
            item.setFileDataSize(resvalue);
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
    public R<TaskRunUseInfo> detailsById(@RequestParam("id") Long id) {
        return R.success(iTaskRunUseInfoService.detailsById(id));
    }

    /**
     * 新增接口
     *
     * @param taskRunTransInfo 新增数据
     * @return 结果
     */
    @Log(title = "使用任务日志信息表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口")
    @PostMapping("/insert")
    public R<TaskRunUseInfo> insert(@RequestBody @Validated({InsertGroup.class}) TaskRunUseInfo useRunTransInfo) {
        useRunTransInfo.setCreateTime(LocalDateTime.now());
        useRunTransInfo.setCreatorId(getUserId());
        useRunTransInfo.setCreator(getUsername());
        return iTaskRunUseInfoService.insert(useRunTransInfo);
    }


    /**
     * 修改接口
     *
     * @param taskRunInfo 删除数据
     * @return 结果
     */
    @Log(title = "传输任务日志信息表", businessType = OperateType.INSERT)
    @ApiOperation("新增/修改并上报接口")
    @PostMapping("/insertAndupdate")
    public R<TaskRunUseInfo> insertAndupdate(@RequestBody @Validated({InsertGroup.class}) TaskRunUseInfo taskRunUseInfo) {
        taskRunUseInfo.setCreateTime(LocalDateTime.now());
        taskRunUseInfo.setCreatorId(getUserId());
        taskRunUseInfo.setCreator(getUsername());
        return iTaskRunUseInfoService.insertAndUpdate(getLoginUser(), taskRunUseInfo);
    }

    /**
     * 修改接口
     *
     * @param taskRunInfo 删除数据
     * @return 结果
     */
    @Log(title = "使用任务日志信息表", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/update")
    public R<TaskRunUseInfo> update(@RequestBody @Validated({UpdateGroup.class}) TaskRunUseInfo useRunTransInfo) {
        useRunTransInfo.setUpdateTime(LocalDateTime.now());
        useRunTransInfo.setUpdaterId(getUserId());
        useRunTransInfo.setUpdater(getUsername());
        return iTaskRunUseInfoService.update(useRunTransInfo);
    }

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    @Log(title = "使用任务日志信息表", businessType = OperateType.DELETE)
    @ApiOperation("批量删除数据")
    @DeleteMapping("/{ids}")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        return iTaskRunUseInfoService.deleteByIds(ids);
    }


}
