package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.government.model.req.FeedbackReq;
import io.boot.fast.api.government.model.res.TaskErrorBaseRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.dao.domain.dto.EventListDto;
import io.boot.fast.dao.domain.dto.EventListParam;
import io.boot.fast.dao.domain.dto.SupervisionListParam;
import io.boot.fast.dao.domain.dto.TimeCountDto;
import io.boot.fast.dao.domain.entity.TaskErrorBase;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.dao.domain.vo.EventTaskErrorVo;
import io.boot.fast.services.domain.vo.supervision.ListSupervisionVo;

import java.time.LocalDate;
import java.time.LocalDateTime;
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
    R<PageResult<TaskErrorBaseRes>> selectList(TaskErrorBaseRes taskErrorBase);


    List<TaskErrorBaseRes> selectUnitProblemsList(TaskErrorBaseRes taskErrorBase);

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
    R<TaskErrorBase> insert(TaskErrorBase taskErrorBase, LoginUser loginUser);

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
     * 根据IDs批量查询
     *
     * @param ids 主键
     * @return
     */
    List<TaskErrorBase> taskErrorBaseListByIds(List<Long> ids);

    /**
     * 统计异常处理
     *
     * @param businessType  业务环节code
     * @param startDate     开始时间
     * @param processStatus 处理状态
     */
    List<TimeCountDto> countProcessed(String businessType, LocalDate startDate, List<String> processStatus);

    List<EventListDto> listEvent(EventListParam param);

    void updateByFeedback(TaskErrorBase taskErrorBase, FeedbackReq feedbackReq);

    List<TimeCountDto> countProcessedNew(LocalDate startDate);

    List<TimeCountDto> countErrorProcessed(String businessType, LocalDateTime start, LocalDateTime end, boolean b);

    Integer taskErrorBaseCount();

    Integer taskErrorReviewCount(Long companyId);

    /**
     * 获取异常原因列表去重数据
     *
     * @return
     */
    List<EventTaskErrorVo> getTaskErrorTextList();

    void problemFeedback(FeedbackReq feedbackReq,LoginUser loginUser);

    PageResult<ListSupervisionVo> listWithoutTaskCode(SupervisionListParam param);

    Integer countErrorProcessedTotal(String businessType, LocalDateTime start, LocalDateTime end, boolean b);
}
