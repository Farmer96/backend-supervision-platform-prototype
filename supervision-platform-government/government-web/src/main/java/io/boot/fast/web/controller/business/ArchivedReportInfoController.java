package io.boot.fast.web.controller.business;

import io.boot.fast.api.government.model.req.ArchivedReportReq;
import io.boot.fast.api.government.model.res.ArchivedReportRes;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.ComplianceUnitAbilityCode;
import io.boot.fast.common.enums.FeedBackType;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.dao.domain.dto.GovernApprovalReq;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.services.feign.CompanyInfoContext;
import io.boot.fast.services.feign.client.ArchivedReportInfoClientGov;
import io.boot.fast.services.service.ICompanyCoefficientConfigService;
import io.boot.fast.services.service.ICompanyInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@Api(tags = "结果上报")
@RequestMapping("/business/archivedReportInfo")
public class ArchivedReportInfoController {

    @Resource
    private ArchivedReportInfoClientGov archivedReportInfoClientGov;

    @Resource
    private ICompanyInfoService companyInfoService;

    @Autowired
    private ICompanyCoefficientConfigService coefficientConfigService;

    /**
     * 政府审批接口
     *
     * @param id 主键ID
     * @return
     */
    @Log(title = "政府审批接口", businessType = OperateType.OTHER)
    @GetMapping("/governApproval")
    @ApiOperation("政府审批接口")
    @PreAuthorize("@ss.hasPermi('business:archivedReportInfo')")
    public R<Boolean> governApproval(@RequestParam("id") Long id,
                                     @RequestParam("governReviewStatus") Integer governReviewStatus,
                                     @RequestParam("governReviewResult") String governReviewResult) {
        try {
            CompanyInfo companyInfo = companyInfoService.getById(1);
            CompanyInfoContext.setCompanyInfo(companyInfo);
            R<Boolean> res = archivedReportInfoClientGov.governApproval(id, governReviewStatus, governReviewResult);
            if (res.isSuccess()) {
                // 归档报告信息
                R<ArchivedReportRes> reportResR = archivedReportInfoClientGov.detail(id);
                if (reportResR.isSuccess() && reportResR.getData() != null) {
                    ArchivedReportRes reportRes = reportResR.getData();
                    Long companyId;
                    if (reportRes.getSourceType() == FeedBackType.COMPANY.getCode()) {
                        companyId = reportRes.getCompanyId();
                    } else {
                        companyId = reportRes.getServiceCompanyId();
                    }
                    // 报告审核通过 企业加分
                    if (governReviewStatus == 1) {
                        coefficientConfigService.calculateAddScore(
                                companyId, ComplianceUnitAbilityCode.REPORT.getCode(),
                                reportRes.getReportTitle());
                    }
                }
            }
            return R.success(res.isSuccess());
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    /**
     * 政府审批接口
     *
     * @param id 主键ID
     * @return
     */
    @Log(title = "政府审批接口", businessType = OperateType.OTHER)
    @PostMapping("/batchGovernApproval")
    @ApiOperation("政府审批接口")
    @PreAuthorize("@ss.hasPermi('business:archivedReportInfo')")
    public R<Boolean> batchGovernApproval(@RequestBody GovernApprovalReq governApprovalReq) {
        if (CollectionUtils.isEmpty(governApprovalReq.getIds())) {
            return R.error("请选择数据");
        }
        try {
            CompanyInfo companyInfo = companyInfoService.getById(1);
            CompanyInfoContext.setCompanyInfo(companyInfo);
            governApprovalReq.getIds().forEach(id -> {
                R<Boolean> res = archivedReportInfoClientGov.governApproval(id, governApprovalReq.getGovernReviewStatus(), governApprovalReq.getGovernReviewResult());
                if (res.isSuccess()) {
                    // 归档报告信息
                    R<ArchivedReportRes> reportResR = archivedReportInfoClientGov.detail(id);
                    if (reportResR.isSuccess() && reportResR.getData() != null) {
                        ArchivedReportRes reportRes = reportResR.getData();
                        Long companyId;
                        if (reportRes.getSourceType() == FeedBackType.COMPANY.getCode()) {
                            companyId = reportRes.getCompanyId();
                        } else {
                            companyId = reportRes.getServiceCompanyId();
                        }
                        // 报告审核通过 企业加分
                        if (governApprovalReq.getGovernReviewStatus() == 1) {
                            coefficientConfigService.calculateAddScore(
                                    companyId, ComplianceUnitAbilityCode.REPORT.getCode(),
                                    reportRes.getReportTitle());
                        }
                    }
                }
            });
            return R.success(true);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    @PostMapping("/selectList")
    @ApiOperation("归档报告表列表接口")
    @PreAuthorize("@ss.hasPermi('business:archivedReportInfo')")
    public R<PageResult<ArchivedReportRes>> selectList(@RequestBody ArchivedReportReq archivedReport) {
        try {
            CompanyInfo companyInfo = companyInfoService.getById(1);
            CompanyInfoContext.setCompanyInfo(companyInfo);
            return archivedReportInfoClientGov.selectList(archivedReport);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */

    @GetMapping("/detailsById")
    @ApiOperation("通过id查询详细信息")
    @PreAuthorize("@ss.hasPermi('business:archivedReportInfo')")
    public R<ArchivedReportRes> detail(@RequestParam("id") Long id) {
        try {
            CompanyInfo companyInfo = companyInfoService.getById(1);
            CompanyInfoContext.setCompanyInfo(companyInfo);
            return archivedReportInfoClientGov.detail(id);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }


}
