package io.boot.fast.services.service;
import java.util.List;
import io.boot.fast.dao.domain.vo.TaskErrorReview;

public interface ITaskErrorReviewService {

    /**
     * 分页查询列表
     *
     * @return
     */
    List<TaskErrorReview> selectList(TaskErrorReview taskFence);

    //通过Table id 提交审批
    boolean submitTaskReview(Long tableid);
}
