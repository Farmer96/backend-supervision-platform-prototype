package io.boot.fast.api.government;

import io.boot.fast.api.government.model.res.TaskErrorFeedbackRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author qq
 */
public interface TaskErrorFeedbackApi {

    /**
     * 问题反馈列表查询
     */
    @PostMapping("/business/taskErrorFeedback/list")
    @ApiOperation("问题反馈列表查询")
    R<PageResult<TaskErrorFeedbackRes>> list(TaskErrorFeedbackRes taskErrorFeedbackRes);

    /**
     * 问题反馈详情查询
     */
    @ApiOperation("问题反馈详情查询")
    @GetMapping("/business/taskErrorFeedback/detailsById")
    R<TaskErrorFeedbackRes> detailsById(@RequestParam("id") Long id);

    @ApiOperation("修改问题反馈")
    @PostMapping("/business/taskErrorFeedback/update")
    R<TaskErrorFeedbackRes> update(TaskErrorFeedbackRes feedbackRes);
}
