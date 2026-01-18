package io.boot.fast.services.service;

import io.boot.fast.api.government.model.res.TaskErrorFeedbackRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.entity.TaskErrorFeedback;
import io.boot.fast.dao.domain.vo.TaskErrorFeedbackVo;

import java.util.List;

public interface ITaskErrorFeedbackService {

    /**
     * 查询异常数据列表
     */
    List<TaskErrorFeedbackRes> selectList(TaskErrorFeedbackRes taskErrorFeedback);

    /**
     * 根据ID查询详情
     */
    TaskErrorFeedback detailsById(Long id);

    /**
     * 新增异常数据
     */
    R<TaskErrorFeedbackRes> insert(TaskErrorFeedback taskErrorFeedback);

    /**
     * 修改异常数据
     */
    R<TaskErrorFeedbackRes> update(TaskErrorFeedback taskErrorFeedback);

    /**
     * 批量删除异常数据
     */
    R<Void> deleteByIds(Long[] ids);
}
