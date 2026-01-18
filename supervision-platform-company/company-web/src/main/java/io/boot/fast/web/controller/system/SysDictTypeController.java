package io.boot.fast.web.controller.system;

import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.constant.UserConstants;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.common.utils.poi.ExcelUtil;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.dao.domain.dto.SysDictTypeDto;
import io.boot.fast.dao.domain.entity.SysDictType;
import io.boot.fast.services.service.ISysDictTypeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

/**
 * 数据字典信息
 *
 * @author admin
 */
@RestController
@Api(tags = "字典类型管理")
@RequestMapping("/system/dict/type")
public class SysDictTypeController extends BaseController {
    @Autowired
    private ISysDictTypeService dictTypeService;

    @PreAuthorize("@ss.hasPermi('system:dictType')")
    @ApiOperation("字典类型列表")
    @GetMapping("/list")
    public R<PageResult<SysDictType>> list(SysDictTypeDto dictType) {
        startPage();
        List<SysDictType> list = dictTypeService.selectDictTypeList(dictType);
        return toPage(list);
    }

    @Log(title = "字典类型", businessType = OperateType.EXPORT)
    //@PreAuthorize("@ss.hasPermi('system:dict:export')")
    @GetMapping("/export")
    @ApiOperation("导出字典类型")
    public R<String> export(SysDictTypeDto dictType) {
        List<SysDictType> list = dictTypeService.selectDictTypeList(dictType);
        ExcelUtil<SysDictType> util = new ExcelUtil<SysDictType>(SysDictType.class);
        return util.exportExcel(list, "字典类型");
    }

    /**
     * 查询字典类型详细
     */
    //@PreAuthorize("@ss.hasPermi('system:dict:query')")
    @GetMapping(value = "/{dictId}")
    @ApiOperation("查询字典类型详细")
    public R<SysDictType> getInfo(@PathVariable Long dictId) {
        return R.success(dictTypeService.selectDictTypeById(dictId));
    }

    /**
     * 新增字典类型
     */
    @PreAuthorize("@ss.hasPermi('system:dictType')")
    @Log(title = "字典类型", businessType = OperateType.INSERT)
    @ApiOperation("新增字典类型")
    @PostMapping
    public R<?> add(@Validated @RequestBody SysDictTypeDto dict) {
        if (StringUtils.isBlank(dict.getDictType())) {
            return R.error("请填写字典类型key");
        }
        if (StringUtils.isBlank(dict.getDictName())) {
            return R.error("请填写字典类型名称");
        }
        if (UserConstants.NOT_UNIQUE.equals(dictTypeService.checkDictTypeUnique(dict))) {
            return R.error("新增字典'" + dict.getDictName() + "'失败，字典类型已存在");
        }
        dict.setCreator(getUsername());
        dict.setCreatorId(getUserId());
        return toResult(dictTypeService.insertDictType(dict));
    }

    /**
     * 修改字典类型
     */
    @PreAuthorize("@ss.hasPermi('system:dictType')")
    @Log(title = "字典类型", businessType = OperateType.UPDATE)
    @ApiOperation("修改字典类型")
    @PutMapping
    public R<?> edit(@Validated @RequestBody SysDictTypeDto dict) {
        if (UserConstants.NOT_UNIQUE.equals(dictTypeService.checkDictTypeUnique(dict))) {
            return R.error("修改字典'" + dict.getDictName() + "'失败，字典类型已存在");
        }
        dict.setUpdater(getUsername());
        dict.setUpdaterId(getUserId());
        return toResult(dictTypeService.updateDictType(dict));
    }

    /**
     * 删除字典类型
     */
    @PreAuthorize("@ss.hasPermi('system:dictType')")
    @Log(title = "字典类型", businessType = OperateType.DELETE)
    @ApiOperation("删除字典类型")
    @DeleteMapping("/{dictIds}")
    public R<?> remove(@PathVariable Long[] dictIds) {
        dictTypeService.deleteDictTypeByIds(dictIds);
        return R.success();
    }

    /**
     * 刷新字典缓存
     */
    //@PreAuthorize("@ss.hasPermi('system:dict:remove')")
    @Log(title = "字典类型", businessType = OperateType.CLEAN)
    @DeleteMapping("/refreshCache")
    @ApiOperation("刷新字典缓存")
    public R<?> refreshCache() {
        dictTypeService.resetDictCache();
        return R.success();
    }

    /**
     * 获取字典选择框列表
     */
    @GetMapping("/optionselect")
    @ApiOperation("获取字典选择框列表")
    public R<List<SysDictType>> optionselect() {
        List<SysDictType> dictTypes = dictTypeService.selectDictTypeAll();
        return R.success(dictTypes);
    }
}
