package io.boot.fast.web.controller.business;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import io.boot.fast.api.company.model.req.AnnouncementNoticeReq;
import io.boot.fast.api.government.ArchivedReportInfoApi;
import io.boot.fast.api.government.model.req.ArchivedReportReq;
import io.boot.fast.api.government.model.res.ArchivedReportRes;
import io.boot.fast.api.government.model.res.ArchivedReportReviewRes;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageRequest;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.FeedBackType;
import io.boot.fast.common.enums.NoticeBusinessTypeEnum;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.enums.ReportLogType;
import io.boot.fast.common.utils.bean.BeanUtils;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.dto.CompanyApprovalReq;
import io.boot.fast.dao.domain.entity.*;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.feign.client.GovAnnouncementClient;
import io.boot.fast.services.feign.client.UnitAnnouncementClient;
import io.boot.fast.services.service.IAnnouncementNoticeService;
import io.boot.fast.services.service.IArchivedReportLogService;
import io.boot.fast.services.service.IArchivedReportReviewService;
import io.boot.fast.services.service.IArchivedReportService;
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
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

import static io.boot.fast.common.utils.uuid.IdUtils.generateIdFromUuid;

@RestController
@Api(tags = "归档报告表")
@RequestMapping("/business/archivedReportInfo")
public class ArchivedReportController extends BaseController implements ArchivedReportInfoApi {

    @Autowired
    private IArchivedReportService archivedReportService;

    @Resource
    private IArchivedReportLogService reportLogService;

    @Resource
    private IArchivedReportReviewService reportReviewService;

    @Resource
    private IAnnouncementNoticeService announcementNoticeService;

    @Resource
    private GovAnnouncementClient govAnnouncementClient;

    @Resource
    private UnitAnnouncementClient unitAnnouncementClient;

    /**
     * 归档报告表列表
     *
     * @return
     */
    @Override
    @PostMapping("/selectList")
    @ApiOperation("归档报告表列表接口")
    public R<PageResult<ArchivedReportRes>> selectList(@RequestBody ArchivedReportReq archivedReport) {
        PageRequest pageRequest = new PageRequest();
        pageRequest.setPageSize(archivedReport.getPageSize());
        pageRequest.setPageNum(archivedReport.getPageNum());
        startPage(pageRequest);
        return R.success(archivedReportService.selectList(archivedReport));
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
    public R<ArchivedReportRes> detail(@RequestParam("id") Long id) {
        return R.success(archivedReportService.detailsById(id));
    }

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    @Log(title = "归档报告表", businessType = OperateType.DELETE)
    @ApiOperation("批量删除数据")
    @DeleteMapping("/{ids}")
    @PreAuthorize("@ss.hasPermi('business:archivedReportInfo')")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        return archivedReportService.deleteByIds(ids);
    }

    /**
     * 新增接口
     *
     * @param archivedReport 新增数据
     * @return 结果
     */
    @Log(title = "归档报告表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口")
    @PostMapping("/insert")
    @PreAuthorize("@ss.hasPermi('business:archivedReportInfo')")
    public R<Void> insert(@RequestBody @Validated({InsertGroup.class}) ArchivedReport archivedReport) {
        archivedReport.setCreateTime(LocalDateTime.now());
        archivedReport.setCreatorId(getUserId());
        archivedReport.setCreator(getUsername());
        archivedReport.setArchiveStatus(0);
        archivedReport.setCompanyReviewStatus(0);
        archivedReport.setGovernReviewStatus(0);
        return archivedReportService.insert(archivedReport);
    }

    /**
     * 暂存整改接口
     *
     * @param reviewRes 删除数据
     * @return 结果
     */
    @Log(title = "归档报告表", businessType = OperateType.UPDATE)
    @ApiOperation("暂存整改接口")
    @PostMapping("/temporaryUpdate")
    @Override
    public R<Boolean> temporaryUpdate(@RequestBody @Validated({UpdateGroup.class}) ArchivedReportReviewRes reviewRes) {
        ArchivedReportReview report = reportReviewService.getById(reviewRes.getId());
        if (report == null) {
            return R.error("报告数据不存在");
        }
        // 保存报告关联表信息
        ArchivedReportReview review = new ArchivedReportReview();
        BeanUtils.copyProperties(reviewRes, review);
        review.setUpdateTime(LocalDateTime.now());
        review.setUpdateStatus(1);
        review.setUpdaterId(getLoginUser().getCompanyId());
        review.setUpdater(getLoginUser().getCompanyName());
        return R.success(reportReviewService.updateById(review));
    }

    /**
     * 修改接口
     *
     * @param reportReq 删除数据
     * @return 结果
     */
    @Log(title = "归档报告表", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/update")
    @Override
    public R<Boolean> update(@RequestBody @Validated({UpdateGroup.class}) ArchivedReportReq reportReq) {
        ArchivedReport report = archivedReportService.getById(reportReq.getId());
        if (report == null) {
            return R.error("数据不存在");
        }
        ArchivedReport archivedReport = new ArchivedReport();
        BeanUtils.copyProperties(reportReq, archivedReport);
        archivedReport.setUpdateTime(LocalDateTime.now());
        archivedReport.setUpdaterId(getUserId());
        archivedReport.setUpdater(getUsername());
        if (report.getSourceType() == FeedBackType.COMPANY.getCode()) {
            // 每次修改 重置审批状态
            archivedReport.setCompanyReviewStatus(1);
            archivedReport.setGovernReviewStatus(0);
        } else {
            // 每次修改 重置审批状态
            archivedReport.setCompanyReviewStatus(0);
            archivedReport.setGovernReviewStatus(3);
        }

        Boolean res = archivedReportService.update(archivedReport, reportReq.getReportReviewRes());
        if (res) {
            //添加操作日志
            ArchivedReportLog reportLog = new ArchivedReportLog();
            if (report.getSourceType() == FeedBackType.COMPANY.getCode()) {
                // 发送消息通知
                String title = "审查报告待审批通知";
                String content = "收到" + reportReq.getCompanyIdName() + "发起的审查报告待审批，报告编号【" + reportReq.getReportCode()+"】，请及时处理";
                govAnnouncementClient.sendNoticeMessage(title, content, NoticeBusinessTypeEnum.EVENT_APPEAL.getBusinessType());
                reportLog.setLogTitle("企业修改审查报告");
                reportLog.setLogType(ReportLogType.COMPANY_APPEAL.getIntCode());
            } else {
                // 发送消息通知
                AnnouncementNotice announcementNotice = new AnnouncementNotice();
                announcementNotice.setReadStatus(0);
                announcementNotice.createBaseInfo();
                announcementNotice.setCompanyId(report.getCompanyId().toString());
                announcementNotice.setType(2);
                announcementNotice.setBusinessType(NoticeBusinessTypeEnum.REPORT.getBusinessType());
                announcementNotice.setId(generateIdFromUuid());
                announcementNotice.setPublishTime(LocalDateTime.now());
                String title = "审查报告待审批通知";
                announcementNotice.setTitle(title);
                String content = "收到" + reportReq.getCompanyIdName() + "发起的审查报告待审批，报告编号【" + reportReq.getReportCode()+"】，请及时处理";
                announcementNotice.setContent(content);
                announcementNoticeService.save(announcementNotice);
                reportLog.setLogTitle("合规修改审查报告");
                reportLog.setLogType(ReportLogType.UINT_APPEAL.getIntCode());
            }
            reportLog.setReportId(archivedReport.getId());
            reportLog.setPersonCharge(archivedReport.getPersonCharge());
            reportLog.setCompanyId(report.getCompanyId());
            reportLog.setServiceCompanyId(report.getServiceCompanyId());
            if (report.getServiceCompanyId() !=null) {
                reportLog.setCompanyName(report.getServiceCompanyName());
            } else {
                reportLog.setCompanyName(report.getCompanyIdName());
            }
            reportLog.setRectificationPlan(archivedReport.getRectificationPlan());
            reportLog.setReviewConclusion(archivedReport.getReviewConclusion());
            reportLog.setRiskAssessment(archivedReport.getRiskAssessment());
            reportLog.setCreator(report.getCompanyIdName());
            reportLog.setCreateTime(LocalDateTime.now());
            reportLogService.insert(reportLog);
        }
        return R.success(true);
    }

    /**
     * 校验接口 Todo add hb 20250513
     *
     * @param id 主键ID
     * @return
     */
    @Log(title = "归档报告表校验接口", businessType = OperateType.OTHER)
    @GetMapping("/check")
    @ApiOperation("校验接口")
    public R<Void> check(@RequestParam("id") Long id) {
        return R.success();
    }

    /**
     * 生成合规服务商报告
     *
     * @return
     */
    @Log(title = "生成合规服务商报告", businessType = OperateType.OTHER)
    @GetMapping("/generateReport")
    @ApiOperation("生成合规服务商报告")
    public R<Boolean> generateReport() {
        archivedReportService.generateUnitReport();
        return R.success(true);
    }

    /**
     * 生成企业报告
     *
     * @return
     */
    @Log(title = "生成企业报告", businessType = OperateType.OTHER)
    @GetMapping("/generateCompanyReport")
    @PreAuthorize("@ss.hasPermi('business:archivedReportInfo')")
    @ApiOperation("生成企业报告")
    public R<Boolean> generateCompanyReport() {
        archivedReportService.generateCompanyReport();
        return R.success(true);
    }

    /**
     * 企业审批接口
     *
     * @param id 主键ID
     * @return
     */
    @Log(title = "企业审批接口", businessType = OperateType.OTHER)
    @GetMapping("/companyApproval")
    @ApiOperation("企业审批接口")
    public R<Boolean> companyApproval(@RequestParam("id") Long id,
                                      @RequestParam("companyReviewStatus") Integer companyReviewStatus,
                                      @RequestParam("companyResult") String companyResult) {
        ArchivedReport report =  archivedReportService.getById(id);
        if (report == null){
            return R.error("报告数据不存在");
        }
        LoginUser loginUser = getLoginUser();

        boolean res = archivedReportService.companyApproval(id, companyReviewStatus, companyResult, loginUser);
        if (res) {
            // 发送消息通知
            final AnnouncementNoticeReq noticeReq = getAnnouncementNoticeReq(companyReviewStatus, companyResult, report.getReportCode(), report.getServiceCompanyId());
            unitAnnouncementClient.receive(noticeReq);
        }
        return R.success(res);
    }

    private static AnnouncementNoticeReq getAnnouncementNoticeReq(Integer companyReviewStatus, String companyResult, String reportCode, Long companyId) {
        String content;
        String title;
        if (companyReviewStatus == 1){
            content = "您发起的合规审查报告，报告编号【" + reportCode +"】，审核已通过";
            title = "审查报告通过通知";
        }else {
            content = "您发起的合规审查报告，报告编号【" + reportCode +"】，审核已驳回，驳回原因：" + companyResult;
            title = "审查报告退回通知";
        }
        AnnouncementNoticeReq noticeReq = new AnnouncementNoticeReq();
        noticeReq.setTitle(title);
        noticeReq.setCompanyId(companyId.toString());
        noticeReq.setContent(content);
        noticeReq.setBusinessType(NoticeBusinessTypeEnum.REPORT.getBusinessType());
        return noticeReq;
    }

    /**
     * 企业批量审批接口
     */
    @Log(title = "企业批量审批接口", businessType = OperateType.OTHER)
    @PostMapping("/batchCompanyApproval")
    @ApiOperation("企业审批接口")
    public R<Boolean> batchCompanyApproval(@RequestBody CompanyApprovalReq companyApprovalReq) {
        LoginUser loginUser = getLoginUser();
        if (CollectionUtils.isEmpty(companyApprovalReq.getIds())) {
            return R.error("操作失败");
        }
        AtomicBoolean res = new AtomicBoolean(false);
        companyApprovalReq.getIds().forEach(id -> {
            res.set(archivedReportService.companyApproval(id, companyApprovalReq.getCompanyReviewStatus(), companyApprovalReq.getCompanyResult(), loginUser));
        });

        if (res.get()) {
            // 发送消息通知
            // 查询审查报告
            List<ArchivedReport> reports = archivedReportService.reportListByIds(companyApprovalReq.getIds());
            if (CollectionUtils.isNotEmpty(reports)) {
                String codes = reports.stream()
                        .map(ArchivedReport::getReportCode)
                        .collect(Collectors.joining(", "));
                final AnnouncementNoticeReq noticeReq = getAnnouncementNoticeReq(companyApprovalReq.getCompanyReviewStatus(), companyApprovalReq.getCompanyResult(),
                        codes, reports.get(0).getServiceCompanyId());
                unitAnnouncementClient.receive(noticeReq);
            }
        }
        return R.success(true);
    }

    /**
     * 政府审批接口
     *
     * @param id 主键ID
     * @return
     */
    @Log(title = "政府审批接口", businessType = OperateType.OTHER)
    @GetMapping("/governApproval")
    @ApiOperation("政府审批接口")
    @Override
    public R<Boolean> governApproval(@RequestParam("id") Long id,
                                     @RequestParam("governReviewStatus") Integer governReviewStatus,
                                     @RequestParam("governReviewResult") String governReviewResult) {
        ArchivedReport report = archivedReportService.getById(id);
        if (report == null) {
            return R.error("数据不存在");
        }
        ArchivedReport archivedReport = new ArchivedReport();
        LocalDateTime now = LocalDateTime.now();
        archivedReport.setUpdateTime(now);
        archivedReport.setUpdaterId(getUserId());
        archivedReport.setUpdater(getUsername());
        archivedReport.setId(id);
        archivedReport.setGovernReviewStatus(governReviewStatus);
        archivedReport.setGovernReviewResult(governReviewResult);
        if (governReviewStatus == 1) {
            archivedReport.setArchiveStatus(1);
            archivedReport.setArchiveTime(now);
        } else if (governReviewStatus == 2) {
            // 判断提交报告方是否是企业
            if (report.getSourceType() == FeedBackType.COMPANY.getCode()) {
                archivedReport.setCompanyReviewStatus(4);
            } else {
                archivedReport.setCompanyReviewStatus(3);
            }
        }

        Boolean res = archivedReportService.update(archivedReport, new ArrayList<>());
        if (res) {
            //添加操作日志
            ArchivedReportLog reportLog = new ArchivedReportLog();
            reportLog.setLogTitle("政府审批");
            reportLog.setLogType(ReportLogType.GOVERNMENT_APPROVAL.getIntCode());
            reportLog.setReportId(id);
            reportLog.setReviewResult(governReviewResult);
            reportLog.setCompanyId(report.getCompanyId());
            reportLog.setServiceCompanyId(report.getServiceCompanyId());
            reportLog.setCompanyName("政府");
            reportLog.setReviewStatus(governReviewStatus);
            reportLog.setCreator("admin");
            reportLog.setCreateTime(LocalDateTime.now());
            reportLogService.insert(reportLog);
            // 发送消息通知
            if (report.getSourceType() == 1 ) {
                String content;
                String title;
                if (governReviewStatus == 1){
                    content = "您发起的合规审查报告，报告编号【" + report.getReportCode() +"】，审核已通过";
                    title = "审查报告通过通知";
                }else {
                    content = "您发起的合规审查报告，报告编号【" + report.getReportCode() +"】，审核已驳回，驳回原因：" + governReviewResult;
                    title = "审查报告退回通知";
                }
                // 发送企业端通知
                announcementNoticeService.sendNoticeMessage(title ,content , NoticeBusinessTypeEnum.REPORT.getBusinessType());

            }else {
                //发送合规端通知
                final AnnouncementNoticeReq noticeReq = getAnnouncementNoticeReq(governReviewStatus, governReviewResult, report.getReportCode(),
                        report.getServiceCompanyId());
                unitAnnouncementClient.receive(noticeReq);
            }
        }

        return R.success(true);
    }


}
