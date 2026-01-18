package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.company.model.TaskInfoReq;
import io.boot.fast.api.government.model.req.AddTaskInfoReq;
import io.boot.fast.api.government.model.req.TaskInfoLogReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.dao.domain.dto.QueryTaskInfoDto;
import io.boot.fast.dao.domain.entity.TaskInfo;
import io.boot.fast.dao.domain.vo.TaskDataStatisticsVo;
import io.boot.fast.dao.domain.vo.TaskStatisticsVo;
import io.boot.fast.services.domain.model.LoginUser;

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
    TaskInfo detailsByTaskId(Long taskId, LoginUser currentUser);

    /**
     * 任务数据详情接口
     *
     * @param taskCode 任务Code
     * @return
     */
    TaskInfo detailsByTaskCode(String taskCode, LoginUser currentUser);

    TaskInfo detailsByTaskCode(String taskCode);

    /**
     * 任务数据添加修改接口
     *
     * @param addTaskInfoReq
     * @return
     */
    R<Long> insertAndUpdate(AddTaskInfoReq addTaskInfoReq);


    /**
     * 任务数据删除接口
     *
     * @return
     */
    R<Void> deleteByTaskCode(Long companyId, String taskCode);

    TaskInfo selectByCompanyIdAndTaskCode(Long companyId, String taskCode);

    /**
     * 任务审批列表
     *
     * @param queryTaskInfoDto
     * @param currentUser
     * @return
     */
    List<TaskInfo> taskApproveList(QueryTaskInfoDto queryTaskInfoDto, LoginUser currentUser);

    /**
     * 查询所有企业的任务数据
     *
     * @param queryTaskInfoDto
     * @return
     */
    PageResult<TaskStatisticsVo> queryTaskCompanyList(QueryTaskInfoDto queryTaskInfoDto);

    /**
     * 任务统计
     *
     * @return
     */
    TaskDataStatisticsVo queryTaskDataStatistics(String areaCode);

    /**
     * 中断或重启政府端任务接口
     *
     * @param companyId
     * @param taskInfoLogReq
     * @return
     */
    R<Void> updateGovStatus(Long companyId, TaskInfoLogReq taskInfoLogReq);

    R<Void> updateGovTaskInfo(Long companyId, List<TaskInfoReq> taskInfoReqList);

    R<Void> updateTaskStatus(Long companyId, String taskCode, String closeReason, Integer status, LoginUser loginUser);
}
