package io.boot.fast.services.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;

import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.SupervisionListParam;
import io.boot.fast.dao.domain.dto.TaskRunDestoryDto;
import io.boot.fast.dao.domain.dto.TaskRunOutDto;
import io.boot.fast.dao.domain.entity.TaskRunCompleteInfo;
import io.boot.fast.dao.domain.entity.TaskRunDestoryInfo;
import io.boot.fast.services.domain.model.LoginUser;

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
     * 添加/保存，并上报的哦政府端
     */
    R<TaskRunDestoryInfo> insertAndUpdate(LoginUser user, TaskRunDestoryInfo taskRunDestoryInfo);

    /**
     * 将企业端数据发送到政府端
     *
     * @param id
     */
    void taskRunDestoryPush(long id);
    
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
     * 监控报表列表
     * @param param
     * @return
     */
    List<TaskRunDestoryDto> listSupervision(SupervisionListParam param);
}
