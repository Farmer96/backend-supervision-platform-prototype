package io.boot.fast.api.government;

import io.boot.fast.api.government.model.CompanyRegisterBody;
import io.boot.fast.api.government.model.CompanyRegisterResult;
import io.boot.fast.common.domain.R;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author qq
 */
public interface CompanyRegisterApi {

    /**
     * 企业注册
     *
     * @param body
     * @return 企业id
     */
    @PostMapping("/exchange/government/company-register")
    R<CompanyRegisterResult> companyRegister(@Validated @RequestBody CompanyRegisterBody body);
}
