package io.boot.fast.web.controller.business;

import io.boot.fast.api.company.model.TaskInfoReq;
import io.boot.fast.api.company.model.req.EditTaskFenceReq;
import io.boot.fast.api.government.TaskInfoApi;
import io.boot.fast.api.government.model.req.AddTaskInfoReq;
import io.boot.fast.api.government.model.req.TaskInfoLogReq;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.NoticeBusinessTypeEnum;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.enums.TaskStatusEnum;
import io.boot.fast.dao.domain.dto.QueryTaskInfoDto;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.entity.TaskInfo;
import io.boot.fast.dao.domain.vo.TaskDataStatisticsVo;
import io.boot.fast.dao.domain.vo.TaskStatisticsVo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.feign.CompanyInfoContext;
import io.boot.fast.services.feign.client.CompanyTaskInfoClient;
import io.boot.fast.services.service.IAnnouncementNoticeService;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.ITaskInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@Api(tags = "采集任务表")
@RequestMapping("/business/taskInfo")
public class TaskInfoController extends BaseController implements TaskInfoApi {

    @Autowired
    private ITaskInfoService iTaskInfoService;
    @Autowired
    private CompanyTaskInfoClient companyTaskInfoClient;
    @Autowired
    private ICompanyInfoService icompanyInfoService;
    @Resource
    private IAnnouncementNoticeService announcementNoticeService;

    /**
     * 任务数据列表接口
     *
     * @return
     */
    @GetMapping("/selectList")
    @ApiOperation("任务数据列表接口")
    @PreAuthorize("@ss.hasPermi('business:taskInfo')")
    public R<PageResult<TaskInfo>> selectList(QueryTaskInfoDto queryTaskInfoDto) {
        startPage();
        List<TaskInfo> list = iTaskInfoService.selectList(queryTaskInfoDto);
        return toPage(list);
    }


    /**
     * 任务数据详情接口
     *
     * @param taskId 任务ID
     * @return
     */
    @GetMapping("/detailsByTaskId")
    @ApiOperation("根据任务ID获取任务详情数据")
    @PreAuthorize("@ss.hasPermi('business:taskInfo')")
    public R<TaskInfo> detailsByTaskId(@RequestParam("taskId") Long taskId) {
        TaskInfo taskInfo = iTaskInfoService.detailsByTaskId(taskId, getLoginUser());
        //日志数量
        return R.success(taskInfo);
    }

    /**
     * 新增接口
     *
     * @param addTaskInfoReq
     * @return
     */
    @Override
    @Log(title = "任务数据表", businessType = OperateType.INSERT)
    @PostMapping("/submitTask")
    @ApiOperation("任务提交接口")
    public R<Long> submitTask(@RequestBody @Valid AddTaskInfoReq addTaskInfoReq) {
        long companyId = getCompanyId();
        addTaskInfoReq.setCompanyId(companyId);
        if (CollectionUtils.isNotEmpty(addTaskInfoReq.getTaskFenceList())) {
            addTaskInfoReq.getTaskFenceList().forEach(taskFenceReq -> {
                taskFenceReq.setFenceId(null);
                taskFenceReq.setCompanyId(companyId);
            });
        }
        if (CollectionUtils.isNotEmpty(addTaskInfoReq.getTaskSonList())) {
            addTaskInfoReq.getTaskSonList().forEach(taskSonReq -> {
                taskSonReq.setCompanyId(companyId);
            });
        }
        if (CollectionUtils.isNotEmpty(addTaskInfoReq.getTaskFileList())) {
            addTaskInfoReq.getTaskFileList().forEach(taskFileReq -> {
                taskFileReq.setCompanyId(companyId);
            });
        }
        if (CollectionUtils.isNotEmpty(addTaskInfoReq.getTaskHgComplanyList())) {
            addTaskInfoReq.getTaskHgComplanyList().forEach(taskComplany -> {
                taskComplany.setCompanyId(companyId);
            });
        }
        R<Long> resR = iTaskInfoService.insertAndUpdate(addTaskInfoReq);
        if (resR.isSuccess()) {
            // 查询企业信息
            CompanyInfo companyInfo = icompanyInfoService.getById(companyId);
            // 发送消息通知
            String title = "任务申请待审批通知";
            String content = "收到" + companyInfo.getCompanyName() + "发起的任务申请待审批，任务编号【" + addTaskInfoReq.getTaskCode() + "】，请及时处理!";
            announcementNoticeService.sendNoticeMessage(title, content, NoticeBusinessTypeEnum.TASK.getBusinessType());
        }

        return resR;
    }

    @Log(title = "中断或重启政府端任务接口", businessType = OperateType.UPDATE)
    @PostMapping("/updateGovStatus")
    @ApiOperation("中断或重启政府端任务接口-内部调用")
    @Override
    public R<Void> updateGovStatus(@RequestBody TaskInfoLogReq taskInfoLogReq) {
        Long companyId = getCompanyId();
        return iTaskInfoService.updateGovStatus(companyId, taskInfoLogReq);
    }

    @Override
    @GetMapping("/deleteByTaskCode")
    @ApiOperation("任务数据删除接口")
    public R<Void> deleteByTaskCode(@RequestParam("taskCode") String taskCode) {
        return iTaskInfoService.deleteByTaskCode(getCompanyId(), taskCode);
    }

    @PostMapping("/updateGovTaskInfo")
    @Override
    public R<Void> updateGovTaskInfo(@RequestBody List<TaskInfoReq> taskInfoReqList) {
        Long companyId = getCompanyId();
        return iTaskInfoService.updateGovTaskInfo(companyId, taskInfoReqList);
    }

    /**
     * 任务审批列表
     *
     * @param queryTaskInfoDto
     * @return
     */
    @GetMapping("/taskApproveList")
    @ApiOperation("任务审批列表")
    @PreAuthorize("@ss.hasPermi('business:taskInfo')")
    public R<PageResult<TaskInfo>> taskApproveList(QueryTaskInfoDto queryTaskInfoDto) {
        startPage();
        List<TaskInfo> list = iTaskInfoService.taskApproveList(queryTaskInfoDto, getLoginUser());
        return toPage(list);
    }

    @PostMapping("/editTaskFence/{companyId}")
    @Log(title = "修改任务围栏表", businessType = OperateType.OTHER)
    @ApiOperation("修改任务围栏表")
    @PreAuthorize("@ss.hasPermi('business:taskInfo')")
    public R<Void> editTaskFence(@PathVariable("companyId") Long companyId, @RequestBody @Valid List<EditTaskFenceReq> editTaskFenceReqList) {
        try {
            CompanyInfo companyInfo = icompanyInfoService.getById(companyId);
            CompanyInfoContext.setCompanyInfo(companyInfo);
            R<Void> voidR = companyTaskInfoClient.editTaskFence(editTaskFenceReqList);
            return voidR;
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    /**
     * 查询所有企业的任务数据
     *
     * @param queryTaskInfoDto
     * @return
     */
    @GetMapping("/queryTaskCompanyList")
    @ApiOperation("查询所有企业的任务数据")
    public R<PageResult<TaskStatisticsVo>> queryTaskCompanyList(QueryTaskInfoDto queryTaskInfoDto) {
        startPage();
        return R.success(iTaskInfoService.queryTaskCompanyList(queryTaskInfoDto));
    }

    /**
     * 任务统计
     *
     * @return
     */
    @GetMapping("/queryTaskDataStatistics")
    @ApiOperation("任务统计")
    public R<TaskDataStatisticsVo> queryTaskDataStatistics(String areaCode) {
        return R.success(iTaskInfoService.queryTaskDataStatistics(areaCode));
    }

    /**
     * 中断或重启任务接口
     *
     * @param taskCode 任务编码
     * @param status   更新状态{@link TaskStatusEnum}
     * @return
     */
    @GetMapping("/business/taskInfo/updateStatus")
    @ApiOperation("中断或重启任务接口")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "companyId", value = "企业ID", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "taskCode", value = "任务编码", dataTypeClass = String.class),
            @ApiImplicitParam(name = "status", value = "任务状态", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "closeReason", value = "关闭原因", dataTypeClass = String.class)
    })
    public R<Void> updateStatus(@RequestParam("companyId") Long companyId,
                                @RequestParam("taskCode") String taskCode,
                                @RequestParam(value = "closeReason", required = false) String closeReason,
                                @RequestParam("status") Integer status) {

        LoginUser loginUser = getLoginUser();
        return iTaskInfoService.updateTaskStatus(companyId, taskCode, closeReason, status, loginUser);
    }
}
