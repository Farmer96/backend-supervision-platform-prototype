package io.boot.fast.services.service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.company.model.req.TaskErrorInfoReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.entity.TaskErrorInfo;

public interface ITaskErrorInfoService extends IService<TaskErrorInfo>{

    /**
     * 异常数据表列表接口
     *
     * @param taskErrorBase
     * @return
     */
    List<TaskErrorInfo> selectList(TaskErrorInfo taskErrorBase);

    /**
     * 详情接口
     *
     * @param id 主键ID
     * @return
     */
    TaskErrorInfo detailsById(Long id);

     /**
     * 添加接口
     *
     * @param taskErrorBase
     * @return
     */
    R<TaskErrorInfo> insert(TaskErrorInfo taskErrorBase);

    /**
     * 更新接口
     *
     * @param taskErrorBase
     * @return
     */
    R<TaskErrorInfo> update(TaskErrorInfo taskErrorBase);

    /**
     * 删除接口
     *
     * @param ids 主键
     * @return
     */
    R<Void> deleteByIds(Long[] ids);

    boolean syncData(List<TaskErrorInfoReq> reqList);
}
