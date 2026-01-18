package io.boot.fast.api.government;

import io.boot.fast.api.government.model.req.CompanyFlowConfigSubmitReq;
import io.boot.fast.api.government.model.res.FlowCustomConfigRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

public interface FlowConfigApi {

    @GetMapping("/business/flowCustomConfig/getFlowConfigList")
    R<PageResult<FlowCustomConfigRes>> getFlowConfigList(@RequestParam("typeCode") String typeCode,  @RequestParam("companyId") Long companyId);

    @PostMapping("/business/flowCustomConfig/submit")
    R<Void> submitCompanyFlowConfig(@RequestBody CompanyFlowConfigSubmitReq submitReq);
}
