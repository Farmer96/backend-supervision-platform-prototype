package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.company.model.TaskInfoReq;
import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.api.company.model.req.EditTaskFenceReq;
import io.boot.fast.api.government.model.req.TaskInfoLogReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.TaskStatusEnum;
import io.boot.fast.dao.domain.dto.AddTaskInfoDto;
import io.boot.fast.dao.domain.dto.QueryTaskInfoDto;
import io.boot.fast.dao.domain.dto.StatisticsDataDto;
import io.boot.fast.dao.domain.entity.TaskInfo;
import io.boot.fast.dao.domain.vo.FenceUsageStatisticsVo;
import io.boot.fast.dao.domain.vo.TaskFencePz;
import io.boot.fast.dao.domain.vo.TaskSumMileageVo;
import io.boot.fast.services.domain.model.LoginUser;

import java.time.LocalDateTime;
import java.util.List;

public interface ITaskInfoService extends IService<TaskInfo> {

    /**
     * 任务数据列表接口
     *
     * @param queryTaskInfoDto
     * @return
     */
    List<TaskInfo> selectList(QueryTaskInfoDto queryTaskInfoDto);

    /**
     * 任务数据详情接口
     *
     * @param taskId 任务ID
     * @return
     */
    TaskInfo detailsByTaskId(Long taskId);

    /**
     * 根据任务编码查询任务
     *
     * @param addTaskInfoDto
     * @param loginUser
     * @return
     */
    TaskInfo GetByTaskCode(String taskCode);

    /**
     * 任务数据添加修改接口
     *
     * @param addTaskInfoDto
     * @return
     */
    R<TaskInfo> insertAndUpdate(AddTaskInfoDto addTaskInfoDto, LoginUser loginUser);

    /**
     * 任务数据删除接口
     *
     * @return
     */
    R<Void> deleteByTaskCode(String taskCode);

    /**
     * 任务数据提交政府端审批
     *
     * @param taskId
     * @return
     */
    R<Void> submitFlow(Long taskId, LoginUser loginUser);


    /**
     * 任务数据提交政府端审批
     *
     * @param taskCode
     * @return
     */
    R<Void> submitFlowTaskCode(String taskCode, LoginUser loginUser);

    /**
     * 流程审批回调
     *
     * @return
     */
    R<Void> approveNotify(ApproveNotifyReq approveNotifyReq);

    /**
     * 修改任务围栏表
     *
     * @param editTaskFenceReqList
     * @return
     */
    R<Void> editTaskFence(List<EditTaskFenceReq> editTaskFenceReqList);

    /**
     * 根据围栏编码查询任务
     *
     * @param electronicFenceCode 围栏编码
     * @return
     */
    List<TaskInfo> selectByElectronicFenceCode(String electronicFenceCode);


    /**
     * 采集总里程
     *
     * @return
     */
    TaskSumMileageVo taskSumMileage(String areaCode);

    /**
     * 任务围栏完成率
     *
     * @return
     */
    FenceUsageStatisticsVo fenceUsageStatistics(String areaCode);

    /**
     * 任务记录统计,key:子任务类型,valueOne:任务环节数量,valueTwo:完成数
     *
     * @param start 开始时间
     * @param end   结束时间
     * @return
     */
    List<StatisticsDataDto> queryTaskStatisticsList(LocalDateTime start, LocalDateTime end);


    /**
     * 中断或重启任务接口
     *
     * @param taskCode    任务编码
     * @param closeReason 关闭原因
     * @param status      更新状态{@link TaskStatusEnum}
     * @param loginUser
     * @return
     */
    R<Void> updateStatus(String taskCode, Integer status, String closeReason, LoginUser loginUser);


    R<Void> updateGovTaskInfo(List<TaskInfoReq> taskInfoReqList);

    R<Void> updateCompanyTaskStatus(TaskInfoLogReq taskInfoLogReq);

    /*
    查询正在运行任务的所有围栏
     */
    List<TaskFencePz> selectTaskFencePzs(LocalDateTime date);
}
