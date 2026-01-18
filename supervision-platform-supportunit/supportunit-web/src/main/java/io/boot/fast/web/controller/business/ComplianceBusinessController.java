package io.boot.fast.web.controller.business;

import io.boot.fast.api.company.model.CooperativeEnterpriseApplyBody;
import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.api.company.model.req.CooperativeEnterpriseApplyReq;
import io.boot.fast.api.government.model.res.TaskInfoRes;
import io.boot.fast.api.supportunit.ComplianceBusinessApi;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.ComplianceStatus;
import io.boot.fast.common.enums.CooperationStatus;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.dto.ComplianceBusinessDto;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.entity.ComplianceBusiness;
import io.boot.fast.dao.domain.vo.ComplianceBusinessVo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.feign.CompanyInfoContext;
import io.boot.fast.services.feign.client.BusinessTaskClient;
import io.boot.fast.services.feign.client.CooperativeEnterpriseApplyClientSup;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.IComplianceBusinessService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.CollectionUtils;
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
    private IComplianceBusinessService iComplianceBusinessService;

    @Resource
    private ICompanyInfoService companyInfoService;

    @Autowired
    private BusinessTaskClient businessTaskClient;

    @Resource
    private CooperativeEnterpriseApplyClientSup enterpriseApplyClientSup;
    /**
     * 合规业务技术子表
     * @ArchiverePortinfoDto
     * @return
     */
    @GetMapping("/selectList")
    @ApiOperation("合规业务表接口")
    @PreAuthorize("@ss.hasPermi('business:complianceBusiness')")
    public R<PageResult<ComplianceBusiness>> selectList(ComplianceBusinessDto portinfo) {
        startPage();
        portinfo.setServiceCompanyId(getCompanyId());
        List<ComplianceBusiness> list = iComplianceBusinessService.selectList(portinfo, getCooperativeCompanyCode());
        return toPage(list);
    }

    @GetMapping("/selectListWithChart")
    @ApiOperation("合规业务表接口,带统计图")
    @PreAuthorize("@ss.hasPermi('business:complianceBusiness')")
    public R<?> selectListWithChart(ComplianceBusinessDto portinfo) {
        portinfo.setServiceCompanyId(getCompanyId());
        return R.success(iComplianceBusinessService.selectListWithChart(portinfo));
    }


    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    @GetMapping("/detailsById")
    @ApiOperation("通过id查询详细信息")
    @PreAuthorize("@ss.hasPermi('business:complianceBusiness')")
    public R<ComplianceBusinessVo> detailsById(@RequestParam("id") Long id) { 
        return R.success(iComplianceBusinessService.detailsById(id));
    }

    /**
     * 通过businessCode查询任务列表
     *
     * @param businessCode 主键ID
     * @return
     */
    @GetMapping("/taskListByBusinessCode")
    @ApiOperation("通过businessCode查询任务列表")
    @PreAuthorize("@ss.hasPermi('business:complianceBusiness')")
    @ApiImplicitParam(name = "businessCode", value = "业务Code", dataTypeClass = Long.class, paramType = "query", required = true)
    public R<List<TaskInfoRes>> taskListByBusinessCode(@RequestParam("businessCode") String businessCode) {
        List<TaskInfoRes> taskInfoResList = businessTaskClient.getHgTaskInfoList(businessCode);
        return R.success(taskInfoResList);
    }

    @ApiOperation("校验是否有任务运行中")
    @GetMapping("/isVerificationTaskRun")
    @PreAuthorize("@ss.hasPermi('business:complianceBusiness')")
    @ApiImplicitParam(name = "businessCode", value = "业务Code", dataTypeClass = String.class, paramType = "query", required = true)
    public R<String> isVerificationTaskRun(@RequestParam("businessCode") String businessCode) {
        return iComplianceBusinessService.isVerificationTaskRun(businessCode, getCooperativeCompanyCode());
    }

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    @GetMapping("/detailsByBusinCode")
    @ApiOperation("通过businCode查询详细信息")
    @PreAuthorize("@ss.hasPermi('business:complianceBusiness')")
    public R<ComplianceBusinessVo> detailsByBusinCode(@RequestParam("String") String businCode) { 
        return R.success(iComplianceBusinessService.detailsByBusinessCode(businCode));
    }

    @ApiOperation("删除合规业务数据")
    @GetMapping("/deleteBusiness")
    @PreAuthorize("@ss.hasPermi('business:complianceBusiness')")
    public R<Boolean> deleteBusiness(@RequestParam("business") String business) {
        return R.success(iComplianceBusinessService.deleteBusiness(business,getCooperativeCompanyCode()));
    }

    /**
     * 新增接口
     *
     * @param taskRunTransInfo 新增数据
     * @return 结果
     */
    @Log(title = "合规业务表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口")
    @PostMapping("/insert")
    @PreAuthorize("@ss.hasPermi('business:complianceBusiness')")
    public R<ComplianceBusinessVo> insert(@RequestBody @Validated({InsertGroup.class}) ComplianceBusinessVo portinfo) {
        if (getLoginUser().getCompanyId() == null) {
            return R.error("超管没有企业关联信息，不能添加数据");
        }
        if (portinfo.getComplanyCode() == null) {
            return R.error("请选择合作企业");
        }
        ComplianceBusiness business = iComplianceBusinessService.detailsByBusinessName(portinfo.getBusinessName());
        // 判断合规业务名称是否存在
        if (business != null){
            return R.error("合规业务名称已存在");
        }
        portinfo.setServiceCompanyName(getCompanyName());
        portinfo.setServiceCompanyId(getCompanyId());
        portinfo.setProcessStatus(0);
        portinfo.setPerformanceStatus(0);
        portinfo.setComplianceStatus(ComplianceStatus.YC.getCode());
        // 查询合作企业信息
        CompanyInfo companyInfo = companyInfoService.selectByCode(portinfo.getComplanyCode());
        portinfo.setCompanyId(companyInfo.getId());
        // 查询合作申请信息
        try {
            CompanyInfoContext.setCompanyInfo(companyInfo);
            CooperativeEnterpriseApplyReq applyReq = new CooperativeEnterpriseApplyReq();
            applyReq.setCooperativeCompanyCode(getLoginUser().getCooperativeCompanyCode());
            applyReq.setServiceCompanyId(getLoginUser().getCompanyId());
            R<PageResult<CooperativeEnterpriseApplyBody>> applyBodyR = enterpriseApplyClientSup.selectListRes(applyReq);
            // 查询合作企业信息
            if (applyBodyR.isSuccess() && applyBodyR.getData() != null) {
                List<CooperativeEnterpriseApplyBody> applyBodyList = applyBodyR.getData().getList();
                // 如果没有申请记录
                if (CollectionUtils.isEmpty(applyBodyList)) {
                    return R.error("请先申请合作企业");
                }
                // 核心逻辑：遍历所有申请记录，计算最终状态和时间范围
                LocalDateTime minStart = null;
                LocalDateTime maxEnd = null;
                for (CooperativeEnterpriseApplyBody body : applyBodyList) {
                    LocalDateTime start = body.getStarttime();
                    LocalDateTime end = body.getEndtime();
                    // 1. 计算时间范围（最早的开始，最晚的结束）
                    if (minStart == null || start.isBefore(minStart)) minStart = start;
                    if (maxEnd == null || end.isAfter(maxEnd)) maxEnd = end;
                }
                // 判断履约时间是否在有效期内
                if (minStart.isAfter(portinfo.getPerformanceStart())){
                    return R.error("履约时间不在合作企业合作期限内,请确认开始时间");
                }
                // 判断履约时间是否在有效期内
                if (maxEnd.isBefore(portinfo.getPerformanceEnd())){
                    return R.error("履约时间不在合作企业合作期限内,请确认结束时间");
                }
            }
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
        return iComplianceBusinessService.insert(portinfo,getLoginUser());
    }

    /**
     * 合规业务技术数据添加修改接口
     *
     * @param addBusinessDto
     * @return
     */
    @Log(title = "合规业务提交保存和修改", businessType = OperateType.UPDATE)
    @PostMapping("/insertAndUpdate")
    @ApiOperation("合规业务提交保存和修改")
    @PreAuthorize("@ss.hasPermi('business:complianceBusiness')")
    public R<ComplianceBusinessVo> insertAndUpdate(@RequestBody @Valid ComplianceBusinessVo addBusinessvo) {
        if(addBusinessvo.getBusinessCode() == null) return R.error();
        return iComplianceBusinessService.insertAndUpdate(addBusinessvo, getLoginUser());
    }

    /**
     * 修改接口
     *
     * @param ArchiverePortinfo 删除数据
     * @return 结果
     */
    @Log(title = "合规业务表", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/update")
    @PreAuthorize("@ss.hasPermi('business:complianceBusiness')")
    public R<ComplianceBusinessVo> update(@RequestBody @Validated({UpdateGroup.class}) ComplianceBusinessVo portinfo) {
        // portinfo.setUpdateTime(LocalDateTime.now());
        // portinfo.setUpdaterId(getUserId());
        // portinfo.setUpdater(getUsername());
        return iComplianceBusinessService.update(portinfo,getLoginUser());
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
    @PreAuthorize("@ss.hasPermi('business:complianceBusiness')")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        return iComplianceBusinessService.deleteByIds(ids, getCooperativeCompanyCode());
    }

    /**
     * 合规业务提交政府端审批
     *
     * @param taskId
     * @return
     */
    @GetMapping("/submitFlowBusinessCode")
    @ApiOperation("合规业务提交政府端审批businessCode")
    @PreAuthorize("@ss.hasPermi('business:complianceBusiness')")
    public R<Void> submitFlowTechCode(@RequestParam("businessCode") String businessCode) {
        return iComplianceBusinessService.submitFlowBusinessCode(businessCode, getLoginUser());
    }


    /*
     * 同步保存到政府端
     */
    @ApiOperation("合规业务提交到政府端")
    @GetMapping("/businessPush")
    @PreAuthorize("@ss.hasPermi('business:complianceBusiness')")
    public R<Void> businessPush(@RequestBody @Valid ComplianceBusinessVo businessfo)
    {
        return iComplianceBusinessService.businessPush(businessfo);
    }

    /*
     * 同步保存到政府端
     */
    @ApiOperation("合规业务提交到政府端Code")
    @GetMapping("/businessCodePush")
    @PreAuthorize("@ss.hasPermi('business:complianceBusiness')")
    public R<Void> businessCodePush(@RequestParam("businessCode") String businessCode)
    {
        log.debug("businessCodePush ---->>> {} ",businessCode);
        return iComplianceBusinessService.businessCodePush(businessCode);
    }


    /**
     * 流程审批回调
     *
     * @return
     */
    @PostMapping("/approveNotify")
    @Log(title = "合规业务流程审批回调", businessType = OperateType.OTHER)
    @ApiOperation("合规业务流程审批回调")
    public R<Void> approveNotify(@RequestBody @Valid ApproveNotifyReq approveNotifyReq) {
        return iComplianceBusinessService.approveNotify(approveNotifyReq);
    }
}
