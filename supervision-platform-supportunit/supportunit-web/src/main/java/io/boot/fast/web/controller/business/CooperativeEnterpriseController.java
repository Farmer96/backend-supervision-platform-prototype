package io.boot.fast.web.controller.business;

import cn.hutool.core.bean.BeanUtil;
import io.boot.fast.api.company.model.CooperativeEnterpriseApplyBody;
import io.boot.fast.api.company.model.req.CooperativeEnterpriseApplyReq;
import io.boot.fast.api.government.model.req.CompanyInfoReq;
import io.boot.fast.api.supportunit.CooperativeEnterpriseApi;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.dto.CooperativeEnterpriseDto;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.entity.CooperativeEnterprise;
import io.boot.fast.dao.domain.entity.CooperativeEnterpriseApply;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.feign.CompanyInfoContext;
import io.boot.fast.services.feign.client.CooperativeEnterpriseApplyClientSup;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.ICooperativeEnterpriseApplyService;
import io.boot.fast.services.service.ICooperativeEnterpriseService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@Api(tags = "合作企业表")
@RequestMapping("/business/cooperativeEnterprise")
public class CooperativeEnterpriseController extends BaseController implements CooperativeEnterpriseApi {
    @Autowired
    private ICooperativeEnterpriseService iCooperativeEnterpriseService;

    @Resource
    private ICompanyInfoService companyInfoService;

    @Resource
    private CooperativeEnterpriseApplyClientSup enterpriseApplyClientSup;

    @Autowired
    private ICooperativeEnterpriseApplyService applyService;
    /**
     * 获取政府端企业列表
     * @ArchiverePortinfoDto
     * @return
     */
    @GetMapping("/selectAllList")
    @ApiOperation("获取政府端企业列表")
    @PreAuthorize("@ss.hasPermi('business:cooperativeEnterprise')")
    public R<List<CompanyInfoReq>> selectAllList() {
        return iCooperativeEnterpriseService.selectAllList();
    }

    /**
     * 合作企业表
     * @ArchiverePortinfoDto
     * @return
     */
    @GetMapping("/selectList")
    @ApiOperation("合作企业分页列表接口")
    @PreAuthorize("@ss.hasPermi('business:cooperativeEnterprise')")
    public R<PageResult<CooperativeEnterprise>> selectList(CooperativeEnterpriseDto portinfo) {
        startPage();
        List<CooperativeEnterprise> list = iCooperativeEnterpriseService.selectList(portinfo, getLoginUser());
        return toPage(list);
    }

    /**
     * 查询合作企业所有列表接口
     * @ArchiverePortinfoDto
     * @return
     */
    @GetMapping("/list")
    @ApiOperation("查询合作企业所有列表接口")
    @PreAuthorize("@ss.hasPermi('business:cooperativeEnterprise')")
    public R<PageResult<CooperativeEnterprise>> enterpriseList(CooperativeEnterpriseDto portinfo) {
        startPage();
        // portinfo.setStatus(CooperationStatus.SUCCESS.getIntCode());
        List<CooperativeEnterprise> list = iCooperativeEnterpriseService.enterpriseList(portinfo, getLoginUser());
        return toPage(list);
    }

    /**
     * 企业合作申请列表
     * @applyReq
     * @return
     */
    @PostMapping("/selectApplyList")
    @ApiOperation("企业合作申请列表")
    @PreAuthorize("@ss.hasPermi('business:cooperativeEnterprise')")
    public R<PageResult<CooperativeEnterpriseApplyBody>> selectApplyList(@RequestBody CooperativeEnterpriseApplyReq applyReq) {
        try {
            if (getCompanyId() == null) {
                return R.success(PageResult.of(new ArrayList<>()));
            }
//            if (getCooperativeCompanyCode() == null){
//                return R.success(PageResult.of(new ArrayList<>()));
//            }
            List<CooperativeEnterprise> list = iCooperativeEnterpriseService.selectList(null, getLoginUser());
            CompanyInfo companyInfo = companyInfoService.selectByCode(list.get(0).getComplanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            applyReq.setServiceCompanyId(getCompanyId());
            return enterpriseApplyClientSup.selectListRes(applyReq);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    @PostMapping("/cooperativeApply")
    @ApiOperation("新增企业合作申请")
    @PreAuthorize("@ss.hasPermi('business:cooperativeEnterprise')")
    public R<Boolean> cooperativeApply(@RequestBody @Validated({InsertGroup.class}) CooperativeEnterpriseApplyBody enterpriseApplyBody) {
        try {
            if (getLoginUser().getCompanyId() == null) {
                return R.error("超管没有企业关联信息，不能添加数据");
            }
            CompanyInfo companyInfo = companyInfoService.selectByCode(enterpriseApplyBody.getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            enterpriseApplyBody.setServiceCompanyId(getCompanyId());
            enterpriseApplyBody.setServiceCompanyName(getCompanyName());
            R<Boolean> resR = enterpriseApplyClientSup.cooperativeApply(enterpriseApplyBody);
            if (resR.isSuccess()) {
                // 新增合作企业列表
                CooperativeEnterpriseApply apply = new CooperativeEnterpriseApply();
                BeanUtil.copyProperties(enterpriseApplyBody, apply);
                applyService.insert(apply);
            }
            return resR;
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    @PostMapping("/updateCooperativeApply")
    @ApiOperation("修改企业合作申请")
    @PreAuthorize("@ss.hasPermi('business:cooperativeEnterprise')")
    public R<Boolean> updateCooperativeApply(@RequestBody @Validated({UpdateGroup.class}) CooperativeEnterpriseApplyBody enterpriseApplyBody) {
        try {
            List<CooperativeEnterprise> list = iCooperativeEnterpriseService.selectList(null, getLoginUser());
            CompanyInfo companyInfo = companyInfoService.selectByCode(list.get(0).getComplanyCode());
            enterpriseApplyBody.setApplyStatus(0);
            CompanyInfoContext.setCompanyInfo(companyInfo);
            // 修改合作企业列表
            CooperativeEnterpriseApply apply = new CooperativeEnterpriseApply();
            BeanUtil.copyProperties(enterpriseApplyBody, apply);
            applyService.updateById(apply);
            return enterpriseApplyClientSup.update(enterpriseApplyBody);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    /**
     * 通过合作申请id查询合作申请信息
     *
     * @param id 企业code
     * @return
     */
    @GetMapping("/detailsCooperativeApplyById")
    @ApiOperation("通过合作申请id查询合作申请信息")
    @PreAuthorize("@ss.hasPermi('business:cooperativeEnterprise')")
    public R<CooperativeEnterpriseApplyBody> detailsCooperativeApplyById(@RequestParam("id") Long id) {
        try {
            List<CooperativeEnterprise> list = iCooperativeEnterpriseService.selectList(null, getLoginUser());
            CompanyInfo companyInfo = companyInfoService.selectByCode(list.get(0).getComplanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            return enterpriseApplyClientSup.detailsById(id);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    /**
     * 合作申请审批回调
     *
     * @param enterpriseApplyBody 新增数据
     * @return 结果
     */
    @ApiOperation("合作申请审批回调")
    @PostMapping("/approveNotify")
    public R<Void> approveNotify(@RequestBody CooperativeEnterpriseApplyBody enterpriseApplyBody) {

        //查询企业信息
        CompanyInfo companyInfo = companyInfoService.getById(enterpriseApplyBody.getServiceCompanyId());
        if (companyInfo == null) {
            return R.error("企业信息不存在");
        }
        // 添加合作企业关联合作商关系
        companyInfo.setCooperativeCompanyCode(enterpriseApplyBody.getCooperativeCompanyCode());
        companyInfoService.update(companyInfo);
        // 修改合作企业列表
        CooperativeEnterpriseApply apply = new CooperativeEnterpriseApply();
        BeanUtil.copyProperties(enterpriseApplyBody, apply);
        applyService.updateById(apply);
        return R.success();
    }

    /**
     * 通过id查询合作企业详细信息
     *
     * @param id 主键ID
     * @return
     */
    @GetMapping("/detailsById")
    @ApiOperation("通过id查询合作企业详细信息")
    @PreAuthorize("@ss.hasPermi('business:cooperativeEnterprise')")
    public R<CooperativeEnterprise> detailsById(@RequestParam("id") Long id) {
        return R.success(iCooperativeEnterpriseService.detailsById(id));
    }

    /**
     * 新增接口合作企业
     *
     * @param portinfo 新增数据
     * @return 结果
     */
    @Log(title = "合作企业表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口合作企业")
    @PostMapping("/insert")
    @PreAuthorize("@ss.hasPermi('business:cooperativeEnterprise')")
    public R<CooperativeEnterprise> insert(@RequestBody @Validated({InsertGroup.class}) CooperativeEnterprise portinfo) {
        portinfo.setCreateTime(LocalDateTime.now());
        portinfo.setCreatorId(getUserId());
        portinfo.setCreator(getUsername());
        return iCooperativeEnterpriseService.insert(portinfo);
    }

    /**
     * 修改合作企业接口
     *
     * @param portinfo 删除数据
     * @return 结果
     */
    @Log(title = "合作企业表", businessType = OperateType.UPDATE)
    @ApiOperation("修改合作企业接口")
    @PostMapping("/update")
    @PreAuthorize("@ss.hasPermi('business:cooperativeEnterprise')")
    public R<CooperativeEnterprise> update(@RequestBody @Validated({UpdateGroup.class}) CooperativeEnterprise portinfo) {
        portinfo.setUpdateTime(LocalDateTime.now());
        portinfo.setUpdaterId(getUserId());
        portinfo.setUpdater(getUsername());
        return iCooperativeEnterpriseService.update(portinfo);
    }

    /**
     * 批量删除合作企业数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    @Log(title = "合作企业表", businessType = OperateType.DELETE)
    @ApiOperation("批量删除合作企业数据")
    @DeleteMapping("/{ids}")
    @PreAuthorize("@ss.hasPermi('business:cooperativeEnterprise')")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        return iCooperativeEnterpriseService.deleteByIds(ids);
    }
}
