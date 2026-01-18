package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.EventListDto;
import io.boot.fast.dao.domain.dto.EventListParam;
import io.boot.fast.dao.domain.dto.EventStatisticsDto;
import io.boot.fast.dao.domain.entity.TaskErrorBase;
import io.boot.fast.dao.domain.vo.EventTaskErrorVo;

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
    List<TaskErrorBase> selectList(TaskErrorBase taskErrorBase);


    /**
     * 异常数据表列表接口
     *
     * @param last
     * @param areaCode
     * @return
     */
    List<TaskErrorBase> listEventByAreaCode(LocalDateTime last, String areaCode);

    /**
     * 详情接口
     *
     * @param id 主键ID
     * @return
     */
    TaskErrorBase detailsById(Long id);

    /**
     * 详情接口
     *
     * @param errorCode 异常编码
     * @return
     */
    TaskErrorBase detailsByErrorCode(String errorCode);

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

    TaskErrorBase selectByCompanyIdAndDataId(Long companyId, String dataId);

    List<EventStatisticsDto> statisticsEventByMonth(LocalDateTime startTime, LocalDateTime endTime);

    List<EventListDto> listEvent(EventListParam param);

    /**
     * 获取异常原因列表去重数据
     *
     * @return
     */
    List<EventTaskErrorVo> getTaskErrorTextList();
}
