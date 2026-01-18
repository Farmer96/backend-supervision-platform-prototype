package io.boot.fast.web.controller.monitor;

import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.poi.ExcelUtil;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.dao.domain.dto.OperLogDto;
import io.boot.fast.dao.domain.entity.SysOperLog;
import io.boot.fast.services.service.ISysOperLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 操作日志记录
 *
 * @author admin
 */
@RestController
@RequestMapping("/monitor/operlog")
@Api(tags = "操作日志管理")
public class SysOperlogController extends BaseController {
    @Autowired
    private ISysOperLogService operLogService;

    //@PreAuthorize("@ss.hasPermi('monitor:operlog:list')")
    @GetMapping("/list")
    @ApiOperation("系统操作管理列表")
    public R<PageResult<SysOperLog>> list(OperLogDto operLog) {
        startPage();
        List<SysOperLog> list = operLogService.selectOperLogList(operLog);
        return toPage(list);
    }

    @Log(title = "操作日志", businessType = OperateType.EXPORT)
    //@PreAuthorize("@ss.hasPermi('monitor:operlog:export')")
    @GetMapping("/export")
    @ApiOperation("导出操作日志")
    public R<String> export(OperLogDto operLog) {
        List<SysOperLog> list = operLogService.selectOperLogList(operLog);
        ExcelUtil<SysOperLog> util = new ExcelUtil<SysOperLog>(SysOperLog.class);
        return util.exportExcel(list, "操作日志");
    }

    @Log(title = "操作日志", businessType = OperateType.DELETE)
    //@PreAuthorize("@ss.hasPermi('monitor:operlog:remove')")
    @DeleteMapping("/{operIds}")
    public R<?> remove(@PathVariable Long[] operIds) {
        return toResult(operLogService.deleteOperLogByIds(operIds));
    }

    @Log(title = "操作日志", businessType = OperateType.CLEAN)
    //@PreAuthorize("@ss.hasPermi('monitor:operlog:remove')")
    @DeleteMapping("/clean")
    public R<?> clean() {
        operLogService.cleanOperLog();
        return R.success();
    }
}
