package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.entity.TaskCarInfo;
import io.boot.fast.dao.domain.vo.TaskFencePz;

import java.time.LocalDateTime;
import java.util.List;

public interface ITaskCarInfoService extends IService<TaskCarInfo> {

    /**
     * 分页查询列表
     *
     * @return
     */
    List<TaskCarInfo> selectList(TaskCarInfo taskCarInfo);

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    TaskCarInfo detailsById(Long id);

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
     * @param taskCarInfo 新增数据
     * @return 结果
     */
    R<Void> insert(TaskCarInfo taskCarInfo);

    /**
     * 修改接口
     *
     * @param taskCarInfo 删除数据
     * @return 结果
     */
    R<Void> update(TaskCarInfo taskCarInfo);

    List<TaskCarInfo> selectByTaskId(Long taskId);

}
