package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.government.model.res.TaskErrorBaseRes;
import io.boot.fast.api.government.model.res.TaskErrorInfoRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.BusinessType;
import io.boot.fast.common.enums.ErrorHandleStatus;
import io.boot.fast.dao.domain.dto.TaskRunOutDto;
import io.boot.fast.dao.domain.entity.TaskErrorBase;
import io.boot.fast.dao.domain.entity.TaskErrorInfo;
import io.boot.fast.dao.domain.entity.TaskRunOutInfo;
import io.boot.fast.dao.mapper.TaskRunOutMapper;
import io.boot.fast.services.service.ITaskErrorBaseService;
import io.boot.fast.services.service.ITaskErrorInfoService;
import io.boot.fast.services.service.ITaskRunOutService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TaskRunOutServiceImpl extends ServiceImpl<TaskRunOutMapper, TaskRunOutInfo> implements ITaskRunOutService {

    @Autowired
    private TaskRunOutMapper taskRunOutInfoMapper;
    @Autowired
    private ITaskErrorInfoService iTaskErrorInfoService;
    @Resource
    private ITaskErrorBaseService taskErrorBaseService;

    @Override
    public List<TaskRunOutInfo> selectList(TaskRunOutDto queryOutInfoDto) {
        List<TaskRunOutInfo> list = taskRunOutInfoMapper.selectList(getQW(queryOutInfoDto));

        if (CollectionUtils.isEmpty(list)) {
            return list;
        }
        List<TaskErrorBase> taskErrorBaseList = taskErrorBaseService.list(Wrappers.lambdaQuery(TaskErrorBase.class).eq(TaskErrorBase::getTaskSonCode, BusinessType.OUTBOUND.getDictCode()));
        Map<Long, List<TaskErrorBase>> errorMap = taskErrorBaseList.stream().filter(obj -> Objects.nonNull(obj.getTaskRunCarInfoId()))
                .collect(Collectors.groupingBy(TaskErrorBase::getTaskRunCarInfoId));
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
            double resValue = 0.0;
            if (Objects.nonNull(item.getOutDataSize())) {
                resValue = new BigDecimal(item.getOutDataSize() / 1024).setScale(2, RoundingMode.HALF_UP).doubleValue();
            }
            item.setOutDataSize(resValue);

            List<TaskErrorBase> taskErrorBases = errorMap.get(Long.valueOf(item.getDataId()));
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
            List<TaskErrorBaseRes> taskErrorBaseResList = new ArrayList<>();

            String exceptionCodes = item.getExceptionCodes();
            if (StringUtils.isNotBlank(exceptionCodes)) {
                List<String> exceptionCodeList = Arrays.asList(exceptionCodes.split(","));
                exceptionCodeList.forEach(exceptionCode -> {
                    TaskErrorBase taskErrorBase = exceptionCodeMap.get(exceptionCode);
                    if (Objects.nonNull(taskErrorBase)) {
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
                    }
                });

            }
            item.setTaskErrorBaseResList(taskErrorBaseResList);
        });
        return list;
    }

    @Override
    public TaskRunOutInfo detailsById(Long id) {
        return taskRunOutInfoMapper.selectById(id);
    }

    @Override
    public R<TaskRunOutInfo> insert(TaskRunOutInfo taskRunOutInfo) {
        int insert = taskRunOutInfoMapper.insert(taskRunOutInfo);
        if (insert > 0) {
            return R.success();
        } else {
            return R.error("新增失败");
        }
    }

    /**
     * 更新和保存处理任务日志数据
     *
     * @param taskrunCompletePushReq
     * @return
     */
    @Override
    public R<Boolean> taskRunOutPush(TaskRunOutInfo taskRunInfo) {
        log.info("taskRunDestoryInfoMapper id:{} companyid:{}", taskRunInfo.getId(), taskRunInfo.getCompanyId());
        int i = taskRunOutInfoMapper.insert(taskRunInfo);
        if (i > 0) {
            return R.error("插入成功");
        } else {
            return R.error("插入失败");
        }
    }

    @Override
    public R<TaskRunOutInfo> update(TaskRunOutInfo taskRunOutInfo) {
        int update = taskRunOutInfoMapper.updateById(taskRunOutInfo);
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
        int i = taskRunOutInfoMapper.deleteBatchIds(Arrays.asList(ids));
        if (i > 0) {
            return R.success();
        } else {
            return R.error("删除失败");
        }
    }

    @Override
    public Map<String, Object> sumOutDataSize(String areaCode) {
        return taskRunOutInfoMapper.sumOutDataSize(areaCode);
    }

    /**
     * 构建查询参数
     *
     * @param taskRunTransInfoDto
     * @return
     */
    private LambdaQueryWrapper<TaskRunOutInfo> getQW(TaskRunOutDto outRunInfoDto) {
        if (outRunInfoDto == null) {
            outRunInfoDto = new TaskRunOutDto();
        }
        LambdaQueryWrapper<TaskRunOutInfo> lambdaQueryWrapper = Wrappers.lambdaQuery(TaskRunOutInfo.class)
                .eq(outRunInfoDto.getId() != null, TaskRunOutInfo::getId, outRunInfoDto.getId())
                .eq(outRunInfoDto.getTaskCode() != null, TaskRunOutInfo::getTaskCode, outRunInfoDto.getTaskCode())
                .orderByDesc(TaskRunOutInfo::getId);
        return lambdaQueryWrapper;
    }


}
