package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.government.model.res.TaskErrorReviewLogRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.entity.TaskErrorReview;
import io.boot.fast.dao.domain.entity.TaskErrorReviewLog;
import io.boot.fast.dao.mapper.TaskErrorReviewLogMapper;
import io.boot.fast.services.service.ITaskErrorReviewLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * @author wzg
 */
@Service
@RequiredArgsConstructor
public class TaskErrorReviewLogServiceImpl extends ServiceImpl<TaskErrorReviewLogMapper, TaskErrorReviewLog> implements ITaskErrorReviewLogService {

    private  final TaskErrorReviewLogMapper taskErrorReviewLogMapper;

    @Override
    public R<Boolean> insert(TaskErrorReviewLog taskErrorReviewLog) {
        taskErrorReviewLog.setCreateTime(LocalDateTime.now());
        taskErrorReviewLog.setUpdateTime(LocalDateTime.now());
        int i = taskErrorReviewLogMapper.insert(taskErrorReviewLog);
        if (i > 0) {
            return R.success();
        } else {
            return R.error("插入失败");
        }
    }

    @Override
    public void addReviewLog(TaskErrorReview taskErrorReview, Integer LogType, String remarks, String routeNode) {
        TaskErrorReviewLog reviewLog = new TaskErrorReviewLog();
        reviewLog.setTaskErrorReviewId(taskErrorReview.getId());
        reviewLog.setTaskErrorId(taskErrorReview.getTaskErrorId());
        reviewLog.setReviewResult(taskErrorReview.getReviewResult());
        reviewLog.setCorrectiveMeasure(taskErrorReview.getCorrectiveMeasure());
        reviewLog.setReviewStatus(taskErrorReview.getReviewStatus());
        reviewLog.setCompanyId(taskErrorReview.getCompanyId());
        reviewLog.setRouteNode(routeNode);
        reviewLog.setCompanyName(taskErrorReview.getCurrentHandler());
        reviewLog.setReviewType(taskErrorReview.getReviewType());
        reviewLog.setRejectReason(taskErrorReview.getRejectReason());
        reviewLog.setFileUrl(taskErrorReview.getFileUrl());
        reviewLog.setFileName(taskErrorReview.getFileName());
        reviewLog.setLogType(LogType);
        reviewLog.setRemarks(remarks);
        reviewLog.setCreateTime(LocalDateTime.now());
        reviewLog.setUpdateTime(LocalDateTime.now());
        taskErrorReviewLogMapper.insert(reviewLog);
    }

    @Override
    public List<TaskErrorReviewLog> selectList(Long taskErrorBaseId) {
        if (Objects.isNull(taskErrorBaseId)) {
            return Collections.emptyList();
        }

        LambdaQueryWrapper<TaskErrorReviewLog> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.eq(TaskErrorReviewLog::getTaskErrorId, taskErrorBaseId)
                .orderByAsc(TaskErrorReviewLog::getCreateTime);
        List<TaskErrorReviewLog> logList = taskErrorReviewLogMapper.selectList(queryWrapper);
        if (logList.isEmpty()){
            return Collections.emptyList();
        }
        return logList;
    }

    @Override
    public List<TaskErrorReviewLogRes> selectListRes(Long taskErrorBaseId) {
        List<TaskErrorReviewLogRes> logResList = new ArrayList<>();
        List<TaskErrorReviewLog> logList = this.selectList(taskErrorBaseId);
        if (!logList.isEmpty()) {
            for (TaskErrorReviewLog appealLog : logList) {
                TaskErrorReviewLogRes res = new TaskErrorReviewLogRes();
                BeanUtils.copyProperties(appealLog, res);
                logResList.add(res);
            }
        }
        return logResList;
    }
}
