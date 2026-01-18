package io.boot.fast.services.service;

import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.extension.service.IService;

import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.TaskRunDestoryDto;
import io.boot.fast.dao.domain.entity.TaskRunCompleteInfo;
import io.boot.fast.dao.domain.entity.TaskRunDestoryInfo;

/**
 * 销毁任务日志信息表
 */

public interface ITaskRunDestoryService extends IService<TaskRunDestoryInfo>{
    /**
     * 销毁任务日志信息表列表接口
     *
     * @param taskRunSaveInfoDto
     * @return
     */
    List<TaskRunDestoryInfo> selectList(TaskRunDestoryDto taskRunDestoryInfoDto);


    /**
     * 详情接口
     *
     * @param id 主键ID
     * @return
     */
    TaskRunDestoryInfo detailsById(Long id);


    /**
     * 添加接口
     *
     * @param taskRunInfo
     * @return
     */
    R<TaskRunDestoryInfo> insert(TaskRunDestoryInfo taskRunDestoryInfo);
    /**
     * 更新接口
     *
     * @param taskRunInfo
     * @return
     */
    R<TaskRunDestoryInfo> update(TaskRunDestoryInfo taskRunDestoryInfo);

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
     * @param taskRunInfo
     * @return
     */
    R<Boolean> taskRunDestoryPush(TaskRunDestoryInfo taskRunInfo);

    Map<String, Object> sumDestoryDataSize(String areaCode);
}
