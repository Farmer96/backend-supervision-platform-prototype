package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.dto.TaskErrorReviewReq;
import io.boot.fast.dao.domain.entity.TaskErrorReview;
import io.boot.fast.dao.domain.vo.TaskErrorReviewVo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface TaskErrorReviewMapper extends BaseMapper<TaskErrorReview> {
    List<TaskErrorReviewVo> queryList(TaskErrorReviewReq reviewReq);
}