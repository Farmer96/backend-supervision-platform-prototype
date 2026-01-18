package io.boot.fast.web.controller.business;

import io.boot.fast.api.government.ComplianceBusinessApi;
import io.boot.fast.api.government.model.req.ComplianceBusinessReq;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.dto.ComplianceBusinessDto;
import io.boot.fast.dao.domain.entity.ComplianceBusiness;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.IAnnouncementNoticeService;
import io.boot.fast.services.service.IComplianceBusinessService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@RestController
@Api(tags = "合规业务表")
@RequestMapping("/business/complianceBusiness")
public class ComplianceBusinessController extends BaseController implements ComplianceBusinessApi{
    @Autowired
    IComplianceBusinessService iComplianceBusinessService;

    @Resource
    private IAnnouncementNoticeService announcementNoticeService;

    @GetMapping("/selectList")
    @ApiOperation("获取合规业务表")
    //@PreAuthorize("@ss.hasPermi('business:complianceBusiness')")
    public R<PageResult<ComplianceBusiness>> selectList(ComplianceBusinessDto query)
    {
        startPage();
        List<ComplianceBusiness> reslist = iComplianceBusinessService.selectList(query,getLoginUser());
        return toPage(reslist);
    }


    @Override
    @ApiOperation("校验是否有任务运行中")
    @GetMapping("/isVerificationTaskRun")
    @ApiImplicitParam(name = "businessCode", value = "合规业务code", dataTypeClass = String.class)
    public R<String> isVerificationTaskRun(@RequestParam("businessCode") String businessCode) {
        return R.success(iComplianceBusinessService.getTaskInfoByBusinessCodeAndCompanyId(businessCode, getLoginUser().getCompanyId()));
    }

    @Override
    @ApiOperation("根据code查询任务是否已使用")
    @GetMapping("/isUsedTaskStatus")
    @ApiImplicitParam(name = "businessCode", value = "合规业务code", dataTypeClass = String.class)
    public R<Boolean> isUsedTaskStatus(@RequestParam("businessCode") String businessCode) {
        return R.success(iComplianceBusinessService.isUsedTaskStatus(businessCode, getLoginUser().getCompanyId()));
    }


    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    @GetMapping("/detailsById")
    @ApiOperation("通过id查询详细信息")
   // @PreAuthorize("@ss.hasPermi('business:complianceBusiness')")
    public R<ComplianceBusiness> detailsById(@RequestParam("id") Long id) {
        return R.success(iComplianceBusinessService.detailsById(id,getLoginUser()));
    }

    
    @GetMapping("/detailsByBusiCode")
    @ApiOperation("通过busiCode查询详细信息")
    //@PreAuthorize("@ss.hasPermi('business:complianceBusiness')")
    public R<ComplianceBusiness> detailsByBusinessCode(String busiCode)
    {
        return R.success(iComplianceBusinessService.detailsByBusinessCode(busiCode,getLoginUser()));
    }

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    @Log(title = "合规业务表", businessType = OperateType.DELETE)
    @ApiOperation("批量删除数据")
    @DeleteMapping("/{ids}")
    //@PreAuthorize("@ss.hasPermi('business:complianceBusiness')")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        return iComplianceBusinessService.deleteByIds(ids);
    }

    @Override
    @Log(title = "合规业务表", businessType = OperateType.DELETE)
    @ApiOperation("删除合规业务数据")
    @DeleteMapping("/deleteBusinessy")
    public R<Boolean> deleteBusinessy(@RequestParam("bussinesCodes") String bussinesCodes) {
        return R.success(iComplianceBusinessService.deleteByBussinesCode(bussinesCodes,getLoginUser().getCompanyId()));
    }


    @Override
    @Log(title = "合规业务表", businessType = OperateType.UPDATE)
    @ApiOperation("更新合规状态")
    @GetMapping("/updateBusinessyStatus")
    public R<Boolean> updateBusinessyStatus(@RequestParam("bussinesCodes") String bussinesCodes,@RequestParam("complianceStatus") Integer complianceStatus) {
        return R.success(iComplianceBusinessService.updateBusinessyStatus(bussinesCodes,complianceStatus,getLoginUser().getCompanyId()));
    }

    /**
     * 新增接口
     *
     * @param taskRunInfo 新增数据
     * @return 结果
     */
    @Log(title = "合规业务表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口")
    @PostMapping("/insert")
   // @PreAuthorize("@ss.hasPermi('business:complianceBusiness')")
    public R<ComplianceBusiness> insert(@RequestBody @Validated({InsertGroup.class}) ComplianceBusiness techinfo) {
        techinfo.setCreateTime(LocalDateTime.now());
        techinfo.setCreatorId(getUserId());
        techinfo.setCreator(getUsername());
        return iComplianceBusinessService.insert(techinfo);
    }

    /**
     * 修改接口
     *
     * @param taskRunInfo 删除数据
     * @return 结果
     */
    @Log(title = "合规业务表", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/update")
    // @PreAuthorize("@ss.hasPermi('business:complianceBusiness')")
    public R<ComplianceBusiness> update(@RequestBody @Validated({UpdateGroup.class}) ComplianceBusiness techinfo) {
        techinfo.setUpdateTime(LocalDateTime.now());
        techinfo.setUpdaterId(getUserId());
        techinfo.setUpdater(getUsername());
        return iComplianceBusinessService.update(techinfo);
    }

    @Override
    @Log(title = "合规业务上传更新", businessType = OperateType.UPDATE)
    @PostMapping("/businessyPush")
    @ApiOperation("合规业务上传更新")
    public R<Boolean> businessyPush(@RequestBody @Valid ComplianceBusinessReq body)
    {
//        body.setCompanyId(getCompanyId());
//        body.setComplanyCode(getCompanyId().toString());

        return iComplianceBusinessService.businessPush(body);
    }

}
