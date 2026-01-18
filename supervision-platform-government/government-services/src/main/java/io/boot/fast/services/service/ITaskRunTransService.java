package io.boot.fast.services.service;

import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.TaskRunTransDto;
import io.boot.fast.dao.domain.entity.TaskRunTransInfo;


/**
 * 传输任务日志信息表
 */
public interface ITaskRunTransService extends IService<TaskRunTransInfo>{
    /**
     * 处理任务日志信息表列表接口
     *
     * @param taskRunInfoDto
     * @return
     */
    List<TaskRunTransInfo> selectList(TaskRunTransDto taskRunTransDto);
    /**
     * 详情接口
     *
     * @param id 主键ID
     * @return
     */
    TaskRunTransInfo detailsById(Long id);

    /**
     * 添加接口
     *
     * @param taskRunInfo
     * @return
     */
    R<TaskRunTransInfo> insert(TaskRunTransInfo taskRunInfo);

    /**
     * 更新接口
     *
     * @param taskRunInfo
     * @return
     */
    R<TaskRunTransInfo> update(TaskRunTransInfo taskRunInfo);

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
    R<Boolean> taskRunCompletePush(TaskRunTransInfo taskRunInfo);

    Map<String, Object> sumTransDataSize(String areaCode);
}
