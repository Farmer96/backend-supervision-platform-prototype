package io.boot.fast.web.controller.exchange;

import io.boot.fast.api.company.CompanySwitchApi;
import io.boot.fast.common.domain.R;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.ICompanyInfoService;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author qq
 */
@RestController
public class CompanyExchangeController extends BaseController implements CompanySwitchApi {

    @Resource
    private ICompanyInfoService companyInfoService;

    @Override
    public R<Boolean> companyClose() {
        return R.success(companyInfoService.switchCompany(false));
    }

    @Override
    public R<Boolean> companyOpen() {
        return R.success(companyInfoService.switchCompany(true));
    }

    @Override
    public R<Boolean> updateCompanyScore(Long companyId, Double score) {
        return R.success(companyInfoService.updateCompanyScore(companyId, score));
    }
}
