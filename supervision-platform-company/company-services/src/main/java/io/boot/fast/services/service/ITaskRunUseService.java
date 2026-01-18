package io.boot.fast.services.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.SupervisionListParam;
import io.boot.fast.dao.domain.dto.TaskRunTransDto;
import io.boot.fast.dao.domain.dto.TaskRunUseDto;
import io.boot.fast.dao.domain.entity.TaskRunTransInfo;
import io.boot.fast.dao.domain.entity.TaskRunUseInfo;
import io.boot.fast.services.domain.model.LoginUser;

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

    /*
     * 上报数据
     */
    void taskRunUsePush(long id);

    /*
     * 添加修改上报接口
     */
    R<TaskRunUseInfo> insertAndUpdate(LoginUser user, TaskRunUseInfo taskRunUseInfo);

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
     * 监控报表列表
     * @param param
     * @return
     */
    List<TaskRunUseDto> listSupervision(SupervisionListParam param);

}
