package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.entity.TaskErrorReview;
import io.boot.fast.dao.domain.entity.TaskErrorReviewLog;
import io.boot.fast.dao.mapper.TaskErrorReviewLogMapper;
import io.boot.fast.services.service.ITaskErrorReviewLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * @author wzg
 */
@Service
@RequiredArgsConstructor
public class TaskErrorReviewLogServiceImpl extends ServiceImpl<TaskErrorReviewLogMapper, TaskErrorReviewLog> implements ITaskErrorReviewLogService {

    private final TaskErrorReviewLogMapper taskErrorReviewLogMapper;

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
    public void addReviewLog(TaskErrorReview taskErrorReview, Integer LogType, String remarks) {
        TaskErrorReviewLog reviewLog = new TaskErrorReviewLog();
        reviewLog.setTaskErrorReviewId(taskErrorReview.getId());
        reviewLog.setReviewResult(taskErrorReview.getReviewResult());
        reviewLog.setCorrectiveMeasure(taskErrorReview.getCorrectiveMeasure());
        reviewLog.setReviewStatus(taskErrorReview.getReviewStatus());
        reviewLog.setCompanyId(taskErrorReview.getCompanyId());
        reviewLog.setReviewType(taskErrorReview.getReviewType());
        reviewLog.setFileUrl(taskErrorReview.getFileUrl());
        reviewLog.setFileName(taskErrorReview.getFileName());
        reviewLog.setLogType(LogType);
        reviewLog.setRemarks(remarks);
        reviewLog.setCreateTime(LocalDateTime.now());
        reviewLog.setUpdateTime(LocalDateTime.now());
        taskErrorReviewLogMapper.insert(reviewLog);
    }
}
