package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.TaskRunInfoDto;
import io.boot.fast.dao.domain.entity.ElectronicFence;
import io.boot.fast.dao.domain.entity.TaskRunInfo;
import io.boot.fast.dao.mapper.TaskRunInfoMapper;
import io.boot.fast.services.service.ITaskRunInfoService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class TaskRunInfoServiceImpl extends ServiceImpl<TaskRunInfoMapper,TaskRunInfo> implements ITaskRunInfoService {

    @Autowired
    private TaskRunInfoMapper taskRunInfoMapper;

    @Override
    public List<TaskRunInfo> selectList(TaskRunInfoDto taskRunInfoDto) {
        List<TaskRunInfo> list = taskRunInfoMapper.selectList(getQW(taskRunInfoDto));
        return list;
    }

    @Override
    public TaskRunInfo detailsById(Long id) {
        TaskRunInfo taskRunInfo = taskRunInfoMapper.selectById(id);
        return taskRunInfo;
    }

    @Override
    public R<TaskRunInfo> insert(TaskRunInfo taskRunInfo) {
        int i = taskRunInfoMapper.insert(taskRunInfo);
        if (i > 0) {
            return R.success(detailsById(taskRunInfo.getId()));
        } else {
            return R.error("插入失败");
        }
    }

    @Override
    public R<TaskRunInfo> update(TaskRunInfo taskRunInfo) {
        int i = taskRunInfoMapper.updateById(taskRunInfo);
        if (i > 0) {
            return R.success(detailsById(taskRunInfo.getId()));
        } else {
            return R.error("更新失败");
        }
    }

    @Override
    public R<Void> deleteByIds(Long[] ids) {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id不能为空");
        }
        int i = taskRunInfoMapper.deleteBatchIds(Arrays.asList(ids));
        if (i > 0) {
            return R.success();
        } else {
            return R.error("删除失败");
        }
    }

    /**
     * 构建查询参数
     *
     * @param taskRunInfoDto
     * @return
     */
    private LambdaQueryWrapper<TaskRunInfo> getQW(TaskRunInfoDto taskRunInfoDto) {
        if (taskRunInfoDto == null) {
            taskRunInfoDto = new TaskRunInfoDto();
        }
        LambdaQueryWrapper<TaskRunInfo> lambdaQueryWrapper = Wrappers.lambdaQuery(TaskRunInfo.class)
                .eq(taskRunInfoDto.getId() != null, TaskRunInfo::getId, taskRunInfoDto.getId())
                .eq(taskRunInfoDto.getCompanyId() != null, TaskRunInfo::getCompanyId, taskRunInfoDto.getCompanyId())
                .eq(taskRunInfoDto.getTaskId() != null, TaskRunInfo::getTaskId, taskRunInfoDto.getTaskId())
                .eq(taskRunInfoDto.getTaskStartTime() != null, TaskRunInfo::getTaskStartTime, taskRunInfoDto.getTaskStartTime())
                .eq(StringUtils.isNotBlank(taskRunInfoDto.getTaskCity()), TaskRunInfo::getTaskCity, taskRunInfoDto.getTaskCity())
                .eq(taskRunInfoDto.getTaskWlId() != null, TaskRunInfo::getTaskWlId, taskRunInfoDto.getTaskWlId())
                .eq(taskRunInfoDto.getTaskStatus() != null, TaskRunInfo::getTaskStatus, taskRunInfoDto.getTaskStatus())
                .orderByDesc(TaskRunInfo::getId);
        return lambdaQueryWrapper;
    }
}


