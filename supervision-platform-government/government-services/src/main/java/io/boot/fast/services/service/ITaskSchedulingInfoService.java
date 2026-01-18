package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.dao.domain.entity.TaskSchedulingInfo;

import java.util.List;

/**
 * @author qq
 */
public interface ITaskSchedulingInfoService extends IService<TaskSchedulingInfo> {

    /**
     * 查询调度任务列表
     *
     * @param taskSchedulingInfo
     * @return
     */
    List<TaskSchedulingInfo> selectList(TaskSchedulingInfo taskSchedulingInfo);

    /**
     * 添加流程调度任务
     *
     * @param businessId
     * @param businessSonId
     * @return
     */
    void insertFlowProcess (Long businessId, Long businessSonId);

}
