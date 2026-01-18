package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.TaskRunInfoDto;
import io.boot.fast.dao.domain.entity.TaskInfo;
import io.boot.fast.dao.domain.entity.TaskRunInfo;

import java.util.List;

/**
 * 采集任务日志信息表
 */

public interface ITaskRunInfoService extends IService<TaskRunInfo> {
    /**
     * 采集任务日志信息表列表接口
     *
     * @param taskRunInfoDto
     * @return
     */
    List<TaskRunInfo> selectList(TaskRunInfoDto taskRunInfoDto);


    /**
     * 详情接口
     *
     * @param id 主键ID
     * @return
     */
    TaskRunInfo detailsById(Long id);

    /**
     * 添加接口
     *
     * @param taskRunInfo
     * @return
     */
    R<TaskRunInfo> insert(TaskRunInfo taskRunInfo);

    /**
     * 更新接口
     *
     * @param taskRunInfo
     * @return
     */
    R<TaskRunInfo> update(TaskRunInfo taskRunInfo);

    /**
     * 删除接口
     *
     * @param ids 主键
     * @return
     */
    R<Void> deleteByIds(Long[] ids);
}
