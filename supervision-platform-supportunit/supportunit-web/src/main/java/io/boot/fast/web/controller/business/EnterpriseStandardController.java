package io.boot.fast.web.controller.business;

import io.boot.fast.api.government.model.req.EnterpriseStandardRelationReq;
import io.boot.fast.api.government.model.req.EnterpriseStandardReq;
import io.boot.fast.api.government.model.res.EnterpriseStandardRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.feign.client.EnterpriseStandardSupClient;
import io.boot.fast.services.service.ICompanyInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;

@Slf4j
@RestController
@Api(tags = "企业标准")
@RequestMapping("/business/standard")
public class EnterpriseStandardController extends BaseController {

    @Resource
    private ICompanyInfoService companyInfoService;

    @Resource
    private EnterpriseStandardSupClient enterpriseStandardSupClient;

    @ApiOperation("分页查询标准列表-审核通过的")
    @PostMapping("/pageList")
    public R<PageResult<EnterpriseStandardRes>> pageList(@RequestBody EnterpriseStandardReq enterpriseStandardReq) {

        if (getLoginUser().getCompanyId() == null) {
            return R.success(PageResult.of(new ArrayList<>()));
        }
        CompanyInfo companyInfo = companyInfoService.getCompanyInfo();
        enterpriseStandardReq.setCompanyId(companyInfo.getId());
        enterpriseStandardReq.setCompanyCode(companyInfo.getCompanyCode());
        return enterpriseStandardSupClient.pagelist(enterpriseStandardReq);

    }

    @ApiOperation("查询标准详情")
    @GetMapping("/detailByCode")
    public R<EnterpriseStandardRes> detailByCode(String standardCode) {
        return enterpriseStandardSupClient.detailByCode(standardCode, getCompanyId());

    }

    @ApiOperation("企业关联标准")
    @PostMapping("/related")
    public R<Void> related(@RequestBody EnterpriseStandardRelationReq enterpriseStandardRelationReq) {
        CompanyInfo companyInfo = companyInfoService.getCompanyInfo();
        enterpriseStandardRelationReq.setCompanyId(companyInfo.getId());
        enterpriseStandardRelationReq.setCompanyCode(companyInfo.getCompanyCode());
        enterpriseStandardRelationReq.setCompanyName(companyInfo.getCompanyName());
        return enterpriseStandardSupClient.related(enterpriseStandardRelationReq);

    }
}