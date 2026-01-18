package io.boot.fast.services.service;

import java.util.List;
import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.government.model.req.AddTaskHgComplanyReq;
import io.boot.fast.dao.domain.entity.TaskHgComplany;
import io.boot.fast.dao.domain.entity.TaskInfo;

public interface ITaskHgComplanyService extends IService<TaskHgComplany> {

    List<TaskHgComplany> getTaskFileByTaskId(Long taskId,Long complayId);

    List<TaskHgComplany> getTaskHgByTaskCode(String taskCode,Long complayId);

    String verificationTechByBusineCode(String taskCode,Long complayId);

    String verificationTechByTaskCode(String taskCode,Long complayId);

    void deleteByTaskId(Long taskId);

    /**
     * 批量保存和更新任务合规单位表数据
     *
     * @param taskId       围栏编码
     * @param taskFileList 需要保存的合规单位表数据表
     * @return
     */
    void insertAndUpdate(Long taskId, String taskCode, List<AddTaskHgComplanyReq> taskFileList);

    List<TaskHgComplany> getTaskHgByBusineCode(String busineCode,Long complayId);

    /**
     * 统计任务数量
     *
     * @param busineCode  合规业务编码
     * @param techCode    合规技术编码
     * @param companyId   企业Id
     * @param status      任务状态
     * @return
     */
    Integer getTaskInfoCount(String busineCode, String techCode, Long companyId, Integer status);

    /**
     * 统计任务数量
     *
     * @param busineCode  合规业务编码
     * @param techCode    合规技术编码
     * @param companyId   企业Id
     * @param status      任务状态
     * @return
     */
    List<TaskInfo> getTaskInfoBybusineCodeqAndTechCode(String busineCode, String techCode, Long companyId, Integer status);
}
