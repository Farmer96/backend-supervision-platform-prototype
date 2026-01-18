package io.boot.fast.services.facade;

import io.boot.fast.api.government.model.TaskRunCarInfoReportBody;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.dao.domain.entity.TaskErrorBase;
import io.boot.fast.dao.domain.entity.TaskInfo;
import io.boot.fast.dao.domain.entity.TaskRunCarInfo;
import io.boot.fast.dao.mapper.TaskErrorBaseMapper;
import io.boot.fast.dao.mapper.TaskRunCarInfoMapper;
import io.boot.fast.services.service.ITaskInfoService;
import io.boot.fast.services.service.ITaskRunCarInfoService;
import io.boot.fast.services.service.ITaskSonService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * @author qq
 */
@Component
public class TaskRunCarInfoExchangeFacade {

    @Resource
    private ITaskInfoService taskInfoService;

    @Resource
    private ITaskSonService taskSonService;

    @Resource
    private ITaskRunCarInfoService taskRunCarInfoService;

    @Resource
    private TaskRunCarInfoMapper taskRunCarInfoMapper;

    @Resource
    private TaskErrorBaseMapper taskErrorBaseMapper;


    public Boolean report(Long companyId, TaskRunCarInfoReportBody body) {

        TaskRunCarInfo taskRunCarInfo = new TaskRunCarInfo();
        BeanUtils.copyProperties(body, taskRunCarInfo);

        taskRunCarInfo.setCompanyId(companyId);
        taskRunCarInfo.setDataId(body.getDataId());

        TaskInfo taskInfo = taskInfoService.selectByCompanyIdAndTaskCode(companyId, body.getTaskCode());
        if(Objects.nonNull(taskInfo)){
            taskRunCarInfo.setTaskType(Objects.nonNull(taskInfo.getTaskType()) ? taskInfo.getTaskType().toString() : null);
            taskRunCarInfo.setTaskId(taskInfo.getId());
            taskRunCarInfo.setTaskCode(taskInfo.getTaskCode());
        }

        taskRunCarInfo.setCreateTime(LocalDateTime.now());

        return taskRunCarInfoService.save(taskRunCarInfo);
    }

    public Boolean deleteLogCj(Long companyId,Long id)
    {
        TaskRunCarInfo resitem = taskRunCarInfoMapper.selectOne(Wrappers.lambdaQuery(TaskRunCarInfo.class)
                .eq(id != null, TaskRunCarInfo::getDataId, id)
                .eq(companyId != null, TaskRunCarInfo::getCompanyId, companyId)
                );
        if(null != resitem )
        {
            taskRunCarInfoMapper.deleteById(resitem.getId());
        }
        TaskErrorBase taskerror = taskErrorBaseMapper.selectOne(Wrappers.lambdaQuery(TaskErrorBase.class)
                .eq(id != null, TaskErrorBase::getDataId, id)
                .eq(companyId != null, TaskErrorBase::getCompanyId, companyId));
        if(null == taskerror) return false;
        taskErrorBaseMapper.deleteById(taskerror.getDataId());
        return false;
    }
}
