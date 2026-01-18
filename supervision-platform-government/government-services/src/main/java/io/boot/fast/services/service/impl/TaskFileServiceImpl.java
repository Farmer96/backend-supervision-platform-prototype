package io.boot.fast.services.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.government.model.req.AddTaskFileReq;
import io.boot.fast.dao.domain.entity.TaskFile;
import io.boot.fast.dao.mapper.TaskFileMapper;
import io.boot.fast.services.service.ITaskFileService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TaskFileServiceImpl extends ServiceImpl<TaskFileMapper, TaskFile> implements ITaskFileService {
    @Autowired
    private TaskFileMapper taskFileMapper;
    @Autowired
    private TransactionTemplate transactionTemplate;


    @Override
    public List<TaskFile> getTaskFileByTaskId(Long taskId,Long complayid) {
        List<TaskFile> list = taskFileMapper.selectList(Wrappers.lambdaQuery(TaskFile.class)
                .eq(taskId != null, TaskFile::getTaskId, taskId)
                .eq(complayid != null, TaskFile::getCompanyId,complayid)
                .orderByAsc(TaskFile::getId));
        return list;
    }

    @Override
    public void deleteByTaskId(Long taskId) {
        taskFileMapper.delete(Wrappers.lambdaQuery(TaskFile.class)
                .eq(TaskFile::getTaskId, taskId));
    }

    @Override
    public List<TaskFile> getTaskFileByTaskCode(String taskCode,Long complayid)
    {
        List<TaskFile> list = taskFileMapper.selectList(Wrappers.lambdaQuery(TaskFile.class)
                .eq(taskCode != null,TaskFile::getTaskCode, taskCode)
                .eq(complayid != null,TaskFile::getCompanyId, complayid));
        return list;
    }

    @Override
    public void insertAndUpdate(Long taskId,String taskCode, List<AddTaskFileReq> taskFileList) {
        log.debug("批量保存和更新任务文件表数据,taskId:{},taskFileList:{}", taskId, JSON.toJSONString(taskFileList));
        if (CollectionUtils.isEmpty(taskFileList)) {
            taskFileList = new ArrayList<>();
        }
        List<TaskFile> addList = taskFileList.stream().map(addTaskFileReq -> {
            TaskFile addTaskFile = new TaskFile();
            BeanUtils.copyProperties(addTaskFileReq, addTaskFile);
            addTaskFile.setTaskId(taskId);
            addTaskFile.setTaskCode(taskCode);
            addTaskFile.setCreateTime(LocalDateTime.now());
            return addTaskFile;
        }).collect(Collectors.toList());
        //开始将三部分数据入库
        transactionTemplate.executeWithoutResult(status -> {
            taskFileMapper.delete(Wrappers.lambdaQuery(TaskFile.class)
                    .eq(TaskFile::getTaskCode, taskCode));
            if (CollectionUtils.isNotEmpty(addList)) {
                this.saveBatch(addList);
            }
        });
    }
}
