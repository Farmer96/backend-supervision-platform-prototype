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
import io.boot.fast.dao.domain.dto.TaskRunOutDto;
import io.boot.fast.dao.domain.entity.TaskRunOutInfo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.ITaskRunOutService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@RestController
@Api(tags = "出境任务日志信息表")
@RequestMapping("/business/taskRunOutInfo")
public class TaskRunOutController extends BaseController {
    @Autowired
    private ITaskRunOutService iTaskRunOutInfoService;

    /**
     * 使用任务日志信息表列表
     * @TaskRunTransDto 
     * @return
     */
    @GetMapping("/selectList")
    @ApiOperation("出境任务日志信息表列表接口")
    public R<PageResult<TaskRunOutInfo>> selectList(TaskRunOutDto outRunInfoDto) {
        startPage();
        List<TaskRunOutInfo> list = iTaskRunOutInfoService.selectList(outRunInfoDto);
        for(TaskRunOutInfo item : list)
        {
            Double resvalue = 0.0;
            if( null != item && Objects.nonNull(item.getOutDataSize()))
            {
                resvalue = new BigDecimal(item.getOutDataSize() / 1024).setScale(2, RoundingMode.HALF_UP).doubleValue();
            }
            item.setOutDataSize(resvalue);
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
    public R<TaskRunOutInfo> detailsById(@RequestParam("id") Long id) {
        return R.success(iTaskRunOutInfoService.detailsById(id));
    }

    /**
     * 新增接口
     *
     * @param taskRunTransInfo 新增数据
     * @return 结果
     */
    @Log(title = "出境任务日志信息表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口")
    @PostMapping("/insert")
    public R<TaskRunOutInfo> insert(@RequestBody @Validated({InsertGroup.class}) TaskRunOutInfo outRunTransInfo) {
        outRunTransInfo.setCreateTime(LocalDateTime.now());
        outRunTransInfo.setCreatorId(getUserId());
        outRunTransInfo.setCreator(getUsername());
        return iTaskRunOutInfoService.insert(outRunTransInfo);
    }

    /**
     * 修改接口
     *
     * @param taskRunInfo 删除数据
     * @return 结果
     */
    @Log(title = "出境任务日志信息表", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/update")
    public R<TaskRunOutInfo> update(@RequestBody @Validated({UpdateGroup.class}) TaskRunOutInfo outRunTransInfo) {
        outRunTransInfo.setUpdateTime(LocalDateTime.now());
        outRunTransInfo.setUpdaterId(getUserId());
        outRunTransInfo.setUpdater(getUsername());
        return iTaskRunOutInfoService.update(outRunTransInfo);
    }

    /**
     * 修改接口
     *
     * @param taskRunInfo 删除数据
     * @return 结果
     */
    @Log(title = "出境任务日志信息表", businessType = OperateType.INSERT)
    @ApiOperation("新增/修改并上报接口")
    @PostMapping("/insertAndupdate")
    public R<TaskRunOutInfo> insertAndupdate(@RequestBody @Validated({InsertGroup.class}) TaskRunOutInfo taskRunOutInfo) {
        taskRunOutInfo.setCreateTime(LocalDateTime.now());
        taskRunOutInfo.setCreatorId(getUserId());
        taskRunOutInfo.setCreator(getUsername());
        return iTaskRunOutInfoService.insertAndUpdate(getLoginUser(),taskRunOutInfo);
    }

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    @Log(title = "出境任务日志信息表", businessType = OperateType.DELETE)
    @ApiOperation("批量删除数据")
    @DeleteMapping("/{ids}")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        return iTaskRunOutInfoService.deleteByIds(ids);
    }
}
