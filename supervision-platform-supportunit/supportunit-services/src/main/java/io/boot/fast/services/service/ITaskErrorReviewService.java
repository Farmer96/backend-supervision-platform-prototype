package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.government.model.req.TaskErrReviewReq;
import io.boot.fast.api.government.model.res.TaskErrReviewRes;
import io.boot.fast.api.government.model.res.TaskErrorReviewRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.FeedbackReq;
import io.boot.fast.dao.domain.entity.TaskErrorReview;
import io.boot.fast.services.domain.model.LoginUser;

import java.util.List;

/**
 * 异常数据审查表
 */
public interface ITaskErrorReviewService extends IService<TaskErrorReview> {
    /**
     * 异常数据审查表列表接口
     *
     * @param taskErrorReview
     * @return
     */
    List<TaskErrorReviewRes> selectList(TaskErrorReviewRes taskErrorReview);

    /**
     * 详情接口
     *
     * @param id 主键ID
     * @return
     */
    TaskErrorReviewRes detailsById(Long id);

    /**
     * 添加接口
     *
     * @param taskErrorReview
     * @return
     */
    R<TaskErrorReviewRes> insert(TaskErrorReview taskErrorReview);

    /**
     * 更新接口
     *
     * @param taskErrorReview
     * @return
     */
    R<TaskErrorReview> update(TaskErrorReview taskErrorReview);

    /**
     * 删除接口
     *
     * @param ids 主键
     * @return
     */
    R<Void> deleteByIds(Long[] ids);

    /**
     * 审批回调
     *
     * @param reviewId 审查表ID
     * @param reviewStatus 审查状态
     * @param reviewResult 原因
     * @return
     */
    R<Boolean> approval(Integer type,Long reviewId, Long processid, Integer reviewStatus, String reviewResult);

    /*
     * 提交审批
     */
    boolean submitFlow(Integer type,Long reviewId,LoginUser localuser);


    List<TaskErrReviewRes> selectTaskErrList(TaskErrReviewReq taskErrorReviewReq);

    void saveRecord(FeedbackReq feedbackReq);

    /**
     * 企业端事件分析
     *
     * @param id 审查表ID
     * @param problemReason 问题原因
     * @return
     */
    R<Boolean> eventAnalysis(Long id, String problemReason, LoginUser localuser);

    void submitImprovementPlan(TaskErrorReview taskErrorReview);

    void addReviewLog(TaskErrorReview review, int i, String s);

}