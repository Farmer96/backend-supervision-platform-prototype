package io.boot.fast.api.company;

import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.api.company.model.req.EditTaskFenceReq;
import io.boot.fast.api.government.model.req.TaskInfoLogReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.TaskStatusEnum;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.List;

public interface CompanyTaskInfoApi {

    @PostMapping("/business/taskInfo/approveNotify")
    @ApiOperation("任务流程审批回调")
    R<Void> approveNotify(@RequestBody @Valid ApproveNotifyReq approveNotifyReq);

    /**
     * 修改任务围栏表
     *
     * @param editTaskFenceReqList
     * @return
     */
    @PostMapping("/business/taskInfo/editTaskFence")
    @ApiOperation("修改任务围栏表")
    R<Void> editTaskFence(@RequestBody @Valid List<EditTaskFenceReq> editTaskFenceReqList);

    @PostMapping("/business/taskInfo/updateCompanyTaskStatus")
    @ApiOperation("修改任务围栏表")
    R<Void> updateCompanyTaskStatus(@RequestBody TaskInfoLogReq taskInfoLogReq);

//    /**
//     * 中断或重启任务接口
//     *
//     * @param taskCode    任务编码
//     * @param closeReason 关闭原因
//     * @param status      更新状态{@link TaskStatusEnum}
//     * @return
//     */
//    @GetMapping("/business/taskInfo/updateStatus")
//    @ApiOperation("中断或重启任务接口")
//    R<Void> updateStatus(@RequestParam("taskCode") String taskCode,
//                         @RequestParam("closeReason") String closeReason,
//                         @RequestParam("status") Integer status,
//                         @RequestParam("closeReason") String operator);

}
