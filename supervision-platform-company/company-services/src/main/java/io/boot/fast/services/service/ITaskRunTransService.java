package io.boot.fast.services.service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.SupervisionListParam;
import io.boot.fast.dao.domain.dto.TaskRunTransDto;
import io.boot.fast.dao.domain.entity.TaskRunTransInfo;
import io.boot.fast.services.domain.model.LoginUser;


/**
 * 传输任务日志信息表
 */
public interface ITaskRunTransService extends IService<TaskRunTransInfo> {
    /**
     * 传输任务日志信息表列表接口
     *
     * @param taskRunTransInfoDto
     * @return
     */
    List<TaskRunTransInfo> selectList(TaskRunTransDto taskRunTransInfoDto);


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
    R<TaskRunTransInfo> insert(TaskRunTransInfo taskRunTransInfo);

    /*
     * 上报数据
     */
    void taskRunTransPush(long id);

    /*
     * 添加修改上报接口
     */
    R<TaskRunTransInfo> insertAndUpdate(LoginUser user, TaskRunTransInfo taskRunTransInfo);

    /**
     * 更新接口
     *
     * @param taskRunInfo
     * @return
     */
    R<TaskRunTransInfo> update(TaskRunTransInfo taskRunTransInfo);

    /**
     * 监控报表列表
     * @param param
     * @return
     */
    List<TaskRunTransDto> listSupervision(SupervisionListParam param);

    /**
     * 删除接口
     *
     * @param ids 主键
     * @return
     */
    R<Void> deleteByIds(Long[] ids);
}
