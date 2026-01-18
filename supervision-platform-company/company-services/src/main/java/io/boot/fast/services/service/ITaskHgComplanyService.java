package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.AddTaskHgComplanyDto;
import io.boot.fast.dao.domain.entity.TaskHgComplany;
import io.boot.fast.services.domain.model.LoginUser;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface ITaskHgComplanyService extends IService<TaskHgComplany>{
     /**
     * 分页查询列表
     *
     * @return
     */
    List<TaskHgComplany> selectList(TaskHgComplany hgComplany);

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    TaskHgComplany detailsById(Long id);

    /*
     * 通过taskid查询详细信息
     */
    List<TaskHgComplany> detailsByTaskId(Long taskid);

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    R<Void> deleteByIds(Long[] ids);

    /**
     * 根据任务ID删除数据
     *
     * @param taskId 任务ID
     * @return 结果
     */
    void deleteByTaskId(Long taskId);

    /**
     * 根据任务Code删除数据
     *
     * @param taskCode 任务ID
     * @return 结果
     */
    void deleteByTaskCodes(Set<String> taskCode);

    /**
     * 新增接口
     *
     * @param hgComplany 新增数据
     * @return 结果
     */
    R<Void> insert(TaskHgComplany hgComplany);

    /**
     * 修改接口
     *
     * @param hgComplany 删除数据
     * @return 结果
     */
    R<Void> update(TaskHgComplany hgComplany);

    /*
     * 通过任务ID查询
     */
    List<TaskHgComplany> selectByTaskId(Long taskId);

    /*
     * 通过任务taskCode查询
     */
    List<TaskHgComplany> selectByTaskCode(String taskCode);

    /*
     * 通过任务Code查询
     */
    List<TaskHgComplany> selectByTaskId(String taskCode);


    /*
     * 获取所有合规支持单位
     */
    List<TaskHgComplany> getAllHgComplany(String cooperativeCompanyCode);

    /*
     * 获取所有合规支持单位的业务
     */
    List<TaskHgComplany> getHgComplanyBusiness(String[] complanys, Integer taskCycle);

    /*获取所有合规支持单位的技术 */
    List<TaskHgComplany> getHgBusinessTech(String[] complanys,String[] business);

    /* 通过任务环节获取合格技术 */
    List<TaskHgComplany> getHgTechForTaskSonCode(String taskSonCode);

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
     * 统计合规技术合规业务使用数量
     *
     * @param companyId   企业Id
     * @param status      任务状态
     * @return
     */
    Map<String, Object> getTaskInfoUseCount(String companyId, Integer status);

    /**
     * 统计任务数量
     *
     * @param busineCode  合规业务编码
     * @param techCode    合规技术编码
     * @param companyId   企业Id
     * @param status      任务状态
     * @return
     */
    String getTaskInfoBybusineCodeqAndTechCode(String busineCode, String techCode, Long companyId, Integer status);

    /**
     * 批量保存和更新任务子类表数据
     *
     * @param taskCode      围栏编码
     * @param taskcomplaylist 需要保存的任务子类表
     * @param loginUser   当前操作人
     * @return
     */
    void insertAndUpdate(Long taskId, String taskCode, List<AddTaskHgComplanyDto> taskcomplaylist, LoginUser loginUser);
}
