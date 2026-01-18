package io.boot.fast.api.company;

import io.boot.fast.common.domain.R;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 * @author wzg
 */
public interface TaskHgComplanyApi {

    @ApiOperation("根据业务code校验是否有任务运行中")
    @GetMapping("/business/taskHgComplany/isVerificationTaskRunBybusinessCode")
    @ApiImplicitParam(name = "businessCode", value = "合规业务code", dataTypeClass = String.class)
    R<String> isVerificationTaskRunBybusinessCode(@RequestParam("businessCode") String businessCode);

    @ApiOperation("根据业务code查询任务是否已使用")
    @GetMapping("/business/taskHgComplany/isUsedTaskStatus")
    @ApiImplicitParam(name = "businessCode", value = "合规业务code", dataTypeClass = String.class)
    R<Boolean> isUsedTaskStatusBybusinessCode(@RequestParam("businessCode") String businessCode);

    @ApiOperation("根据技术code校验是否有任务运行中")
    @GetMapping("/business/taskHgComplany/isVerificationTaskRunBytechCode")
    @ApiImplicitParam(name = "techCode", value = "合规技术code", dataTypeClass = String.class)
    R<String> isVerificationTaskRunBytechCode(@RequestParam("techCode") String techCode);

    @ApiOperation("根据技术code查询任务是否已使用")
    @GetMapping("/business/taskHgComplany/isUsedTaskStatusByTechCode")
    @ApiImplicitParam(name = "techCode", value = "合规技术code", dataTypeClass = String.class)
    R<Boolean> isUsedTaskStatusBytechCode(@RequestParam("techCode") String techCode);

    @ApiOperation("查询合规商合规技术合规业务使用统计")
    @GetMapping("/business/taskHgComplany/getTaskInfoUseCount")
    @ApiImplicitParam(name = "companyId", value = "合规商ID", dataTypeClass = Long.class)
    R<Map<String, Object>> getTaskInfoUseCount(@RequestParam("companyId") Long companyId);
}
