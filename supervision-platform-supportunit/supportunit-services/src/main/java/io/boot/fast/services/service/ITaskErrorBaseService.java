package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.government.model.res.TaskErrorBaseRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.EventListDto;
import io.boot.fast.dao.domain.dto.EventListParam;
import io.boot.fast.dao.domain.dto.FeedbackReq;
import io.boot.fast.dao.domain.dto.TimeCountDto;
import io.boot.fast.dao.domain.entity.TaskErrorBase;

import java.time.LocalDate;
import java.util.List;

/**
 * 异常数据表
 */
public interface ITaskErrorBaseService extends IService<TaskErrorBase> {
    /**
     * 异常数据表列表接口
     *
     * @param taskErrorBase
     * @return
     */
    List<TaskErrorBaseRes> selectList(TaskErrorBaseRes taskErrorBase);


    /**
     * 异常数据表列表接口
     *
     * @param taskErrorBase
     * @return
     */
    List<TaskErrorBase> selectList(TaskErrorBase taskErrorBase);

    /**
     * 详情接口
     *
     * @param id 主键ID
     * @return
     */
    TaskErrorBase detailsById(Long id);

    /**
     * 添加接口
     *
     * @param taskErrorBase
     * @return
     */
    R<TaskErrorBase> insert(TaskErrorBase taskErrorBase);

    /**
     * 更新接口
     *
     * @param taskErrorBase
     * @return
     */
    R<TaskErrorBase> update(TaskErrorBase taskErrorBase);

    /**
     * 删除接口
     *
     * @param ids 主键
     * @return
     */
    R<Void> deleteByIds(Long[] ids);

    /**
     * 统计异常处理
     *
     * @param businessType  业务环节code
     * @param startDate     开始时间
     * @param processStatus 处理状态
     */
    List<TimeCountDto> countProcessed(String businessType, LocalDate startDate, List<String> processStatus);

    List<EventListDto> listEvent(EventListParam param);


    Boolean updateByFeedback(TaskErrorBase taskErrorBase, FeedbackReq feedbackReq);
}
