package io.boot.fast.web.controller.business;

import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.api.supportunit.ComplianceTechnologyApi;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.enums.ProcessStatus;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.dto.ComplianceTechnologyDto;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.entity.ComplianceTechnology;
import io.boot.fast.dao.domain.vo.ComplianceTechnologyVo;
import io.boot.fast.dao.mapper.ComplianceTechnologyMapper;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.IComplianceTechnologyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@Api(tags = "合规技术表")
@RequestMapping("/business/compTech")
public class CompTechController extends BaseController implements ComplianceTechnologyApi {

    @Autowired
    private IComplianceTechnologyService iComplianceTechnologyService;

    @Autowired
    private ComplianceTechnologyMapper complianceTechnologyMapper;

    @Resource
    private ICompanyInfoService companyInfoService;

    /**
     * 合规技术表
     *
     * @return
     * @ArchiverePortinfoDto
     */
    @GetMapping("/selectList")
    @ApiOperation("合规业务技术表接口")
    @PreAuthorize("@ss.hasPermi('business:compTech')")
    public R<PageResult<ComplianceTechnology>> selectList(ComplianceTechnologyDto portinfo) {
        startPage();
        portinfo.setServiceCompanyId(getCompanyId());
        List<ComplianceTechnology> list = iComplianceTechnologyService.selectList(portinfo, getCooperativeCompanyCode());
        return toPage(list);
    }

    /**
     * 可用合规技术表接口
     * technologyDto
     * @return 列表
     */
    @GetMapping("/normalTechList")
    @ApiOperation("可用合规技术表接口")
    public R<List<ComplianceTechnology>> normalTechList(ComplianceTechnologyDto technologyDto) {

        technologyDto.setServiceCompanyId(getCompanyId());
        return R.success(iComplianceTechnologyService.normalTechList(technologyDto));
    }

    /**
     * 合规技术表
     *
     * @return
     * @ArchiverePortinfoDto
     */
    @GetMapping("/selectListWithChart")
    @ApiOperation("新合规业务技术表接口,带统计图")
    @PreAuthorize("@ss.hasPermi('business:compTech')")
    public R<?> selectListWithChart(ComplianceTechnologyDto portinfo) {
        portinfo.setServiceCompanyId(getCompanyId());
        return R.success(iComplianceTechnologyService.selectListWithChart(portinfo));
    }

    /**
     * 查询当前合规技术历史版本接口
     *
     * @return
     * @id
     */
    @GetMapping("/selectHistoryListById")
    @ApiOperation("查询当前合规技术历史版本接口")
    @PreAuthorize("@ss.hasPermi('business:compTech')")
    public R<PageResult<ComplianceTechnology>> selectHistoryListById(Long id) {
        startPage();
        List<ComplianceTechnology> list = iComplianceTechnologyService.selectHistoryListById(id);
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
    @PreAuthorize("@ss.hasPermi('business:compTech')")
    public R<ComplianceTechnologyVo> detailsById(@RequestParam("id") Long id) {
        return R.success(iComplianceTechnologyService.detailsById(id));
    }

    private String GetTechCode() {
        return complianceTechnologyMapper.generateTaskCode("HGJS");
    }

    /**
     * 新增接口
     *
     * @param portinfo 新增数据
     * @return 结果
     */
    @Log(title = "合规业务技术表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口")
    @PostMapping("/insert")
    @PreAuthorize("@ss.hasPermi('business:compTech')")
    public R<ComplianceTechnology> insert(@RequestBody @Validated({InsertGroup.class}) ComplianceTechnology portinfo) {
        if (getLoginUser().getCompanyId() == null) {
           return R.error("超管没有企业关联信息，不能添加数据");
        }
        //查询技术是否已存在
        ComplianceTechnology technology = iComplianceTechnologyService.detailsByTechName(portinfo.getTechName());
        if (technology != null ) {
            return R.error("合规技术名称已存在");
        }
        portinfo.setCreateTime(LocalDateTime.now());
        portinfo.setCreatorId(getUserId());
        portinfo.setCreator(getUsername());
        portinfo.setTechCode(GetTechCode());
        portinfo.setHistoryTechCode(portinfo.getTechCode());
        portinfo.setServiceCompanyId(getLoginUser().getCompanyId());
        portinfo.setServiceCompanyName(getCompanyName());
        // 查询合作企业信息
        CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
        portinfo.setCompanyCode(getCooperativeCompanyCode());
        portinfo.setCompanyName(companyInfo.getCompanyName());
        portinfo.setCompanyId(companyInfo.getId());
        return iComplianceTechnologyService.insert(portinfo);
    }

    /**
     * 新增接口
     *
     * @param portinfo 新增数据
     * @return 结果
     */
    @Log(title = "合规业务技术表", businessType = OperateType.INSERT)
    @ApiOperation("新增版本")
    @PostMapping("/addVersion")
    @PreAuthorize("@ss.hasPermi('business:compTech')")
    public R<ComplianceTechnology> addVersion(@RequestBody @Validated({InsertGroup.class}) ComplianceTechnology portinfo) {
        portinfo.setCreateTime(LocalDateTime.now());
        portinfo.setCreatorId(getUserId());
        portinfo.setCreator(getUsername());
        portinfo.setTechCode(GetTechCode());
        portinfo.setServiceCompanyId(getLoginUser().getCompanyId());
        portinfo.setServiceCompanyName(getCompanyName());
        // 查询合作企业信息
        CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
        portinfo.setCompanyCode(getCooperativeCompanyCode());
        portinfo.setCompanyName(companyInfo.getCompanyName());
        portinfo.setCompanyId(companyInfo.getId());
        return iComplianceTechnologyService.addVersion(portinfo);
    }

    /**
     * 修改接口
     *
     * @param portinfo 删除数据
     * @return 结果
     */
    @Log(title = "合规业务技术表", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/update")
    @PreAuthorize("@ss.hasPermi('business:compTech')")
    public R<ComplianceTechnology> update(@RequestBody @Validated({UpdateGroup.class}) ComplianceTechnology portinfo) {

        portinfo.setUpdateTime(LocalDateTime.now());
        portinfo.setUpdaterId(getUserId());
        portinfo.setUpdater(getUsername());
        return iComplianceTechnologyService.update(portinfo);
    }

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    @Log(title = "合规业务技术表", businessType = OperateType.DELETE)
    @ApiOperation("批量删除数据")
    @DeleteMapping("/{ids}")
    @PreAuthorize("@ss.hasPermi('business:compTech')")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        return iComplianceTechnologyService.deleteByIds(ids, getCooperativeCompanyCode());
    }

    @ApiOperation("删除合规技术数据")
    @GetMapping("/deleteTechCode")
    @PreAuthorize("@ss.hasPermi('business:compTech')")
    public R<Boolean> deleteTechCode(@RequestParam("techCode") String techCode) {
        return R.success(iComplianceTechnologyService.deleteByTechCode(techCode, getCooperativeCompanyCode()));
    }

    @ApiOperation("校验是否有任务运行中")
    @GetMapping("/isVerificationTaskRun")
    @PreAuthorize("@ss.hasPermi('business:compTech')")
    public R<String> isVerificationTaskRun(@RequestParam("techCode") String techCode) {
        return iComplianceTechnologyService.isVerificationTaskRun(techCode, getCooperativeCompanyCode());
    }

    /**
     * 合规业务技术提交政府端审批
     *
     * @param techCode
     * @return
     */
    @GetMapping("/submitFlowTechCode")
    @ApiOperation("合规技术提交政府端审批techCode")
    @PreAuthorize("@ss.hasPermi('business:compTech')")
    public R<String> submitFlowTechCode(@RequestParam("techCode") String techCode) {
        return iComplianceTechnologyService.submitFlowTechCode(techCode, getLoginUser());
    }

    /**
     * 合规业务技术数据添加修改接口
     *
     * @param addTechInfoDto
     * @return
     */
    @Log(title = "合规技术提交保存和修改", businessType = OperateType.UPDATE)
    @PostMapping("/insertAndUpdate")
    @ApiOperation("合规技术提交保存和修改")
    @PreAuthorize("@ss.hasPermi('business:compTech')")
    public R<ComplianceTechnology> insertAndUpdate(@RequestBody @Valid ComplianceTechnologyDto addTechInfoDto) {
        return iComplianceTechnologyService.insertAndUpdate(addTechInfoDto, getLoginUser());
    }

    /**
     * 流程审批回调
     *
     * @return
     */
    @PostMapping("/approveNotify")
    @Log(title = "合规技术流程审批回调", businessType = OperateType.OTHER)
    @ApiOperation("合规技术流程审批回调")
    public R<Void> approveNotify(@RequestBody @Valid ApproveNotifyReq approveNotifyReq) {
        return iComplianceTechnologyService.approveNotify(approveNotifyReq);
    }
}

