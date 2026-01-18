package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.government.model.req.FeedbackReq;
import io.boot.fast.api.government.model.res.CompanyListRes;
import io.boot.fast.api.government.model.res.TaskErrorBaseRes;
import io.boot.fast.api.government.model.res.TaskErrorInfoRes;
import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.*;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.dao.domain.dto.EventListDto;
import io.boot.fast.dao.domain.dto.EventListParam;
import io.boot.fast.dao.domain.dto.SupervisionListParam;
import io.boot.fast.dao.domain.dto.TimeCountDto;
import io.boot.fast.dao.domain.entity.*;
import io.boot.fast.dao.domain.vo.EventTaskErrorVo;
import io.boot.fast.dao.mapper.SysConfigMapper;
import io.boot.fast.dao.mapper.TaskErrorBaseMapper;
import io.boot.fast.dao.mapper.TaskErrorReviewMapper;
import io.boot.fast.services.domain.converter.TaskErrorBaseConverter;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.domain.vo.supervision.ListSupervisionVo;
import io.boot.fast.services.feign.client.CompanyInfoClient;
import io.boot.fast.services.feign.client.TaskErrorInfoClient;
import io.boot.fast.services.helper.DictHelper;
import io.boot.fast.services.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TaskErrorBaseServiceImpl extends ServiceImpl<TaskErrorBaseMapper, TaskErrorBase> implements ITaskErrorBaseService {

    @Autowired
    private TaskErrorBaseMapper taskErrorBaseMapper;

    @Autowired
    private ICompanyInfoService iCompanyInfoService;

    @Resource
    private ICarInfoService iCarInfoService;

    @Resource
    private ITaskInfoService iTaskInfoService;

    @Resource
    private SysConfigMapper sysConfigMapper;

    @Resource
    private TaskErrorInfoClient taskErrorInfoClient;

    @Resource
    private TaskErrorReviewMapper taskErrorReviewMapper;

    @Resource
    private CompanyInfoClient companyInfoClient;

    @Resource
    private ITaskErrorReviewService iTaskErrorReviewService;

    @Resource
    private ITaskErrorReviewLogService iTaskErrorReviewLogService;


    @Resource
    private ITaskErrorInfoService iTaskErrorInfoService;

    @Override
    public R<PageResult<TaskErrorBaseRes>> selectList(TaskErrorBaseRes taskErrorBase) {
        EventListParam eventListParam = new EventListParam();
        BeanUtils.copyProperties(taskErrorBase, eventListParam);
        eventListParam.setBusinessType(taskErrorBase.getTaskSonCode());
        eventListParam.setVin(taskErrorBase.getCarVim());
        List<EventListDto> listEvent = taskErrorBaseMapper.listEvent(eventListParam);
        Map<String, String> taskTypeMap = DictHelper.getDictMap(DictTypeConstants.TASK_TYPE);
        Map<String, String> businessTypeMap = DictHelper.getDictMap(DictTypeConstants.BUSINESS_TYPE);
        Map<String, String> dataTypeMap = DictHelper.getDictMap(DictTypeConstants.TASK_FILE_TYPE);
        Map<String, String> reportStatusMap = DictHelper.getDictMap(DictTypeConstants.EVENT_REPORT_STATUS);
        Map<String, String> statusMap = DictHelper.getDictMap(DictTypeConstants.EVENT_STATUS);
        Map<String, String> appealMap = DictHelper.getDictMap(DictTypeConstants.EVENT_APPEAL_STATUS);
        List<TaskErrorInfo> taskErrorInfoList = Optional.ofNullable(iTaskErrorInfoService.list()).orElseGet(ArrayList::new);
        Map<String, List<TaskErrorInfoRes>> taskErrorInfoMap = taskErrorInfoList.stream()
                .filter(Objects::nonNull)
                .filter(info -> org.apache.commons.lang3.StringUtils.isNotBlank(info.getTaskErrorCode()))
                .collect(Collectors.groupingBy(
                        TaskErrorInfo::getTaskErrorCode,
                        LinkedHashMap::new,
                        Collectors.mapping(info -> {
                            TaskErrorInfoRes res = new TaskErrorInfoRes();
                            BeanUtils.copyProperties(info, res);
                            return res;
                        }, Collectors.toList())
                ));
        // 转换为PageResult
        PageResult<TaskErrorBaseRes> result = PageResult.of(listEvent, x -> {
            TaskErrorBaseRes vo = new TaskErrorBaseRes();
            BeanUtils.copyProperties(x, vo);
            vo.setId(x.getId());
            vo.setTaskName(x.getTaskName());
            vo.setTaskCode(x.getTaskCode());
            vo.setIsFeedBack(x.getIsFeedBack());
            vo.setTaskSonCode(x.getBusinessType());
            vo.setTaskType(x.getTaskType());
            vo.setTaskTypeText(taskTypeMap.get(x.getTaskType()));
            vo.setBusinessType(x.getBusinessType());
            vo.setBusinessTypeText(businessTypeMap.get(x.getBusinessType()));
            vo.setVin(x.getVin());
            vo.setCarVim(x.getVin());
            vo.setDataType(x.getDataType());
            vo.setDataTypeText(dataTypeMap.get(x.getDataType()));
            vo.setCreateTime(x.getCreateTime());
            vo.setReportStatus(x.getReportStatus());
            vo.setReportStatusText(reportStatusMap.get(x.getReportStatus()));
            vo.setStatus(x.getStatus());
            vo.setStatusText(statusMap.get(x.getStatus()));
            String errorCode = x.getErrorCode();
            vo.setErrorCode(errorCode);
            vo.setErrorText(x.getErrorText());
            if (null != errorCode && errorCode.length() > 2) {
                String errorTypeCode = Arrays.stream(errorCode.split(","))
                        .map(code -> code.substring(0, 2))
                        .collect(Collectors.joining(","));
                vo.setErrorTypeCode(errorTypeCode);
                vo.setErrorTypeText(DictHelper.getDictLabel(DictTypeConstants.TASK_LOG_ERROR_TYPE, errorTypeCode));
            }
            vo.setAppealStatus(x.getAppealStatus());
            vo.setAppealStatusText(appealMap.get(x.getAppealStatus()));
            List<TaskErrorInfoRes> resList = new ArrayList<>();
            String taskErrorTypeText = "";
            if (StringUtils.isNotBlank(x.getTaskErrorCode())) {
                List<String> taskErrorCodeList = Arrays.asList(x.getTaskErrorCode().split(","));
                resList = taskErrorCodeList.stream().filter(code -> Objects.nonNull(taskErrorInfoMap.get(code))).flatMap(code -> taskErrorInfoMap.get(code).stream()).collect(Collectors.toList());
                taskErrorTypeText = resList.stream().map(TaskErrorInfoRes::getTaskErrorTypeText).distinct().collect(Collectors.joining(","));
            }
            vo.setTaskErrorInfoResList(resList);
            vo.setErrorTypeText(taskErrorTypeText);
            return vo;
        });

        return R.success(result);
    }

    @Override
    public List<TaskErrorBaseRes> selectUnitProblemsList(TaskErrorBaseRes taskErrorBase) {
        List<TaskErrorBase> list = taskErrorBaseMapper.selectList(Wrappers.lambdaQuery(TaskErrorBaseConverter.INSTANCE.resToEntity(taskErrorBase)));

        return TaskErrorBaseConverter.INSTANCE.entitiesToResList(list);
    }

    @Override
    public List<TaskErrorBase> selectList(TaskErrorBase taskErrorBase) {
        List<TaskErrorBase> list = taskErrorBaseMapper.selectList(getQW(taskErrorBase));
        return list;
    }

    @Override
    public TaskErrorBase detailsById(Long id) {
        TaskErrorBase taskErrorBase = taskErrorBaseMapper.selectById(id);
        List<TaskErrorInfo> taskErrorInfoList = Optional.ofNullable(iTaskErrorInfoService.list()).orElseGet(ArrayList::new);
        Map<String, List<TaskErrorInfoRes>> taskErrorInfoMap = taskErrorInfoList.stream()
                .filter(Objects::nonNull)
                .filter(info -> org.apache.commons.lang3.StringUtils.isNotBlank(info.getTaskErrorCode()))
                .collect(Collectors.groupingBy(
                        TaskErrorInfo::getTaskErrorCode,
                        LinkedHashMap::new,
                        Collectors.mapping(info -> {
                            TaskErrorInfoRes res = new TaskErrorInfoRes();
                            BeanUtils.copyProperties(info, res);
                            return res;
                        }, Collectors.toList())
                ));
        //异常详情
        List<TaskErrorInfoRes> resList = new ArrayList<>();
        if (org.springframework.util.StringUtils.hasText(taskErrorBase.getTaskErrorCode())) {
            List<String> taskErrorCodeList = Arrays.asList(taskErrorBase.getTaskErrorCode().split(","));
            resList = taskErrorCodeList.stream().filter(code -> Objects.nonNull(taskErrorInfoMap.get(code))).flatMap(code -> taskErrorInfoMap.get(code).stream()).collect(Collectors.toList());
        }
        taskErrorBase.setTaskErrorInfoResList(resList);
        return taskErrorBase;
    }

    @Override
    public R<TaskErrorBase> insert(TaskErrorBase taskErrorBase, LoginUser loginUser) {
        SysConfig carErrorCountConfig = sysConfigMapper.selectOne(Wrappers.lambdaQuery(SysConfig.class).eq(SysConfig::getConfigKey, "car.error.count"));
        SysConfig taskErrorCountConfig = sysConfigMapper.selectOne(Wrappers.lambdaQuery(SysConfig.class).eq(SysConfig::getConfigKey, "task.error.count"));
        taskErrorBase.setCreateTime(LocalDateTime.now());
        taskErrorBase.setCreatorId(loginUser.getUserId());
        taskErrorBase.setCreator(loginUser.getUsername());
        int i = taskErrorBaseMapper.insert(taskErrorBase);
        try {
            //1.判断同一车辆同一任务 出现异常次数,关闭车辆采集能力
            if (Objects.nonNull(taskErrorBase.getCarVim())) {
                Integer errorCount = taskErrorBaseMapper.selectCount(Wrappers.lambdaQuery(TaskErrorBase.class)
                        .ne(TaskErrorBase::getProcessStatus, ErrorHandleStatus.YCL.getDictCode())
                        .eq(TaskErrorBase::getCarVim, taskErrorBase.getCarVim())
                        .eq(TaskErrorBase::getTaskCode, taskErrorBase.getTaskCode()));
                if (Objects.equals(carErrorCountConfig.getConfigType(), "Y")
                        && errorCount >= Integer.parseInt(carErrorCountConfig.getConfigValue())) {
                    Set<String> carSet = new HashSet<>();
                    carSet.add(taskErrorBase.getCarVim());
                    iCarInfoService.setCollectStatusByVim(carSet, 0);
                }
            }
            //2.判断任务累计次数，暂停任务
            Integer taskErrorCount = taskErrorBaseMapper.selectCount(Wrappers.lambdaQuery(TaskErrorBase.class)
                    .ne(TaskErrorBase::getProcessStatus, ErrorHandleStatus.YCL.getDictCode())
                    .eq(TaskErrorBase::getTaskCode, taskErrorBase.getTaskCode()));
            if (Objects.equals(taskErrorCountConfig.getConfigType(), "Y")
                    && taskErrorCount >= Integer.parseInt(taskErrorCountConfig.getConfigValue())) {
                String closeReason = "采集异常" + taskErrorCount + "次，暂停任务执行";
                iTaskInfoService.updateStatus(taskErrorBase.getTaskCode(), TaskStatusEnum.PAUSE.getStatus(), closeReason, loginUser);
            }
        } catch (Exception e) {
            if (i > 0) {
                return R.success(detailsById(taskErrorBase.getId()));
            } else {
                return R.error("插入失败");
            }
        }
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
        // 2. 批量更新主表状态
        List<TaskErrorBase> taskErrorBases = Arrays.stream(ids).map(id -> {
            TaskErrorBase taskErrorBase = new TaskErrorBase();
            taskErrorBase.setId(id);
            taskErrorBase.setIsDel(DeleteStatus.DELETED.getCode());
            return taskErrorBase;
        }).collect(Collectors.toList());

        if (!this.updateBatchById(taskErrorBases)) {
            return R.error("删除失败");
        }

        return R.success();
    }

    @Override
    public List<TaskErrorBase> taskErrorBaseListByIds(List<Long> ids) {
        // 如果 ids 为空或长度为 0，返回空集合，而不是报错
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }

        // 使用 Arrays.asList 更直观，无需强转 Object
        return taskErrorBaseMapper.selectList(Wrappers.lambdaQuery(TaskErrorBase.class)
                .in(TaskErrorBase::getId,ids));
    }

    @Override
    public List<TimeCountDto> countProcessed(String businessType, LocalDate startDate, List<String> appealStatus) {
        return taskErrorBaseMapper.countProcessed(businessType, startDate, appealStatus);
    }

    @Override
    public List<EventListDto> listEvent(EventListParam param) {
        return taskErrorBaseMapper.listEvent(param);
    }

    @Override
    public void updateByFeedback(TaskErrorBase taskErrorBase, FeedbackReq feedbackReq) {
        CompanyInfo companyInfo = iCompanyInfoService.getCompanyInfo();
        taskErrorBase.setCompanyId((companyInfo.getId()));
        taskErrorBase.setCompanyName(companyInfo.getCompanyName());
        taskErrorBase.setServiceCompanyName(feedbackReq.getServiceCompanyName());
        taskErrorBase.setServiceCompanyId(feedbackReq.getCompanyId());
        taskErrorBase.setPriorityLevel(feedbackReq.getPriorityLevel());
        taskErrorBase.setProblemDesc(feedbackReq.getProblemDesc());
        taskErrorBase.setProcessStatus(ErrorHandleStatus.CLZ.getDictCode());
        taskErrorBase.setIsFeedBack(feedbackReq.getExceptionType());
        taskErrorBase.setCurrentNode(feedbackReq.getExceptionType());
        taskErrorBase.setExceptionCategory(ExceptionCategory.WTFK.getDictCode());
        taskErrorBaseMapper.updateById(taskErrorBase);
    }

    @Override
    public List<TimeCountDto> countProcessedNew(LocalDate startDate) {
        return taskErrorBaseMapper.countProcessedNew(startDate);
    }

    @Override
    public List<TimeCountDto> countErrorProcessed(String businessType, LocalDateTime start, LocalDateTime end, boolean b) {
        return taskErrorBaseMapper.countErrorProcessed(businessType, start, end, b);
    }

    @Override
    public Integer taskErrorBaseCount() {
        return taskErrorBaseMapper.selectCount(Wrappers.lambdaQuery(TaskErrorBase.class)
                .eq(TaskErrorBase::getIsFeedBack, 1)
                .eq(TaskErrorBase::getIsDel, DeleteStatus.ACTIVE.getCode()));
    }

    @Override
    public Integer taskErrorReviewCount(Long companyId) {
        return taskErrorBaseMapper.selectCount(Wrappers.lambdaQuery(TaskErrorBase.class)
                .eq(TaskErrorBase::getServiceCompanyId, companyId)
                .eq(TaskErrorBase::getIsFeedBack, 2)
                .eq(TaskErrorBase::getIsDel, DeleteStatus.ACTIVE.getCode()));
    }

    @Override
    public List<EventTaskErrorVo> getTaskErrorTextList() {
        return taskErrorBaseMapper.getTaskErrorTextList();
    }

    @Override
    public void problemFeedback(FeedbackReq feedbackReq, LoginUser loginUser) {
        TaskErrorBase taskErrorBase = this.getById(feedbackReq.getTaskErrorId());
        if (Objects.isNull(taskErrorBase)) {
            return;
        }
        TaskErrorInfo errorInfo = iTaskErrorInfoService.getOne(Wrappers.lambdaQuery(TaskErrorInfo.class)
                .eq(TaskErrorInfo::getTaskErrorCode, taskErrorBase.getTaskErrorCode())
                .last("limit 1")
        );
        feedbackReq.setPriorityLevel(risklevel.getNameByCode(errorInfo.getTaskErrorlevel()));
        Integer logType = 0;
        String remarks = "";
        CompanyListRes companyListRes = new CompanyListRes();
        if (feedbackReq.getCompanyId() != null) {
            // 查询企业信息
            R<CompanyListRes> companyListResR = companyInfoClient.detailsCompanyById(feedbackReq.getCompanyId());
            if (companyListResR.isSuccess() && companyListResR.getData() != null) {
                companyListRes = companyListResR.getData();
            }
        }
        TaskErrorReviewLog log = new TaskErrorReviewLog();
        feedbackReq.setServiceCompanyName(companyListRes.getCompanyName());
        taskErrorBase.setAppealStatus(EventAppealStatus.WAITING.getDictCode());
        taskErrorBase.setFeedbackTime(LocalDateTime.now());
        this.updateByFeedback(taskErrorBase, feedbackReq);
        logType = TaskErrorReviewLogTypeEnum.CLAIM_COMPANY.getCode();
        remarks = "企业反馈合规问题";
        log.setReviewType(2);
        if (Objects.equals(feedbackReq.getExceptionType(), 1)) {
            feedbackReq.setTaskSonCode(taskErrorBase.getTaskSonCode());
            feedbackReq.setProblemDesc(taskErrorBase.getTaskErrorText());
            TaskErrorReview taskErrorReview = iTaskErrorReviewService.saveRecord(feedbackReq);

            iTaskErrorReviewService.submitImprovementPlanWithFlow(taskErrorReview, loginUser);
        } else {
            //记录日志
            log.setRouteNode(taskErrorBase.getCompanyName());
            log.setCorrectiveMeasure(feedbackReq.getCorrectiveMeasure());
            log.setTaskErrorId(taskErrorBase.getId());
            log.setCompanyId(taskErrorBase.getCompanyId());
            log.setCompanyName(taskErrorBase.getCompanyName());
            log.setFileUrl(feedbackReq.getFileUrl());
            log.setLogType(logType);
            log.setRemarks(remarks);
            log.setCreateTime(LocalDateTime.now());
            iTaskErrorReviewLogService.save(log);
        }
    }

    @Override
    public PageResult<ListSupervisionVo> listWithoutTaskCode(SupervisionListParam param) {
        if (StringUtils.isNotBlank(param.getEventType())) {
            return PageResult.of(new ArrayList<>());
        }
        LambdaQueryWrapper<TaskErrorBase> queryWrapper = Wrappers.lambdaQuery(TaskErrorBase.class)
                .eq(TaskErrorBase::getCarVim, param.getVin())
                .ge(Objects.nonNull(param.getStartTime()), TaskErrorBase::getCreateTime, param.getStartTime())
                .le(Objects.nonNull(param.getEndTime()), TaskErrorBase::getCreateTime, param.getEndTime())
                .isNull(TaskErrorBase::getTaskCode);

        if (StringUtils.isNotBlank(param.getTaskStatus()) && param.getTaskStatus().equals("正常")) {
            return PageResult.of(new ArrayList<>());
        }

        if (StringUtils.isNotBlank(param.getTaskStatus()) && param.getTaskStatus().equals("异常")) {
            queryWrapper.ne(TaskErrorBase::getProcessStatus, "100");
        }

        if (StringUtils.isNotBlank(param.getTaskStatus()) && param.getTaskStatus().equals("异常已处理")) {
            queryWrapper.eq(TaskErrorBase::getProcessStatus, "100");
        }
        if (StringUtils.isNotBlank(param.getBusinessType())) {
            queryWrapper.eq(TaskErrorBase::getTaskSonCode, param.getBusinessType());
        }
        List<TaskErrorBase> taskErrorBaseList = this.list(queryWrapper);
        List<TaskErrorInfo> taskErrorInfoList = Optional.ofNullable(iTaskErrorInfoService.list()).orElseGet(ArrayList::new);
        Map<String, List<TaskErrorInfoRes>> taskErrorInfoMap = taskErrorInfoList.stream()
                .filter(Objects::nonNull)
                .filter(info -> org.apache.commons.lang3.StringUtils.isNotBlank(info.getTaskErrorCode()))
                .collect(Collectors.groupingBy(
                        TaskErrorInfo::getTaskErrorCode,
                        LinkedHashMap::new,
                        Collectors.mapping(info -> {
                            TaskErrorInfoRes res = new TaskErrorInfoRes();
                            BeanUtils.copyProperties(info, res);
                            return res;
                        }, Collectors.toList())
                ));
        Map<String, String> businessMap = DictHelper.getDictMap(DictTypeConstants.BUSINESS_TYPE);

        return PageResult.of(taskErrorBaseList, taskErrorBase -> {
            ListSupervisionVo listSupervisionVo = new ListSupervisionVo();
            listSupervisionVo.setTaskName("无任务采集");
            listSupervisionVo.setBusinessType(taskErrorBase.getTaskSonCode());
            listSupervisionVo.setBusinessTypeText(businessMap.get(taskErrorBase.getTaskSonCode()));
            listSupervisionVo.setVin(taskErrorBase.getCarVim());
            listSupervisionVo.setExecuteStartTime(taskErrorBase.getCreateTime());
            listSupervisionVo.setExecuteEndTime(taskErrorBase.getCreateTime());
            listSupervisionVo.setReason(taskErrorBase.getTaskErrorText());
            if (StringUtils.isNotBlank(taskErrorBase.getProcessStatus()) && taskErrorBase.getProcessStatus().equals("100")) {
                listSupervisionVo.setTaskStatus("异常已处理");
            } else {
                listSupervisionVo.setTaskStatus("异常");
            }
            List<TaskErrorInfoRes> resList = new ArrayList<>();
            if (StringUtils.isNotBlank(taskErrorBase.getTaskErrorCode())) {
                List<String> taskErrorCodeList = Arrays.asList(taskErrorBase.getTaskErrorCode().split(","));
                resList = taskErrorCodeList.stream().filter(code -> Objects.nonNull(taskErrorInfoMap.get(code))).flatMap(code -> taskErrorInfoMap.get(code).stream()).collect(Collectors.toList());
            }
            listSupervisionVo.setTaskErrorInfoResList(resList);
            return listSupervisionVo;
        });
    }

    @Override
    public Integer countErrorProcessedTotal(String businessType, LocalDateTime start, LocalDateTime end, boolean b) {
        return taskErrorBaseMapper.countErrorProcessedTotal(businessType, start, end, b);
    }

    /**
     * 构建查询参数
     *
     * @param taskErrorBase
     * @return
     */
    private LambdaQueryWrapper<TaskErrorBase> getQW(TaskErrorBaseRes taskErrorBase) {
        if (taskErrorBase == null) {
            taskErrorBase = new TaskErrorBaseRes();
        }
        assert taskErrorBase.getIsFeedBack() != null;
        LambdaQueryWrapper<TaskErrorBase> lambdaQueryWrapper = Wrappers.lambdaQuery(TaskErrorBase.class)
                .eq(taskErrorBase.getId() != null, TaskErrorBase::getId, taskErrorBase.getId())
                .eq(TaskErrorBase::getIsDel, DeleteStatus.ACTIVE.getCode())
                .eq(taskErrorBase.getStatus() != null, TaskErrorBase::getStatus, taskErrorBase.getStatus())
                .eq(taskErrorBase.getAppealStatus() != null, TaskErrorBase::getAppealStatus, taskErrorBase.getAppealStatus())
                .eq(taskErrorBase.getTaskRunCarInfoId() != null, TaskErrorBase::getTaskRunCarInfoId, taskErrorBase.getTaskRunCarInfoId())
                .eq(taskErrorBase.getIsFeedBack() != null, TaskErrorBase::getIsFeedBack, taskErrorBase.getIsFeedBack())
                .like(taskErrorBase.getCompanyName() != null, TaskErrorBase::getCompanyName, taskErrorBase.getCompanyName()).orderByDesc(TaskErrorBase::getId);
        return lambdaQueryWrapper;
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
                .eq(taskErrorBase.getTaskCode() != null, TaskErrorBase::getTaskCode, taskErrorBase.getTaskCode())
                .eq(taskErrorBase.getTaskSonCode() != null, TaskErrorBase::getTaskSonCode, taskErrorBase.getTaskSonCode())
                .eq(TaskErrorBase::getIsDel, DeleteStatus.ACTIVE.getCode())
                .eq(taskErrorBase.getStatus() != null, TaskErrorBase::getStatus, taskErrorBase.getStatus())
                .eq(taskErrorBase.getPriorityLevel() != null, TaskErrorBase::getPriorityLevel, taskErrorBase.getPriorityLevel())
                .eq(taskErrorBase.getIsFeedBack() != null, TaskErrorBase::getIsFeedBack, taskErrorBase.getIsFeedBack())
                .eq(StringUtils.isNotBlank(taskErrorBase.getExceptionCode()), TaskErrorBase::getExceptionCode, taskErrorBase.getExceptionCode())
                .eq(taskErrorBase.getAppealStatus() != null, TaskErrorBase::getAppealStatus, taskErrorBase.getAppealStatus())
                .eq(taskErrorBase.getTaskRunCarInfoId() != null, TaskErrorBase::getTaskRunCarInfoId, taskErrorBase.getTaskRunCarInfoId())
                .orderByDesc(TaskErrorBase::getCreateTime).orderByAsc(TaskErrorBase::getProcessStatus);
        return lambdaQueryWrapper;
    }
}
