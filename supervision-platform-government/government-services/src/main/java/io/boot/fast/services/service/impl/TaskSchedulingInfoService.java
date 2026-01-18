package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.dao.domain.entity.TaskSchedulingInfo;
import io.boot.fast.dao.mapper.TaskSchedulingInfoMapper;
import io.boot.fast.services.service.ITaskSchedulingInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author qq on 2022/3/18
 */
@Service
@RequiredArgsConstructor
public class TaskSchedulingInfoService extends ServiceImpl<TaskSchedulingInfoMapper, TaskSchedulingInfo> implements ITaskSchedulingInfoService {

    @Autowired
    private TaskSchedulingInfoMapper taskSchedulingInfoMapper;

    @Override
    public List<TaskSchedulingInfo> selectList(TaskSchedulingInfo taskScheduling)
    {
        return taskSchedulingInfoMapper.selectList(getQW(taskScheduling));
    }

    @Override
    public void insertFlowProcess(Long businessId, Long businessSonId){
        TaskSchedulingInfo schedulingInfo  = new TaskSchedulingInfo();
        schedulingInfo.setTaskType(1);
        schedulingInfo.setTaskSchedulingId(1L);
        schedulingInfo.setCreateTime(LocalDateTime.now());
        schedulingInfo.setTaskName("流程任务回调");
        schedulingInfo.setBusinessId(businessId);
        schedulingInfo.setBusinessSonId(businessSonId);
        schedulingInfo.setStatus(0);
        taskSchedulingInfoMapper.insert(schedulingInfo);
    }
    /**
     * 构建查询参数
     *
     * @param taskSchedulingInfo
     * @return
     */
    private LambdaQueryWrapper<TaskSchedulingInfo> getQW(TaskSchedulingInfo taskSchedulingInfo) {
        if (taskSchedulingInfo == null) {
            taskSchedulingInfo = new TaskSchedulingInfo();
        }
        LambdaQueryWrapper<TaskSchedulingInfo> lambdaQueryWrapper = Wrappers.lambdaQuery(TaskSchedulingInfo.class)
                .eq(taskSchedulingInfo.getId() != null, TaskSchedulingInfo::getId, taskSchedulingInfo.getId())
                .eq(taskSchedulingInfo.getStatus() != null, TaskSchedulingInfo::getStatus, taskSchedulingInfo.getStatus())
                .eq(taskSchedulingInfo.getBusinessId() != null, TaskSchedulingInfo::getBusinessId, taskSchedulingInfo.getBusinessId())
                .eq(taskSchedulingInfo.getTaskType() != null, TaskSchedulingInfo::getTaskType, taskSchedulingInfo.getTaskType())
                .eq(taskSchedulingInfo.getTaskSchedulingId() != null, TaskSchedulingInfo::getTaskSchedulingId, taskSchedulingInfo.getTaskSchedulingId())
                .orderByDesc(TaskSchedulingInfo::getId);
        return lambdaQueryWrapper;
    }
}
