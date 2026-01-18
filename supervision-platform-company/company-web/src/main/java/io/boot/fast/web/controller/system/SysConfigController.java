package io.boot.fast.web.controller.system;

import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.annotation.RepeatSubmit;
import io.boot.fast.common.constant.UserConstants;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.poi.ExcelUtil;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.dao.domain.entity.SysConfig;
import io.boot.fast.services.service.ISysConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 参数配置 信息操作处理
 *
 * @author admin
 */
@RestController
@RequestMapping("/system/config")
@Api(tags = "参数配置")
public class SysConfigController extends BaseController {
    @Autowired
    private ISysConfigService configService;

    /**
     * 获取参数配置列表
     */
    @PreAuthorize("@ss.hasPermi('system:config')")
    @GetMapping("/list")
    @ApiOperation("获取参数配置列表")
    public R<PageResult<SysConfig>> list(SysConfig config) {
        startPage();
        List<SysConfig> list = configService.selectConfigList(config);
        return toPage(list);
    }

    @Log(title = "参数管理", businessType = OperateType.EXPORT)
    //@PreAuthorize("@ss.hasPermi('system:config:export')")
    @GetMapping("/export")
    @ApiOperation("参数导出")
    public R<String> export(SysConfig config) {
        List<SysConfig> list = configService.selectConfigList(config);
        ExcelUtil<SysConfig> util = new ExcelUtil<SysConfig>(SysConfig.class);
        return util.exportExcel(list, "参数数据");
    }

    /**
     * 根据参数编号获取详细信息
     */
    //@PreAuthorize("@ss.hasPermi('system:config:query')")
    @GetMapping(value = "/{configId}")
    @ApiOperation("根据参数编号获取详细信息")
    public R<SysConfig> getInfo(@PathVariable Long configId) {
        return R.success(configService.selectConfigById(configId));
    }

    /**
     * 根据参数键名查询参数值
     */
    @GetMapping(value = "/configKey/{configKey}")
    @ApiOperation("根据参数键名查询参数值")
    public R<String> getConfigKey(@PathVariable String configKey) {
        return R.success(configService.selectConfigByKey(configKey));
    }

    /**
     * 新增参数配置
     */
    //@PreAuthorize("@ss.hasPermi('system:config:add')")
    @Log(title = "参数管理", businessType = OperateType.INSERT)
    @PostMapping
    @RepeatSubmit
    @ApiOperation("新增参数配置")
    public R<?> add(@Validated @RequestBody SysConfig config) {
        if (UserConstants.NOT_UNIQUE.equals(configService.checkConfigKeyUnique(config))) {
            return R.error("新增参数'" + config.getConfigName() + "'失败，参数键名已存在");
        }
        config.setCreator(getUsername());
        config.setCreatorId(getUserId());
        return toResult(configService.insertConfig(config));
    }

    /**
     * 修改参数配置
     */
    //@PreAuthorize("@ss.hasPermi('system:config:edit')")
    @Log(title = "参数管理", businessType = OperateType.UPDATE)
    @PutMapping
    @ApiOperation("修改参数配置")
    public R<?> edit(@Validated @RequestBody SysConfig config) {
        if (UserConstants.NOT_UNIQUE.equals(configService.checkConfigKeyUnique(config))) {
            return R.error("修改参数'" + config.getConfigName() + "'失败，参数键名已存在");
        }
        config.setUpdater(getUsername());
        config.setUpdaterId(getUserId());
        return toResult(configService.updateConfig(config));
    }

    /**
     * 删除参数配置
     */
    //@PreAuthorize("@ss.hasPermi('system:config:remove')")
    @Log(title = "参数管理", businessType = OperateType.DELETE)
    @DeleteMapping("/{configIds}")
    @ApiOperation("删除参数配置")
    public R<?> remove(@PathVariable Long[] configIds) {
        configService.deleteConfigByIds(configIds);
        return R.success();
    }

    /**
     * 刷新参数缓存
     */
    //@PreAuthorize("@ss.hasPermi('system:config:remove')")
    @Log(title = "参数管理", businessType = OperateType.CLEAN)
    @DeleteMapping("/refreshCache")
    @ApiOperation("刷新参数配置")
    public R<?> refreshCache() {
        configService.resetConfigCache();
        return R.success();
    }
}
