package io.boot.fast.web.controller.business;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.boot.fast.api.company.CompanyTaskInfoApi;
import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.api.company.model.req.EditTaskFenceReq;
import io.boot.fast.api.government.model.req.TaskInfoLogReq;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.enums.ProcessStatus;
import io.boot.fast.dao.domain.dto.*;
import io.boot.fast.dao.domain.entity.TaskInfo;
import io.boot.fast.dao.domain.entity.TaskRunCarInfo;
import io.boot.fast.dao.domain.vo.FenceUsageStatisticsVo;
import io.boot.fast.dao.domain.vo.TaskSumMileageVo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.service.ElectronicFenceImportService;
import io.boot.fast.services.service.IElectronicFenceService;
import io.boot.fast.services.service.ITaskRunCarInfoService;
import io.boot.fast.services.service.impl.TaskInfoServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@Api(tags = "采集任务表")
@RequestMapping("/business/taskInfo")
public class TaskInfoController extends BaseController implements CompanyTaskInfoApi {

    @Autowired
    private TaskInfoServiceImpl iTaskInfoService;
    @Autowired
    private IElectronicFenceService iElectronicFenceService;
    @Autowired
    private ITaskRunCarInfoService iTaskRunCarInfoService;
    @Autowired
    private ElectronicFenceImportService electronicFenceImportService;

    /**
     * 任务数据列表接口
     *
     * @param queryTaskInfoDto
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
    public R<TaskInfo> detailsByTaskId(@RequestParam("taskId") Long taskId) {
        TaskInfo taskInfo = iTaskInfoService.detailsByTaskId(taskId);
        return R.success(taskInfo);
    }

    /**
     * 任务数据详情接口
     *
     * @param taskCode
     * @return
     */
    @GetMapping("/detailsByTaskCode")
    @ApiOperation("根据任务Code获取任务详情数据")
    public R<TaskInfo> detailsByTaskCode(@RequestParam("taskCode") String taskCode) {
        TaskInfo taskInfo = iTaskInfoService.GetByTaskCode(taskCode);
        return R.success(taskInfo);
    }

    /**
     * 任务数据添加修改接口
     *
     * @param addTaskInfoDto
     * @return
     */
    @Log(title = "任务数据添加修改接口", businessType = OperateType.UPDATE)
    @PostMapping("/insertAndUpdate")
    @ApiOperation("任务数据添加修改接口")
    public R<TaskInfo> insertAndUpdate(@RequestBody @Valid AddTaskInfoDto addTaskInfoDto) {
        return iTaskInfoService.insertAndUpdate(addTaskInfoDto, getLoginUser());
    }

    /**
     * 任务数据删除接口
     *
     * @param taskCode 任务ID
     * @return
     */
    @Log(title = "任务数据表", businessType = OperateType.DELETE)
    @GetMapping("/deleteByTaskCode")
    @ApiOperation("根据任务编码删除任务数据")
    public R<Void> deleteByTaskCode(@RequestParam("taskCode") String taskCode) {
        return iTaskInfoService.deleteByTaskCode(taskCode);
    }

    /**
     * 任务数据提交政府端审批
     *
     * @param taskId
     * @return
     */
    @GetMapping("/submitFlowTaskId")
    @ApiOperation("任务数据提交政府端审批TaskId")
    public R<Void> submitFlowTaskId(@RequestParam("taskId") Long taskId) {
        return iTaskInfoService.submitFlow(taskId, getLoginUser());
    }

    /**
     * 任务数据批量提交政府端审批
     */
    @PostMapping("/submitFlowTaskIds")
    @ApiOperation("任务数据提交政府端审批TaskId")
    public R<Void> submitFlowTaskIds(@RequestBody List<Long> taskIds) {
        taskIds.forEach(taskId -> {
            iTaskInfoService.submitFlow(taskId, getLoginUser());
        });
        return R.success();
    }

    /**
     * 任务数据提交政府端审批
     *
     * @param taskCode
     * @return
     */
    @GetMapping("/submitFlowTaskCode")
    @ApiOperation("任务数据提交政府端审批TaskCode")
    public R<Void> submitFlowTaskCode(@RequestParam("taskCode") String taskCode) {
        return iTaskInfoService.submitFlowTaskCode(taskCode, getLoginUser());
    }

    /**
     * 流程审批回调
     *
     * @return
     */
    @PostMapping("/approveNotify")
    @Log(title = "任务流程审批回调", businessType = OperateType.OTHER)
    @ApiOperation("任务流程审批回调")
    public R<Void> approveNotify(@RequestBody @Valid ApproveNotifyReq approveNotifyReq) {
        return iTaskInfoService.approveNotify(approveNotifyReq);
    }

    @PostMapping("/editTaskFence")
    @Log(title = "修改任务围栏表", businessType = OperateType.OTHER)
    @ApiOperation("修改任务围栏表")
    @Override
    public R<Void> editTaskFence(@RequestBody @Valid List<EditTaskFenceReq> editTaskFenceReqList) {
        return iTaskInfoService.editTaskFence(editTaskFenceReqList);
    }

    @PostMapping("/updateCompanyTaskStatus")
    @ApiOperation("中断或重启政府端任务接口-内部调用")
    @Override
    public R<Void> updateCompanyTaskStatus(TaskInfoLogReq taskInfoLogReq) {
        return iTaskInfoService.updateCompanyTaskStatus(taskInfoLogReq);
    }

    @Log(title = "中断或重启任务接口", businessType = OperateType.UPDATE)
    @GetMapping("/updateStatus")
    @ApiOperation("中断或重启任务接口")
    public R<Void> updateStatus(@RequestParam("taskCode") String taskCode,
                                @RequestParam(value = "closeReason", required = false) String closeReason,
                                @RequestParam("status") Integer status) {

        LoginUser loginUser = getLoginUser();
        return iTaskInfoService.updateStatus(taskCode, status, closeReason, loginUser);
    }


    /**
     * 采集总里程
     *
     * @return
     */
    @GetMapping("/taskSumMileage")
    @ApiOperation("采集总里程")
    @ApiImplicitParam(name = "areaCode", value = "区域编码", dataTypeClass = String.class, required = false, paramType = "query")
    public R<TaskSumMileageVo> taskSumMileage(@RequestParam(value = "areaCode", required = false) String areaCode) {
        return R.success(iTaskInfoService.taskSumMileage(areaCode));
    }

    /**
     * 任务围栏完成率
     *
     * @return
     */
    @GetMapping("/fenceUsageStatistics")
    @ApiOperation("任务围栏完成率")
    @ApiImplicitParam(name = "areaCode", value = "区域编码", dataTypeClass = String.class, required = false, paramType = "query")
    public R<FenceUsageStatisticsVo> fenceUsageStatistics(@RequestParam(value = "areaCode", required = false) String areaCode) {
        return R.success(iTaskInfoService.fenceUsageStatistics(areaCode));
    }

    /**
     * 任务记录统计,key:子任务类型,valueOne:任务环节数量,valueTwo:完成数
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return
     */
    @GetMapping("/queryTaskStatisticsList")
    @ApiOperation("任务记录统计,key:子任务类型,valueOne:任务环节数量,valueTwo:日志条数")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "startTime", value = "开始时间,格式:yyyy-MM-dd", dataTypeClass = String.class, required = false, paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间,格式:yyyy-MM-dd", dataTypeClass = String.class, required = false, paramType = "query")
    })
    public R<List<StatisticsDataDto>> queryTaskStatisticsList(@RequestParam(value = "startTime", required = false) String startTime,
                                                              @RequestParam(value = "endTime", required = false) String endTime) {
        LocalDateTime start = null;
        if (StringUtils.isNotBlank(startTime)) {
            start = LocalDate.parse(startTime).atTime(LocalTime.MIN);
        }
        LocalDateTime end = null;
        if (StringUtils.isNotBlank(endTime)) {
            end = LocalDate.parse(endTime).atTime(LocalTime.MAX);
        }
        return R.success(iTaskInfoService.queryTaskStatisticsList(start, end));
    }

    /**
     * 根据围栏编码查询任务
     *
     * @param electronicFenceCode 围栏编码
     * @return
     */
    @GetMapping("/selectByElectronicFenceCode")
    @ApiOperation("根据围栏编码查询任务")
    public R<List<TaskInfo>> selectByElectronicFenceCode(@RequestParam("electronicFenceCode") String electronicFenceCode) {
        return R.success(iTaskInfoService.selectByElectronicFenceCode(electronicFenceCode));
    }

    /*
     * 导入电子围栏文件
     */
    @GetMapping("/inputTaskFenceFile")
    @ApiOperation("导入电子围栏文件")
    public R<List<InputTaskFenceDto>> inputTaskFenceFile(@RequestParam("fencefile") String fencefile) {
        String lastFive = "";
        if (fencefile.length() >= 5) {
            lastFive = fencefile.substring(fencefile.length() - 5);
        }
        if (!lastFive.equals(".conf")) {
            return R.error("文件格式不对");
        }
        return iElectronicFenceService.inputFenceFile(fencefile);
    }

    /*
     * 导入电子围栏文件
     */
    @PostMapping("/inputTaskFenceFiles")
    @ApiOperation("批量导入电子围栏文件")
    public R<?> inputTaskFenceFiles(@RequestBody ImportFenceFilesRequest request) {
        return electronicFenceImportService.importFenceFiles(request.getFenceFiles(), request.getAreaCode(), request.getAreaName());
    }

    /*
     *
     */
    @GetMapping("/taskFenceListCheck")
    @ApiOperation("批量电子围栏检查")
    public R<List<InputTaskFenceDto>> taskFenceListCheck(@RequestParam("fencelist") String[] fencelist) {
        return R.success(iElectronicFenceService.CheckInPutFenceData(fencelist));
    }

    @GetMapping("/selectAllTaskCode")
    @ApiOperation("查询采集表里的任务")
    public R<List<Map<String, String>>> selectAllTaskCode() {
        List<TaskInfo> list = iTaskInfoService.list(Wrappers.lambdaQuery(TaskInfo.class)
                .eq(TaskInfo::getIsDel, 0)
                .eq(TaskInfo::getTaskProcessStatus, ProcessStatus.SQTG.getCode()));
        List<Map<String, String>> result = new ArrayList<>();
        list.forEach(taskInfo -> {
            Map<String, String> map = new HashMap<>();
            map.put("taskCode", taskInfo.getTaskCode());
            map.put("taskName", taskInfo.getTaskName());
            result.add(map);
        });
        return R.success(result);
    }

    @GetMapping("/carListByTaskCode")
    @ApiOperation("根据taskCode选择车辆")
    public R<Set<String>> carListByTaskCode(String taskCode) {
        List<TaskRunCarInfo> list = iTaskRunCarInfoService.list(Wrappers.lambdaQuery(TaskRunCarInfo.class)
                .eq(TaskRunCarInfo::getIsDel, 0)
                .eq(TaskRunCarInfo::getTaskCode, taskCode));
        if (CollectionUtils.isEmpty(list)) {
            return R.success(new HashSet<>());
        }
        Set<String> carSet = list.stream().map(TaskRunCarInfo::getCarVim).collect(Collectors.toSet());
        return R.success(carSet);
    }

}
