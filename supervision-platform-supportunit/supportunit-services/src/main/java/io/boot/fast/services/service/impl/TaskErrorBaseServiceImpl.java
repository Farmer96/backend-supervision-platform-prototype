package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.government.model.res.TaskErrorBaseRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.ErrorHandleStatus;
import io.boot.fast.dao.domain.dto.EventListDto;
import io.boot.fast.dao.domain.dto.EventListParam;
import io.boot.fast.dao.domain.dto.FeedbackReq;
import io.boot.fast.dao.domain.dto.TimeCountDto;
import io.boot.fast.dao.domain.entity.TaskErrorBase;
import io.boot.fast.dao.mapper.TaskErrorBaseMapper;
import io.boot.fast.services.service.ITaskErrorBaseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
public class TaskErrorBaseServiceImpl extends ServiceImpl<TaskErrorBaseMapper, TaskErrorBase> implements ITaskErrorBaseService {

    @Autowired
    private TaskErrorBaseMapper taskErrorBaseMapper;


    @Override
    public List<TaskErrorBaseRes> selectList(TaskErrorBaseRes taskErrorBase) {
        List<TaskErrorBaseRes> resList = new ArrayList<>();
        List<TaskErrorBase> list = taskErrorBaseMapper.selectList(getQW(taskErrorBase));
        if (list != null && !list.isEmpty()) {
            for (TaskErrorBase base : list) {
                TaskErrorBaseRes baseRes = new TaskErrorBaseRes();
                BeanUtils.copyProperties(base, baseRes);
                resList.add(baseRes);
            }
        }
        return resList;
    }

    @Override
    public List<TaskErrorBase> selectList(TaskErrorBase taskErrorBase) {
        List<TaskErrorBase> list = taskErrorBaseMapper.selectList(getQW(taskErrorBase));
        return list;
    }

    @Override
    public TaskErrorBase detailsById(Long id) {
        TaskErrorBase taskErrorBase = taskErrorBaseMapper.selectById(id);
        return taskErrorBase;
    }

    @Override
    public R<TaskErrorBase> insert(TaskErrorBase taskErrorBase) {
        int i = taskErrorBaseMapper.insert(taskErrorBase);
        if (i > 0) {
            return R.success(detailsById(taskErrorBase.getId()));
        } else {
            return R.error("插入失败");
        }
    }

    @Override
    public R<TaskErrorBase> update(TaskErrorBase taskErrorBase) {
        int i = taskErrorBaseMapper.updateById(taskErrorBase);
        if (i > 0) {
            return R.success(detailsById(taskErrorBase.getId()));
        } else {
            return R.error("更新失败");
        }
    }

    @Override
    public R<Void> deleteByIds(Long[] ids) {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id不能为空");
        }
        int i = taskErrorBaseMapper.deleteBatchIds(Arrays.asList(ids));
        if (i > 0) {
            return R.success();
        } else {
            return R.error("删除失败");
        }
    }

    @Override
    public List<TimeCountDto> countProcessed(String businessType, LocalDate startDate, List<String> appealStatus) {
        return taskErrorBaseMapper.countProcessed(businessType, startDate, appealStatus);
    }

    @Override
    public List<EventListDto> listEvent(EventListParam param) {
        return taskErrorBaseMapper.listEvent(param);
    }

    /**
     * 构建查询参数
     *
     * @param taskErrorBase
     * @return
     */
    private LambdaQueryWrapper<TaskErrorBase> getQW(TaskErrorBaseRes taskErrorBase) {
        if (taskErrorBase == null) {
            taskErrorBase = new TaskErrorBaseRes();
        }
        assert taskErrorBase.getIsFeedBack() != null;
        LambdaQueryWrapper<TaskErrorBase> lambdaQueryWrapper = Wrappers.lambdaQuery(TaskErrorBase.class)
                .eq(taskErrorBase.getId() != null, TaskErrorBase::getId, taskErrorBase.getId())
                .eq(taskErrorBase.getStatus() != null, TaskErrorBase::getStatus, taskErrorBase.getStatus())
                .eq(taskErrorBase.getAppealStatus() != null, TaskErrorBase::getAppealStatus, taskErrorBase.getAppealStatus())
                .eq(taskErrorBase.getTaskRunCarInfoId() != null, TaskErrorBase::getTaskRunCarInfoId, taskErrorBase.getTaskRunCarInfoId())
                .eq(taskErrorBase.getIsFeedBack() != null, TaskErrorBase::getIsFeedBack, Integer.valueOf(taskErrorBase.getIsFeedBack()))
                .orderByDesc(TaskErrorBase::getId);
        return lambdaQueryWrapper;
    }

    @Override
    public Boolean updateByFeedback(TaskErrorBase taskErrorBase, FeedbackReq feedbackReq) {
        taskErrorBase.setPriorityLevel(feedbackReq.getPriorityLevel());
        taskErrorBase.setProblemDesc(feedbackReq.getProblemDesc());
        taskErrorBase.setProcessStatus(ErrorHandleStatus.CLZ.getDictCode());
        taskErrorBase.setIsFeedBack(feedbackReq.getExceptionType());
        taskErrorBase.setCurrentNode(feedbackReq.getExceptionType());
        return taskErrorBaseMapper.updateById(taskErrorBase) > 0;
    }

    /**
     * 构建查询参数
     *
     * @param taskErrorBase
     * @return
     */
    private LambdaQueryWrapper<TaskErrorBase> getQW(TaskErrorBase taskErrorBase) {
        if (taskErrorBase == null) {
            taskErrorBase = new TaskErrorBase();
        }
        LambdaQueryWrapper<TaskErrorBase> lambdaQueryWrapper = Wrappers.lambdaQuery(TaskErrorBase.class)
                .eq(taskErrorBase.getId() != null, TaskErrorBase::getId, taskErrorBase.getId())
                .eq(taskErrorBase.getStatus() != null, TaskErrorBase::getStatus, taskErrorBase.getStatus())
                .eq(taskErrorBase.getAppealStatus() != null, TaskErrorBase::getAppealStatus, taskErrorBase.getAppealStatus())
                .eq(taskErrorBase.getTaskRunCarInfoId() != null, TaskErrorBase::getTaskRunCarInfoId, taskErrorBase.getTaskRunCarInfoId())
                .orderByDesc(TaskErrorBase::getCreateTime);
        return lambdaQueryWrapper;
    }
}
