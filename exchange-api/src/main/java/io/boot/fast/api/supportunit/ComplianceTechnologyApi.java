package io.boot.fast.api.supportunit;

import javax.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.common.domain.R;
import io.swagger.annotations.ApiOperation;

public interface ComplianceTechnologyApi {
    @PostMapping("/business/compTech/approveNotify")
    @ApiOperation("合规技术审批回调")
    R<Void> approveNotify(@RequestBody @Valid ApproveNotifyReq approveNotifyReq);
}
