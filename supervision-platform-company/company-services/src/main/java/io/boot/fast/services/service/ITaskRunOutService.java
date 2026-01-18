package io.boot.fast.services.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;

import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.SupervisionListParam;
import io.boot.fast.dao.domain.dto.TaskRunOutDto;
import io.boot.fast.dao.domain.dto.TaskRunSaveDto;
import io.boot.fast.dao.domain.entity.TaskRunDestoryInfo;
import io.boot.fast.dao.domain.entity.TaskRunOutInfo;
import io.boot.fast.services.domain.model.LoginUser;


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
     * 添加/保存，并上报的哦政府端
     */
    R<TaskRunOutInfo> insertAndUpdate(LoginUser user, TaskRunOutInfo taskRunOutInfo);

    /**
     * 将企业端数据发送到政府端
     *
     * @param id
     */
    void taskRunOutPush(long id);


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
     * 监控报表列表
     * @param param
     * @return
     */
    List<TaskRunOutDto> listSupervision(SupervisionListParam param);
}
