package io.boot.fast.services.service;

import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.TaskRunUseDto;
import io.boot.fast.dao.domain.entity.TaskRunTransInfo;
import io.boot.fast.dao.domain.entity.TaskRunUseInfo;

/**
 * 使用任务日志信息表
 */

public interface ITaskRunUseService extends IService<TaskRunUseInfo> {
    /**
     * 使用任务日志信息表列表接口
     *
     * @param taskRunUseInfoDto
     * @return
     */
    List<TaskRunUseInfo> selectList(TaskRunUseDto taskRunUseInfoDto);

    /**
     * 详情接口
     *
     * @param id 主键ID
     * @return
     */
    TaskRunUseInfo detailsById(Long id);


    /**
     * 添加接口
     *
     * @param taskRunInfo
     * @return
     */
    R<TaskRunUseInfo> insert(TaskRunUseInfo taskRunUseInfo);

    /**
     * 更新接口
     *
     * @param taskRunInfo
     * @return
     */
    R<TaskRunUseInfo> update(TaskRunUseInfo taskRunUseInfo);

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
    R<Boolean> taskRunUsePush(TaskRunUseInfo taskRunInfo);

    Map<String, Object> sumFileDataSize(String areaCode);
}
