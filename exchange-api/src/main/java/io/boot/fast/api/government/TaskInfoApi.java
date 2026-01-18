package io.boot.fast.api.government;

import io.boot.fast.api.company.model.TaskInfoReq;
import io.boot.fast.api.government.model.req.AddTaskInfoReq;
import io.boot.fast.api.government.model.req.TaskInfoLogReq;
import io.boot.fast.common.domain.R;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.List;

public interface TaskInfoApi {

    /**
     * 新增接口
     *
     * @return
     */
    @PostMapping("/business/taskInfo/submitTask")
    @ApiOperation("任务提交接口")
    R<Long> submitTask(@RequestBody @Valid AddTaskInfoReq addTaskInfoReq);

    /**
     * 中断或重启政府端任务接口
     *
     * @param taskInfoLogReq
     * @return
     */
    @PostMapping("/business/taskInfo/updateGovStatus")
    @ApiOperation("中断或重启政府端任务接口")
    R<Void> updateGovStatus(@RequestBody TaskInfoLogReq taskInfoLogReq);

    /**
     * 任务数据删除接口
     *
     * @return
     */
    @GetMapping("/business/taskInfo/deleteByTaskCode")
    @ApiOperation("任务数据删除接口")
    R<Void> deleteByTaskCode(@RequestParam("taskCode") String taskCode);

    @PostMapping("/business/taskInfo/updateGovTaskInfo")
    @ApiOperation("更新政府端任务信息")
    R<Void> updateGovTaskInfo(@RequestBody List<TaskInfoReq> taskInfoReqList);

}
