package io.boot.fast.web.controller.business;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;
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

import io.boot.fast.api.government.TaskRunCompleteApi;
import io.boot.fast.api.government.TaskRunDestoryApi;
import io.boot.fast.api.government.model.TaskRunCompleteReportBody;
import io.boot.fast.api.government.model.TaskRunDestoryReportBody;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.dto.TaskRunDestoryDto;
import io.boot.fast.dao.domain.entity.TaskRunCompleteInfo;
import io.boot.fast.dao.domain.entity.TaskRunDestoryInfo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.ITaskRunDestoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@RestController
@Api(tags = "销毁任务日志信息表")
@RequestMapping("/business/taskRunDestoryInfo")
public class TaskRunDestoryController extends BaseController implements TaskRunDestoryApi{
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

    @Override
    @PostMapping("/taskRunDestoryPush")
    @ApiOperation("销毁任务日志上传接口")
    public R<Boolean> taskRunDestoryPush(@RequestBody TaskRunDestoryReportBody taskrunPushReq) {
        TaskRunDestoryInfo taskInfo = new TaskRunDestoryInfo();
        BeanUtils.copyProperties(taskrunPushReq,taskInfo);
        taskInfo.setCreateTime(LocalDateTime.now());
        taskInfo.setCompanyId(getCompanyId());
        taskInfo.setCreatorId(getUserId());
        taskInfo.setCreator(getUsername());
        R<Boolean> res = iTaskRunDestoryInfoService.taskRunDestoryPush(taskInfo);
        return res;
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
