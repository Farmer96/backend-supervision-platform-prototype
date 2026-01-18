package io.boot.fast.web.controller.business;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.dto.TaskRunSaveDto;
import io.boot.fast.dao.domain.entity.TaskRunSaveInfo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.ITaskRunSaveService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@RestController
@Api(tags = "存储任务日志信息表")
@RequestMapping("/business/taskRunSaveInfo")
public class TaskRunSaveController extends BaseController {
    @Autowired
    private ITaskRunSaveService iTaskRunSaveInfoService;

    /**
     * 传输任务日志信息表列表
     * @TaskRunTransDto 
     * @return
     */
    @GetMapping("/selectList")
    @ApiOperation("存储任务日志信息表列表接口")
    public R<PageResult<TaskRunSaveInfo>> selectList(TaskRunSaveDto saveRunInfoDto) {
        startPage();
        List<TaskRunSaveInfo> list = iTaskRunSaveInfoService.selectList(saveRunInfoDto);
        for(TaskRunSaveInfo item : list)
        {
            Double resvalue = 0.0;
            if( null != item && Objects.nonNull(item.getStorageDataSize()))
            {
                resvalue = new BigDecimal(item.getStorageDataSize() / 1024).setScale(2, RoundingMode.HALF_UP).doubleValue();
            }
            item.setStorageDataSize(resvalue);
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
    public R<TaskRunSaveInfo> detailsById(@RequestParam("id") Long id) {
        return R.success(iTaskRunSaveInfoService.detailsById(id));
    }

    /**
     * 新增接口
     *
     * @param taskRunTransInfo 新增数据
     * @return 结果
     */
    @Log(title = "存储任务日志信息表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口")
    @PostMapping("/insert")
    public R<TaskRunSaveInfo> insert(@RequestBody @Validated({InsertGroup.class}) TaskRunSaveInfo saveRunTransInfo) {
        saveRunTransInfo.setCreateTime(LocalDateTime.now());
        saveRunTransInfo.setCreatorId(getUserId());
        saveRunTransInfo.setCreator(getUsername());
        return iTaskRunSaveInfoService.insert(saveRunTransInfo);
    }

    /**
     * 修改接口
     *
     * @param taskRunInfo 删除数据
     * @return 结果
     */
    @Log(title = "保存任务日志信息表", businessType = OperateType.INSERT)
    @ApiOperation("新增/修改并上报接口")
    @PostMapping("/insertAndupdate")
    public R<TaskRunSaveInfo> insertAndupdate(@RequestBody @Validated({InsertGroup.class}) TaskRunSaveInfo taskRunSaveInfo) {
        taskRunSaveInfo.setCreateTime(LocalDateTime.now());
        taskRunSaveInfo.setCreatorId(getUserId());
        taskRunSaveInfo.setCreator(getUsername());
        return iTaskRunSaveInfoService.insertAndUpdate(getLoginUser(),taskRunSaveInfo);
    }



    /**
     * 修改接口
     *
     * @param taskRunInfo 删除数据
     * @return 结果
     */
    @Log(title = "存储任务日志信息表", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/update")
    public R<TaskRunSaveInfo> update(@RequestBody @Validated({UpdateGroup.class}) TaskRunSaveInfo taskRunSaveInfo) {
        taskRunSaveInfo.setUpdateTime(LocalDateTime.now());
        taskRunSaveInfo.setUpdaterId(getUserId());
        taskRunSaveInfo.setUpdater(getUsername());
        return iTaskRunSaveInfoService.update(taskRunSaveInfo);
    }

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    @Log(title = "存储任务日志信息表", businessType = OperateType.DELETE)
    @ApiOperation("批量删除数据")
    @DeleteMapping("/{ids}")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        return iTaskRunSaveInfoService.deleteByIds(ids);
    }

}
