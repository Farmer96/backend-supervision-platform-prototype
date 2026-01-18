package io.boot.fast.api.company;

import io.boot.fast.common.domain.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author qq
 */
public interface CompanySwitchApi {

    /**
     * 企业采集关闭
     */
    @PostMapping("/exchange/company/close")
    R<Boolean> companyClose();

    /**
     * 企业采集开启
     */
    @PostMapping("/exchange/company/open")
    R<Boolean> companyOpen();

    /**
     * 企业信誉分同步
     */
    @GetMapping("/exchange/company/updateCompanyScore")
    R<Boolean> updateCompanyScore(@RequestParam("companyId") Long companyId, @RequestParam("score") Double score);


}
