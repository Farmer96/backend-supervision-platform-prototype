package io.boot.fast.api.company;

import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.common.domain.R;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

public interface EnterpriseStandardApi {

    @PostMapping("/business/standard/approveNotify")
    @ApiOperation("任务流程审批回调")
    R<Void> approveNotify(@RequestBody @Valid ApproveNotifyReq approveNotifyReq);

    @PostMapping("/business/standard/approveFinalNotify")
    @ApiOperation("任务流程审批回调")
    R<Void> approveFinalNotify(@RequestBody @Valid ApproveNotifyReq approveNotifyReq);
}
