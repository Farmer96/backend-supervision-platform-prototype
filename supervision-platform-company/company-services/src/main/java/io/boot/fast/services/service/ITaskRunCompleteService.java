package io.boot.fast.services.service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.ListSupervisionDto;
import io.boot.fast.dao.domain.dto.SupervisionListParam;
import io.boot.fast.dao.domain.dto.TaskRunCompleteDto;
import io.boot.fast.dao.domain.entity.TaskRunCompleteInfo;
import io.boot.fast.services.domain.model.LoginUser;


public interface ITaskRunCompleteService extends IService<TaskRunCompleteInfo> {

    /**
     * 传输任务日志信息表列表接口
     *
     * @param taskRunTransInfoDto
     * @return
     */
    List<TaskRunCompleteInfo> selectList(TaskRunCompleteDto taskRunCompleteInfoDto);

    /**
     * 详情接口
     *
     * @param id 主键ID
     * @return
     */
    TaskRunCompleteInfo detailsById(Long id);

    /**
     * 添加接口
     *
     * @param taskRunInfo
     * @return
     */
    R<TaskRunCompleteInfo> insert(TaskRunCompleteInfo taskRunCompleteInfo);

    /**
     * 更新接口
     *
     * @param taskRunInfo
     * @return
     */
    R<TaskRunCompleteInfo> update(TaskRunCompleteInfo taskRunCompleteInfo);


    /**
     * 删除接口
     *
     * @param ids 主键
     * @return
     */
    R<Void> deleteByIds(Long[] ids);


    /**
     * 添加/保存，并上报的哦政府端
     */
    R<TaskRunCompleteInfo> insertAndUpdate(LoginUser user, TaskRunCompleteInfo taskRunCompleteInfo);

    /**
     * 将企业端数据发送到政府端
     *
     * @param id
     */
    void taskRunCompletePush(long id);

     /**
     * 监控报表列表
     * @param param
     * @return
     */
    List<TaskRunCompleteDto> listSupervision(SupervisionListParam param);
}
