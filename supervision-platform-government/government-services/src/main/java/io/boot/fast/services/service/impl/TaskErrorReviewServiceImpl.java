package io.boot.fast.services.service.impl;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;
import io.boot.fast.dao.domain.vo.TaskErrorReview;
import io.boot.fast.services.service.ITaskErrorReviewService;

@Slf4j
@Service
public class TaskErrorReviewServiceImpl  implements ITaskErrorReviewService{

    @Override
    public List<TaskErrorReview> selectList(TaskErrorReview taskFence)
    {
        return null;
    }

    @Override
    public boolean submitTaskReview(Long tableid)
    {
        return false;
    }
}
