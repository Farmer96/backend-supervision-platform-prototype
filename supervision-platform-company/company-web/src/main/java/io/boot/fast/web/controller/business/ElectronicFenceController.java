package io.boot.fast.web.controller.business;


import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.boot.fast.api.company.CompanyElectronicFenceApi;
import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.api.company.model.req.ElectronicFenceReq;
import io.boot.fast.api.government.model.ElectronicFenceBody;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.dao.domain.dto.AddElectroincFenceListDto;
import io.boot.fast.dao.domain.dto.AddElectronicFenceDto;
import io.boot.fast.dao.domain.dto.InputTaskFenceDto;
import io.boot.fast.dao.domain.dto.QueryElectronicFenceDto;
import io.boot.fast.dao.domain.entity.BaseArea;
import io.boot.fast.dao.domain.entity.ElectronicFence;
import io.boot.fast.dao.domain.vo.*;
import io.boot.fast.dao.mapper.BaseAreaMapper;
import io.boot.fast.file.config.RequireCaptcha;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.IElectronicFenceService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


@RestController
@Api(tags = "电子围栏列表")
@RequestMapping("/business/electronicFence")
public class ElectronicFenceController extends BaseController implements CompanyElectronicFenceApi {

    @Autowired
    private IElectronicFenceService electronicFenceService;
    @Autowired
    private BaseAreaMapper baseAreaMapper;

    @GetMapping("/selectList")
    @ApiOperation("获取电子围栏列表")
    @PreAuthorize("@ss.hasPermi('business:electronicFence')")
    public R<PageResult<ElectronicFence>> selectList(QueryElectronicFenceDto queryElectronicFenceDto) {
        if (StringUtils.isNotBlank(queryElectronicFenceDto.getFenceCityCode())) {
            List<BaseArea> areaList = baseAreaMapper.selectList(Wrappers.lambdaQuery(BaseArea.class)
                    .like(BaseArea::getRootPath, queryElectronicFenceDto.getFenceCityCode())
                    .select(BaseArea::getAreaCode));
            Set<String> cityCodeSet = areaList.stream().map(BaseArea::getAreaCode).collect(Collectors.toSet());
            if (CollectionUtils.isEmpty(cityCodeSet)) {
                cityCodeSet.add("-1");
            }
            queryElectronicFenceDto.setFenceCityCode(null);
            queryElectronicFenceDto.setCityCodeSet(cityCodeSet);
        }
        startPage();
        List<ElectronicFence> list = electronicFenceService.selectList(queryElectronicFenceDto);
        return toPage(list);
    }

    /**
     * 根据围栏编号查询围栏详情接口
     *
     * @param fenceCode 围栏编号
     * @return
     */
    @GetMapping("/detailsByFenceCode")
    @ApiOperation("根据围栏编号查询围栏详情接口")
    @PreAuthorize("@ss.hasPermi('business:electronicFence')")
    @ApiImplicitParam(name = "fenceCode", value = "围栏编号", dataTypeClass = String.class, required = true, paramType = "query")
    public R<ElectronicFence> detailsByFenceCode(@RequestParam("fenceCode") String fenceCode) {
        return R.success(electronicFenceService.detailsByFenceCode(fenceCode));
    }

    /**
     * 根据围栏编号删除围栏数据接口
     *
     * @param fenceCode 围栏编号
     * @return
     */
    @Log(title = "电子围栏表", businessType = OperateType.DELETE)
    @GetMapping("/deleteByFenceCode")
    @ApiOperation("根据围栏编号删除围栏数据接口")
    @PreAuthorize("@ss.hasPermi('business:electronicFence')")
    @ApiImplicitParam(name = "fenceCode", value = "围栏编号", dataTypeClass = String.class, required = true, paramType = "query")
    public R<Void> deleteByFenceCode(@RequestParam("fenceCode") String fenceCode) {
        return electronicFenceService.deleteByFenceCode(fenceCode);
    }

    /**
     * 更新和保存围栏数据
     *
     * @param addElectronicFenceDto
     * @return
     */
    @Log(title = "更新和保存围栏数据", businessType = OperateType.UPDATE)
    @PostMapping("/insertAndUpdate")
    @PreAuthorize("@ss.hasPermi('business:electronicFence')")
    @ApiOperation("更新和保存围栏数据")
    public R<ElectronicFence> insertAndUpdate(@RequestBody @Valid AddElectronicFenceDto addElectronicFenceDto) {
        return electronicFenceService.insertAndUpdate(addElectronicFenceDto, getLoginUser());
    }


    /**
     * 新增企业围栏
     *
     * @param addElectronicFenceDto
     * @return
     */
    @Log(title = "新增企业围栏", businessType = OperateType.UPDATE)
    @PostMapping("/saveFence")
    @PreAuthorize("@ss.hasPermi('business:electronicFence')")
    @ApiOperation("新增企业围栏")
    public R<ElectronicFence> saveFence(@RequestBody @Valid AddElectronicFenceDto addElectronicFenceDto) {
        return electronicFenceService.saveFence(addElectronicFenceDto, getLoginUser());
    }

    /**
     * 电子围栏有效时间设置
     *
     * @param electronicFenceBody
     * @return
     */
    @Override
    @Log(title = "电子围栏有效时间设置", businessType = OperateType.UPDATE)
    @PostMapping("/validTimeSetting")
    @ApiOperation("电子围栏有效时间设置")
    public R<Boolean> validTimeSetting(@RequestBody @Valid ElectronicFenceBody electronicFenceBody) {
        AddElectronicFenceDto dto = new AddElectronicFenceDto();
        BeanUtils.copyProperties(electronicFenceBody, dto);
        R<ElectronicFence> electronicFenceR = electronicFenceService.validTimeSetting(dto, getLoginUser());
        return R.success(electronicFenceR.isSuccess());
    }


    /*
     * 保存所有围栏数据
     */
    @Log(title = "批量保存围栏数据", businessType = OperateType.UPDATE)
    @PostMapping("/SaveFenceList")
    @PreAuthorize("@ss.hasPermi('business:electronicFence')")
    @ApiOperation("批量保存围栏数据")
    public R<List<AddElectroincFenceListDto>> SaveFenceList(@RequestBody @Valid List<AddElectroincFenceListDto> addfencelist) {
        return electronicFenceService.SaveFenceList(addfencelist, getLoginUser());
    }

    @Log(title = "关闭围栏接口", businessType = OperateType.UPDATE)
    @GetMapping("/closeFence")
    @ApiOperation("关闭围栏接口")
    public R<Void> closeFence(@RequestParam(value = "fenceCode", required = false) String fenceCode) {
        return electronicFenceService.closeFence(fenceCode);
    }

    @Log(title = "关闭围栏接口-政府调用", businessType = OperateType.UPDATE)
    @GetMapping("/closeFenceByGov")
    @ApiOperation("关闭围栏接口-政府调用")
    public R<Void> closeFenceByGov(@RequestParam(value = "fenceCode", required = false) String fenceCode) {
        return electronicFenceService.closeFenceByGov(fenceCode);
    }

    @Log(title = "开启围栏接口", businessType = OperateType.UPDATE)
    @GetMapping("/openFence")
    @ApiOperation("开启围栏接口")
    public R<Void> openFence(@RequestParam(value = "fenceCode", required = false) String fenceCode) {
        return electronicFenceService.openFence(fenceCode);
    }

    @Log(title = "开启围栏接口-政府调用", businessType = OperateType.UPDATE)
    @GetMapping("/openFenceByGov")
    @ApiOperation("开启围栏接口-政府调用")
    public R<Void> openFenceByGov(@RequestParam(value = "fenceCode", required = false) String fenceCode) {
        return electronicFenceService.openFenceByGov(fenceCode);
    }

    @Log(title = "计算围栏数据", businessType = OperateType.UPDATE)
    @GetMapping("/caClueFence")
    @ApiOperation("计算围栏数据")
    @PreAuthorize("@ss.hasPermi('business:electronicFence')")
    public R<Void> caClueFence(@RequestParam("fenceCode") String fenceCode) {
        return electronicFenceService.caculeFence(fenceCode);
    }

    @GetMapping("/selectListforids/{ids}")
    @ApiOperation("获取电子围栏列表-围栏ids")
    public R<List<ElectronicFence>> selectListForids(@PathVariable("ids") Long[] ids) {
        return R.success(electronicFenceService.selectListForids(ids));
    }

    @GetMapping("/selectListforcodes/{fenceCodes}")
    @ApiOperation("获取电子围栏列表-围栏编码s")
    public R<List<ElectronicFence>> selectListForids(@PathVariable("fenceCodes") String[] fenceCodes) {
        return R.success(electronicFenceService.selectListForCodes(fenceCodes));
    }

    /**
     * 围栏数据统计
     *
     * @param areaCode 区域编码,不传默认全国
     * @return
     */
    @GetMapping("/fenceStatistics")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "areaCode", value = "区域编码,不传默认全国", dataTypeClass = String.class, required = false, paramType = "query"),
            @ApiImplicitParam(name = "fenceType", value = "围栏类型", dataTypeClass = Integer.class, required = true, paramType = "query")
    })
    @ApiOperation("围栏数据统计,统计围栏数量,面积,占比")
    @PreAuthorize("@ss.hasPermi('business:electronicFence')")
    public R<FenceDataStatisticsVo> fenceStatistics(@RequestParam(value = "areaCode", required = false) String areaCode,
                                                    @RequestParam(value = "fenceType", required = true) Integer fenceType) {
        return electronicFenceService.fenceStatistics(areaCode, fenceType);
    }

    /**
     * 围栏省市区域面积数量统计
     *
     * @return
     */
    @GetMapping("/fenceProvinceAreaCountList")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "areaCode", value = "区域编码,不传默认全国", dataTypeClass = String.class, required = false, paramType = "query"),
            @ApiImplicitParam(name = "fenceType", value = "围栏类型", dataTypeClass = Integer.class, required = true, paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间,格式:yyyy-MM-dd", dataTypeClass = LocalDateTime.class, required = false, paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间,格式:yyyy-MM-dd", dataTypeClass = LocalDateTime.class, required = false, paramType = "query")
    })
    @ApiOperation("围栏省市区域面积数量统计")
    @PreAuthorize("@ss.hasPermi('business:electronicFence')")
    public R<FenceProvinceAreaCountVo> fenceProvinceAreaCountList(@RequestParam(value = "areaCode", required = false) String areaCode,
                                                                  @RequestParam(value = "fenceType", required = true) Integer fenceType,
                                                                  @RequestParam(value = "startTime", required = false) LocalDateTime startTime,
                                                                  @RequestParam(value = "endTime", required = false) LocalDateTime endTime
    ) {
        return electronicFenceService.fenceProvinceAreaCountList(areaCode, fenceType, startTime, endTime);
    }

    /**
     * 流程审批回调
     *
     * @return
     */
    @Override
    @PostMapping("/approveNotify")
    @ApiOperation("流程审批回调")
    public R<Void> approveNotify(@RequestBody @Valid ApproveNotifyReq approveNotifyReq) {
        return electronicFenceService.approveNotify(approveNotifyReq);
    }

    @GetMapping("/submitFlow")
    @ApiOperation("将围栏数据提交到工作流")
    public R<Void> submitFlow(@RequestParam("fenceId") Long fenceId) {
        return electronicFenceService.submitFlow(fenceId, getLoginUser());
    }

    @GetMapping("/getFenceTreeData")
    @ApiOperation("围栏类型树查询围栏数据")
    public R<List<ReqFenceTreeVo>> getFenceTreeData(QueryFenceVo fenceTypelist) {
        return R.success(electronicFenceService.fenceTreeDataList(fenceTypelist));
    }

    @GetMapping("/getFenceAllTreeData")
    @ApiOperation("围栏类型树查询围栏所有数据")
    public R<List<ReqFenceTreeAllVo>> getFenceTreeAllData(@RequestParam("earecodes") String[] earecodes) {
        return R.success(electronicFenceService.fenceTreeAllDataList(earecodes));
    }

    @RequireCaptcha
    @Log(title = "关闭所有围栏", businessType = OperateType.UPDATE)
    @Override
    @GetMapping("/closeAllFence")
    @ApiOperation("关闭所有围栏")
    public R<Void> closeAllFence(@RequestParam(value = "fenceType", required = true) String fenceType) {
        return electronicFenceService.closeAllFence(fenceType);
    }

    @Log(title = "关闭所有围栏-政府调用", businessType = OperateType.UPDATE)
    @Override
    @GetMapping("/closeAllFenceWithoutCaptcha")
    @ApiOperation("关闭所有围栏-政府调用")
    public R<Void> closeAllFenceWithoutCaptcha(@RequestParam(value = "fenceType", required = true) String fenceType) {
        return electronicFenceService.closeAllFenceByGov(fenceType);
    }

    @Override
    @PostMapping("/downGovFenceList")
    @ApiOperation("政府下发围栏回调")
    public R<Void> downGovFenceList(@RequestBody @Valid List<ElectronicFenceReq> govfences) {
        if (null == govfences || govfences.isEmpty()) return R.error("没有围栏数据");
        electronicFenceService.inserDownGovFenceData(govfences);
        return R.success();
    }

    @PostMapping("/exportFenceFile")
    @ApiOperation("导入电子围栏文件")
    @PreAuthorize("@ss.hasPermi('business:electronicFence')")
    public R<List<InputTaskFenceDto>> inputTaskFenceFile(@RequestPart MultipartFile fencefile) {
        return electronicFenceService.exportFenceFile(fencefile);
    }
}
