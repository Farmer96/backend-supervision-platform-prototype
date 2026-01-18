package io.boot.fast.services.service.impl;

import io.boot.fast.dao.domain.entity.*;
import io.boot.fast.dao.mapper.*;
import io.boot.fast.services.service.TaskOperationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Slf4j
@Service
public class TaskOperationServiceImpl implements TaskOperationService {
    @Autowired
    private TaskRunCarInfoMapper taskRunCarInfoMapper;

    @Autowired
    private TaskRunTransMapper taskRunTransMapper;

    @Autowired
    private TaskRunSaveMapper taskRunSaveMapper;

    @Autowired
    private TaskRunDestoryMapper taskRunDestoryMapper;

    @Autowired
    private TaskRunOutMapper taskRunOutMapper;

    @Autowired
    private TaskRunShareMapper taskRunShareMapper;

    @Autowired
    private TaskRunUseMapper taskRunUseMapper;

    @Autowired
    private TaskRunCompleteMapper taskRunCompleteMapper;


    @Override
    public void updateErrorByTaskId(Long taskId, String taskSonId) {
        if (Objects.equals(taskSonId, "1")) { // 采集
            TaskRunCarInfo taskRunCarInfo = taskRunCarInfoMapper.selectById(taskId);
            if (taskRunCarInfo != null) {
                taskRunCarInfo.setTaskDataValidation(null);
                taskRunCarInfo.setErrorTypeCode(null);
                taskRunCarInfoMapper.updateById(taskRunCarInfo);
            }
        } else if (Objects.equals(taskSonId, "2")) { // 处理
            TaskRunCompleteInfo taskRunComplete = taskRunCompleteMapper.selectById(taskId);
            if (taskRunComplete != null) {
                taskRunComplete.setTaskDataValidation(null);
                taskRunComplete.setErrorTypeCode(null);
                taskRunCompleteMapper.updateById(taskRunComplete);
            }
        } else if (Objects.equals(taskSonId, "3")) { // 存储
            TaskRunSaveInfo taskRunSave = taskRunSaveMapper.selectById(taskId);
            if (taskRunSave != null) {
                taskRunSave.setTaskDataValidation(null);
                taskRunSave.setErrorTypeCode(null);
                taskRunSaveMapper.updateById(taskRunSave);
            }
        } else if (Objects.equals(taskSonId, "4")) { // 传输
            TaskRunTransInfo taskRunTrans = taskRunTransMapper.selectById(taskId);
            if (taskRunTrans != null) {
                taskRunTrans.setTaskDataValidation(null);
                taskRunTrans.setErrorTypeCode(null);
                taskRunTransMapper.updateById(taskRunTrans);
            }
        } else if (Objects.equals(taskSonId, "5")) { // 使用
            TaskRunUseInfo taskRunUse = taskRunUseMapper.selectById(taskId);
            if (taskRunUse != null) {
                taskRunUse.setTaskDataValidation(null);
                taskRunUse.setErrorTypeCode(null);
                taskRunUseMapper.updateById(taskRunUse);
            }
        } else if (Objects.equals(taskSonId, "6")) { // 共享
            TaskRunShareInfo taskRunShare = taskRunShareMapper.selectById(taskId);
            if (taskRunShare != null) {
                taskRunShare.setTaskDataValidation(null);
                taskRunShare.setErrorTypeCode(null);
                taskRunShareMapper.updateById(taskRunShare);
            }
        } else if (Objects.equals(taskSonId, "7")) { // 出境
            TaskRunOutInfo taskRunOut = taskRunOutMapper.selectById(taskId);
            if (taskRunOut != null) {
                taskRunOut.setTaskDataValidation(null);
                taskRunOut.setErrorTypeCode(null);
                taskRunOutMapper.updateById(taskRunOut);
            }
        } else if (Objects.equals(taskSonId, "8")) { // 销毁
            TaskRunDestoryInfo taskRunDestory = taskRunDestoryMapper.selectById(taskId);
            if (taskRunDestory != null) {
                taskRunDestory.setTaskDataValidation(null);
                taskRunDestory.setErrorTypeCode(null);
                taskRunDestoryMapper.updateById(taskRunDestory);
            }
        } else {
            log.warn("未知的任务类型: {}", taskId);
        }
    }
}
