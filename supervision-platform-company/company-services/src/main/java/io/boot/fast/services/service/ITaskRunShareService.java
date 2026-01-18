package io.boot.fast.services.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;

import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.SupervisionListParam;
import io.boot.fast.dao.domain.dto.TaskRunSaveDto;
import io.boot.fast.dao.domain.dto.TaskRunShareDto;
import io.boot.fast.dao.domain.entity.TaskRunSaveInfo;
import io.boot.fast.dao.domain.entity.TaskRunShareInfo;
import io.boot.fast.dao.domain.entity.TaskRunUseInfo;
import io.boot.fast.services.domain.model.LoginUser;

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
     * 添加/保存，并上报的哦政府端
     */
    R<TaskRunShareInfo> insertAndUpdate(LoginUser user, TaskRunShareInfo taskRunShareInfo);

    /**
     * 将企业端数据发送到政府端
     *
     * @param id
     */
    void taskRunSharePush(long id);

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
     * 监控报表列表
     * @param param
     * @return
     */
    List<TaskRunShareDto> listSupervision(SupervisionListParam param);
}
