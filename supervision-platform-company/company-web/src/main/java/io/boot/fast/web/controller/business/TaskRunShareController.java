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
import io.boot.fast.dao.domain.dto.TaskRunShareDto;
import io.boot.fast.dao.domain.entity.TaskRunShareInfo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.ITaskRunShareService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@RestController
@Api(tags = "共享任务日志信息表")
@RequestMapping("/business/taskRunShareInfo")
public class TaskRunShareController extends BaseController {
    @Autowired
    private ITaskRunShareService iTaskRunShareInfoService;

    /**
     * 共享任务日志信息表列表
     * @TaskRunTransDto 
     * @return
     */
    @GetMapping("/selectList")
    @ApiOperation("共享任务日志信息表列表接口")
    public R<PageResult<TaskRunShareInfo>> selectList(TaskRunShareDto useRunInfoDto) {
        startPage();
        List<TaskRunShareInfo> list = iTaskRunShareInfoService.selectList(useRunInfoDto);
        for(TaskRunShareInfo item : list)
        {
            Double resvalue = 0.0;
            if( null != item && Objects.nonNull(item.getShareDataSize()))
            {
                resvalue = new BigDecimal(item.getShareDataSize() / 1024).setScale(2, RoundingMode.HALF_UP).doubleValue();
            }
            item.setShareDataSize(resvalue);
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
    public R<TaskRunShareInfo> detailsById(@RequestParam("id") Long id) {
        return R.success(iTaskRunShareInfoService.detailsById(id));
    }

    /**
     * 新增接口
     *
     * @param taskRunTransInfo 新增数据
     * @return 结果
     */
    @Log(title = "共享任务日志信息表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口")
    @PostMapping("/insert")
    public R<TaskRunShareInfo> insert(@RequestBody @Validated({InsertGroup.class}) TaskRunShareInfo shareRunTransInfo) {
        shareRunTransInfo.setCreateTime(LocalDateTime.now());
        shareRunTransInfo.setCreatorId(getUserId());
        shareRunTransInfo.setCreator(getUsername());
        return iTaskRunShareInfoService.insert(shareRunTransInfo);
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
    public R<TaskRunShareInfo> insertAndupdate(@RequestBody @Validated({InsertGroup.class}) TaskRunShareInfo taskRunShareInfo) {
        taskRunShareInfo.setCreateTime(LocalDateTime.now());
        taskRunShareInfo.setCreatorId(getUserId());
        taskRunShareInfo.setCreator(getUsername());
        return iTaskRunShareInfoService.insertAndUpdate(getLoginUser(),taskRunShareInfo);
    }


    /**
     * 修改接口
     *
     * @param taskRunInfo 删除数据
     * @return 结果
     */
    @Log(title = "共享任务日志信息表", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/update")
    public R<TaskRunShareInfo> update(@RequestBody @Validated({UpdateGroup.class}) TaskRunShareInfo shareRunTransInfo) {
        shareRunTransInfo.setUpdateTime(LocalDateTime.now());
        shareRunTransInfo.setUpdaterId(getUserId());
        shareRunTransInfo.setUpdater(getUsername());
        return iTaskRunShareInfoService.update(shareRunTransInfo);
    }

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    @Log(title = "共享任务日志信息表", businessType = OperateType.DELETE)
    @ApiOperation("批量删除数据")
    @DeleteMapping("/{ids}")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        return iTaskRunShareInfoService.deleteByIds(ids);
    }
}
