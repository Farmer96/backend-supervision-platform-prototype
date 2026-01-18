package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.dao.domain.entity.ElectronicFence;
import io.boot.fast.dao.domain.entity.TaskCarInfo;
import io.boot.fast.dao.mapper.TaskCarInfoMapper;
import io.boot.fast.services.service.ITaskCarInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
public class TaskCarInfoServiceImpl extends ServiceImpl<TaskCarInfoMapper,TaskCarInfo> implements ITaskCarInfoService {

    @Autowired
    private TaskCarInfoMapper taskCarInfoMapper;

    @Override
    public List<TaskCarInfo> selectList(TaskCarInfo taskCarInfo) {
        return taskCarInfoMapper.selectList(getQW(taskCarInfo));
    }

    @Override
    public TaskCarInfo detailsById(Long id) {
        return taskCarInfoMapper.selectById(id);
    }

    @Override
    public R<Void> deleteByIds(Long[] ids) {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id列表不能为空");
        }
        int i = taskCarInfoMapper.deleteBatchIds(Arrays.asList(ids));
        if (i > 0) {
            return R.success();
        } else {
            return R.error("删除失败");
        }
    }

    @Override
    public void deleteByTaskId(Long taskId) {
        if (taskId == null) {
            throw new BusinessException("任务编码不能为空");
        }
        taskCarInfoMapper.delete(Wrappers.lambdaQuery(TaskCarInfo.class)
                .eq(TaskCarInfo::getTaskId, taskId));
    }

    @Override
    public R<Void> insert(TaskCarInfo taskCarInfo) {
        int count = SqlHelper.retCount(taskCarInfoMapper.selectCount(Wrappers.lambdaQuery(TaskCarInfo.class)
                .eq(TaskCarInfo::getTaskId, taskCarInfo.getTaskId())
                .eq(TaskCarInfo::getCarId, taskCarInfo.getCarId())));
        if (count > 0) {
            return R.error("该汽车与当前任务已经绑定过了");
        }
        int insert = taskCarInfoMapper.insert(taskCarInfo);
        if (insert > 0) {
            return R.success();
        } else {
            return R.error("新增失败");
        }
    }

    @Override
    public R<Void> update(TaskCarInfo taskCarInfo) {
        int count = SqlHelper.retCount(taskCarInfoMapper.selectCount(Wrappers.lambdaQuery(TaskCarInfo.class)
                .eq(TaskCarInfo::getTaskId, taskCarInfo.getTaskId())
                .eq(TaskCarInfo::getCarId, taskCarInfo.getCarId())
                .ne(TaskCarInfo::getId, taskCarInfo.getId())));
        if (count > 0) {
            return R.error("该汽车与当前任务已经绑定过了");
        }
        int i = taskCarInfoMapper.updateById(taskCarInfo);
        if (i > 0) {
            return R.success();
        } else {
            return R.error("更新失败");
        }
    }

    /**
     * 构建查询参数
     *
     * @param
     * @return
     */
    private LambdaQueryWrapper<TaskCarInfo> getQW(TaskCarInfo taskCarInfo) {
        if (taskCarInfo == null) {
            taskCarInfo = new TaskCarInfo();
        }
        LambdaQueryWrapper<TaskCarInfo> lambdaQueryWrapper = Wrappers.lambdaQuery(TaskCarInfo.class)
                .eq(taskCarInfo.getCompanyId() != null, TaskCarInfo::getCompanyId, taskCarInfo.getCompanyId())
                .eq(taskCarInfo.getId() != null, TaskCarInfo::getId, taskCarInfo.getId())
                .eq(taskCarInfo.getTaskId() != null, TaskCarInfo::getTaskId, taskCarInfo.getTaskId())
                .eq(taskCarInfo.getCarId() != null, TaskCarInfo::getCarId, taskCarInfo.getCarId())
                .orderByDesc(TaskCarInfo::getId);
        return lambdaQueryWrapper;
    }
}
