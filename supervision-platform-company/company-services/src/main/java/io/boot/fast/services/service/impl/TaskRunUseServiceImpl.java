package io.boot.fast.services.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.government.model.TaskRunUseReportBody;
import io.boot.fast.api.government.model.res.TaskErrorBaseRes;
import io.boot.fast.api.government.model.res.TaskErrorInfoRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.BusinessType;
import io.boot.fast.common.enums.ErrorHandleStatus;
import io.boot.fast.common.enums.EventReportStatus;
import io.boot.fast.common.enums.EventStatus;
import io.boot.fast.dao.domain.dto.SupervisionListParam;
import io.boot.fast.dao.domain.dto.TaskRunUseDto;
import io.boot.fast.dao.domain.entity.TaskErrorBase;
import io.boot.fast.dao.domain.entity.TaskErrorInfo;
import io.boot.fast.dao.domain.entity.TaskRunUseInfo;
import io.boot.fast.dao.mapper.TaskRunUseMapper;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.facade.EndpointFacade;
import io.boot.fast.services.feign.client.TaskErrorInfoClient;
import io.boot.fast.services.feign.client.TaskRunUseClient;
import io.boot.fast.services.rabbitMq.TaskReportMessageProducer;
import io.boot.fast.services.service.ITaskErrorBaseService;
import io.boot.fast.services.service.ITaskErrorInfoService;
import io.boot.fast.services.service.ITaskRunUseService;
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
public class TaskRunUseServiceImpl extends ServiceImpl<TaskRunUseMapper, TaskRunUseInfo> implements ITaskRunUseService {
    @Resource
    private TaskRunUseMapper taskRunUseInfoMapper;
    @Resource
    private TaskRunUseClient taskRunUseClient;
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
    public List<TaskRunUseInfo> selectList(TaskRunUseDto queryUseInfoDto) {
        List<TaskRunUseInfo> list = taskRunUseInfoMapper.selectList(getQW(queryUseInfoDto));
        if (CollectionUtils.isEmpty(list)) {
            return list;
        }
        List<TaskErrorBase> taskErrorBaseList = taskErrorBaseService.list(Wrappers.lambdaQuery(TaskErrorBase.class).eq(TaskErrorBase::getTaskSonCode, BusinessType.USE.getDictCode()));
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
    public TaskRunUseInfo detailsById(Long id) {
        return taskRunUseInfoMapper.selectById(id);
    }

    @Override
    public R<TaskRunUseInfo> insert(TaskRunUseInfo taskRunUseInfo) {
        int insert = taskRunUseInfoMapper.insert(taskRunUseInfo);
        if (insert > 0) {

            return R.success();
        } else {
            return R.error("新增失败");
        }
    }

    @Override
    public void taskRunUsePush(long id) {
        TaskRunUseReportBody govIem = new TaskRunUseReportBody();
        TaskRunUseInfo taskTrans = detailsById(id);
        BeanUtils.copyProperties(taskTrans, govIem);
        taskRunUseClient.taskRunUsePush(govIem);
    }

    /**
     * 构建查询参数
     *
     * @param taskRunUseInfo
     * @return
     */
    @Override
    public R<TaskRunUseInfo> insertAndUpdate(LoginUser user, TaskRunUseInfo taskRunUseInfo) {
        boolean insert = this.save(taskRunUseInfo);
        if (!insert) {
            return R.error("新增失败");
        }
        boolean isError = false;
        List<TaskErrorBase> errorlist = new ArrayList<>();
        if (StringUtils.isNotBlank(taskRunUseInfo.getErrorTypeCode())) {
            isError = true;
            List<String> errorTypeCodeList = Arrays.asList(taskRunUseInfo.getErrorTypeCode().split(","));
            List<String> errorTextList = Arrays.asList(taskRunUseInfo.getTaskDataValidation().split(","));
            for (int i = 0; i < errorTypeCodeList.size(); i++) {
                String errorTypeCode = errorTypeCodeList.get(i);
                TaskErrorBase taskErrorBase = new TaskErrorBase();
                taskErrorBase.setCreateTime(taskRunUseInfo.getCreateTime());
                taskErrorBase.setIsDel(0);
                taskErrorBase.setAppealStatus("0");
                taskErrorBase.setCompanyId(user.getCompanyId());
                taskErrorBase.setCompanyName(user.getCompanyName());
                taskErrorBase.setCompanyCode(user.getCompanyCode());
                taskErrorBase.setCarVim(taskRunUseInfo.getCarVim());
                taskErrorBase.setTaskCode(taskRunUseInfo.getTaskCode());
                taskErrorBase.setStatus(EventStatus.ABNORMAL.getCode());
                taskErrorBase.setTaskErrorCode(errorTypeCode);
                taskErrorBase.setTaskErrorText(errorTextList.get(i));
                taskErrorBase.setTaskRunCarInfoId(taskRunUseInfo.getId());
                taskErrorBase.setTaskErrorTime(taskRunUseInfo.getCreateTime());
                taskErrorBase.setTaskSonCode(BusinessType.USE.getDictCode());
                R<TaskErrorBase> TaskErrorBaseResult = iTaskErrorBaseService.insert(taskErrorBase, user);
                taskErrorBase = TaskErrorBaseResult.getData();
                errorlist.add(taskErrorBase);
            }
        }
        if (CollectionUtils.isNotEmpty(errorlist)) {
            List<String> exceptionCodes = errorlist.stream().map(TaskErrorBase::getExceptionCode).collect(Collectors.toList());
            taskRunUseInfo.setExceptionCodes(String.join(",", exceptionCodes));
            this.updateById(taskRunUseInfo);
        }
        try {
            log.info("开始准备发送处理日志消息到RabbitMQ");
            // 构建采集日志JSON消息
            JSONObject message = JSONObject.parseObject(JSONObject.toJSONString(taskRunUseInfo));
            log.info("创建JSON消息对象完成");

            message.put("messageType", "task_run_use_info");
            message.remove("id");
            message.put("timestamp", System.currentTimeMillis());
            message.put("dataId", taskRunUseInfo.getId().toString());

            // 公司信息
            message.put("companyCode", user.getCompanyCode());
            message.put("companyName", user.getCompanyName());
            message.put("companyId", user.getCompanyId());
            log.info("设置公司信息: CompanyCode={}, CompanyName={}, CompanyId={}",
                    user.getCompanyCode(), user.getCompanyName(), user.getCompanyId());

            // 任务子类型（采集）
            message.put("taskSonCode", "5");
            log.info("准备发送消息到RabbitMQ: {}", message.toJSONString());
            // 发送到RabbitMQ
            taskReportMessageProducer.sendTaskRunCarReport(message);

        } catch (Exception e) {
            log.error("发送采集日志消息失败，ID: {}", taskRunUseInfo.getId(), e);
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
        return R.success(taskRunUseInfo);
    }

    @Override
    public R<TaskRunUseInfo> update(TaskRunUseInfo taskRunUseInfo) {
        int update = taskRunUseInfoMapper.updateById(taskRunUseInfo);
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
        int i = taskRunUseInfoMapper.deleteBatchIds(Arrays.asList(ids));
        if (i > 0) {
            return R.success();
        } else {
            return R.error("删除失败");
        }
    }

    /**
     * 构建查询参数
     *
     * @return
     */
    private LambdaQueryWrapper<TaskRunUseInfo> getQW(TaskRunUseDto transRunInfoDto) {
        if (transRunInfoDto == null) {
            transRunInfoDto = new TaskRunUseDto();
        }
        LambdaQueryWrapper<TaskRunUseInfo> lambdaQueryWrapper = Wrappers.lambdaQuery(TaskRunUseInfo.class)
                .eq(transRunInfoDto.getId() != null, TaskRunUseInfo::getId, transRunInfoDto.getId())
                .eq(transRunInfoDto.getTaskCode() != null, TaskRunUseInfo::getTaskCode, transRunInfoDto.getTaskCode())
                .eq(transRunInfoDto.getCarVim() != null, TaskRunUseInfo::getCarVim, transRunInfoDto.getCarVim())
                .orderByDesc(TaskRunUseInfo::getId);
        return lambdaQueryWrapper;
    }

    /**
     * 监控报表列表
     *
     * @param param
     * @return
     */
    @Override
    public List<TaskRunUseDto> listSupervision(SupervisionListParam param) {
        return taskRunUseInfoMapper.listSupervision(param);
    }
}
