package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.company.model.req.EditTaskFenceReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.AddElectronicFenceFileDto;
import io.boot.fast.dao.domain.dto.AddTaskFenceDto;
import io.boot.fast.dao.domain.entity.TaskFence;
import io.boot.fast.services.domain.model.LoginUser;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface ITaskFenceService extends IService<TaskFence> {

    /**
     * 分页查询列表
     *
     * @return
     */
    List<TaskFence> selectList(TaskFence taskFence);

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    TaskFence detailsById(Long id);

    /*
     * 通过taskid查询详细信息
     */
    List<TaskFence> detailsByTaskId(Long taskid);

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    R<Void> deleteByIds(Long[] ids);

    /**
     * 根据任务ID删除数据
     *
     * @param taskId 任务ID
     * @return 结果
     */
    void deleteByTaskId(Long taskId);

    /**
     * 新增接口
     *
     * @param taskFence 新增数据
     * @return 结果
     */
    R<Void> insert(TaskFence taskFence);

    /**
     * 修改接口
     *
     * @param taskFence 删除数据
     * @return 结果
     */
    R<Void> update(TaskFence taskFence);

    List<TaskFence> selectByTaskId(Long taskId);

    /**
     * 批量保存和更新任务围栏数据
     *
     * @param taskId      围栏编码
     * @param taskCode      围栏编码
     * @param taskFenceList 需要保存的任务围栏表
     * @param loginUser     当前操作人
     * @return
     */
    void insertAndUpdate(Long taskId, String taskCode, List<AddTaskFenceDto> taskFenceList, LoginUser loginUser);

    /**
     * 根据围栏编码查询任务ID
     *
     * @param fenceCode
     * @return
     */
    Set<Long> getTaskIdsByFenceCode(String fenceCode);

    /**
     * 修改任务围栏表
     *
     * @param editTaskFenceReqMap
     * @return
     */
    void editTaskFence(Map<Long, List<EditTaskFenceReq>> editTaskFenceReqMap);

    /**
     * 任务审批通过时更新围栏审核状态
     *
     * @param taskId
     */
    void taskApprovedUpdateVerifyStatus(Long taskId);
}
