package io.boot.fast.web.controller.exchange;

import io.boot.fast.api.company.CompanyAptitudeApprovalNotifyApi;
import io.boot.fast.api.company.model.CompanyAptitudeApprovalNotifyBody;
import io.boot.fast.common.domain.R;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.ICompanyAptitudeService;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author qq
 */
@RestController
public class CompanyAptitudeExchangeController extends BaseController implements CompanyAptitudeApprovalNotifyApi {

    @Resource
    private ICompanyAptitudeService companyAptitudeService;

    @Override
    public R<Boolean> companyAptitudeNotify(CompanyAptitudeApprovalNotifyBody body) {
        companyAptitudeService.approve(body);
        return R.success(true);
    }
}
