package io.boot.fast.web.controller.business;

import io.boot.fast.common.domain.R;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.task.TaskSchedulerService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Api(tags = "跑批调度任务")
@RequestMapping("/business/taskScheduling")
public class TaskSchedulerController extends BaseController {

    @Autowired
    private TaskSchedulerService taskSchedulerService;

    /**
     * 重启跑批任务
     *
     * @return
     */
    @GetMapping("/reloadAllTasks")
    @ApiOperation("重启跑批任务")
    public R<Boolean> reloadAllTasks() {
        taskSchedulerService.reloadAllTasks();
        return R.success(true);
    }

    /**
     * 暂停跑批任务
     *
     * @return
     */
    @GetMapping("/cancelTask")
    @ApiOperation("暂停跑批任务")
    public R<Boolean> cancelTask(String taskId) {
        taskId = "task_" + taskId;
        taskSchedulerService.cancelTask(taskId);
        return R.success(true);
    }
}
