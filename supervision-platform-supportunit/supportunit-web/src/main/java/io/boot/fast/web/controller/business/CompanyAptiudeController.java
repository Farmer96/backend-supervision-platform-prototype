package io.boot.fast.web.controller.business;

import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.api.supportunit.CompanyAptiudeNotifyApi;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.entity.CompanyAptitude;
import io.boot.fast.dao.domain.vo.CompanyAptitudeVo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.domain.vo.CompanyAptitudeListVo;
import io.boot.fast.services.service.ICompanyAptitudeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;


@Slf4j
@RestController
@Api(tags = "企业资质表")
@RequestMapping("/business/CompanyAptiude")
public class CompanyAptiudeController extends BaseController implements CompanyAptiudeNotifyApi{

    @Autowired
    ICompanyAptitudeService iCompanyAptitudeService;
    /**
     * 企业资质表
     * @ArchiverePortinfoDto
     * @return
     */
    @GetMapping("/selectList")
    @ApiOperation("企业资质表接口")
    @PreAuthorize("@ss.hasPermi('business:CompanyAptiude')")
    public R<PageResult<CompanyAptitudeListVo>> selectList(CompanyAptitude portinfo) {
        startPage();
        portinfo.setCompanyId(getCompanyId());
        return R.success(iCompanyAptitudeService.selectList(portinfo));
    }

    /**
     * 合规资质表接口
     * @ArchiverePortinfoDto
     * @return
     */
    @GetMapping("/complianceList")
    @ApiOperation("合规资质表接口")
    public R<List<CompanyAptitudeListVo>> complianceList() {
        List<CompanyAptitudeListVo> list = iCompanyAptitudeService.complianceList(getCompanyId());
        return R.success(list);
    }
    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    @GetMapping("/detailsById")
    @ApiOperation("通过id查询详细信息")
    @PreAuthorize("@ss.hasPermi('business:CompanyAptiude')")
    public R<CompanyAptitude> detailsById(@RequestParam("id") Long id) { 
        return R.success(iCompanyAptitudeService.detailsById(id));
    }

    /**
     * 新增接口
     *
     * @param portinfo 新增数据
     * @return 结果
     */
    @Log(title = "企业资质表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口")
    @PostMapping("/insert")
    @PreAuthorize("@ss.hasPermi('business:CompanyAptiude')")
    public R<CompanyAptitude> insert(@RequestBody @Validated({InsertGroup.class}) CompanyAptitude portinfo) {
        if (getLoginUser().getCompanyId() == null) {
            return R.error("超管没有企业关联信息，不能添加数据");
        }
        portinfo.setCompanyId(getCompanyId());
        return iCompanyAptitudeService.insert(portinfo);
    }


    /**
     * 修改接口
     *
     * @param portinfo 删除数据
     * @return 结果
     */
    @Log(title = "企业资质表", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/update")
    @PreAuthorize("@ss.hasPermi('business:CompanyAptiude')")
    public R<CompanyAptitude> update(@RequestBody @Validated({UpdateGroup.class}) CompanyAptitude portinfo) {
        // portinfo.setUpdateTime(LocalDateTime.now());
        // portinfo.setUpdaterId(getUserId());
        // portinfo.setUpdater(getUsername());
        return iCompanyAptitudeService.update(portinfo);
    }

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    @Log(title = "企业资质表", businessType = OperateType.DELETE)
    @ApiOperation("批量删除数据")
    @DeleteMapping("/{ids}")
    @PreAuthorize("@ss.hasPermi('business:CompanyAptiude')")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        return iCompanyAptitudeService.deleteByIds(ids);
    }

    /**
     * 企业资质提交政府端审批
     *
     * @param id
     * @return
     */
    @GetMapping("/submitFlowByID")
    @ApiOperation("企业资质提交政府端审批submitFlowByID")
    @PreAuthorize("@ss.hasPermi('business:CompanyAptiude')")
    public R<Void> submitFlowCompanyTuideID(@RequestParam("id") Long id) {
        return iCompanyAptitudeService.submitFlowCompanyAptitude(id, getLoginUser());
    }

    /**
     * 企业资质数据添加修改接口
     *
     * @param companyAptitude
     * @return
     */
    @Log(title = "企业资质表提交保存和修改", businessType = OperateType.UPDATE)
    @PostMapping("/insertAndUpdate")
    @ApiOperation("企业资质交保存和修改")
    @PreAuthorize("@ss.hasPermi('business:CompanyAptiude')")
    public R<CompanyAptitude> insertAndUpdate(@RequestBody @Valid CompanyAptitude companyAptitude) {
        companyAptitude.setCompanyId(getCompanyId());
        return iCompanyAptitudeService.insertAndUpdate(companyAptitude, getLoginUser());
    }

    /**
     * 流程审批回调
     *
     * @return
     */
    @Override
    @PostMapping("/approveNotify")
    @Log(title = "企业资质流程审批回调", businessType = OperateType.OTHER)
    @ApiOperation("企业资质流程审批回调")
    public R<Void> companyAptitudeNotify(@RequestBody ApproveNotifyReq approveNotifyReq) {
        return iCompanyAptitudeService.approveNotify(approveNotifyReq);
    }

    @GetMapping("/getcomplanyPending")
    @ApiOperation("获取企业资质统计")
    public R<PageResult<CompanyAptitudeVo>> getcomplanyPending() {
        startPage();
        List<CompanyAptitudeVo> list = iCompanyAptitudeService.getCompanyPending(getCompanyId());
        return toPage(list);
    }
}

