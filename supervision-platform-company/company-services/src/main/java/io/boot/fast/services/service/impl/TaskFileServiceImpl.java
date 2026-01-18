package io.boot.fast.services.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.common.enums.DeleteStatus;
import io.boot.fast.dao.domain.dto.AddTaskFileDto;
import io.boot.fast.dao.domain.entity.TaskFile;
import io.boot.fast.dao.mapper.TaskFileMapper;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.service.ITaskFileService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TaskFileServiceImpl extends ServiceImpl<TaskFileMapper, TaskFile> implements ITaskFileService {
    @Autowired
    private TaskFileMapper taskFileMapper;
    @Autowired
    private TransactionTemplate transactionTemplate;


    @Override
    public List<TaskFile> getTaskFileByTaskId(Long taskId) {
        List<TaskFile> list = taskFileMapper.selectList(Wrappers.lambdaQuery(TaskFile.class)
                .eq(TaskFile::getTaskId, taskId)
                .orderByAsc(TaskFile::getId));
        return list;
    }

    @Override
    public void deleteByTaskId(Long taskId) {
        TaskFile taskFile = new TaskFile();
        taskFile.setIsDel(DeleteStatus.DELETED.getCode());
        taskFileMapper.update(taskFile, Wrappers.lambdaQuery(TaskFile.class)
                .eq(TaskFile::getTaskId, taskId));
    }

    private void DeleteForCodes(String taskcode)
    {
        do
        {
            List<TaskFile> list = taskFileMapper.selectList(Wrappers.lambdaQuery(TaskFile.class)
                .eq(TaskFile::getTaskCode, taskcode)
                .orderByAsc(TaskFile::getId));
            for(TaskFile item : list){
                taskFileMapper.deleteById(item.getId());
            }
        }while(false);
    }

    @Override
    public void insertAndUpdate(Long taskid,String taskCode, List<AddTaskFileDto> taskFileList, LoginUser loginUser) {
        log.debug("批量保存和更新任务文件表数据,taskId:{},taskFileList:{},loginUser:{}", taskCode, JSON.toJSONString(taskFileList), JSON.toJSONString(loginUser));
        if (CollectionUtils.isEmpty(taskFileList)) {
            taskFileList = new ArrayList<>();
        }
        Set<String> idSet = taskFileList.stream().map(AddTaskFileDto::getTaskCode).filter(Objects::nonNull).collect(Collectors.toSet());
        List<TaskFile> list = taskFileMapper.selectList(Wrappers.lambdaQuery(TaskFile.class)
                .eq(TaskFile::getTaskCode, taskCode)
                .orderByAsc(TaskFile::getId));
        Map<String, TaskFile> map = list.stream().collect(Collectors.toMap(TaskFile::getTaskCode, t -> t, (t1, t2) -> t1));
        //需要删除的数据
        Set<String> deleteIdSet = new HashSet<>(map.keySet());
        deleteIdSet.removeAll(idSet);
        //需要新增的数据
        List<TaskFile> addList = new ArrayList<>();
        //需要更新的数据
        List<TaskFile> updateList = new ArrayList<>();
        //需要修改的数据
        taskFileList.stream().forEach(addTaskFileDto -> {
            if (addTaskFileDto.getId() == null || !map.containsKey(addTaskFileDto.getTaskCode())) {
                TaskFile addTaskFile = new TaskFile();
                BeanUtils.copyProperties(addTaskFileDto, addTaskFile);
                addTaskFile.setTaskCode(taskCode);
                addTaskFile.setTaskId(taskid);
                addTaskFile.setCreatorId(loginUser.getUserId());
                addTaskFile.setCreator(loginUser.getUsername());
                addTaskFile.setCreateTime(LocalDateTime.now());
                addList.add(addTaskFile);
            } else {
                TaskFile updateTaskFile = new TaskFile();
                BeanUtils.copyProperties(addTaskFileDto, updateTaskFile);
                updateTaskFile.setUpdaterId(loginUser.getUserId());
                updateTaskFile.setUpdater(loginUser.getUsername());
                updateTaskFile.setUpdateTime(LocalDateTime.now());
                updateList.add(updateTaskFile);
            }
        });
        //开始将三部分数据入库
        transactionTemplate.executeWithoutResult(status -> {
            if (CollectionUtils.isNotEmpty(deleteIdSet)) {
                // taskFileMapper.deleteBatchIds(deleteIdSet);
                DeleteForCodes(taskCode);
            }
            if (CollectionUtils.isNotEmpty(addList)) {
                this.saveBatch(addList);
            }
            if (CollectionUtils.isNotEmpty(updateList)) {
                updateList.stream().forEach(updateElectronicFenceFile -> {
                    taskFileMapper.updateById(updateElectronicFenceFile);
                });
            }
        });
    }
}
