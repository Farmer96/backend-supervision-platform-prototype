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
import io.boot.fast.dao.domain.dto.TaskRunCompleteDto;
import io.boot.fast.dao.domain.entity.TaskRunCompleteInfo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.ITaskRunCompleteService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@RestController
@Api(tags = "处理任务日志信息表")
@RequestMapping("/business/taskRunCompleteInfo")
public class TaskRunCompleteController extends BaseController{
    @Autowired
    private ITaskRunCompleteService iTaskRunCompleteInfoService;


    /**
     * 处理任务日志信息表列表
     * @TaskRunCompleteDto
     * @return
     */
    @GetMapping("/selectList")
    @ApiOperation("处理任务日志信息表列表接口")
    public R<PageResult<TaskRunCompleteInfo>> selectList(TaskRunCompleteDto taskRunInfoDto) {
        startPage();
        List<TaskRunCompleteInfo> list = iTaskRunCompleteInfoService.selectList(taskRunInfoDto);
        for(TaskRunCompleteInfo item : list)
        {
            item.setCompleteStartTime(item.getCreateTime());
            Double resvalue = 0.0;
            if( null != item && Objects.nonNull(item.getCompleteDataSize()))
            {
                resvalue = new BigDecimal(item.getCompleteDataSize() / 1024).setScale(2, RoundingMode.HALF_UP).doubleValue();
            }
            item.setCompleteDataSize(resvalue);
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
        return R.success(iTaskRunCompleteInfoService.detailsById(id));
    }

    /**
     * 新增接口
     *
     * @param taskRunTransInfo 新增数据
     * @return 结果
     */
    @Log(title = "处理任务日志信息表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口")
    @PostMapping("/insert")
    public R<TaskRunCompleteInfo> insert(@RequestBody @Validated({InsertGroup.class}) TaskRunCompleteInfo taskRunCompleteInfo) {
        taskRunCompleteInfo.setCreateTime(LocalDateTime.now());
        taskRunCompleteInfo.setCreatorId(getUserId());
        taskRunCompleteInfo.setCreator(getUsername());
        return iTaskRunCompleteInfoService.insert(taskRunCompleteInfo);
    }

    /**
     * 修改接口
     *
     * @param taskRunInfo 删除数据
     * @return 结果
     */
    @Log(title = "处理任务日志信息表", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/update")
    public R<TaskRunCompleteInfo> update(@RequestBody @Validated({UpdateGroup.class}) TaskRunCompleteInfo taskRunCompleteInfo) {
        taskRunCompleteInfo.setUpdateTime(LocalDateTime.now());
        taskRunCompleteInfo.setUpdaterId(getUserId());
        taskRunCompleteInfo.setUpdater(getUsername());
        return iTaskRunCompleteInfoService.update(taskRunCompleteInfo);
    }

    /**
     * 修改接口
     *
     * @param taskRunInfo 删除数据
     * @return 结果
     */
    @Log(title = "处理任务日志信息表", businessType = OperateType.INSERT)
    @ApiOperation("新增/修改并上报接口")
    @PostMapping("/insertAndupdate")
    public R<TaskRunCompleteInfo> insertAndupdate(@RequestBody @Validated({InsertGroup.class}) TaskRunCompleteInfo taskRunCompleteInfo) {
        taskRunCompleteInfo.setCreateTime(LocalDateTime.now());
        taskRunCompleteInfo.setCreatorId(getUserId());
        taskRunCompleteInfo.setCreator(getUsername());
        taskRunCompleteInfo.setCompleteStartTime(LocalDateTime.now());
        taskRunCompleteInfo.setCompleteEndTime(LocalDateTime.now().plusSeconds(2));
        return iTaskRunCompleteInfoService.insertAndUpdate(getLoginUser(), taskRunCompleteInfo);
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
        return iTaskRunCompleteInfoService.deleteByIds(ids);
    }


    /**
     * 上报接口
     *
     * @param id 主键ID
     * @return
     */
    @Log(title = "处理日志表上报接口", businessType = OperateType.OTHER)
    @GetMapping("/submit")
    @ApiOperation("上报接口")
    public R<TaskRunCompleteInfo> submit(@RequestParam("id") Long id) {
        return R.success();
    }
}
