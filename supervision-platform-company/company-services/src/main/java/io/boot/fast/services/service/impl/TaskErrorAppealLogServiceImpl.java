package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.government.model.res.TaskErrorAppealLogRes;
import io.boot.fast.dao.domain.entity.TaskErrorAppealLog;
import io.boot.fast.dao.mapper.TaskErrorAppealLogMapper;
import io.boot.fast.services.service.ITaskErrorAppealLogService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * @author qq
 */
@Service
public class TaskErrorAppealLogServiceImpl extends ServiceImpl<TaskErrorAppealLogMapper, TaskErrorAppealLog> implements ITaskErrorAppealLogService {

    @Autowired
    private TaskErrorAppealLogMapper taskErrorAppealLogMapper;


    @Override
    public List<TaskErrorAppealLog> selectList(Long taskErrorBaseId) {
        if (Objects.isNull(taskErrorBaseId)) {
            return Collections.emptyList();
        }

        LambdaQueryWrapper<TaskErrorAppealLog> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.eq(TaskErrorAppealLog::getTaskErrorBaseId, taskErrorBaseId)
                .orderByDesc(TaskErrorAppealLog::getCreateTime);
        List<TaskErrorAppealLog> logList = taskErrorAppealLogMapper.selectList(queryWrapper);
        if (logList.isEmpty()){
            return Collections.emptyList();
        }
        return logList;
    }

    @Override
    public List<TaskErrorAppealLogRes> selectListRes(Long taskErrorBaseId) {
        List<TaskErrorAppealLogRes> logResList = new ArrayList<>();
        List<TaskErrorAppealLog> logList = this.selectList(taskErrorBaseId);
        if (!logList.isEmpty()) {
            for (TaskErrorAppealLog appealLog : logList) {
                TaskErrorAppealLogRes res = new TaskErrorAppealLogRes();
                BeanUtils.copyProperties(appealLog, res);
                logResList.add(res);
            }
        }
        return logResList;
    }
}
