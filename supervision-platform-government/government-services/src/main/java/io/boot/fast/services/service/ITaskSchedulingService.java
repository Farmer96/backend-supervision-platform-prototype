package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.dao.domain.entity.TaskScheduling;

import java.util.List;

/**
 * @author qq
 */
public interface ITaskSchedulingService extends IService<TaskScheduling> {

    /**
     * 查询调度任务列表
     *
     * @param taskScheduling
     * @return
     */
    List<TaskScheduling> selectList(TaskScheduling taskScheduling);

    /**
     * 添加流程调度任务
     *
     * @param businessId
     * @param businessSonId
     * @return
     */
    void insertFlowProcess (Long businessId, Long businessSonId);

}
