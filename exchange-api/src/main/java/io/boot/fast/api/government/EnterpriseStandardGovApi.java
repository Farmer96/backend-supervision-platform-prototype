package io.boot.fast.api.government;

import io.boot.fast.api.government.model.req.EnterpriseStandardRelationReq;
import io.boot.fast.api.government.model.req.EnterpriseStandardReq;
import io.boot.fast.api.government.model.res.EnterpriseStandardRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

public interface EnterpriseStandardGovApi {
    @PostMapping("/business/standard/push")
    R<Boolean> pushData(@RequestBody EnterpriseStandardReq EnterpriseStandardReq);

    @PostMapping("/business/standard/pagelist")
    R<PageResult<EnterpriseStandardRes>> pagelist(@RequestBody EnterpriseStandardReq enterpriseStandard);

    @GetMapping("/business/standard/detailByCode")
    R<EnterpriseStandardRes> detailByCode(@RequestParam("standardCode") String standardCode, @RequestParam("companyId") Long companyId);

    @PostMapping("/business/standard/related")
    R<Void> related(@RequestBody EnterpriseStandardRelationReq enterpriseStandardRelationReq);

    @GetMapping("/business/standard/updateByCode")
    R<Void> updateByCode(@RequestParam("standardCode") String standardCode, @RequestParam("companyId") Long companyId);
}
