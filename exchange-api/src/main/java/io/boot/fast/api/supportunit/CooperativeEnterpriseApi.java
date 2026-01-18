package io.boot.fast.api.supportunit;

import io.boot.fast.api.company.model.CooperativeEnterpriseApplyBody;
import io.boot.fast.common.domain.R;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
//

public interface CooperativeEnterpriseApi {
    @PostMapping("/business/cooperativeEnterprise/approveNotify")
    @ApiOperation("合作申请审批回调")
    R<Void> approveNotify(@RequestBody CooperativeEnterpriseApplyBody enterpriseApplyBody);
}
