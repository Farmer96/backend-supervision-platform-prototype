package io.boot.fast.api.government;

import io.boot.fast.api.government.model.req.SubmitFlowReq;
import io.boot.fast.api.government.model.res.FlowOperationRecordVo;
import io.boot.fast.api.government.model.res.FlowProcessVoRes;
import io.boot.fast.common.domain.R;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface FlowProcessApi {

    //发起流程
    @PostMapping("/business/flow/process/submitFlow")
    @ApiOperation("发起流程")
    R<Long> submitFlow(@RequestBody @Valid SubmitFlowReq submitFlowReq);

    //发起流程
    @PostMapping("/business/flow/process/submitFlowNew")
    @ApiOperation("发起流程New")
    R<Long> submitFlowNew(@RequestBody @Valid SubmitFlowReq submitFlowReq);


    @GetMapping("/business/flow/process/detail")
    @ApiOperation("查询流程节点")
    R<Object> getProcessDetail(@RequestParam("processIds") Set<Long> processIds);

    @GetMapping("/business/flow/process/queryProcessRes")
    @ApiOperation("查询流程日志详情-对外接口")
    R<FlowProcessVoRes> queryProcessRes(@RequestParam("processId") Long processId);

    @GetMapping("/business/flow/process/queryFullProcessRecords")
    @ApiOperation("查询完整流程操作记录")
    R<List<FlowOperationRecordVo>> queryFullProcessRecords(@RequestParam("processId") Long processId);

    @GetMapping("/business/flow/process/queryAllProcessByIds")
    @ApiOperation("查询完整流程操作记录")
    R<List<FlowOperationRecordVo>> queryAllProcessByIds(@RequestParam("processIds") String processIds);

}
