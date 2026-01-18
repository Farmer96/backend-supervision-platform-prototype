package io.boot.fast.api.supportunit;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.common.domain.R;
import io.swagger.annotations.ApiOperation;
//

public interface ComplianceBusinessApi {
    @PostMapping("/business/complianceBusiness/approveNotify")
    @ApiOperation("任务流程审批回调")
    R<Void> approveNotify(@RequestBody @Valid ApproveNotifyReq approveNotifyReq);
}
