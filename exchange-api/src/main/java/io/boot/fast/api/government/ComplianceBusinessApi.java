package io.boot.fast.api.government;

import io.boot.fast.api.government.model.req.ComplianceBusinessReq;
import io.boot.fast.common.domain.R;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

public interface ComplianceBusinessApi {

    /**
     * 审批合规技术上报
     */
    @PostMapping("/business/complianceBusiness/businessyPush")
    R<Boolean> businessyPush(@RequestBody @Valid ComplianceBusinessReq body);

    @DeleteMapping("/business/complianceBusiness/deleteBusinessy")
    R<Boolean> deleteBusinessy(@RequestParam("bussinesCodes") String bussinesCodes);

    /**
     * 更新合规状态
     */
    @GetMapping("/business/complianceBusiness/updateBusinessyStatus")
    R<Boolean> updateBusinessyStatus(@RequestParam("bussinesCodes") String bussinesCodes,@RequestParam("complianceStatus") Integer complianceStatus);

    @GetMapping("/business/complianceBusiness/isVerificationTaskRun")
    R<String> isVerificationTaskRun(@RequestParam("businessCode") String businessCode);

    @ApiOperation("根据code查询任务是否已使用")
    @GetMapping("/business/ComplianceTechnology/isUsedTaskStatus")
    R<Boolean> isUsedTaskStatus(@RequestParam("businessCode") String businessCode);
}
