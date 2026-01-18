package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.government.model.res.TaskErrorFeedbackRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.services.domain.vo.event.EventListVo;
import io.boot.fast.dao.domain.dto.EventListParam;
import io.boot.fast.dao.domain.entity.TaskErrorFeedback;
import io.boot.fast.dao.mapper.TaskErrorFeedbackMapper;
import io.boot.fast.services.facade.EventFacade;
import io.boot.fast.services.service.ITaskErrorFeedbackService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TaskErrorFeedbackServiceImpl extends ServiceImpl<TaskErrorFeedbackMapper, TaskErrorFeedback> implements ITaskErrorFeedbackService {

    @Resource
    private EventFacade eventFacade;

    @Resource
    private TaskErrorFeedbackMapper taskErrorFeedbackMapper;

    @Override
    public List<TaskErrorFeedbackRes> selectList(TaskErrorFeedbackRes taskErrorFeedbackRes) {
        List<TaskErrorFeedbackRes> resList = new ArrayList<>();
        List<TaskErrorFeedback> errorFeedbackList = taskErrorFeedbackMapper.selectList(buildQueryWrapper(taskErrorFeedbackRes));
        if (errorFeedbackList != null && !errorFeedbackList.isEmpty()) {
            for (TaskErrorFeedback feedback : errorFeedbackList) {
                TaskErrorFeedbackRes res = new TaskErrorFeedbackRes();
                BeanUtils.copyProperties(feedback, res);
                resList.add(res);
            }
        }
        return resList;
    }


    @Override
    public TaskErrorFeedback detailsById(Long id) {
        return taskErrorFeedbackMapper.selectById(id);
    }

    @Override
    public R<TaskErrorFeedbackRes> insert(TaskErrorFeedback TaskErrorFeedback) {
        int result = taskErrorFeedbackMapper.insert(TaskErrorFeedback);
        if (result > 0) {
            return R.success();
        }
        return R.error("新增失败");
    }

    @Override
    public R<TaskErrorFeedbackRes> update(TaskErrorFeedback taskErrorFeedback) {
        int result = taskErrorFeedbackMapper.updateById(taskErrorFeedback);
        if (result > 0) {
            return R.success();
        }
        return R.error("更新失败");
    }

    @Override
    public R<Void> deleteByIds(Long[] ids) {
        if (ids == null || ids.length == 0) {
            return R.error("删除ID不能为空");
        }

        int result = taskErrorFeedbackMapper.deleteBatchIds(Arrays.asList(ids));
        if (result > 0) {
            return R.success();
        }
        return R.error("删除失败");
    }

    /**
     * 构建查询条件
     */
    private LambdaQueryWrapper<TaskErrorFeedback> buildQueryWrapper(TaskErrorFeedbackRes taskErrorFeedback) {
        if (taskErrorFeedback == null) {
            taskErrorFeedback = new TaskErrorFeedbackRes();
        }

        return Wrappers.lambdaQuery(TaskErrorFeedback.class)
                .eq(taskErrorFeedback.getId() != null, TaskErrorFeedback::getId, taskErrorFeedback.getId())
                .eq(taskErrorFeedback.getEvaluationStatus() != null, TaskErrorFeedback::getExceptionType, taskErrorFeedback.getExceptionType())
                .orderByDesc(TaskErrorFeedback::getId);
    }
}
