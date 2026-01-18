package io.boot.fast.web.controller.business;


import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.dto.ElectronicFenceFileDto;
import io.boot.fast.dao.domain.entity.ElectronicFenceFile;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.IElectronicFenceFileService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import io.boot.fast.dao.domain.vo.FenceGeoCheckVo;
import io.boot.fast.dao.domain.vo.FenceReportGovVo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@Api(tags = "电子围栏文件表")
@RequestMapping("/business/electronicFenceFile")
public class ElectronicFenceFileController extends BaseController {

    @Autowired
    private IElectronicFenceFileService ielectronicFenceFileService;

    /**
     * 查询文件列表
     *
     * @param electronicFenceFileDto
     * @return
     */
    @GetMapping("/selectList")
    @ApiOperation("查询文件列表")
    public R<PageResult<ElectronicFenceFile>> selectList(ElectronicFenceFileDto electronicFenceFileDto) {
        startPage();
        List<ElectronicFenceFile> list = ielectronicFenceFileService.selectList(electronicFenceFileDto);
        return toPage(list);
    }

    /**
     * 新增文件
     *
     * @param electronicFenceFile
     */
    @Log(title = "电子围栏文件表", businessType = OperateType.INSERT)
    @PostMapping("/insert")
    @ApiOperation("新增文件")
    public R<Void> insert(@RequestBody @Validated({InsertGroup.class}) ElectronicFenceFile electronicFenceFile) {
        electronicFenceFile.setFenceCreateTime(LocalDateTime.now());
        electronicFenceFile.setCreateTime(LocalDateTime.now());
        electronicFenceFile.setCreatorId(getUserId());
        electronicFenceFile.setCreator(getUsername());
        return ielectronicFenceFileService.insert(electronicFenceFile);
    }

    /**
     * 修改文件
     *
     * @param electronicFenceFile
     */
    @Log(title = "电子围栏文件表", businessType = OperateType.UPDATE)
    @PostMapping("/update")
    @ApiOperation("修改文件")
    public R<Void> update(@RequestBody @Validated({UpdateGroup.class}) ElectronicFenceFile electronicFenceFile) {
        electronicFenceFile.setUpdateTime(LocalDateTime.now());
        electronicFenceFile.setUpdaterId(getUserId());
        electronicFenceFile.setUpdater(getUsername());
        return ielectronicFenceFileService.update(electronicFenceFile);
    }

    /**
     * 根据文件ID删除文件
     *
     * @param id 文件ID
     */
    @Log(title = "电子围栏文件表", businessType = OperateType.DELETE)
    @GetMapping("/deleteById")
    @ApiOperation("根据文件ID删除文件")
    @ApiImplicitParam(name = "id", value = "文件ID", dataTypeClass = Long.class, required = true, paramType = "query")
    public R<Void> deleteById(@RequestParam("id") Long id) {
        return ielectronicFenceFileService.deleteById(id);
    }

    /**
     * 对自建围栏文件与政府下发的围栏进行比对判断是审批还是报备
     */
    @GetMapping("/checkFenceInGovData")
    @ApiOperation("检查围栏是否在政府的公共围栏中")
    public R<FenceGeoCheckVo> checkFenceFileInGov(FenceGeoCheckVo fenceData)
    {
        return R.success(ielectronicFenceFileService.checkFenceInGovGeo(fenceData,getLoginUser()));
    }

    @PostMapping("/reportFenceGov")
    @ApiOperation("报备电子围栏采集任务")
    public R<FenceReportGovVo> reportFenceDataToGov(List<FenceGeoCheckVo> fencelist)
    {
        return R.success(ielectronicFenceFileService.reportFenceDataToGov(fencelist,getLoginUser()));
    }

}
