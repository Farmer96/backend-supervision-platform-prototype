package io.boot.fast.services.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.government.model.TaskRunTransReportBody;
import io.boot.fast.api.government.model.res.TaskErrorBaseRes;
import io.boot.fast.api.government.model.res.TaskErrorInfoRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.BusinessType;
import io.boot.fast.common.enums.ErrorHandleStatus;
import io.boot.fast.common.enums.EventReportStatus;
import io.boot.fast.common.enums.EventStatus;
import io.boot.fast.dao.domain.dto.SupervisionListParam;
import io.boot.fast.dao.domain.dto.TaskRunTransDto;
import io.boot.fast.dao.domain.entity.TaskErrorBase;
import io.boot.fast.dao.domain.entity.TaskErrorInfo;
import io.boot.fast.dao.domain.entity.TaskRunTransInfo;
import io.boot.fast.dao.mapper.TaskRunTransMapper;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.facade.EndpointFacade;
import io.boot.fast.services.feign.client.TaskErrorInfoClient;
import io.boot.fast.services.feign.client.TaskRunTransClient;
import io.boot.fast.services.rabbitMq.TaskReportMessageProducer;
import io.boot.fast.services.service.ITaskErrorBaseService;
import io.boot.fast.services.service.ITaskErrorInfoService;
import io.boot.fast.services.service.ITaskRunTransService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TaskRunTransServiceImpl extends ServiceImpl<TaskRunTransMapper, TaskRunTransInfo> implements ITaskRunTransService {
    @Resource
    private TaskRunTransMapper taskRunTransInfoMapper;
    @Resource
    private TaskRunTransClient taskRunTransClient;
    @Resource
    private ITaskErrorBaseService iTaskErrorBaseService;
    @Resource
    private EndpointFacade endpointFacade;
    @Resource
    private TaskErrorInfoClient taskErrorInfoClient;
    @Resource
    private ITaskErrorBaseService taskErrorBaseService;
    @Resource
    private ITaskErrorInfoService iTaskErrorInfoService;
    @Resource
    private TaskReportMessageProducer taskReportMessageProducer;

    @Override
    public List<TaskRunTransInfo> selectList(TaskRunTransDto queryTransInfoDto) {
        List<TaskRunTransInfo> list = taskRunTransInfoMapper.selectList(getQW(queryTransInfoDto));
        if (CollectionUtils.isEmpty(list)) {
            return list;
        }
        List<TaskErrorBase> taskErrorBaseList = taskErrorBaseService.list(Wrappers.lambdaQuery(TaskErrorBase.class).eq(TaskErrorBase::getTaskSonCode, BusinessType.TRANSPORT.getDictCode()));
        Map<Long, List<TaskErrorBase>> errorMap = taskErrorBaseList.stream().filter(obj -> Objects.nonNull(obj.getTaskRunCarInfoId())).collect(Collectors.groupingBy(TaskErrorBase::getTaskRunCarInfoId));
        Map<String, TaskErrorBase> exceptionCodeMap = taskErrorBaseList.stream()
                .filter(Objects::nonNull)
                .filter(obj -> StringUtils.isNotBlank(obj.getExceptionCode()))
                .collect(Collectors.toMap(
                        TaskErrorBase::getExceptionCode,
                        Function.identity(),
                        (existing, replacement) -> existing, // 处理重复key：保留第一个
                        LinkedHashMap::new));
        List<TaskErrorInfo> taskErrorInfoList = Optional.ofNullable(iTaskErrorInfoService.list()).orElseGet(ArrayList::new);
        // 创建TaskErrorInfo的映射（按errorCode分组）
        Map<String, List<TaskErrorInfoRes>> errorInfoMap = taskErrorInfoList.stream()
                .filter(Objects::nonNull)
                .filter(info -> StringUtils.isNotBlank(info.getTaskErrorCode()))
                .collect(Collectors.groupingBy(
                        TaskErrorInfo::getTaskErrorCode,
                        LinkedHashMap::new,
                        Collectors.mapping(info -> {
                            TaskErrorInfoRes res = new TaskErrorInfoRes();
                            BeanUtils.copyProperties(info, res);
                            return res;
                        }, Collectors.toList())
                ));
        list.forEach(item -> {
//            if (StringUtils.isNotBlank(item.getTaskDataValidation())) {
//                try {
//                    String errorTypeCode = Arrays.stream(item.getTaskDataValidation().split(",")).map(x -> x.substring(0, 2)).collect(Collectors.joining(","));
//                    item.setErrorTypeCode(errorTypeCode);
////                item.setErrorTypeText(DictHelper.getDictLabel(DictTypeConstants.TASK_LOG_ERROR_TYPE, errorTypeCode));
////                String collect = Arrays.stream(item.getTaskDataValidation().split(",")).filter(StringUtils::isNotBlank)
////                        .map(code -> DictHelper.getDictLabel(DictTypeConstants.TASK_DATA_VALIDATION, code))
////                        .filter(StringUtils::isNotBlank)
////                        .collect(Collectors.joining(","));
////                item.setReason(collect);
//                } catch (Exception ignore) {
//                    log.error("解析失败:", ignore);
//                }
//            }
            // 设置异常详情 - 处理多个错误码
            String errorCodeStr = item.getErrorTypeCode();
            if (StringUtils.isNotBlank(errorCodeStr)) {
                List<TaskErrorInfoRes> matchedList = Arrays.stream(errorCodeStr.split(","))
                        .map(String::trim)
                        .map(errorInfoMap::get)
                        .filter(Objects::nonNull)
                        .flatMap(List::stream)
                        .collect(Collectors.toList());

                item.setTaskErrorInfoResList(matchedList);
            }

            if (item.getCreateTime() != null) {
                item.setTransStartTime(item.getCreateTime());
                item.setTransEndTime(item.getCreateTime().plusSeconds((long) item.getTransTimeLong()));
            }

            List<TaskErrorBase> taskErrorBases = errorMap.get(item.getId());
            if (CollectionUtils.isNotEmpty(taskErrorBases)) {
                TaskErrorBase taskErrorBase = taskErrorBases.get(0);
                if (Objects.equals(taskErrorBase.getProcessStatus(), ErrorHandleStatus.YCL.getDictCode())) {
                    item.setTaskStatus("异常已处理");
                } else {
                    item.setTaskStatus("异常");
                }
            } else {
                item.setTaskStatus("正常");
            }
            List<TaskErrorBaseRes> taskErrorBaseResList = new ArrayList<>();

            String exceptionCodes = item.getExceptionCodes();
            if (StringUtils.isNotBlank(exceptionCodes)) {
                List<String> exceptionCodeList = Arrays.asList(exceptionCodes.split(","));
                exceptionCodeList.forEach(exceptionCode -> {
                    TaskErrorBase taskErrorBase = exceptionCodeMap.get(exceptionCode);

                    TaskErrorBaseRes taskErrorBaseRes = new TaskErrorBaseRes();

                    taskErrorBaseRes.setExceptionCode(taskErrorBase.getExceptionCode());
                    taskErrorBaseRes.setExceptionCategory(taskErrorBase.getExceptionCategory());
                    String processStatus = taskErrorBase.getProcessStatus();
                    if (Objects.isNull(processStatus) || processStatus.equals(ErrorHandleStatus.WCL.getDictCode())) {
                        taskErrorBaseRes.setProcessStatus("未处理");
                    } else if (processStatus.equals(ErrorHandleStatus.YCL.getDictCode())) {
                        taskErrorBaseRes.setProcessStatus("已完成");
                    } else {
                        taskErrorBaseRes.setProcessStatus("处理中");
                    }
                    taskErrorBaseRes.setBusinessType(taskErrorBase.getTaskSonCode());
                    taskErrorBaseRes.setTaskErrorText(taskErrorBase.getTaskErrorText());
                    taskErrorBaseResList.add(taskErrorBaseRes);
                });

            }
            item.setTaskErrorBaseResList(taskErrorBaseResList);
        });
        return list;
    }

    @Override
    public TaskRunTransInfo detailsById(Long id) {
        return taskRunTransInfoMapper.selectById(id);
    }

    @Override
    public R<TaskRunTransInfo> insert(TaskRunTransInfo taskRunTransInfo) {
        int insert = taskRunTransInfoMapper.insert(taskRunTransInfo);
        if (insert > 0) {
            return R.success();
        } else {
            return R.error("新增失败");
        }
    }

    @Override
    public R<TaskRunTransInfo> update(TaskRunTransInfo taskRunTransInfo) {
        int update = taskRunTransInfoMapper.updateById(taskRunTransInfo);
        if (update > 0) {
            return R.success();
        } else {
            return R.error("新增失败");
        }
    }

    @Override
    public R<Void> deleteByIds(Long[] ids) {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id列表不能为空");
        }
        int i = taskRunTransInfoMapper.deleteBatchIds(Arrays.asList(ids));
        if (i > 0) {
            return R.success();
        } else {
            return R.error("删除失败");
        }
    }

    @Override
    public void taskRunTransPush(long id) {
        TaskRunTransReportBody govIem = new TaskRunTransReportBody();
        TaskRunTransInfo taskTrans = detailsById(id);
        BeanUtils.copyProperties(taskTrans, govIem);
        taskRunTransClient.taskRunTransPush(govIem);
    }

    private void CheckServcerInfo(TaskRunTransInfo transInfo) {
        do {
            if (-1 != transInfo.getTransMode().toLowerCase().indexOf("http")) {
                //明文传输
            }


        } while (false);
    }

    /**
     * 构建查询参数
     *
     * @param taskRunTransInfoDto
     * @return
     */
    @Override
    public R<TaskRunTransInfo> insertAndUpdate(LoginUser user, TaskRunTransInfo taskRunTransInfo) {
//        CheckServcerInfo(taskRunTransInfo);
        boolean insert = this.save(taskRunTransInfo);
        if (!insert) {
            return R.error("新增失败");
        }
        boolean isError = false;
        List<TaskErrorBase> errorlist = new ArrayList<>();
        if (StringUtils.isNotBlank(taskRunTransInfo.getErrorTypeCode())) {
            isError = true;
            List<String> errorTypeCodeList = Arrays.asList(taskRunTransInfo.getErrorTypeCode().split(","));
            List<String> errorTextList = Arrays.asList(taskRunTransInfo.getTaskDataValidation().split(","));
            for (int i = 0; i < errorTypeCodeList.size(); i++) {
                String errorTypeCode = errorTypeCodeList.get(i);
                TaskErrorBase taskErrorBase = new TaskErrorBase();
                taskErrorBase.setCreateTime(taskRunTransInfo.getCreateTime());
                taskErrorBase.setIsDel(0);
                taskErrorBase.setAppealStatus("0");
                taskErrorBase.setCompanyId(user.getCompanyId());
                taskErrorBase.setCompanyName(user.getCompanyName());
                taskErrorBase.setCompanyCode(user.getCompanyCode());
                taskErrorBase.setCarVim(taskRunTransInfo.getCarVim());
                taskErrorBase.setTaskCode(taskRunTransInfo.getTaskCode());
                taskErrorBase.setStatus(EventStatus.ABNORMAL.getCode());
                taskErrorBase.setTaskErrorCode(errorTypeCode);
                taskErrorBase.setTaskErrorText(errorTextList.get(i));
                taskErrorBase.setTaskRunCarInfoId(taskRunTransInfo.getId());
                taskErrorBase.setTaskErrorTime(taskRunTransInfo.getCreateTime());
                taskErrorBase.setTaskSonCode(BusinessType.TRANSPORT.getDictCode());
                R<TaskErrorBase> TaskErrorBaseResult = iTaskErrorBaseService.insert(taskErrorBase, user);
                taskErrorBase = TaskErrorBaseResult.getData();
                errorlist.add(taskErrorBase);
            }
        }
        if (CollectionUtils.isNotEmpty(errorlist)) {
            List<String> exceptionCodes = errorlist.stream().map(TaskErrorBase::getExceptionCode).collect(Collectors.toList());
            taskRunTransInfo.setExceptionCodes(String.join(",", exceptionCodes));
            this.updateById(taskRunTransInfo);
        }
        try {
            log.info("开始准备发送处理日志消息到RabbitMQ");
            // 构建采集日志JSON消息
            JSONObject message = JSONObject.parseObject(JSONObject.toJSONString(taskRunTransInfo));
            log.info("创建JSON消息对象完成");

            message.put("messageType", "task_run_trans_info");
            message.remove("id");
            message.put("timestamp", System.currentTimeMillis());
            message.put("dataId", taskRunTransInfo.getId().toString());

            // 公司信息
            message.put("companyCode", user.getCompanyCode());
            message.put("companyName", user.getCompanyName());
            message.put("companyId", user.getCompanyId());
            log.info("设置公司信息: CompanyCode={}, CompanyName={}, CompanyId={}",
                    user.getCompanyCode(), user.getCompanyName(), user.getCompanyId());

            // 任务子类型（采集）
            message.put("taskSonCode", "4");
            log.info("准备发送消息到RabbitMQ: {}", message.toJSONString());
            // 发送到RabbitMQ
            taskReportMessageProducer.sendTaskRunCarReport(message);

        } catch (Exception e) {
            log.error("发送采集日志消息失败，ID: {}", taskRunTransInfo.getId(), e);
        }

        log.info("开始处理异常消息发送，异常列表大小: {}", errorlist.size());

        if (isError && !errorlist.isEmpty()) {
            for (TaskErrorBase taskErrorBase : errorlist) {
                try {
                    log.info("处理异常消息发送，TaskErrorBase ID: {}", taskErrorBase.getId());

                    // 更新异常上报状态
                    taskErrorBase.setReportStatus(EventReportStatus.REPORTED.getCode());
                    // 构建异常JSON消息
                    JSONObject errorMessage = JSONObject.parseObject(JSONObject.toJSONString(taskErrorBase));
                    errorMessage.put("dataId", taskErrorBase.getId().toString());
                    errorMessage.put("messageType", "task_error_base");
                    // 公司信息
                    errorMessage.put("companyId", user.getCompanyId());
                    errorMessage.put("companyName", user.getCompanyName());
                    errorMessage.put("companyCode", user.getCompanyCode());
                    errorMessage.put("reportStatus", taskErrorBase.getReportStatus());
                    log.info("准备发送异常消息到RabbitMQ: {}", errorMessage.toJSONString());
                    // 发送到RabbitMQ
                    taskReportMessageProducer.sendTaskErrorReport(errorMessage);
                    taskErrorBaseService.update(taskErrorBase);
                    log.info("异常消息发送成功，ID: {}", taskErrorBase.getId());

                } catch (Exception e) {
                    log.error("发送异常消息失败，ID: {}", taskErrorBase.getId(), e);
                    // 更新异常上报状态为失败
                    taskErrorBase.setReportStatus(EventReportStatus.INITIAL.getCode());
                    taskErrorBaseService.update(taskErrorBase);
                }
            }
        }
        return R.success(taskRunTransInfo);
    }

    /**
     * 构建查询参数
     *
     * @param taskRunTransInfoDto
     * @return
     */
    private LambdaQueryWrapper<TaskRunTransInfo> getQW(TaskRunTransDto transRunInfoDto) {
        if (transRunInfoDto == null) {
            transRunInfoDto = new TaskRunTransDto();
        }
        LambdaQueryWrapper<TaskRunTransInfo> lambdaQueryWrapper = Wrappers.lambdaQuery(TaskRunTransInfo.class)
                .eq(transRunInfoDto.getId() != null, TaskRunTransInfo::getId, transRunInfoDto.getId())
                .eq(transRunInfoDto.getTaskCode() != null, TaskRunTransInfo::getTaskCode, transRunInfoDto.getTaskCode())
                .eq(transRunInfoDto.getCarVim() != null, TaskRunTransInfo::getCarVim, transRunInfoDto.getCarVim())
                .eq(transRunInfoDto.getTransStartTime() != null, TaskRunTransInfo::getTransStartTime, transRunInfoDto.getTransStartTime())
                .eq(transRunInfoDto.getTransEndTime() != null, TaskRunTransInfo::getTransEndTime, transRunInfoDto.getTransEndTime())
                .orderByDesc(TaskRunTransInfo::getId);
        return lambdaQueryWrapper;
    }

    @Override
    public List<TaskRunTransDto> listSupervision(SupervisionListParam param) {
        return taskRunTransInfoMapper.listSupervision(param);
    }
}
