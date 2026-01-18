package io.boot.fast.web.controller.business;

import io.boot.fast.api.government.ComplianceTechnologyApi;
import io.boot.fast.api.government.model.ComplianceTechnologyBody;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.dto.ComplianceTechnologyDto;
import io.boot.fast.dao.domain.entity.ComplianceTechnology;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.service.IAnnouncementNoticeService;
import io.boot.fast.services.service.IComplianceTechnologyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;


@RestController
@Api(tags = "合规技术表")
@RequestMapping("/business/ComplianceTechnology")
public class ComplianceTechnologyController extends BaseController implements ComplianceTechnologyApi {

    @Autowired
    IComplianceTechnologyService iComplianceTechnologyService;

    @Resource
    private IAnnouncementNoticeService announcementNoticeService;

    @GetMapping("/selectList")
    @ApiOperation("获取合规技术表")
    //@PreAuthorize("@ss.hasPermi('business:ComplianceTechnology')")
    public R<PageResult<ComplianceTechnology>> selectList(ComplianceTechnologyDto query)
    {
        startPage();
        List<ComplianceTechnology> reslist = iComplianceTechnologyService.selectList(query,getLoginUser());
        return toPage(reslist);
    }

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    @GetMapping("/detailsById")
    @ApiOperation("通过id查询详细信息")
    //@PreAuthorize("@ss.hasPermi('business:ComplianceTechnology')")
    public R<ComplianceTechnology> detailsById(@RequestParam("id") Long id) {
        return R.success(iComplianceTechnologyService.detailsById(id,getLoginUser()));
    }

    @GetMapping("/detailsByTechCode")
    @ApiOperation("通过techCode查询详细信息")
    //@PreAuthorize("@ss.hasPermi('business:ComplianceTechnology')")
    public R<ComplianceTechnology> detailsByTechCode(String techCode)
    {
        return R.success(iComplianceTechnologyService.detailsByTechCode(techCode,getLoginUser()));
    }

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    @Log(title = "合规技术表", businessType = OperateType.DELETE)
    @ApiOperation("批量删除数据")
    @DeleteMapping("/{ids}")
    //@PreAuthorize("@ss.hasPermi('business:ComplianceTechnology')")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        LoginUser loginUser = getLoginUser();
        return iComplianceTechnologyService.deleteByIds(ids, loginUser);
    }

    @Override
    @ApiOperation("删除合规技术表")
    @Log(title = "合规技术表", businessType = OperateType.DELETE)
    @DeleteMapping("/deleteTechnology")
    public R<Boolean> deleteTechnology(@RequestParam("technology") String technology) {
        return R.success(iComplianceTechnologyService.deleteByTechnologyCode(technology,getLoginUser()));
    }

    @Override
    @ApiOperation("校验是否有任务运行中")
    @GetMapping("/isVerificationTaskRun")
    public R<String> isVerificationTaskRun(@RequestParam("technology") String technology) {
        return R.success(iComplianceTechnologyService.getTaskInfoByBusinessCodeAndCompanyId(technology,getLoginUser().getCompanyId()));
    }

    @Override
    @ApiOperation("根据code查询任务是否已使用")
    @GetMapping("/isUsedTaskStatus")
    @ApiImplicitParam(name = "businessCode", value = "合规业务code", dataTypeClass = String.class)
    public R<Boolean> isUsedTaskStatus(@RequestParam("businessCode") String businessCode) {
        return R.success(iComplianceTechnologyService.isUsedTaskStatus(businessCode, getLoginUser().getCompanyId()));
    }

    /**
     * 新增接口
     *
     * @param taskRunInfo 新增数据
     * @return 结果
     */
    @Log(title = "合规技术表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口")
    @PostMapping("/insert")
   // @PreAuthorize("@ss.hasPermi('business:ComplianceTechnology')")
    public R<ComplianceTechnology> insert(@RequestBody @Validated({InsertGroup.class}) ComplianceTechnology techinfo) {
        techinfo.setCreateTime(LocalDateTime.now());
        techinfo.setCreatorId(getUserId());
        techinfo.setCreator(getUsername());
        return iComplianceTechnologyService.insert(techinfo);
    }

    /**
     * 修改接口
     *
     * @param taskRunInfo 删除数据
     * @return 结果
     */
    @Log(title = "合规技术表", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/update")
   // @PreAuthorize("@ss.hasPermi('business:ComplianceTechnology')")
    public R<ComplianceTechnology> update(@RequestBody @Validated({UpdateGroup.class}) ComplianceTechnology techinfo) {
        techinfo.setUpdateTime(LocalDateTime.now());
        techinfo.setUpdaterId(getUserId());
        techinfo.setUpdater(getUsername());
        return iComplianceTechnologyService.update(techinfo);
    }

    @Override
    @Log(title = "合规技术上传更新", businessType = OperateType.UPDATE)
    @PostMapping("/technologyPush")
    @ApiOperation("合规技术上传更新")
    public R<Boolean> technologyPush(@RequestBody ComplianceTechnologyBody technolog)
    {
        ComplianceTechnology indata = new ComplianceTechnology();
        BeanUtils.copyProperties(technolog,indata);

        return iComplianceTechnologyService.technologyPush(indata);
    }


    

}
