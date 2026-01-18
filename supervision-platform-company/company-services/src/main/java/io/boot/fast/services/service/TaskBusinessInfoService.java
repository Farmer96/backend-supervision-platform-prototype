package io.boot.fast.services.service;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.dao.domain.entity.*;
import io.boot.fast.services.helper.DictHelper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Service
public class TaskBusinessInfoService {

    @Resource
    private ITaskRunCarInfoService taskRunCarInfoService;

    @Resource
    private ITaskRunCompleteService taskRunCompleteService;

    @Resource
    private ITaskRunDestoryService taskRunDestoryService;

    @Resource
    private ITaskRunTransService taskRunTransService;

    @Resource
    private ITaskRunOutService taskRunOutService;

    @Resource
    private ITaskRunSaveService taskRunSaveService;

    @Resource
    private ITaskRunShareService taskRunShareService;

    @Resource
    private ITaskRunUseService taskRunUseService;

    public Map<String, Object> getTaskBusinessDataSize(Long id, String taskSonCode) {
        Map<String, Object> result = new HashMap<>();
        String taskDataType;
        String dataTypeText;
        String taskDataFile;
        Integer taskDataMileage;
        switch (taskSonCode) {
            case "1":
                TaskRunCarInfo taskRunCarInfo = taskRunCarInfoService.detailsById(id);
                if (Objects.nonNull(taskRunCarInfo)) {
                    taskDataType = taskRunCarInfo.getTaskDataType();
                    dataTypeText = DictHelper.getDictLabel(DictTypeConstants.TASK_FILE_TYPE, taskDataType);
                    taskDataFile = taskRunCarInfo.getTaskDataFile();
                    result.put("dataType", taskDataType);
                    result.put("dataTypeText", dataTypeText);
                    result.put("dataFile", taskDataFile);
                    if (null != taskRunCarInfo.getTaskDataSize()) {
                        double value = new BigDecimal(taskRunCarInfo.getTaskDataSize() / 1024).setScale(2, RoundingMode.HALF_UP).doubleValue();
                        result.put("dataSize", value);
                    }
                    taskDataMileage = taskRunCarInfo.getTaskDataMileage();
                    if (Objects.nonNull(taskDataMileage)) {
                        result.put("mileage", taskDataMileage.doubleValue() / 1000);
                    }
                    result.put("duration", taskRunCarInfo.getTaskDataDuration());
                    result.put("fenceCode", taskRunCarInfo.getElectronicFenceCode());
                }

                break;
            case "2":
                TaskRunCompleteInfo taskRunCompleteInfo = taskRunCompleteService.detailsById(id);
                if (Objects.nonNull(taskRunCompleteInfo)) {
                    taskDataType = taskRunCompleteInfo.getCompleteDataType();
                    dataTypeText = DictHelper.getDictLabel(DictTypeConstants.TASK_FILE_TYPE, taskDataType);
                    taskDataFile = taskRunCompleteInfo.getCompleteFileName();
                    result.put("dataType", taskDataType);
                    result.put("dataTypeText", dataTypeText);
                    result.put("dataFile", taskDataFile);
                    double value1 = new BigDecimal(taskRunCompleteInfo.getCompleteDataSize() / 1024).setScale(2, RoundingMode.HALF_UP).doubleValue();
                    result.put("dataSize", value1);
                }

                break;
            case "3":
                TaskRunSaveInfo taskRunSaveInfo = taskRunSaveService.detailsById(id);
                if (Objects.nonNull(taskRunSaveInfo)) {
                    taskDataType = taskRunSaveInfo.getStorageDataType();
                    dataTypeText = DictHelper.getDictLabel(DictTypeConstants.TASK_FILE_TYPE, taskDataType);
                    taskDataFile = taskRunSaveInfo.getStorageFileName();
                    result.put("dataType", taskDataType);
                    result.put("dataTypeText", dataTypeText);
                    result.put("dataFile", taskDataFile);
                    double value2 = new BigDecimal(taskRunSaveInfo.getStorageDataSize() / 1024).setScale(2, RoundingMode.HALF_UP).doubleValue();
                    result.put("dataSize", value2);
                }

                break;
            case "4":
                TaskRunTransInfo taskRunTransInfo = taskRunTransService.detailsById(id);
                if (Objects.nonNull(taskRunTransInfo)) {
                    taskDataType = taskRunTransInfo.getTransDataType();
                    dataTypeText = DictHelper.getDictLabel(DictTypeConstants.TASK_FILE_TYPE, taskDataType);
                    taskDataFile = taskRunTransInfo.getTransFileName();
                    result.put("dataType", taskDataType);
                    result.put("dataTypeText", dataTypeText);
                    result.put("dataFile", taskDataFile);
                    double value3 = new BigDecimal(taskRunTransInfo.getTransDataSize() / 1024).setScale(2, RoundingMode.HALF_UP).doubleValue();
                    result.put("dataSize", value3);
                }

                break;
            case "5":
                TaskRunUseInfo taskRunUseInfo = taskRunUseService.detailsById(id);
                if (Objects.nonNull(taskRunUseInfo)) {
                    taskDataType = taskRunUseInfo.getFileDatType();
                    dataTypeText = DictHelper.getDictLabel(DictTypeConstants.TASK_FILE_TYPE, taskDataType);
                    taskDataFile = taskRunUseInfo.getFileName();
                    result.put("dataType", taskDataType);
                    result.put("dataTypeText", dataTypeText);
                    result.put("dataFile", taskDataFile);
                    double value4 = new BigDecimal(taskRunUseInfo.getFileDataSize() / 1024).setScale(2, RoundingMode.HALF_UP).doubleValue();
                    result.put("dataSize", value4);
                }
                break;
            case "6":
                TaskRunOutInfo taskRunOutInfo = taskRunOutService.detailsById(id);
                if (Objects.nonNull(taskRunOutInfo)) {
                    taskDataType = taskRunOutInfo.getOutDataType();
                    dataTypeText = DictHelper.getDictLabel(DictTypeConstants.TASK_FILE_TYPE, taskDataType);
                    taskDataFile = taskRunOutInfo.getOutFileList();
                    result.put("dataType", taskDataType);
                    result.put("dataTypeText", dataTypeText);
                    result.put("dataFile", taskDataFile);
                    double value5 = new BigDecimal(taskRunOutInfo.getOutDataSize() / 1024).setScale(2, RoundingMode.HALF_UP).doubleValue();
                    result.put("dataSize", value5);
                }
                break;
            case "7":
                TaskRunShareInfo taskRunShareInfo = taskRunShareService.detailsById(id);
                if (Objects.nonNull(taskRunShareInfo)) {
                    taskDataType = taskRunShareInfo.getShareDataType();
                    dataTypeText = DictHelper.getDictLabel(DictTypeConstants.TASK_FILE_TYPE, taskDataType);
                    taskDataFile = taskRunShareInfo.getShareFileList();
                    result.put("dataType", taskDataType);
                    result.put("dataTypeText", dataTypeText);
                    result.put("dataFile", taskDataFile);
                    double value6 = new BigDecimal(taskRunShareInfo.getShareDataSize() / 1024).setScale(2, RoundingMode.HALF_UP).doubleValue();
                    result.put("dataSize", value6);
                }

                break;
            case "8":
                TaskRunDestoryInfo taskRunDestoryInfo = taskRunDestoryService.detailsById(id);
                if (Objects.nonNull(taskRunDestoryInfo)) {
                    taskDataType = taskRunDestoryInfo.getDestoryDataType();
                    dataTypeText = DictHelper.getDictLabel(DictTypeConstants.TASK_FILE_TYPE, taskDataType);
                    taskDataFile = taskRunDestoryInfo.getDestoryFileList();
                    result.put("dataType", taskDataType);
                    result.put("dataTypeText", dataTypeText);
                    result.put("dataFile", taskDataFile);
                    double value7 = new BigDecimal(taskRunDestoryInfo.getDestoryDataSize() / 1024).setScale(2, RoundingMode.HALF_UP).doubleValue();
                    result.put("dataSize", value7);
                }
                break;
        }
        return result;
    }
}
