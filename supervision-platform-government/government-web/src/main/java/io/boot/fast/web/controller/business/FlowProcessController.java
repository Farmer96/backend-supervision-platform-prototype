package io.boot.fast.web.controller.business;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import io.boot.fast.api.government.FlowProcessApi;
import io.boot.fast.api.government.model.req.SubmitFlowReq;
import io.boot.fast.api.government.model.res.FlowOperationRecordVo;
import io.boot.fast.api.government.model.res.FlowProcessVoRes;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.FlowProcessNodeActionEnum;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.dao.domain.dto.workflow.NodeApproveDto;
import io.boot.fast.dao.domain.dto.workflow.SubmitFlowDto;
import io.boot.fast.dao.domain.vo.workflow.*;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.IFlowCustomProcessService;
import io.boot.fast.services.service.IFlowProcessService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.lang.reflect.Array;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@Api(tags = "工作流流程接口")
@RequestMapping("/business/flow/process")
public class FlowProcessController extends BaseController implements FlowProcessApi {

    @Autowired
    private IFlowProcessService iFlowProcessService;
    @Autowired
    private ICompanyInfoService iCompanyInfoService;
    @Autowired
    private IFlowCustomProcessService flowCustomProcessService;

    @ApiOperation("预览流程")
    @ApiImplicitParam(name = "workflowCode", value = "工作流的编码", dataTypeClass = String.class, required = false, paramType = "query", defaultValue = "common_workflow")
    @GetMapping("/flowPreview")
    public R<List<FlowPreviewVo>> flowPreview(@RequestParam(value = "workflowCode", defaultValue = "common_workflow") String workflowCode) {
        return iFlowProcessService.flowPreview(workflowCode);
    }

    @Log(title = "工作流流程接口", businessType = OperateType.INSERT)
    @PostMapping("/submitFlow")
    @ApiOperation("发起流程")
    @Override
    public R<Long> submitFlow(@RequestBody @Valid SubmitFlowReq submitFlowReq) {
        if (submitFlowReq.getProcessId() != null) {
            NodeApproveDto nodeApproveDto = new NodeApproveDto();
            nodeApproveDto.setProcessId(submitFlowReq.getProcessId());
            nodeApproveDto.setNodeAction(FlowProcessNodeActionEnum.AGREE.getAction());
            nodeApproveDto.setApprovalOpinion("重新提交");
            nodeApproveDto.setApprovalUserId(submitFlowReq.getSubmitUserId());
            nodeApproveDto.setApprovalUserName(submitFlowReq.getSubmitUserName());
            nodeApproveDto.setCompanyId(submitFlowReq.getCompanyId());
            return iFlowProcessService.resubmitFlow(nodeApproveDto, getLoginUser());
        } else {
            SubmitFlowDto submitFlowDto = new SubmitFlowDto();
            BeanUtils.copyProperties(submitFlowReq, submitFlowDto);
            submitFlowDto.setSubmitUserId(submitFlowReq.getSubmitUserId());
            submitFlowDto.setSubmitUserName(submitFlowReq.getSubmitUserName());
            if (StringUtils.isBlank(submitFlowDto.getWorkflowCode())) {
                submitFlowDto.setWorkflowCode(SubmitFlowDto.COMMON_WORKFLOW);
            }
            submitFlowDto.setCompanyId(getCompanyId());
            return iFlowProcessService.submitFlow(submitFlowDto, getLoginUser());
        }
    }

    @Log(title = "工作流流程接口new", businessType = OperateType.INSERT)
    @PostMapping("/submitFlowNew")
    @ApiOperation("发起流程New")
    public R<Long> submitFlowNew(@RequestBody @Valid SubmitFlowReq submitFlowReq) {

        SubmitFlowDto submitFlowDto = new SubmitFlowDto();
        BeanUtils.copyProperties(submitFlowReq, submitFlowDto);
        if (StringUtils.isBlank(submitFlowDto.getWorkflowCode())) {
            submitFlowDto.setWorkflowCode(SubmitFlowDto.COMMON_WORKFLOW);
        }
        return flowCustomProcessService.submitCustomFlow(submitFlowDto);

    }


    @Log(title = "工作流流程接口", businessType = OperateType.OTHER)
    @PostMapping("/approveCustomFlow")
    @ApiOperation("自定义审批流程")
    public R<Void> approveCustomFlow(@RequestBody @Valid NodeApproveDto nodeApproveDto) {
        LoginUser loginUser = getLoginUser();
        nodeApproveDto.setApprovalUserId(loginUser.getUserId());
        nodeApproveDto.setApprovalUserName(loginUser.getUsername());
        return flowCustomProcessService.approveCustomFlow(nodeApproveDto, loginUser);
    }


    @Log(title = "工作流流程接口-查询流程节点", businessType = OperateType.OTHER)
    @Override
    @ApiOperation("查询流程节点")
    @GetMapping("/detail")
    public R<Object> getProcessDetail(@RequestParam("processIds") Set<Long> processIds) {
        Map<Long, CurrentNodeVo> map = iFlowProcessService.queryActionButtonMap(processIds, getLoginUser());

        return R.success(map);
    }

    @Log(title = "工作流流程接口", businessType = OperateType.OTHER)
    @PostMapping("/nodeApprove")
    @ApiOperation("审批流程")
    public R<Void> nodeApprove(@RequestBody @Valid NodeApproveDto nodeApproveDto) {
        nodeApproveDto.setApprovalUserId(getUserId());
        nodeApproveDto.setApprovalUserName(getUsername());
        return iFlowProcessService.nodeApprove(nodeApproveDto, getLoginUser());
    }

    @Log(title = "工作流流程接口", businessType = OperateType.OTHER)
    @PostMapping("/nodeApproveIds")
    @ApiOperation("批量审批流程")
    public R<Void> nodeApproveIds(@RequestBody @Valid List<NodeApproveDto> nodeApproveDtoList) {
        if (CollectionUtils.isEmpty(nodeApproveDtoList)) {
            return R.error();
        }
        nodeApproveDtoList.forEach(nodeApproveDto -> {
            nodeApproveDto.setApprovalUserId(getUserId());
            nodeApproveDto.setApprovalUserName(getUsername());
            iFlowProcessService.nodeApprove(nodeApproveDto, getLoginUser());
        });
        return R.success();
    }


    @GetMapping("/queryProcess")
    @ApiOperation("查询流程")
    @ApiImplicitParam(name = "processId", value = "流程ID", dataTypeClass = Long.class, required = true, paramType = "query")
    public R<FlowProcessVo> queryProcess(@RequestParam("processId") Long processId) {
        return R.success(iFlowProcessService.queryProcess(processId));
    }

    @GetMapping("/queryProcessRes")
    @ApiOperation("查询流程日志详情-对外接口")
    @ApiImplicitParam(name = "processId", value = "流程ID", dataTypeClass = Long.class, required = true, paramType = "query")
    public R<FlowProcessVoRes> queryProcessRes(@RequestParam("processId") Long processId) {
        return R.success(iFlowProcessService.queryProcessRes(processId));
    }

    @GetMapping("/queryProcessNode")
    @ApiOperation("查询审批节点")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "processId", value = "流程ID", dataTypeClass = Long.class, required = true, paramType = "query"),
            @ApiImplicitParam(name = "processNodeId", value = "节点ID", dataTypeClass = Long.class, required = true, paramType = "query")
    })
    public R<FlowProcessVo> queryProcessNode(@RequestParam("processId") Long processId, @RequestParam("processNodeId") Long processNodeId) {
        return R.success(iFlowProcessService.queryProcessNode(processId, processNodeId));
    }

    /**
     * 待审批统计
     *
     * @return
     */
    @GetMapping("/waitApproveStatistics")
    @ApiOperation("待审批统计")
    public R<WaitApproveStatisticsVo> waitApproveStatistics() {
        return R.success(iFlowProcessService.waitApproveStatistics());
    }


    @GetMapping("/queryMonthFlowApproveList")
    @ApiOperation("月份审批记录统计")
    @ApiImplicitParam(name = "year", value = "指定年份", dataTypeClass = Integer.class, required = true, paramType = "query")
    public R<List<MonthFlowApproveVo>> queryMonthFlowApproveList(@RequestParam("year") Integer year) {
        return R.success(iFlowProcessService.queryMonthFlowApproveList(year));
    }

    @Log(title = "工作流全流程接口", businessType = OperateType.OTHER)
    @GetMapping("/queryFullProcessRecords")
    @ApiOperation("查询完整流程操作记录")
    @ApiImplicitParam(name = "processId", value = "流程ID", dataTypeClass = Long.class, required = true, paramType = "query")
    public R<List<FlowOperationRecordVo>> queryFullProcessRecords(@RequestParam("processId") Long processId) {
        return R.success(iFlowProcessService.queryFullProcessRecords(processId));
    }

    @Log(title = "工作流多ID全流程接口", businessType = OperateType.OTHER)
    @GetMapping("/queryAllProcessByIds")
    @ApiOperation("查询完整流程操作记录")
    @ApiImplicitParam(name = "processId", value = "流程ID", dataTypeClass = Long.class, required = true, paramType = "query")
    public R<List<FlowOperationRecordVo>> queryAllProcessByIds(@RequestParam("processIds") String processIds) {
        List<Long> processIdList = Arrays.stream(processIds.split(",")).map(Long::parseLong).collect(Collectors.toList());
        List<FlowOperationRecordVo> resList = new ArrayList<>();
        processIdList.forEach(processId -> {
            resList.addAll(iFlowProcessService.queryFullProcessRecords(processId));
        });
        resList.sort(Comparator.comparing(FlowOperationRecordVo::getOperationTime));
        return R.success(resList);
    }
}
