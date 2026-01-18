package io.boot.fast.api.government;

import io.boot.fast.api.company.model.req.EnterpriseTechnologyReq;
import io.boot.fast.common.domain.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

public interface EnterpriseTechnologyGovApi {
    @PostMapping("/business/technology/push")
    R<Boolean> pushData(@RequestBody EnterpriseTechnologyReq enterpriseTechnologyReq);

    @GetMapping("/business/technology/delete")
    void deleteById(@RequestParam("technologyCode") String technologyCode, @RequestParam("companyId") Long companyId);
}
