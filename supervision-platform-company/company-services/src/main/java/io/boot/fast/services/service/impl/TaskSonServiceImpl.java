package io.boot.fast.services.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.DeleteStatus;
import io.boot.fast.common.enums.YesOrNoStatus;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.dao.domain.dto.AddTaskSonDto;
import io.boot.fast.dao.domain.entity.TaskSon;
import io.boot.fast.dao.mapper.TaskInfoMapper;
import io.boot.fast.dao.mapper.TaskSonMapper;
import io.boot.fast.services.domain.model.LoginUser;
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
    public R<Void> deleteByIds(Long[] ids) {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id不能为空");
        }
        // 2. 批量更新主表状态
        List<TaskSon> taskSonList = Arrays.stream(ids)
                .map(id -> {
                    TaskSon taskSon = new TaskSon();
                    taskSon.setId(id);
                    taskSon.setIsDel(DeleteStatus.DELETED.getCode());
                    return taskSon;
                })
                .collect(Collectors.toList());

        if (!this.updateBatchById(taskSonList)) {
            return R.error("删除失败");
        }

        return R.success();
    }

    @Override
    public void deleteByTaskId(Long taskId) {
        if (taskId == null) {
            throw new BusinessException("任务id不能为空");
        }
        TaskSon taskSon = new TaskSon();
        taskSon.setTaskId(taskId);
        taskSon.setIsDel(DeleteStatus.DELETED.getCode());
        taskSonMapper.update(taskSon, Wrappers.lambdaQuery(TaskSon.class)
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
    public List<TaskSon> selectByTaskCode(String taskCode) {
        List<TaskSon> list = taskSonMapper.selectList(Wrappers.lambdaQuery(TaskSon.class)
                .eq(TaskSon::getTaskCode, taskCode)
                .orderByAsc(TaskSon::getId));
        return list;
    }

    @Override
    public List<TaskSon> selectByTaskId(Long taskId)
    {
        List<TaskSon> list = taskSonMapper.selectList(Wrappers.lambdaQuery(TaskSon.class)
                .eq(TaskSon::getTaskId, taskId)
                .orderByAsc(TaskSon::getId));
        return list;
    }

    private void DeleteForCodes(String taskcode)
    {
        do
        {
            List<TaskSon> list = taskSonMapper.selectList(Wrappers.lambdaQuery(TaskSon.class)
                .eq(TaskSon::getTaskCode, taskcode)
                .orderByAsc(TaskSon::getId));
            for(TaskSon item : list){
                taskSonMapper.deleteById(item.getId());
            }
        }while(false);
    }

    @Override
    public void insertAndUpdate(Long taskId, String taskCode, List<AddTaskSonDto> taskSonList, LoginUser loginUser) {
        log.debug("批量保存和更新任务子类表数据,taskId:{},taskSonList:{},loginUser:{}", taskCode, JSON.toJSONString(taskSonList), JSON.toJSONString(loginUser));
        if (CollectionUtils.isEmpty(taskSonList)) {
            taskSonList = new ArrayList<>();
        }
        Set<String> idSet = taskSonList.stream().map(AddTaskSonDto::getTaskCode).filter(Objects::nonNull).collect(Collectors.toSet());
        List<TaskSon> list = taskSonMapper.selectList(Wrappers.lambdaQuery(TaskSon.class)
                .eq(TaskSon::getTaskCode, taskCode)
                .orderByAsc(TaskSon::getId));
        Map<String, TaskSon> map = list.stream().collect(Collectors.toMap(TaskSon::getTaskCode, t -> t, (t1, t2) -> t1));
        //需要删除的数据
        Set<String> deleteIdSet = new HashSet<>(map.keySet());
        deleteIdSet.removeAll(idSet);
        //需要新增的数据
        List<TaskSon> addList = new ArrayList<>();
        //需要更新的数据
        List<TaskSon> updateList = new ArrayList<>();
        //需要修改的数据
        taskSonList.stream().forEach(addTaskSonDto -> {
            if (addTaskSonDto.getId() == null || !map.containsKey(addTaskSonDto.getTaskCode())) {
                TaskSon addTaskSon = new TaskSon();
                BeanUtils.copyProperties(addTaskSonDto, addTaskSon);
                addTaskSon.setTaskCode(taskCode);
                addTaskSon.setTaskId(taskId);
                addTaskSon.setCreatorId(loginUser.getUserId());
                addTaskSon.setCreator(loginUser.getUsername());
                addTaskSon.setCreateTime(LocalDateTime.now());
                if (addTaskSon.getTaskStatus() == null) {
                    addTaskSon.setTaskStatus(YesOrNoStatus.YES.getCode());
                }
                addList.add(addTaskSon);
            } else {
                TaskSon updateTaskSon = new TaskSon();
                BeanUtils.copyProperties(addTaskSonDto, updateTaskSon);
                updateTaskSon.setUpdaterId(loginUser.getUserId());
                updateTaskSon.setUpdater(loginUser.getUsername());
                updateTaskSon.setUpdateTime(LocalDateTime.now());
                updateList.add(updateTaskSon);
            }
        });
        //开始将三部分数据入库
        transactionTemplate.executeWithoutResult(status -> {
            if (CollectionUtils.isNotEmpty(deleteIdSet)) {
                // taskSonMapper.deleteBatchIds(deleteIdSet);
                DeleteForCodes(taskCode);
            }
            if (CollectionUtils.isNotEmpty(addList)) {
                this.saveBatch(addList);
            }
            if (CollectionUtils.isNotEmpty(updateList)) {
                updateList.stream().forEach(updateTaskSon -> {
                    taskSonMapper.updateById(updateTaskSon);
                });
            }
        });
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
                .eq(TaskSon::getIsDel, DeleteStatus.ACTIVE.getCode())
                .eq(taskSon.getTaskId() != null, TaskSon::getTaskId, taskSon.getTaskId())
                .eq(taskSon.getTaskSonCode() != null, TaskSon::getTaskSonCode, taskSon.getTaskSonCode())
                .eq(StringUtils.isNotBlank(taskSon.getTaskCode()), TaskSon::getTaskCode, taskSon.getTaskCode())
                .orderByDesc(TaskSon::getId);
        return lambdaQueryWrapper;
    }
    @Override
     /*
     * 查询任务子表的分类个数
     */
    public Map<Integer,Integer> GetTaskSonCodeNum(LocalDateTime startime,LocalDateTime endtime)
    {
        Map<Integer,Integer> resdata = new HashMap<>();
        return resdata;
    }
}
