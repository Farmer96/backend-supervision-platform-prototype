package io.boot.fast.api.government;

import io.boot.fast.api.government.model.ComplianceTechnologyBody;
import io.boot.fast.common.domain.R;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;


public interface ComplianceTechnologyApi {

    /**
     * 审批合规技术上报
     */
    @PostMapping("/business/ComplianceTechnology/technologyPush")
    R<Boolean> technologyPush(@RequestBody @Valid ComplianceTechnologyBody body);

    @DeleteMapping("/business/ComplianceTechnology/deleteTechnology")
    R<Boolean> deleteTechnology(@RequestParam("technology") String technology);

    /**
     * 校验是否有任务运行中
     */
    @GetMapping("/business/ComplianceTechnology/isVerificationTaskRun")
    R<String> isVerificationTaskRun(@RequestParam("technology") String technology);

    @ApiOperation("根据code查询任务是否已使用")
    @GetMapping("/business/ComplianceTechnology/isUsedTaskStatus")
    R<Boolean> isUsedTaskStatus(@RequestParam("businessCode") String businessCode);
}
