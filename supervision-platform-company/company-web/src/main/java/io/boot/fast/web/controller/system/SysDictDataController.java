package io.boot.fast.web.controller.system;

import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.common.utils.poi.ExcelUtil;
import io.boot.fast.dao.domain.dto.SysDictTypeDto;
import io.boot.fast.dao.domain.entity.SysDictType;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.dao.domain.dto.SysDictDataDto;
import io.boot.fast.dao.domain.entity.SysDictData;
import io.boot.fast.services.service.ISysDictDataService;
import io.boot.fast.services.service.ISysDictTypeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 数据字典信息
 *
 * @author admin
 */
@RestController
@Api(tags = "字典管理")
@RequestMapping("/system/dictdata")
public class SysDictDataController extends BaseController {
    @Autowired
    private ISysDictDataService dictDataService;

    @Autowired
    private ISysDictTypeService dictTypeService;

    //@PreAuthorize("@ss.hasPermi('system:dict')")
    @GetMapping("/list")
    @ApiOperation("获取字典列表")
    public R<PageResult<SysDictData>> list(SysDictDataDto dictData) {
        startPage();
        List<SysDictData> list = dictDataService.selectDictDataList(dictData);
        return toPage(list);
    }

    @Log(title = "字典数据", businessType = OperateType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:dict')")
    @GetMapping("/export")
    @ApiOperation("导出字典")
    public R<String> export(SysDictDataDto dictData) {
        List<SysDictData> list = dictDataService.selectDictDataList(dictData);
        ExcelUtil<SysDictData> util = new ExcelUtil<SysDictData>(SysDictData.class);
        return util.exportExcel(list, "字典数据");
    }

    /**
     * 查询字典数据详细
     */
    //@PreAuthorize("@ss.hasPermi('system:dict:query')")
    @GetMapping(value = "/{dictCode}")
    @ApiOperation("查询字典数据详细")
    public R<SysDictData> getInfo(@PathVariable Long dictCode) {
        return R.success(dictDataService.selectDictDataById(dictCode));
    }

    /**
     * 根据字典类型查询字典数据信息
     */
    @GetMapping(value = "/type/{dictType}")
    @ApiOperation("根据字典类型查询字典数据信息")
    public R<List<SysDictData>> dictType(@PathVariable String dictType) {
        List<SysDictData> data = dictTypeService.selectDictDataByType(dictType);
        if (StringUtils.isNull(data)) {
            data = new ArrayList<SysDictData>();
        }
        return R.success(data);
    }

    /**
     * 新增字典类型
     */
    @PreAuthorize("@ss.hasPermi('system:dict')")
    @Log(title = "字典数据", businessType = OperateType.INSERT)
    @ApiOperation("添加字典")
    @PutMapping("/create")
    public R<?> add(@Validated @RequestBody SysDictDataDto dict) {
        dict.setCreator(getUsername());
        dict.setCreatorId(getUserId());
        return toResult(dictDataService.insertDictData(dict));
    }

    /**
     * 修改保存字典类型
     */
    @PreAuthorize("@ss.hasPermi('system:dict')")
    @Log(title = "字典数据", businessType = OperateType.UPDATE)
    @ApiOperation("根据类型修改字典")
    @PutMapping("/update")
    public R<?> edit(@Validated @RequestBody SysDictTypeDto dict) {
        dict.setUpdater(getUsername());
        dict.setUpdaterId(getUserId());
        return toResult(dictDataService.updateDictData(dict));
    }

    @Log(title = "字典数据", businessType = OperateType.UPDATE)
    @ApiOperation("修改单个字典")
    @PutMapping("/updateOne")
    public R<?> updateOne(@Validated @RequestBody SysDictDataDto dict) {
        dict.setUpdater(getUsername());
        dict.setUpdaterId(getUserId());
        return toResult(dictDataService.updateDictDataOne(dict));
    }

    /**
     * 删除字典类型
     */
    @PreAuthorize("@ss.hasPermi('system:dict')")
    @Log(title = "字典类型", businessType = OperateType.DELETE)
    @ApiOperation("删除字典")
    @DeleteMapping("/{dictCodes}")
    public R<?> remove(@PathVariable Long[] dictCodes) {
        dictDataService.deleteDictDataByIds(dictCodes);
        return R.success();
    }
}
