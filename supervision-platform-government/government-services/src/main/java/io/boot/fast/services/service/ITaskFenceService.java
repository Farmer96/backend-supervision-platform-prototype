package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.government.model.req.AddTaskFenceReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.entity.TaskFence;
import io.boot.fast.file.domain.FileVo;

import java.util.List;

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

    /**
     * 导出接口
     *
     * @param taskFence 条件数据
     * @return 结果
     */
    R<FileVo> export(TaskFence taskFence, String typeName, String outputPath);

    List<TaskFence> selectByTaskId(Long taskId,Long complayid);

    //获取任务围栏列表
    List<TaskFence> selectByTaskCode(String taskCode,Long complayid);

    /**
     * 批量保存和更新任务围栏数据
     *
     * @param taskId        围栏编码
     * @param taskCode        围栏编码
     * @param taskFenceList 需要保存的任务围栏表
     * @return
     */
    void insertAndUpdate(Long taskId, String taskCode, List<AddTaskFenceReq> taskFenceList);
}
