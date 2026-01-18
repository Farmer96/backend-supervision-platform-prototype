package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.AddTaskSonDto;
import io.boot.fast.dao.domain.entity.TaskSon;
import io.boot.fast.services.domain.model.LoginUser;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 任务子表接口
 */
public interface ITaskSonService extends IService<TaskSon> {


    /**
     * 分页查询任务子表列表
     *
     * @return
     */
    List<TaskSon> selectList(TaskSon taskSon);

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    TaskSon detailsById(Long id);

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    R<Void> deleteByIds(Long[] ids);

    /**
     * 根据任务id删除数据
     *
     * @param taskId 任务id
     * @return 结果
     */
    void deleteByTaskId(Long taskId);

    /**
     * 新增接口
     *
     * @param taskSon 新增数据
     * @return 结果
     */
    R<Void> insert(TaskSon taskSon);

    /**
     * 修改接口
     *
     * @param taskSon 删除数据
     * @return 结果
     */
    R<Void> update(TaskSon taskSon);

    /*
     * 查询任务对应的业务
     */
    List<TaskSon> selectByTaskCode(String taskCode);

    /*
     * 查询任务对应的业务
     */
    List<TaskSon> selectByTaskId(Long taskId);

    /**
     * 批量保存和更新任务子类表数据
     *
     * @param taskId      围栏id
     * @param taskCode    围栏编码
     * @param taskSonList 需要保存的任务子类表
     * @param loginUser   当前操作人
     * @return
     */
    void insertAndUpdate(Long taskId,String taskCode, List<AddTaskSonDto> taskSonList, LoginUser loginUser);

    /*
     * 查询任务子表的分类个数
     */
    Map<Integer,Integer> GetTaskSonCodeNum(LocalDateTime startime,LocalDateTime endtime);
}
