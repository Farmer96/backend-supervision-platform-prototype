package io.boot.fast.services.service;

import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.extension.service.IService;

import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.TaskRunOutDto;
import io.boot.fast.dao.domain.entity.TaskRunDestoryInfo;
import io.boot.fast.dao.domain.entity.TaskRunOutInfo;



public interface ITaskRunOutService extends IService<TaskRunOutInfo>{
    /**
     * 出境任务日志信息表列表接口
     *
     * @param taskRunUseInfoDto
     * @return
     */
    List<TaskRunOutInfo> selectList(TaskRunOutDto taskRunOutInfoDto);

    /**
     * 详情接口
     *
     * @param id 主键ID
     * @return
     */
    TaskRunOutInfo detailsById(Long id);


    /**
     * 添加接口
     *
     * @param taskRunInfo
     * @return
     */
    R<TaskRunOutInfo> insert(TaskRunOutInfo taskRunOutInfo);

    /**
     * 更新接口
     *
     * @param taskRunInfo
     * @return
     */
    R<TaskRunOutInfo> update(TaskRunOutInfo taskRunOutInfo);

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
    R<Boolean> taskRunOutPush(TaskRunOutInfo taskRunInfo);

    Map<String, Object> sumOutDataSize(String areaCode);
}
