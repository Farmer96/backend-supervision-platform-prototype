package io.boot.fast.web.controller.business;

import io.boot.fast.api.government.model.res.FlowOperationRecordVo;
import io.boot.fast.common.domain.R;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.feign.client.FlowProcessClient;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@RestController
@Api(tags = "流程信息")
@RequestMapping("/business/flow/process")
public class FlowProcessController extends BaseController {

    @Resource
    private FlowProcessClient flowProcessClient;

    @GetMapping("/queryFullProcessRecords")
    @ApiOperation("查询完整流程操作记录")
    public R<List<FlowOperationRecordVo>> queryFullProcessRecords(@RequestParam("processId") Long processId) {
        return flowProcessClient.queryFullProcessRecords(processId);
    }

    @GetMapping("/queryAllProcessByIds")
    @ApiOperation("查询完整流程操作记录")
    public R<List<FlowOperationRecordVo>> queryAllProcessByIds(@RequestParam("processIds") String processIds) {
        return flowProcessClient.queryAllProcessByIds(processIds);
    }

}