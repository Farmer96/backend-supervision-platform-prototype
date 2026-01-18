package io.boot.fast.api.government;

import io.boot.fast.api.government.model.req.CompanyInfoReq;
import io.boot.fast.api.government.model.res.CompanyListRes;
import io.boot.fast.api.government.model.res.TaskErrorReviewRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import java.util.List;

public interface CompanyInfoGovApi {

    /**
     * 企业信息更新
     *
     * @param companyInfoReq
     * @return 备案结果
     */
    @PostMapping("/business/company-info/updateCompanyInfoApi")
    R<String> updateCompanyInfoApi(@RequestBody CompanyInfoReq companyInfoReq);

    /**
     * 删除企业
     *
     * @return res
     */
    @DeleteMapping("/business/company-info/{ids}")
    R<Void> deleteByIds(@PathVariable("ids") Long[] ids);


    /**
     * 获取企业列表
     */
    @GetMapping("/business/company-info/companyList")
    R<List<CompanyInfoReq>> companyList();


    @PostMapping("/business/company-info/pageCompanyList")
    @ApiOperation("企业端获取企业分页列表")
    R<PageResult<CompanyListRes>> pageCompanyList(@RequestBody CompanyInfoReq companyInfoReq);

    @GetMapping("/business/company-info/detailsCompanyById")
    @ApiOperation("通过id查询企业详细信息")
    R<CompanyListRes> detailsCompanyById(@RequestParam("id") Long id);

    @PostMapping("/business/company-info/calculationErrorScore")
    @ApiOperation("根据审查预警计算异常扣分")
    R<Void> calculationErrorScore(@RequestBody TaskErrorReviewRes record, @RequestParam("companyId") Long companyId);

    @GetMapping("/business/company-info/calculateAddScore")
    @ApiOperation("根据业务类型企业加分")
    R<Void> calculateAddScore(@RequestParam("companyId") Long companyId, @RequestParam("businessType") String businessType,
                              @RequestParam("businessCode") String businessCode);
}
