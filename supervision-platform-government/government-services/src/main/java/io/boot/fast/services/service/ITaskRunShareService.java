package io.boot.fast.services.service;

import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.extension.service.IService;

import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.TaskRunShareDto;
import io.boot.fast.dao.domain.entity.TaskRunSaveInfo;
import io.boot.fast.dao.domain.entity.TaskRunShareInfo;
import io.boot.fast.dao.domain.entity.TaskRunUseInfo;

public interface ITaskRunShareService extends IService<TaskRunShareInfo> {
/**
     * 共享任务日志信息表列表接口
     *
     * @param taskRunUseInfoDto
     * @return
     */
    List<TaskRunShareInfo> selectList(TaskRunShareDto taskRunShareInfoDto);

    /**
     * 详情接口
     *
     * @param id 主键ID
     * @return
     */
    TaskRunShareInfo detailsById(Long id);


    /**
     * 添加接口
     *
     * @param taskRunInfo
     * @return
     */
    R<TaskRunShareInfo> insert(TaskRunShareInfo taskRunShareInfo);

    /**
     * 更新接口
     *
     * @param taskRunInfo
     * @return
     */
    R<TaskRunShareInfo> update(TaskRunShareInfo taskRunShareInfo);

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
    R<Boolean> taskRunSharePush(TaskRunShareInfo taskRunInfo);

    Map<String, Object> sumShareDataSize(String areaCode);
}
