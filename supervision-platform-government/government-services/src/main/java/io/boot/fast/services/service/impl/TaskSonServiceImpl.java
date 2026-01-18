package io.boot.fast.services.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.api.government.model.req.AddTaskSonReq;
import io.boot.fast.dao.domain.entity.TaskFence;
import io.boot.fast.dao.domain.entity.TaskSon;
import io.boot.fast.dao.mapper.TaskInfoMapper;
import io.boot.fast.dao.mapper.TaskSonMapper;
import io.boot.fast.services.service.ITaskSonService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TaskSonServiceImpl extends ServiceImpl<TaskSonMapper, TaskSon> implements ITaskSonService {

    @Autowired
    private TaskSonMapper taskSonMapper;
    @Autowired
    private TransactionTemplate transactionTemplate;
    @Autowired
    private TaskInfoMapper taskInfoMapper;

    @Override
    public List<TaskSon> selectList(TaskSon taskSon) {
        return taskSonMapper.selectList(getQW(taskSon));
    }

    @Override
    public TaskSon detailsById(Long id) {
        return taskSonMapper.selectById(id);
    }

    @Override
    public List<TaskSon> selectByTaskCode(String taskCode, Long complayid)
    {
        List<TaskSon> reslist = taskSonMapper.selectList(Wrappers.lambdaQuery(TaskSon.class)
        .eq(taskCode != null, TaskSon::getId, taskCode)
        .eq(complayid != null, TaskSon::getCompanyId, complayid)
        );
        return reslist;
    }

    @Override
    public R<Void> deleteByIds(Long[] ids) {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id不能为空");
        }
        int i = taskSonMapper.deleteBatchIds(Arrays.asList(ids));
        if (i > 0) {
            return R.success();
        } else {
            return R.error("删除失败");
        }
    }

    @Override
    public void deleteByTaskId(Long taskId) {
        if (taskId == null) {
            throw new BusinessException("任务id不能为空");
        }
        taskSonMapper.delete(Wrappers.lambdaQuery(TaskSon.class)
                .eq(TaskSon::getTaskId, taskId));
    }

    @Override
    public R<Void> insert(TaskSon taskSon) {
        int insert = taskSonMapper.insert(taskSon);
        if (insert > 0) {
            return R.success();
        } else {
            return R.error("新增失败");
        }
    }

    @Override
    public R<Void> update(TaskSon taskSon) {
        int i = taskSonMapper.updateById(taskSon);
        if (i > 0) {
            return R.success();
        } else {
            return R.error("更新失败");
        }
    }

    @Override
    public List<TaskSon> selectByTaskId(Long taskId,Long complayid) {
        List<TaskSon> list = taskSonMapper.selectList(Wrappers.lambdaQuery(TaskSon.class)
                .eq(null !=taskId, TaskSon::getTaskId, taskId)
                .eq(null !=complayid, TaskSon::getCompanyId, complayid)
                .orderByAsc(TaskSon::getId));
        return list;
    }

    @Override
    public void insertAndUpdate(Long taskId,String taskCode, List<AddTaskSonReq> taskSonList) {
        log.debug("批量保存和更新任务子类表数据,taskId:{},taskSonList:{}", taskId, JSON.toJSONString(taskSonList));
        if (CollectionUtils.isEmpty(taskSonList)) {
            taskSonList = new ArrayList<>();
        }
        List<TaskSon> addList = taskSonList.stream().map(addTaskSonReq -> {
            TaskSon addTaskSon = new TaskSon();
            BeanUtils.copyProperties(addTaskSonReq, addTaskSon);
            addTaskSon.setTaskId(taskId);
            addTaskSon.setTaskCode(taskCode);
            addTaskSon.setCreateTime(LocalDateTime.now());
            return addTaskSon;
        }).collect(Collectors.toList());
        //开始将三部分数据入库
        transactionTemplate.executeWithoutResult(status -> {
            taskSonMapper.delete(Wrappers.lambdaQuery(TaskSon.class)
                    .eq(TaskSon::getTaskCode, taskCode));
            if (CollectionUtils.isNotEmpty(addList)) {
                this.saveBatch(addList);
            }
        });
    }

    @Override
    public TaskSon selectByTaskIdAndTaskCode(Long taskId, String taskCode) {
        return taskSonMapper.selectOne(Wrappers.lambdaQuery(TaskSon.class).eq(TaskSon::getTaskId, taskId).eq(TaskSon::getTaskCode, taskCode));
    }

    /**
     * 构建查询参数
     *
     * @param
     * @return
     */
    private LambdaQueryWrapper<TaskSon> getQW(TaskSon taskSon) {
        if (taskSon == null) {
            taskSon = new TaskSon();
        }
        LambdaQueryWrapper<TaskSon> lambdaQueryWrapper = Wrappers.lambdaQuery(TaskSon.class)
                .eq(taskSon.getId() != null, TaskSon::getId, taskSon.getId())
                .eq(taskSon.getCompanyId() != null, TaskSon::getCompanyId, taskSon.getCompanyId())
                .eq(taskSon.getTaskId() != null, TaskSon::getTaskId, taskSon.getTaskId())
                .eq(StringUtils.isNotBlank(taskSon.getTaskCode()), TaskSon::getTaskCode, taskSon.getTaskCode());
        return lambdaQueryWrapper;
    }
}
