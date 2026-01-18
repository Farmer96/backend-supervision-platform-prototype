package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.entity.TaskErrorReview;
import io.boot.fast.dao.domain.entity.TaskErrorReviewLog;

/**
 * @author wzg
 */
public interface ITaskErrorReviewLogService extends IService<TaskErrorReviewLog> {

    /**
     * 添加接口
     *
     * @param taskErrorReviewLog
     * @return
     */
    R<Boolean> insert(TaskErrorReviewLog taskErrorReviewLog);


    /**
     * 添加日志接口
     *
     * @param taskErrorReview
     * @param  LogType 日志类型
     * @param  remarks 备注
     * @return
     */
    void addReviewLog(TaskErrorReview taskErrorReview, Integer LogType, String remarks);
}
