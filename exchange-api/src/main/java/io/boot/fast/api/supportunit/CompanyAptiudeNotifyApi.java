package io.boot.fast.api.supportunit;

import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.common.domain.R;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

public interface CompanyAptiudeNotifyApi {

    @PostMapping("/business/CompanyAptiude/approveNotify")
    @ApiOperation("合规支持单位资质流程审批回调")
    R<Void> companyAptitudeNotify(@RequestBody ApproveNotifyReq approveNotifyReq);
}
