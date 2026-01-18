package io.boot.fast.web.controller.business;

import io.boot.fast.api.government.model.req.ArchivedReportReq;
import io.boot.fast.api.government.model.res.ArchivedReportRes;
import io.boot.fast.api.government.model.res.ArchivedReportReviewRes;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.FeedBackType;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.feign.CompanyInfoContext;
import io.boot.fast.services.feign.client.ArchivedReportInfoSupClient;
import io.boot.fast.services.service.ICompanyInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;


@Slf4j
@RestController
@Api(tags = "归档报告表")
@RequestMapping("/business/archivedReportInfo")
public class ArchivedPortInfoController extends BaseController {

    @Resource
    private ArchivedReportInfoSupClient archivedReportInfoSupClient;

    @Resource
    private ICompanyInfoService companyInfoService;

    /**
     * 归档报告表列表
     *
     * @return
     */
    @PostMapping("/selectList")
    @ApiOperation("归档报告表列表接口")
    @PreAuthorize("@ss.hasPermi('business:archivedReportInfo')")
    public R<PageResult<ArchivedReportRes>> selectList(@RequestBody ArchivedReportReq archivedReport) {
        try {
            if (StringUtils.isBlank(getCooperativeCompanyCode())) {
                return R.success(PageResult.of(new ArrayList<>()));
            }
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            archivedReport.setSourceType(FeedBackType.SUPPORT_UNIT.getCode());
            archivedReport.setServiceCompanyId(getCompanyId());
            return archivedReportInfoSupClient.selectList(archivedReport);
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
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            return archivedReportInfoSupClient.detail(id);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }


    /**
     * 修改接口
     *
     * @param archivedReport 删除数据
     * @return 结果
     */
    @Log(title = "归档报告表", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/update")
    @PreAuthorize("@ss.hasPermi('business:archivedReportInfo')")
    public R<Boolean> update(@RequestBody ArchivedReportReq archivedReport) {
        try {
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            return archivedReportInfoSupClient.update(archivedReport);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    /**
     * 暂存整改接口
     *
     * @param reviewRes 整改数据
     * @return 结果
     */
    @Log(title = "归档报告表", businessType = OperateType.UPDATE)
    @ApiOperation("暂存整改接口")
    @PostMapping("/temporaryUpdate")
    @PreAuthorize("@ss.hasPermi('business:archivedReportInfo')")
    public R<Boolean> temporaryUpdate(@RequestBody ArchivedReportReviewRes reviewRes) {
        try {
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            return archivedReportInfoSupClient.temporaryUpdate(reviewRes);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    /**
     * 生成审查报告
     *
     * @return
     */
    @GetMapping("/generateReport")
    @ApiOperation("生成审查报告")
    @PreAuthorize("@ss.hasPermi('business:archivedReportInfo')")
    public R<Boolean> generateReport() {
        try {
            if (StringUtils.isBlank(getCooperativeCompanyCode())) {
                return R.success(true);
            }
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            return archivedReportInfoSupClient.generateReport();
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }




}