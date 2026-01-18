package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.dao.domain.entity.TaskScheduling;
import io.boot.fast.dao.mapper.TaskSchedulingMapper;
import io.boot.fast.services.service.ITaskSchedulingService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author qq on 2022/3/18
 */
@Service
@RequiredArgsConstructor
public class TaskSchedulingService  extends ServiceImpl<TaskSchedulingMapper, TaskScheduling> implements ITaskSchedulingService {

    @Autowired
    private TaskSchedulingMapper taskSchedulingMapper;

    @Override
    public List<TaskScheduling> selectList(TaskScheduling taskScheduling)
    {
        return taskSchedulingMapper.selectList(getQW(taskScheduling));
    }

    @Override
    public void insertFlowProcess(Long businessId, Long businessSonId){
        TaskScheduling taskScheduling  = new TaskScheduling();
        taskScheduling.setTaskType(1);
        taskScheduling.setTaskSchedulingName("流程任务回调");
        taskScheduling.setTaskCycle("一分钟一次");
        taskScheduling.setStatus(0);
        taskScheduling.setCron("0 0/1 * * * ?");
        taskScheduling.setTaskClass("io.boot.fast.services.task.DataSyncTask");
        taskSchedulingMapper.insert(taskScheduling);
    }
    /**
     * 构建查询参数
     *
     * @param taskScheduling
     * @return
     */
    private LambdaQueryWrapper<TaskScheduling> getQW(TaskScheduling taskScheduling) {
        if (taskScheduling == null) {
            taskScheduling = new TaskScheduling();
        }
        LambdaQueryWrapper<TaskScheduling> lambdaQueryWrapper = Wrappers.lambdaQuery(TaskScheduling.class)
                .eq(taskScheduling.getId() != null, TaskScheduling::getId, taskScheduling.getId())
                .eq(taskScheduling.getStatus() != null, TaskScheduling::getStatus, taskScheduling.getStatus())
                .eq(taskScheduling.getTaskType() != null, TaskScheduling::getTaskType, taskScheduling.getTaskType())
                .eq(taskScheduling.getTaskCycle() != null, TaskScheduling::getTaskCycle, taskScheduling.getTaskCycle())
                .orderByDesc(TaskScheduling::getId);
        return lambdaQueryWrapper;
    }
}
