package io.boot.fast.web.controller.business;


import io.boot.fast.api.company.CooperativeEnterpriseApplyApi;
import io.boot.fast.api.company.model.CooperativeEnterpriseApplyBody;
import io.boot.fast.api.company.model.req.AnnouncementNoticeReq;
import io.boot.fast.api.company.model.req.CompanyCountReq;
import io.boot.fast.api.company.model.req.CooperativeEnterpriseApplyReq;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageRequest;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.NoticeBusinessTypeEnum;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.bean.BeanUtils;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.entity.AnnouncementNotice;
import io.boot.fast.dao.domain.entity.CooperativeEnterpriseApply;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.feign.client.UnitAnnouncementClient;
import io.boot.fast.services.service.IAnnouncementNoticeService;
import io.boot.fast.services.service.ICooperativeEnterpriseApplyService;
import io.boot.fast.services.service.ITaskErrorBaseService;
import io.boot.fast.services.service.ITaskHgComplanyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static io.boot.fast.common.utils.uuid.IdUtils.generateIdFromUuid;


@RestController
@Api(tags = "企业合作申请表")
@RequestMapping("/business/enterpriseApply")
@RequiredArgsConstructor
public class CooperativeEnterpriseApplyController extends BaseController implements CooperativeEnterpriseApplyApi {

    private final  ICooperativeEnterpriseApplyService enterpriseApplyService;

    private final ITaskErrorBaseService taskErrorBaseService;

    private final  ITaskHgComplanyService iTaskHgComplanyService;

    private final  IAnnouncementNoticeService announcementNoticeService;

    private final UnitAnnouncementClient unitAnnouncementClient;

    /**
     * 查询企业合作申请列表
     *
     * @param enterpriseApplyReq
     * @return
     */
    @GetMapping("/selectList")
    @ApiOperation("查询企业合作申请列表")
    @PreAuthorize("@ss.hasPermi('business:enterpriseApply')")
    public R<PageResult<CooperativeEnterpriseApply>> selectList(CooperativeEnterpriseApplyReq enterpriseApplyReq) {
        startPage();
        List<CooperativeEnterpriseApply> list = enterpriseApplyService.selectList(enterpriseApplyReq);
        return toPage(list);
    }

    /**
     * 查询企业合作申请列表
     *
     * @param enterpriseApplyReq
     * @return
     */
    @Override
    @PostMapping("/selectListRes")
    @ApiOperation("合规端查询企业合作申请列表")
    public R<PageResult<CooperativeEnterpriseApplyBody>> selectListRes(@RequestBody CooperativeEnterpriseApplyReq enterpriseApplyReq) {
        PageRequest pageRequest = new PageRequest();
        pageRequest.setPageSize(enterpriseApplyReq.getPageSize());
        pageRequest.setPageNum(enterpriseApplyReq.getPageNum());
        startPage(pageRequest);
        return enterpriseApplyService.selectListRes(enterpriseApplyReq);
    }

    /**
     * 新增企业合作申请
     *
     * @param enterpriseApplyBody
     */
    @Override
    @Log(title = "企业合作申请表", businessType = OperateType.INSERT)
    @PostMapping("/cooperativeApply")
    @ApiOperation("新增企业合作申请")
    public R<Boolean> cooperativeApply(@RequestBody @Validated({InsertGroup.class}) CooperativeEnterpriseApplyBody enterpriseApplyBody) {
        CooperativeEnterpriseApply enterpriseApply = new CooperativeEnterpriseApply();
        BeanUtils.copyProperties(enterpriseApplyBody, enterpriseApply);
        enterpriseApply.setApplyStatus(0);
        enterpriseApply.setApplyTime(LocalDateTime.now());
        enterpriseApply.setCreateTime(LocalDateTime.now());
        enterpriseApply.setCreatorId(getUserId());
        enterpriseApply.setCreator(getUsername());
        R<Boolean> booleanR = enterpriseApplyService.insert(enterpriseApply);
        if (booleanR.isSuccess()){
            //发送申请信息
            AnnouncementNotice announcementNotice = new AnnouncementNotice();
            announcementNotice.setType(2);
            announcementNotice.setReadStatus(0);
            announcementNotice.setId(generateIdFromUuid());
            announcementNotice.createBaseInfo();
            announcementNotice.setCompanyId(getLoginUser().getCompanyId().toString());
            announcementNotice.setPublishTime(LocalDateTime.now());
            announcementNotice.setTitle("合作申请通知");
            announcementNotice.setContent("收到"+enterpriseApply.getServiceCompanyName()+"发起的"+
                    enterpriseApply.getStarttime()+"到"+enterpriseApply.getEndtime()+"的合作申请，请尽快处理！");
            announcementNotice.setBusinessType(NoticeBusinessTypeEnum.COMPANY_APPLY.getBusinessType());
            announcementNoticeService.save(announcementNotice);
        }

        return booleanR;
    }

    /**
     * 修改企业合作申请
     *
     * @param enterpriseApplyBody
     */
    @Override
    @Log(title = "企业合作申请表", businessType = OperateType.UPDATE)
    @PostMapping("/update")
    @ApiOperation("修改企业合作申请")
    public R<Boolean> update(@RequestBody @Validated({UpdateGroup.class}) CooperativeEnterpriseApplyBody enterpriseApplyBody) {
        CooperativeEnterpriseApply enterpriseApply = new CooperativeEnterpriseApply();
        BeanUtils.copyProperties(enterpriseApplyBody, enterpriseApply);
        enterpriseApply.setUpdateTime(LocalDateTime.now());
        enterpriseApply.setUpdaterId(getUserId());
        enterpriseApply.setUpdater(getUsername());
        enterpriseApply.setUpdater(getUsername());
        return R.success(enterpriseApplyService.updateById(enterpriseApply));
    }

    /**
     * 审批企业合作申请
     *
     * @param id
     * @param applyStatus
     * @param approvalRemarks
     */
    @Log(title = "企业合作申请表", businessType = OperateType.UPDATE)
    @GetMapping("/approval")
    @ApiOperation("审批企业合作申请")
    @PreAuthorize("@ss.hasPermi('business:enterpriseApply')")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "申请id", dataTypeClass = Long.class, paramType = "query"),
            @ApiImplicitParam(name = "applyStatus", value = "审批状态 0申请中 1已通过 2未通过 ", dataTypeClass = Integer.class, paramType = "query"),
            @ApiImplicitParam(name = "approvalRemarks", value = "审批备注", dataTypeClass = String.class, paramType = "query"),
    })
    public R<Boolean> approval(@RequestParam("id") Long id,
                               @RequestParam("applyStatus") Integer applyStatus,
                               @RequestParam("approvalRemarks") String approvalRemarks) {
        CooperativeEnterpriseApply enterpriseApply = enterpriseApplyService.getById(id);
        if (enterpriseApply == null) {
           return R.error("审批数据不存在");
        }
        if (enterpriseApply.getApplyStatus() != 0) {
            return R.error("不符合审批状态");
        }
        enterpriseApply.setApprovalRemarks(approvalRemarks);
        enterpriseApply.setId(id);
        enterpriseApply.setApplyStatus(applyStatus);
        enterpriseApply.setUpdateTime(LocalDateTime.now());
        enterpriseApply.setApprovalTime(LocalDateTime.now());
        enterpriseApply.setUpdaterId(getUserId());
        enterpriseApply.setUpdater(getUsername());
        enterpriseApply.setUpdater(getUsername());
        Boolean res = enterpriseApplyService.approval(enterpriseApply);
        if (res){
            //发送申请信息
            final AnnouncementNoticeReq announcementNotice = getAnnouncementNotice(applyStatus, enterpriseApply);
            unitAnnouncementClient.receive(announcementNotice);
        }
        return R.success(res);
    }

    private AnnouncementNoticeReq getAnnouncementNotice(Integer applyStatus, CooperativeEnterpriseApply enterpriseApply) {
        AnnouncementNoticeReq announcementNotice = new AnnouncementNoticeReq();
        announcementNotice.setType(2);
        announcementNotice.setCompanyId(enterpriseApply.getServiceCompanyId().toString());
        announcementNotice.setTitle("合作申请通知");
        if (applyStatus == 1) { //申请通过
            announcementNotice.setContent("您申请的与"+ getLoginUser().getCompanyName() +
                    enterpriseApply.getStarttime()+"到"+ enterpriseApply.getEndtime()+"的合作申请已通过！");
        }else {  //申请退回
            announcementNotice.setContent("您申请的与"+ getLoginUser().getCompanyName() +
                    enterpriseApply.getStarttime()+"到"+ enterpriseApply.getEndtime()+"的合作申请已退回，退回原因：" +
                    enterpriseApply.getApprovalRemarks()+ "！");
        }
        announcementNotice.setBusinessType(NoticeBusinessTypeEnum.COMPANY_APPLY.getBusinessType());
        return announcementNotice;
    }

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    @Override
    @GetMapping("/detailsById")
    @ApiOperation("通过id查询详细信息")
    public R<CooperativeEnterpriseApplyBody> detailsById(@RequestParam("id") Long id) {
        CooperativeEnterpriseApplyBody enterpriseApplyBody = new CooperativeEnterpriseApplyBody();
        CooperativeEnterpriseApply enterpriseApply = enterpriseApplyService.getById(id);
        BeanUtils.copyProperties(enterpriseApply, enterpriseApplyBody);
        return R.success(enterpriseApplyBody);
    }

    /**
     * 通过服务商ID删除合作申请
     *
     * @param serviceCompanyIds 主键ID
     * @return
     */
    @Override
    @GetMapping("/deleteByServiceCompanyId")
    @ApiOperation("通过服务商ID删除合作申请")
    public R<Boolean> deleteByServiceCompanyId(@RequestParam("serviceCompanyIds") Long[] serviceCompanyIds) {
        return enterpriseApplyService.deleteByServiceCompanyId(serviceCompanyIds);
    }

    /**
     * 通过id查询详细信息
     *
     * @param serviceCompanyId 服务商ID
     * @param cooperativeCompanyCode 合作企业code
     * @return
     */
    @Override
    @GetMapping("/detailsByCompanyCode")
    @ApiOperation("查询合作申请详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "serviceCompanyId", value = "服务商ID", dataTypeClass = Long.class, paramType = "query"),
            @ApiImplicitParam(name = "cooperativeCompanyCode", value = "合作企业code", dataTypeClass = String.class, paramType = "query")
    })
    public R<CooperativeEnterpriseApplyBody> detailsByCompanyCode(@RequestParam("serviceCompanyId") Long serviceCompanyId,
                                                         @RequestParam("cooperativeCompanyCode") String cooperativeCompanyCode) {
        CooperativeEnterpriseApplyBody enterpriseApplyBody = new CooperativeEnterpriseApplyBody();
        CooperativeEnterpriseApply enterpriseApply = enterpriseApplyService.detailsByCompanyCodeAndCompanyId(serviceCompanyId ,cooperativeCompanyCode);
        BeanUtils.copyProperties(enterpriseApply, enterpriseApplyBody);
        return R.success(enterpriseApplyBody);
    }

    @Override
    @GetMapping("/countErrorReview")
    @ApiOperation("统计合规服务商异常数量、技术、业务数量")
    public R<CompanyCountReq> companyCount(@RequestParam("companyId") Long companyId) {
        CompanyCountReq countReq = new CompanyCountReq();
        countReq.setViolationCount(taskErrorBaseService.taskErrorBaseCount());
        countReq.setProblemCount(taskErrorBaseService.taskErrorReviewCount(companyId));
        Map<String, Object> objectMap = iTaskHgComplanyService.getTaskInfoUseCount(companyId.toString(),null);
        countReq.setTechCount(((Long) objectMap.get("techcount")).intValue());
        countReq.setBusinessCount(((Long) objectMap.get("businecount")).intValue());
        return R.success(countReq);
    }
}
