package io.boot.fast.services.service;

import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.extension.service.IService;

import io.boot.fast.api.government.model.TaskRunCompleteReportBody;
import io.boot.fast.api.government.model.req.ElectronicFencePushReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.TaskRunCompleteDto;
import io.boot.fast.dao.domain.entity.TaskRunCompleteInfo;

/**
 * 处理任务日志信息表
 */
public interface ITaskRunCompleteService extends IService<TaskRunCompleteInfo> {
    /**
     * 处理任务日志信息表列表接口
     *
     * @param taskRunInfoDto
     * @return
     */
    List<TaskRunCompleteInfo> selectList(TaskRunCompleteDto taskRunCompleteDto);
    /**
     * 详情接口
     *
     * @param id 主键ID
     * @return
     */
    TaskRunCompleteInfo detailsById(Long id);

    /**
     * 添加接口
     *
     * @param taskRunInfo
     * @return
     */
    R<TaskRunCompleteInfo> insert(TaskRunCompleteInfo taskRunInfo);

    /**
     * 更新接口
     *
     * @param taskRunInfo
     * @return
     */
    R<TaskRunCompleteInfo> update(TaskRunCompleteInfo taskRunInfo);

    /**
     * 删除接口
     *
     * @param ids 主键
     * @return
     */
    R<Void> deleteByIds(Long[] ids);

    /**
     * 更新和保存处理任务日志数据
     *
     * @param taskrunCompletePushReq
     * @return
     */
    R<Boolean> taskRunCompletePush(TaskRunCompleteInfo taskRunInfo);

    Map<String, Object> sumCompleteDataSize(String areaCode);
}
