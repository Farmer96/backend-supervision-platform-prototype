package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.DeleteStatus;
import io.boot.fast.dao.domain.dto.EventListDto;
import io.boot.fast.dao.domain.dto.EventListParam;
import io.boot.fast.dao.domain.dto.EventStatisticsDto;
import io.boot.fast.dao.domain.entity.TaskErrorBase;
import io.boot.fast.dao.domain.vo.EventTaskErrorVo;
import io.boot.fast.dao.mapper.TaskErrorBaseMapper;
import io.boot.fast.services.service.ITaskErrorBaseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
public class TaskErrorBaseServiceImpl extends ServiceImpl<TaskErrorBaseMapper, TaskErrorBase> implements ITaskErrorBaseService {

    @Autowired
    private TaskErrorBaseMapper taskErrorBaseMapper;


    @Override
    public List<TaskErrorBase> selectList(TaskErrorBase taskErrorBase) {
        List<TaskErrorBase> list = taskErrorBaseMapper.selectList(getQW(taskErrorBase));
        return list;
    }

    @Override
    public List<TaskErrorBase> listEventByAreaCode(LocalDateTime last, String areaCode) {
        List<TaskErrorBase> list = taskErrorBaseMapper.listEventByAreaCode(last ,areaCode);
        return list;
    }

    @Override
    public TaskErrorBase detailsById(Long id) {
        TaskErrorBase taskErrorBase = taskErrorBaseMapper.selectById(id);
        if(null != taskErrorBase)
        {
            
        }
        return taskErrorBase;
    }

    @Override
    public TaskErrorBase detailsByErrorCode(String errorCode) {
        return taskErrorBaseMapper.selectOne(Wrappers.<TaskErrorBase>lambdaQuery()
                .eq(TaskErrorBase::getExceptionCode, errorCode)
                .eq(TaskErrorBase::getIsDel, DeleteStatus.ACTIVE.getCode())
                .last(" limit 1 ")
        );
    }

    @Override
    public R<TaskErrorBase> insert(TaskErrorBase taskErrorBase) {
        int i = taskErrorBaseMapper.insert(taskErrorBase);
        if (i > 0) {
            return R.success(detailsById(taskErrorBase.getId()));
        } else {
            return R.error("插入失败");
        }
    }

    @Override
    public R<TaskErrorBase> update(TaskErrorBase taskErrorBase) {
        int i = taskErrorBaseMapper.updateById(taskErrorBase);
        if (i > 0) {
            return R.success(detailsById(taskErrorBase.getId()));
        } else {
            return R.error("更新失败");
        }
    }

    @Override
    public R<Void> deleteByIds(Long[] ids) {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id不能为空");
        }
        int i = taskErrorBaseMapper.deleteBatchIds(Arrays.asList(ids));
        if (i > 0) {
            return R.success();
        } else {
            return R.error("删除失败");
        }
    }

    @Override
    public TaskErrorBase selectByCompanyIdAndDataId(Long companyId, String dataId) {
        return taskErrorBaseMapper.selectOne(Wrappers.<TaskErrorBase>lambdaQuery()
        .eq(TaskErrorBase::getCompanyId, companyId)
        .eq(TaskErrorBase::getDataId, dataId)
        );
    }

    @Override
    public List<EventStatisticsDto> statisticsEventByMonth(LocalDateTime startTime, LocalDateTime endTime) {
        return taskErrorBaseMapper.statisticsEventByMonth(startTime, endTime);
    }

    @Override
    public List<EventListDto> listEvent(EventListParam param) {
        return taskErrorBaseMapper.listEvent(param);
    }

    @Override
    public List<EventTaskErrorVo> getTaskErrorTextList() {
        return taskErrorBaseMapper.getTaskErrorTextList();
    }


    /**
     * 构建查询参数
     *
     * @param taskErrorBase
     * @return
     */
    private LambdaQueryWrapper<TaskErrorBase> getQW(TaskErrorBase taskErrorBase) {
        if (taskErrorBase == null) {
            taskErrorBase = new TaskErrorBase();
        }
        LambdaQueryWrapper<TaskErrorBase> lambdaQueryWrapper = Wrappers.lambdaQuery(TaskErrorBase.class)
                .eq(taskErrorBase.getId() != null, TaskErrorBase::getId, taskErrorBase.getId())
                .eq(taskErrorBase.getProcessStatus() != null, TaskErrorBase::getProcessStatus, taskErrorBase.getProcessStatus())
                .eq(taskErrorBase.getAppealStatus() != null, TaskErrorBase::getAppealStatus, taskErrorBase.getAppealStatus())
                .eq(taskErrorBase.getCompanyId() != null, TaskErrorBase::getCompanyId, taskErrorBase.getCompanyId())
                .eq(taskErrorBase.getTaskErrorCode() != null, TaskErrorBase::getTaskErrorCode, taskErrorBase.getTaskErrorCode())
//                .eq(taskErrorBase.getTaskRunInfoId() != null, TaskErrorBase::getTaskRunInfoId, taskErrorBase.getTaskRunInfoId())
//                .eq(taskErrorBase.getTaskCarId() != null, TaskErrorBase::getTaskCarId, taskErrorBase.getTaskCarId())
                .eq(taskErrorBase.getTaskRunCarInfoId() != null, TaskErrorBase::getTaskRunCarInfoId, taskErrorBase.getTaskRunCarInfoId())
                .orderByDesc(TaskErrorBase::getId);
        return lambdaQueryWrapper;
    }
}
