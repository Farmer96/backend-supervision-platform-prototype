package io.boot.fast.api.government;

import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.api.government.model.req.TaskErrReviewReq;
import io.boot.fast.api.government.model.res.TaskErrReviewRes;
import io.boot.fast.api.government.model.res.TaskErrorReviewRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * @author wzg
 */
public interface TaskErrorReviewApi {

    /**
     * 审查预警列表查询
     */
    @PostMapping("/business/taskErrorReview/selectListPlus")
    @ApiOperation("审查预警列表查询")
    R<PageResult<TaskErrorReviewRes>> selectListPlus(@RequestBody TaskErrorReviewRes errorReviewRes);

    /**
     * 审查预警列表查询
     */
    @PostMapping("/business/taskErrorReview/v1/selectTaskErrList")
    @ApiOperation("审查预警列表查询")
    R<PageResult<TaskErrReviewRes>> selectTaskErrList(@RequestBody TaskErrReviewReq errorReviewRes);

    /**
     * 审查预警详情查询
     */
    @ApiOperation("审查预警详情查询")
    @GetMapping("/business/taskErrorReview/detailsById")
    R<TaskErrorReviewRes> detailsById(@RequestParam("id") Long id);


    /**
     * 提交到审查预警
     */
    @PostMapping("/business/taskErrorReview/hginsert")
    @ApiOperation("合规端提交到审查预警")
    R<TaskErrorReviewRes> hginsert(@RequestBody TaskErrorReviewRes errorReviewRes);


    @ApiOperation("修改接口")
    @PostMapping("/business/taskErrorReview/updateHG")
    R<TaskErrorReviewRes> updateHG(@RequestBody TaskErrorReviewRes taskErrorReview);

    /**
     * 提交到审查预警
     */
    @PostMapping("/business/taskErrorReview/insert")
    @ApiOperation("提交到审查预警")
    R<TaskErrorReviewRes> insert(@RequestBody TaskErrorReviewRes errorReviewRes);

    /**
     * 企业端审查预警审批
     */
    @ApiOperation("企业审查预警审批回调")
    @PostMapping("/business/taskErrorReview/approval")
    R<Boolean> approval(@RequestBody @Valid ApproveNotifyReq approveNotifyReq);
    //

    /**
     * 企业端审查预警审批
     */
    @ApiOperation("合规审查预警审批回调")
    @PostMapping("/business/taskErrorReview/approvalsubport")
    R<Boolean> approvalsubport(@RequestBody @Valid ApproveNotifyReq approveNotifyReq);

    /**
     * 合规端整改审批
     */
    @ApiOperation("合规端整改审批")
    @GetMapping("/business/taskErrorReview/submitFlowHg")
    R<Boolean> submitFlowHg(@RequestParam("tableid") Long tableid);

    @ApiOperation("合规端异常申诉")
    @GetMapping("/business/taskErrorReview/submitFlowHgAppeal")
    R<Boolean> submitFlowHgAppeal(@RequestParam("tableid") Long tableid);

    @ApiOperation("合规同意或退回 企业端问题移交到企业端")
    @GetMapping("/business/taskErrorReview/approvalReviewHg")
    R<Boolean> approvalReviewHg(@RequestParam("id") Integer id, @RequestParam("reason") String reason);

    @GetMapping("/business/taskErrorReview/hgAppeal")
    @ApiOperation("合规异常申诉")
    R<Boolean> hgAppeal(@RequestParam("id") Integer id, @RequestParam("appealDesc") String appealDesc, @RequestParam(value = "attach", required = false) String attach, @RequestParam("source") String source);

    @GetMapping("/business/taskErrorReview/reviewToAppeal")
    @ApiOperation("合规从预警审查走异常申诉")
    R<Boolean> reviewToAppeal(@RequestParam("id") Integer id, @RequestParam("appealDesc") String appealDesc, @RequestParam(value = "attach", required = false) String attach, @RequestParam(value = "source", required = false) String source);

    @ApiOperation("各个环节分类统计数量")
    @GetMapping("/business/taskErrorReview/getCountByBusinessType")
    R<Map<String, Integer>> getCountByBusinessType(@RequestParam(value = "exceptionType", required = false) Integer exceptionType, @RequestParam(value = "serviceCompanyId", required = false) Long serviceCompanyId);

    @ApiOperation("统计异常发起方")
    @GetMapping("/business/taskErrorReview/getCountByErrorSource")
    R<Map<String, Integer>> getCountByErrorSource(@RequestParam(value = "exceptionType", required = false) Integer exceptionType, @RequestParam(value = "serviceCompanyId", required = false) Long serviceCompanyId);

    @ApiOperation("统计风险等级")
    @GetMapping("/business/taskErrorReview/getCountByRiskLevel")
    R<Map<String, Integer>> getCountByRiskLevel(@RequestParam(value = "exceptionType", required = false) Integer exceptionType, @RequestParam(value = "serviceCompanyId", required = false) Long serviceCompanyId);

    @ApiOperation("统计操作状态")
    @GetMapping("/business/taskErrorReview/getCountByStatus")
    R<Map<String, List<Map<String, Integer>>>> getCountByStatus(@RequestParam(value = "days", required = false) Integer days, @RequestParam(value = "exceptionType", required = false) Integer exceptionType, @RequestParam(value = "serviceCompanyId", required = false) Long serviceCompanyId, @RequestParam(value = "type") Integer type);
}
