package io.boot.fast.api.company;

import io.boot.fast.api.company.model.CompanyAptitudeApprovalNotifyBody;
import io.boot.fast.common.domain.R;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author qq
 */
public interface CompanyAptitudeApprovalNotifyApi {

    /**
     * 企业资质审核通知
     */
    @PostMapping("/exchange/company/company-aptitude-notify")
    R<Boolean> companyAptitudeNotify(@Validated @RequestBody CompanyAptitudeApprovalNotifyBody body);
}
