package io.boot.fast.api.government;
import io.boot.fast.api.government.model.CompanyAptitudeBody;
import io.boot.fast.common.domain.R;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

public interface CompanyAptiudeZZApi {
    /**
     * 企业资质备案
     *
     * @param body
     * @return 备案结果
     */
    @PostMapping("/exchange/government/company-aptitudezz")
    R<Boolean> companyAptitudezz(@Validated @RequestBody CompanyAptitudeBody body);
}
