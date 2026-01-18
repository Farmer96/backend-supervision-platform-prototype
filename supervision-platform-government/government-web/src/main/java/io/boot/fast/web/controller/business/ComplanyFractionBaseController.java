package io.boot.fast.web.controller.business;


import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.entity.ComplanyFractionBase;
import io.boot.fast.framework.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import io.boot.fast.services.service.IComplanyFractionBaseService;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@RestController
@Api(tags = "加分减分基础表")
@RequestMapping("/business/ComplanyFractionBase")
public class ComplanyFractionBaseController extends BaseController {

    @Autowired
    IComplanyFractionBaseService iComplanyFractionBaseService;
    /**
     * 查询加分减分基础表
     *
     * @param complanyFractionBase
     * @return
     */
    @GetMapping("/selectList")
    @ApiOperation("查询加分减分基础表")
    @PreAuthorize("@ss.hasPermi('business:ComplanyFractionBase')")
    public R<PageResult<ComplanyFractionBase>> selectList(ComplanyFractionBase complanyFractionBase) {
        startPage();
        List<ComplanyFractionBase> list = iComplanyFractionBaseService.selectList(complanyFractionBase);
        return toPage(list);
    }


    /**
     * 新增文件
     *
     * @param complanyFractionBase
     */
    @Log(title = "新增加分减分基础表", businessType = OperateType.INSERT)
    @PostMapping("/insert")
    @ApiOperation("新增加分减分基础表")
    @PreAuthorize("@ss.hasPermi('business:ComplanyFractionBase')")
    public R<ComplanyFractionBase> insert(@RequestBody @Validated({InsertGroup.class}) ComplanyFractionBase complanyFractionBase) {
        complanyFractionBase.setCreateTime(LocalDateTime.now());
        complanyFractionBase.setCreatorId(getUserId());
        complanyFractionBase.setCreator(getUsername());
        return iComplanyFractionBaseService.insert(complanyFractionBase);
    }

    /**
     * 修改文件
     *
     * @param complanyFractionBase
     */
    @Log(title = "新增查询加分减分基础表", businessType = OperateType.UPDATE)
    @PostMapping("/update")
    @ApiOperation("修改加分减分基础表")
    @PreAuthorize("@ss.hasPermi('business:ComplanyFractionBase')")
    public R<ComplanyFractionBase> update(@RequestBody @Validated({UpdateGroup.class}) ComplanyFractionBase complanyFractionBase) {
        complanyFractionBase.setUpdateTime(LocalDateTime.now());
        complanyFractionBase.setUpdaterId(getUserId());
        complanyFractionBase.setUpdater(getUsername());
        return iComplanyFractionBaseService.update(complanyFractionBase);
    }

    /**
     * 根据文件ID删除文件
     *
     * @param id 文件ID
     */
    @Log(title = "加分减分基础表", businessType = OperateType.DELETE)
    @GetMapping("/deleteById")
    @ApiOperation("根据ID删除加分减分基础表")
    @PreAuthorize("@ss.hasPermi('business:ComplanyFractionBase')")
    @ApiImplicitParam(name = "id", value = "ID", dataTypeClass = Long.class, required = true, paramType = "query")
    public R<Void> deleteById(@RequestParam("id") Long id) {
        return iComplanyFractionBaseService.deleteById(id);
    }
}
