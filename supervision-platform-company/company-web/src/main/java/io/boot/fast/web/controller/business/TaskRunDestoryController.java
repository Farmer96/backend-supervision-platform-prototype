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
import io.boot.fast.dao.domain.dto.TaskRunDestoryDto;
import io.boot.fast.dao.domain.entity.TaskRunDestoryInfo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.ITaskRunDestoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@RestController
@Api(tags = "销毁任务日志信息表")
@RequestMapping("/business/taskRunDestoryInfo")
public class TaskRunDestoryController extends BaseController{
    @Autowired
    private ITaskRunDestoryService iTaskRunDestoryInfoService;

    /**
     * 传输任务日志信息表列表
     * @TaskRunTransDto 
     * @return
     */
    @GetMapping("/selectList")
    @ApiOperation("销毁任务日志信息表列表接口")
    public R<PageResult<TaskRunDestoryInfo>> selectList(TaskRunDestoryDto destoryRunInfoDto) {
        startPage();
        List<TaskRunDestoryInfo> list = iTaskRunDestoryInfoService.selectList(destoryRunInfoDto);
        for(TaskRunDestoryInfo item : list)
        {
            Double resvalue = 0.0;
            if( null != item && Objects.nonNull(item.getDestoryDataSize()))
            {
                resvalue = new BigDecimal(item.getDestoryDataSize() / 1024).setScale(2, RoundingMode.HALF_UP).doubleValue();
            }
            item.setDestoryDataSize(resvalue);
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
    public R<TaskRunDestoryInfo> detailsById(@RequestParam("id") Long id) {
        return R.success(iTaskRunDestoryInfoService.detailsById(id));
    }

    /**
     * 新增接口
     *
     * @param taskRunTransInfo 新增数据
     * @return 结果
     */
    @Log(title = "销毁任务日志信息表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口")
    @PostMapping("/insert")
    public R<TaskRunDestoryInfo> insert(@RequestBody @Validated({InsertGroup.class}) TaskRunDestoryInfo destoryRunTransInfo) {
        destoryRunTransInfo.setCreateTime(LocalDateTime.now());
        destoryRunTransInfo.setCreatorId(getUserId());
        destoryRunTransInfo.setCreator(getUsername());
        return iTaskRunDestoryInfoService.insert(destoryRunTransInfo);
    }

    /**
     * 修改接口
     *
     * @param taskRunInfo 删除数据
     * @return 结果
     */
    @Log(title = "销毁任务日志信息表", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/update")
    public R<TaskRunDestoryInfo> update(@RequestBody @Validated({UpdateGroup.class}) TaskRunDestoryInfo destoryRunSaveInfo) {
        destoryRunSaveInfo.setUpdateTime(LocalDateTime.now());
        destoryRunSaveInfo.setUpdaterId(getUserId());
        destoryRunSaveInfo.setUpdater(getUsername());
        return iTaskRunDestoryInfoService.update(destoryRunSaveInfo);
    }

    /**
     * 修改接口
     *
     * @param taskRunInfo 删除数据
     * @return 结果
     */
    @Log(title = "共享任务日志信息表", businessType = OperateType.INSERT)
    @ApiOperation("新增/修改并上报接口")
    @PostMapping("/insertAndupdate")
    public R<TaskRunDestoryInfo> insertAndupdate(@RequestBody @Validated({InsertGroup.class}) TaskRunDestoryInfo taskRunDestoryInfo) {
        taskRunDestoryInfo.setCreateTime(LocalDateTime.now());
        taskRunDestoryInfo.setCreatorId(getUserId());
        taskRunDestoryInfo.setCreator(getUsername());
        return iTaskRunDestoryInfoService.insertAndUpdate(getLoginUser(),taskRunDestoryInfo);
    }

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    @Log(title = "销毁任务日志信息表", businessType = OperateType.DELETE)
    @ApiOperation("批量删除数据")
    @DeleteMapping("/{ids}")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        return iTaskRunDestoryInfoService.deleteByIds(ids);
    }
}
