package io.boot.fast.services.service;
import java.util.List;
import java.util.Map;

import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.TaskRunSaveDto;
import io.boot.fast.dao.domain.entity.TaskRunOutInfo;
import io.boot.fast.dao.domain.entity.TaskRunSaveInfo;
import com.baomidou.mybatisplus.extension.service.IService;


/**
 * 存储任务日志信息表
 */

public interface ITaskRunSaveService extends IService<TaskRunSaveInfo> {
    /**
     * 存储任务日志信息表列表接口
     *
     * @param taskRunSaveInfoDto
     * @return
     */
    List<TaskRunSaveInfo> selectList(TaskRunSaveDto taskRunSaveInfoDto);


    /**
     * 详情接口
     *
     * @param id 主键ID
     * @return
     */
    TaskRunSaveInfo detailsById(Long id);


    /**
     * 添加接口
     *
     * @param taskRunInfo
     * @return
     */
    R<TaskRunSaveInfo> insert(TaskRunSaveInfo taskRunSaveInfo);
    /**
     * 更新接口
     *
     * @param taskRunInfo
     * @return
     */
    R<TaskRunSaveInfo> update(TaskRunSaveInfo taskRunTransInfo);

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
    R<Boolean> taskRunSavePush(TaskRunSaveInfo taskRunInfo);

    Map<String, Object> sumStorageDataSize(String areaCode);
}
