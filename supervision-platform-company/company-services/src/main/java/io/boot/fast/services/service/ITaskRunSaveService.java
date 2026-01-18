package io.boot.fast.services.service;
import java.util.List;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.SupervisionListParam;
import io.boot.fast.dao.domain.dto.TaskRunSaveDto;
import io.boot.fast.dao.domain.dto.TaskRunTransDto;
import io.boot.fast.dao.domain.entity.TaskRunOutInfo;
import io.boot.fast.dao.domain.entity.TaskRunSaveInfo;
import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.services.domain.model.LoginUser;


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
     * 添加/保存，并上报的哦政府端
     */
    R<TaskRunSaveInfo> insertAndUpdate(LoginUser user, TaskRunSaveInfo taskRunSaveInfo);

    /**
     * 将企业端数据发送到政府端
     *
     * @param id
     */
    void taskRunSavePush(long id);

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
     * 监控报表列表
     * @param param
     * @return
     */
    List<TaskRunSaveDto> listSupervision(SupervisionListParam param);
}
