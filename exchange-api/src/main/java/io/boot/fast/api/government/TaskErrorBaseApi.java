package io.boot.fast.api.government;

import io.boot.fast.api.company.model.EventTaskErrorBody;
import io.boot.fast.api.government.model.req.FeedbackReq;
import io.boot.fast.api.government.model.res.TaskErrorBaseRes;
import io.boot.fast.api.government.model.res.TaskErrorReviewLogRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author qq
 */
public interface TaskErrorBaseApi {

    /**
     * 异常数据表列表接口查询
     */
    @PostMapping("/business/taskErrorBase/selectListRes")
    @ApiOperation("异常数据表列表接口查询")
    R<PageResult<TaskErrorBaseRes>> selectListRes(@RequestBody TaskErrorBaseRes taskErrorBaseRes);


    /**
     * 异常数据表列表接口查询
     */
    @PostMapping("/business/taskErrorBase/getUserProblems")
    @ApiOperation("合规端调用企业端反馈的合规端问题信息明细")
    R<Object> getUserProblems(@RequestBody TaskErrorBaseRes taskErrorBaseRes);


    /**
     * 异常数据表详情接口
     */
    @GetMapping("/business/taskErrorBase/detailsById")
    R<TaskErrorBaseRes> detailsById(@RequestParam("id") Long id);

    /**
     * 合规端异常申诉
     */
    @ApiOperation("合规端异常申诉")
    @PostMapping("/business/taskErrorBase/appeal")
    R<Boolean> appealEvent(@RequestParam("id") Long id, @RequestParam("appealDesc") String appealDesc, @RequestParam(value = "attach", required = false) String attach, @RequestParam("source") String source);

    /**
     * 合规端问题反馈
     */
    @PostMapping("/business/taskErrorBase/problemFeedbackHg")
    R<?> problemFeedbackHg(@RequestBody FeedbackReq feedbackReq);

    /**
     * 通过id查询审批日志列表
     *
     * @param id 主键ID
     * @return
     */
    @GetMapping("/business/taskErrorBase/getLogListById")
    R<List<TaskErrorReviewLogRes>> getLogListById(@RequestParam("id") Long id);

    @GetMapping("/business/taskErrorBase/getTaskErrorTextList")
    @ApiOperation("查询分组异常错误码分组列表")
    R<List<EventTaskErrorBody>> getTaskErrorTextList();
}
