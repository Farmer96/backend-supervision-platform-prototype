package io.boot.fast.services.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.company.model.req.AnnouncementNoticeReq;
import io.boot.fast.api.government.CompanyInfoGovApi;
import io.boot.fast.api.government.model.TaskErrorBaseAppealBody;
import io.boot.fast.api.government.model.req.FeedbackReq;
import io.boot.fast.api.government.model.req.SubmitFlowReq;
import io.boot.fast.api.government.model.req.TaskErrReviewReq;
import io.boot.fast.api.government.model.res.TaskErrReviewRes;
import io.boot.fast.api.government.model.res.TaskErrorInfoRes;
import io.boot.fast.api.government.model.res.TaskErrorReviewLogRes;
import io.boot.fast.api.government.model.res.TaskErrorReviewRes;
import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.*;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.dao.domain.dto.EventListParam;
import io.boot.fast.dao.domain.dto.TaskErrorReviewReq;
import io.boot.fast.dao.domain.entity.*;
import io.boot.fast.dao.domain.vo.TaskErrorReviewVo;
import io.boot.fast.dao.mapper.TaskErrorBaseMapper;
import io.boot.fast.dao.mapper.TaskErrorReviewMapper;
import io.boot.fast.services.domain.converter.TaskErrReviewConverter;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.domain.vo.event.EventListVo;
import io.boot.fast.services.facade.EventFacade;
import io.boot.fast.services.feign.client.*;
import io.boot.fast.services.helper.DictHelper;
import io.boot.fast.services.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static io.boot.fast.services.helper.SecurityUtils.getUserId;
import static io.boot.fast.services.helper.SecurityUtils.getUsername;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskErrorReviewServiceImpl extends ServiceImpl<TaskErrorReviewMapper, TaskErrorReview> implements ITaskErrorReviewService {

    @Resource
    private EventFacade eventFacade;
    @Resource
    private FlowProcessClient flowProcessClient;
    @Resource
    private TaskErrorReviewMapper taskErrorReviewMapper;
    @Resource
    private ITaskErrorBaseService iTaskErrorBaseService;
    @Resource
    private ITaskErrorReviewLogService taskErrorReviewLogService;

    @Resource
    private ICompanyInfoService iCompanyInfoService;

    @Resource
    private TaskErrorBaseMapper taskErrorBaseMapper;

    @Resource
    private NoticeGovClient noticeGovClient;

    @Resource
    private TaskErrorInfoClient taskErrorInfoClient;

    @Resource
    private CompanyInfoGovApi companyInfoGovApi;

    @Resource
    private ITaskErrorInfoService iTaskErrorInfoService;

    @Resource
    private IAnnouncementNoticeService noticeService;

    @Resource
    private UnitAnnouncementClient unitAnnouncementClient;

    @Resource
    private TaskErrorBaseClient taskErrorBaseClient;

    @Override
    public PageResult<TaskErrorReviewRes> selectList(TaskErrorReviewRes taskErrorReview) {
        TaskErrorReviewReq reviewReq = new TaskErrorReviewReq();
        BeanUtils.copyProperties(taskErrorReview, reviewReq);
        if (Objects.nonNull(taskErrorReview.getReviewStatus())) {
            List<Integer> reviewList = Arrays.stream(taskErrorReview.getReviewStatus().split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .map(Integer::valueOf)
                    .collect(Collectors.toList());
            reviewReq.setReviewStatusList(reviewList);
        }
        List<TaskErrorReviewVo> taskErrorReviewVos = taskErrorReviewMapper.queryList(reviewReq);
        Map<String, String> taskTypeMap = DictHelper.getDictMap(DictTypeConstants.TASK_TYPE);
        Map<String, String> businessTypeMap = DictHelper.getDictMap(DictTypeConstants.BUSINESS_TYPE);
        Map<String, String> dataTypeMap = DictHelper.getDictMap(DictTypeConstants.TASK_FILE_TYPE);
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
        return PageResult.of(taskErrorReviewVos, obj -> {
            TaskErrorReviewRes res = new TaskErrorReviewRes();
            BeanUtils.copyProperties(obj, res);
            if (Objects.nonNull(obj.getReviewStatus())) {
                res.setReviewStatus(obj.getReviewStatus().toString());
            }
            res.setDataTypeText(taskTypeMap.get(obj.getTaskType()));
            res.setBusinessTypeText(businessTypeMap.get(obj.getBusinessType()));
            res.setDataTypeText(dataTypeMap.get(obj.getDataType()));
            List<TaskErrorInfoRes> resList = new ArrayList<>();
            String taskErrorTypeText = "";
            if (Objects.nonNull(obj.getErrorCode())) {
                List<String> taskErrorCodeList = Arrays.asList(obj.getErrorCode().split(","));
                resList = taskErrorCodeList.stream().filter(code -> Objects.nonNull(taskErrorInfoMap.get(code))).flatMap(code -> taskErrorInfoMap.get(code).stream()).collect(Collectors.toList());
                taskErrorTypeText = resList.stream().map(TaskErrorInfoRes::getTaskErrorTypeText).collect(Collectors.joining(","));
            }
            res.setTaskErrorInfoResList(resList);
            res.setErrorTypeCodeText(taskErrorTypeText);
            if (Objects.nonNull(obj.getProblemDesc())) {
                res.setErrorText(obj.getErrorText() + ", 描述：" + obj.getProblemDesc());
            }
            return res;
        });
    }

    public List<EventListVo> getTaskErrorBase(List<Long> ids) {
        EventListParam param = new EventListParam();
        param.setIds(ids);
        return eventFacade.getList(param);
    }

    @Override
    public TaskErrorReviewRes detailsById(Long id) {
        try {
            TaskErrorReviewRes reviewRes = new TaskErrorReviewRes();
            TaskErrorReviewReq reviewReq = new TaskErrorReviewReq();
            reviewReq.setId(Math.toIntExact(id));
            List<TaskErrorReviewVo> taskErrorReviewVos = taskErrorReviewMapper.queryList(reviewReq);
            if (CollectionUtils.isEmpty(taskErrorReviewVos)) {
                return reviewRes;
            }
            Map<String, String> taskTypeMap = DictHelper.getDictMap(DictTypeConstants.TASK_TYPE);
            Map<String, String> businessTypeMap = DictHelper.getDictMap(DictTypeConstants.BUSINESS_TYPE);
            Map<String, String> dataTypeMap = DictHelper.getDictMap(DictTypeConstants.TASK_FILE_TYPE);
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
            TaskErrorReviewVo taskErrorReviewVo = taskErrorReviewVos.get(0);

            BeanUtils.copyProperties(taskErrorReviewVo, reviewRes);
            if (Objects.nonNull(taskErrorReviewVo.getReviewStatus())) {
                reviewRes.setReviewStatus(taskErrorReviewVo.getReviewStatus().toString());
            }
            reviewRes.setDataTypeText(taskTypeMap.get(taskErrorReviewVo.getTaskType()));
            reviewRes.setBusinessTypeText(businessTypeMap.get(taskErrorReviewVo.getBusinessType()));
            reviewRes.setDataTypeText(dataTypeMap.get(taskErrorReviewVo.getDataType()));
            List<TaskErrorInfoRes> resList = new ArrayList<>();
            String taskErrorTypeText = "";
            if (Objects.nonNull(taskErrorReviewVo.getErrorCode())) {
                List<String> taskErrorCodeList = Arrays.asList(taskErrorReviewVo.getErrorCode().split(","));
                resList = taskErrorCodeList.stream().filter(code -> Objects.nonNull(taskErrorInfoMap.get(code))).flatMap(code -> taskErrorInfoMap.get(code).stream()).collect(Collectors.toList());
                taskErrorTypeText = resList.stream().map(TaskErrorInfoRes::getTaskErrorTypeText).collect(Collectors.joining(","));
            }
            reviewRes.setTaskErrorInfoResList(resList);
            reviewRes.setErrorTypeCodeText(taskErrorTypeText);
            // 查询日志列表
            List<TaskErrorReviewLog> logs = taskErrorReviewLogService.list(
                    Wrappers.lambdaQuery(TaskErrorReviewLog.class)
                            .eq(TaskErrorReviewLog::getTaskErrorReviewId, id)
                            .orderByAsc(TaskErrorReviewLog::getId));

            reviewRes.setReviewLogList(logs.stream()
                    .map(this::convertToReviewLogRes)
                    .collect(Collectors.toList()));

            return reviewRes;
        } catch (Exception e) {
            throw new RuntimeException("审查详情获取失败", e);
        }
    }

    @Override
    public TaskErrorReview detailsByTaskErrorId(Long taskErrorId) {
        TaskErrorReview taskErrorReview = taskErrorReviewMapper.selectOne(Wrappers.lambdaQuery(TaskErrorReview.class)
                .eq(TaskErrorReview::getTaskErrorId, taskErrorId)
                .last("limit 1"));
        return taskErrorReview;
    }

    @Override
    public R<TaskErrorReviewRes> insert(TaskErrorReview review) {
        review.setCreateTime(LocalDateTime.now());
        review.setCreatorId(getUserId());
        review.setCreator(getUsername());
        review.setProcessStatus(ErrorHandleStatus.CLZ.getCode());
        review.setReportStatus(0);
        CompanyInfo companyInfo = iCompanyInfoService.getCompanyInfo();
        review.setCompanyId(companyInfo.getId());
        review.setCompanyName(companyInfo.getCompanyName());
        TaskErrorReviewRes reviewRes = new TaskErrorReviewRes();
        TaskErrorBase taskErrorBase = taskErrorBaseMapper.selectById(review.getTaskErrorId());
        review.setErrorSourceType(taskErrorBase.getErrorSourceType());
        int i = taskErrorReviewMapper.insert(review);
        BeanUtils.copyProperties(review, reviewRes);
        if (i > 0) {
            return R.success(reviewRes);
        } else {
            return R.error("插入失败");
        }
    }

    @Override
    public R<TaskErrorReview> update(TaskErrorReview taskErrorReview) {
        int i = taskErrorReviewMapper.updateById(taskErrorReview);
        if (i > 0) {
            TaskErrorReview review = taskErrorReviewMapper.selectById(taskErrorReview.getId());
            return R.success(review);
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
        List<TaskErrorReview> errorReviewList = Arrays.stream(ids)
                .map(id -> {
                    TaskErrorReview errorReview = new TaskErrorReview();
                    errorReview.setId(id);
                    errorReview.setIsDel(DeleteStatus.DELETED.getCode());
                    return errorReview;
                })
                .collect(Collectors.toList());

        if (!this.updateBatchById(errorReviewList)) {
            return R.error("删除失败");
        }
        return R.success();
    }

    @Override
    public R<Boolean> approval(Integer type, Long reviewId, Long processid, Integer reviewStatus, String reviewResult) {
        if (reviewId == null) {
            return R.error("审查id不能为空");
        }
        TaskErrorReview taskErrorReview = taskErrorReviewMapper.selectById(reviewId);
        if (taskErrorReview == null) {
            return R.error("审查数据不存在");
        }
        log.debug("流程审批回调,approveNotifyReq:{}", reviewId);
        FlowProcessStatusEnum flowProcessStatusEnum = FlowProcessStatusEnum.getByStatus(reviewStatus);
        if (flowProcessStatusEnum == null) {
            throw new BusinessException("无法识别流程状态[" + reviewStatus + "]");
        }
        boolean needSendNotice = false; // 标记是否需要发送通知
        boolean isApproved = false;     // 标记是否为通过状态（用于区分驳回）
        LocalDateTime now = LocalDateTime.now();
        switch (flowProcessStatusEnum) {
            case APPROVAL: {//申请已提交
                taskErrorReview.setTaskProcessId(processid);
                taskErrorReview.setProcessStatus(ErrorHandleStatus.CLZ.getCode());
                taskErrorReview.setTaskProcessStatus(reviewStatus);
                taskErrorReview.setReviewStatus(Objects.equals(type, 0) ? ReviewStatusEnum.COMPANY_ERROR.getCode() : ReviewStatusEnum.COMPANY_AGREE_SUPPORT.getCode());
                break;
            }
            case RETURN: {//申请驳回
                taskErrorReview.setTaskProcessStatus(reviewStatus);

                taskErrorReview.setReturnTime(now);
                taskErrorReview.setReviewTime(LocalDateTime.now());
                taskErrorReview.setReturnReason(reviewResult);
                taskErrorReview.setReviewResult(reviewResult);
                taskErrorReview.setRejectReason(reviewResult);
                String currentHandler = Objects.equals(type, 0) ? taskErrorReview.getCompanyName() : "腾讯地图";
                taskErrorReview.setCurrentHandler(currentHandler);
                taskErrorReview.setReviewStatus(Objects.equals(type, 0) ? ReviewStatusEnum.GOVERN_BACK_COMPANY.getCode() : ReviewStatusEnum.GOVERN_BACK_SUPPORT.getCode());
                taskErrorReviewLogService.addReviewLog(taskErrorReview, TaskErrorReviewLogTypeEnum.RETURN_GOVERN.getCode(), "政府端审批驳回", "政府");
                needSendNotice = true;
                break;
            }
            case COMPLETE: {//申请通过
                taskErrorReview.setTaskProcessStatus(reviewStatus);
                taskErrorReview.setProcessStatus(ErrorHandleStatus.YCL.getCode());
                taskErrorReview.setReviewTime(now);
                taskErrorReview.setReviewResult(reviewResult);
                taskErrorReview.setCurrentHandler(null);
                taskErrorReview.setReviewStatus(Objects.equals(type, 0) ? ReviewStatusEnum.GOVERN_AGREE_COMPANY.getCode() : ReviewStatusEnum.GOVERN_AGREE_SUPPORT.getCode());
                taskErrorReviewLogService.addReviewLog(taskErrorReview, TaskErrorReviewLogTypeEnum.COMPLETE_GOVERN.getCode(), "政府端审批通过", "政府");
                TaskErrorBase taskErrorBase = taskErrorBaseMapper.selectOne(Wrappers.lambdaQuery(TaskErrorBase.class).eq(true, TaskErrorBase::getId, taskErrorReview.getTaskErrorId()));
                taskErrorBase.setProcessStatus(ErrorHandleStatus.YCL.getDictCode());
                taskErrorBase.setStatus(EventStatus.NORMAL_NEW.getDictCode());
                taskErrorBase.setApprovalTime(now);
                taskErrorBaseMapper.updateById(taskErrorBase);
                //同步修改政府异常表的状态
                TaskErrorBaseAppealBody body = new TaskErrorBaseAppealBody();
                body.setDataId(String.valueOf(taskErrorBase.getId()));
                body.setProcessStatus(ErrorHandleStatus.YCL.getDictCode());
                body.setStatus(EventStatus.NORMAL_NEW.getDictCode());
                taskErrorBaseClient.syncUpdate(body);
                // 计算异常扣分
                TaskErrorReviewRes reviewRes = detailsById(taskErrorReview.getId());
                Long companyId;
                if (taskErrorReview.getReviewType() == FeedBackType.COMPANY.getCode()) {
                    companyId = taskErrorReview.getCompanyId();
                } else {
                    companyId = taskErrorReview.getServiceCompanyId();
                }
                log.info("开始计算企业异常扣分---------------");
                needSendNotice = true;
                isApproved = true;
                companyInfoGovApi.calculationErrorScore(reviewRes, companyId);
                break;
            }
            default: {
                throw new BusinessException("无法处理该流程状态");
            }
        }
        // 修改审查表数据
        taskErrorReview.setUpdateTime(now);
        int res = taskErrorReviewMapper.updateById(taskErrorReview);
        if (res > 0) {
            if (needSendNotice) {
                // 发送通知消息
                String title;
                String content;
                // 查询异常编号
                TaskErrorBase taskErrorBase = iTaskErrorBaseService.getById(taskErrorReview.getTaskErrorId());
                if (isApproved) {
                    title = "预警审查整改申请通过通知";
                    content = "您发起的异常整改，异常编码为【" + taskErrorBase.getExceptionCode() + "】已审批通过";
                } else {
                    title = "预警审查整改申请驳回通知";
                    content = "您发起的异常整改，异常编码为【" + taskErrorBase.getExceptionCode() + "】已审批驳回，驳回原因：" + reviewResult;
                }
                if (taskErrorReview.getReviewType() == FeedBackType.COMPANY.getCode()) {
                    noticeService.sendNoticeMessage(title, content, NoticeBusinessTypeEnum.REVIEW.getBusinessType());
                } else {
                    final AnnouncementNoticeReq noticeReq = getAnnouncementNoticeReq(isApproved, reviewResult, taskErrorBase.getExceptionCode(), taskErrorBase.getServiceCompanyId());
                    unitAnnouncementClient.receive(noticeReq);
                }

            }
        }

        return R.success();
    }

    private static AnnouncementNoticeReq getAnnouncementNoticeReq(Boolean companyReviewStatus, String companyResult, String reportCode, Long companyId) {
        String content;
        String title;
        if (companyReviewStatus) {
            content = "您发起的异常整改，异常编码为【" + reportCode + "】，审核已通过";
            title = "审查报告通过通知";
        } else {
            content = "您发起的异常整改，异常编码为【" + reportCode + "】，审核已驳回，驳回原因：" + companyResult;
            title = "审查报告退回通知";
        }
        AnnouncementNoticeReq noticeReq = new AnnouncementNoticeReq();
        noticeReq.setTitle(title);
        noticeReq.setCompanyId(companyId.toString());
        noticeReq.setContent(content);
        noticeReq.setBusinessType(NoticeBusinessTypeEnum.REVIEW.getBusinessType());
        return noticeReq;
    }

    @Override
    public boolean submitFlow(Integer type, Long reviewId, LoginUser loginUser) {
        boolean bRes = false;
        do {
            TaskErrorReviewRes item = detailsById(reviewId);
            if (null == item) break;
            log.debug("整改措施数据提交政府端审批:{}", reviewId);
            SubmitFlowReq submitFlowReq = new SubmitFlowReq();
            if (Objects.equals(type, 0))
                submitFlowReq.setBusinessType(FlowBusinessTypeEnum.QYTESKERROREVIEW.getBusinessType());
            else if (Objects.equals(type, 1))
                submitFlowReq.setBusinessType(FlowBusinessTypeEnum.HGTESKERROREVIEW.getBusinessType());

            submitFlowReq.setBusinessId(reviewId.toString());
            submitFlowReq.setSubmitUserId(loginUser.getUserId());
            // submitFlowReq.setProcessId(taskInfo.getTaskProcessId()); //暂时不填写
            log.debug("发起流程入参:{}", JSON.toJSONString(submitFlowReq));
            R<Long> longR = flowProcessClient.submitFlow(submitFlowReq);
            log.debug("发起流程出参:{}", JSON.toJSONString(longR));
            if (!longR.isSuccess()) {
                break;
            }
            log.debug("发起流程成功,processId:{}", longR.getData());
            bRes = true;
        } while (false);
        return bRes;
    }

    @Override
    public TaskErrorReview saveRecord(FeedbackReq feedbackReq) {
        TaskErrorReview review = new TaskErrorReview();
        LocalDateTime now = LocalDateTime.now();
        review.setCreateTime(now);
        review.setUpdateTime(now);
        review.setCreatorId(getUserId());
        review.setCreator(getUsername());
        review.setReportStatus(0);
        //企业类型
        review.setTaskErrorId(feedbackReq.getTaskErrorId().longValue());
        review.setCorrectiveMeasure(feedbackReq.getCorrectiveMeasure());
        review.setFileUrl(feedbackReq.getFileUrl());
        review.setReviewType(feedbackReq.getExceptionType());
        review.setTaskSonCode(feedbackReq.getTaskSonCode());
        review.setPriorityLevel(feedbackReq.getPriorityLevel());
        CompanyInfo companyInfo = iCompanyInfoService.getCompanyInfo();
        review.setCompanyId(companyInfo.getId());
        review.setCompanyName(companyInfo.getCompanyName());
        review.setErrorSource(review.getCompanyName());
        review.setAbnormalProblem(feedbackReq.getProblemDesc());
        review.setCurrentHandler(review.getCompanyName());
        if (Objects.equals(feedbackReq.getPriorityLevel(), 1)) {
            review.setProcessStatus(ErrorHandleStatus.CLZ.getCode());
            review.setReviewStatus(ReviewStatusEnum.COMPANY_ERROR.getCode());
        } else {
            review.setProcessStatus(ErrorHandleStatus.YCL.getCode());
            review.setReviewStatus(ReviewStatusEnum.COMPANY_END.getCode());
        }
        TaskErrorBase taskErrorBase = taskErrorBaseMapper.selectById(review.getTaskErrorId());
        review.setErrorSourceType(taskErrorBase.getErrorSourceType());
        taskErrorReviewMapper.insert(review);
        return review;
    }


    @Override
    public R<TaskErrorReview> problemFeedbackHg(FeedbackReq feedbackReq, LoginUser loginUser) {
        TaskErrorBase taskErrorBase = iTaskErrorBaseService.getById(feedbackReq.getTaskErrorId());
        if (Objects.isNull(taskErrorBase)) {
            return R.error("反馈数据不存在");
        }
        try {
            TaskErrorReview review = new TaskErrorReview();
            LocalDateTime now = LocalDateTime.now();
            review.setCreateTime(now);
            review.setUpdateTime(now);
            review.setCreatorId(getUserId());
            review.setCreator(getUsername());
            review.setProcessStatus(ErrorHandleStatus.WCL.getCode());
            review.setReportStatus(0);
            //企业类型
            review.setTaskErrorId(feedbackReq.getTaskErrorId().longValue());

            review.setCompanyId(taskErrorBase.getCompanyId());
            review.setCompanyName(taskErrorBase.getCompanyName());
            review.setServiceCompanyId(feedbackReq.getCompanyId());
            review.setServiceCompanyName(feedbackReq.getErrorSource());
            review.setAbnormalProblem(taskErrorBase.getTaskErrorText());
            review.setCurrentHandler(taskErrorBase.getCompanyName());
            if (feedbackReq.getExceptionType() == 2) {
                review.setFileName(feedbackReq.getFileName());
                review.setFileUrl(feedbackReq.getFileUrl());
                review.setCorrectiveMeasure(feedbackReq.getCorrectiveMeasure());
                review.setProcessStatus(ErrorHandleStatus.WCL.getCode());
                review.setReviewStatus(ReviewStatusEnum.SUPPORT_ERROR.getCode());
                review.setReviewType(feedbackReq.getExceptionType());
            } else {
                // 合规端拒绝认领填写原因
                review.setRejectReason(feedbackReq.getRejectReason());
                review.setProcessStatus(ErrorHandleStatus.WCL.getCode());
                review.setReviewStatus(ReviewStatusEnum.SUPPORT_TO_COMPANY.getCode());
            }
            review.setProblemReason(taskErrorBase.getProblemDesc());
            if (Objects.nonNull(taskErrorBase.getPriorityLevel())) {
                review.setPriorityLevel(taskErrorBase.getPriorityLevel());
            }
            review.setTaskSonCode(taskErrorBase.getTaskSonCode());

            review.setErrorSource(feedbackReq.getErrorSource());
            review.setErrorSourceType(taskErrorBase.getErrorSourceType());
            taskErrorReviewMapper.insert(review);

            // 更新异常表处理状态
            TaskErrorBase taskErrorBaseNew = new TaskErrorBase();
            taskErrorBaseNew.setId(taskErrorBase.getId());
            taskErrorBaseNew.setProcessStatus(ErrorHandleStatus.CLZ_YJ.getDictCode());
            iTaskErrorBaseService.saveOrUpdate(taskErrorBaseNew);
            Integer logType = 0;
            String remarks = "";
            if (feedbackReq.getExceptionType() == FeedBackType.COMPANY.getCode()) {
                logType = TaskErrorReviewLogTypeEnum.RETURN_SUPPORT_UNIT.getCode();
                remarks = "合规不同意认领，驳回";
            } else if (feedbackReq.getExceptionType() == FeedBackType.SUPPORT_UNIT.getCode()) {
                logType = TaskErrorReviewLogTypeEnum.CLAIM_SUPPORT_UNIT.getCode();
                remarks = "合规认领并提交整改";
            }
            taskErrorReviewLogService.addReviewLog(review, logType, remarks, feedbackReq.getErrorSource());
            return R.success(review);
        } catch (Exception e) {
            return R.error("反馈失败");
        }
    }

    @Override
    public Long updateByTaskErrorId(Integer id, String source) {
        TaskErrorReview taskErrorReview = taskErrorReviewMapper.selectById(id);
        if (Objects.nonNull(taskErrorReview)) {
            if (Strings.isBlank(source)) {
                taskErrorReview.setReviewStatus(ReviewStatusEnum.COMPANY_APPEAL.getCode());
                taskErrorBaseMapper.updateIsFeedBack(taskErrorReview.getTaskErrorId());
            } else {
                taskErrorReview.setReviewStatus(ReviewStatusEnum.SUPPORT_APPEAL.getCode());
            }
            taskErrorReview.setProcessStatus(ErrorHandleStatus.YSS.getCode());
            taskErrorReview.setUpdateTime(LocalDateTime.now());
            taskErrorReviewMapper.updateById(taskErrorReview);
            return taskErrorReview.getTaskErrorId();
        }
        return null;
    }

    @Override
    public List<TaskErrReviewRes> selectTaskErrList(TaskErrReviewReq taskErrorReviewReq) {
        List<TaskErrorReview> list = taskErrorReviewMapper.selectList(
                Wrappers.lambdaQuery(TaskErrReviewConverter.INSTANCE.reqToEntity(taskErrorReviewReq))
        );

        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }

        List<TaskErrReviewRes> resList = TaskErrReviewConverter.INSTANCE.entitiesToResList(list);

        // 批量获取关联数据，避免多次查询
        List<Long> ids = resList.stream()
                .map(TaskErrReviewRes::getTaskErrorId)
                .collect(Collectors.toList());

        if (!ids.isEmpty()) {
            Map<Long, EventListVo> eventMap = getTaskErrorBase(ids).stream()
                    .collect(Collectors.toMap(EventListVo::getId, Function.identity()));

            // 使用 Map 进行高效查找
            resList.forEach(data -> {
                EventListVo eventVo = eventMap.get(data.getTaskErrorId());
                if (eventVo != null) {
                    BeanUtils.copyProperties(eventVo, data);
                }
            });
        }

        return resList;
    }

    @Override
    public TaskErrorReview submitImprovementPlan(TaskErrorReview taskErrorReview) {
        TaskErrorReview review = taskErrorReviewMapper.selectById(taskErrorReview.getId());
        //新增或修改 异常类型字段
        TaskErrorBase taskErrorBase = taskErrorBaseMapper.selectById(review.getTaskErrorId());
        review.setCorrectiveMeasure(taskErrorReview.getCorrectiveMeasure());
        review.setFileUrl(taskErrorReview.getFileUrl());
        LocalDateTime now = LocalDateTime.now();
        review.setUpdateTime(now);
        review.setReviewType(1);
        CompanyInfo companyInfo = iCompanyInfoService.getCompanyInfo();
        taskErrorBase.setExceptionCategory(ExceptionCategory.QYWT.getDictCode());
        if (Objects.equals(review.getPriorityLevel(), 1)) {
            review.setCurrentHandler("政府");
            review.setProcessStatus(ErrorHandleStatus.ZGZ.getCode());
            review.setReviewStatus(ReviewStatusEnum.COMPANY_ERROR.getCode());
            AnnouncementNoticeReq announcementNoticeReq = getAnnouncementNoticeReq(now, review, taskErrorBase);
            noticeGovClient.noticeGovernment(announcementNoticeReq);
        } else {
            review.setCurrentHandler(companyInfo.getCompanyName());
            review.setProcessStatus(ErrorHandleStatus.YCL.getCode());
            taskErrorBase.setProcessStatus(ErrorHandleStatus.YCL.getDictCode());
            taskErrorBase.setApprovalTime(now);
            taskErrorBase.setStatus(EventStatus.NORMAL_NEW.getCode());
            review.setReviewStatus(ReviewStatusEnum.COMPANY_END.getCode());
            review.setReviewTime(now);
            taskErrorBaseMapper.updateById(taskErrorBase);
            //同步政府端异常表状态
            TaskErrorBaseAppealBody body = new TaskErrorBaseAppealBody();
            body.setDataId(String.valueOf(taskErrorBase.getId()));
            body.setProcessStatus(ErrorHandleStatus.YCL.getDictCode());
            body.setStatus(EventStatus.NORMAL_NEW.getDictCode());
            taskErrorBaseClient.syncUpdate(body);
        }
        taskErrorReviewLogService.addReviewLog(review, TaskErrorReviewLogTypeEnum.CORRECTIVE_COMPANY.getCode(), "企业提交整改", companyInfo.getCompanyName());
        taskErrorReviewMapper.updateById(review);

        // 低风险、中风险整改直接扣分
        if (!Objects.equals(review.getPriorityLevel(), 1)) {
            // 计算异常扣分
            TaskErrorReviewRes reviewRes = detailsById(taskErrorReview.getId());
            Long companyId;
            if (taskErrorReview.getReviewType() == FeedBackType.COMPANY.getCode()) {
                companyId = taskErrorReview.getCompanyId();
            } else {
                companyId = taskErrorReview.getServiceCompanyId();
            }
            log.info("开始计算企业异常扣分---------------");
            companyInfoGovApi.calculationErrorScore(reviewRes, companyId);
        }

        return review;
    }

    //添加通知
    @Override
    public AnnouncementNoticeReq getAnnouncementNoticeReq(LocalDateTime now, TaskErrorReview review, TaskErrorBase taskErrorBase) {
        AnnouncementNoticeReq announcementNoticeReq = new AnnouncementNoticeReq();
        announcementNoticeReq.setType(2);
        announcementNoticeReq.setTitle("整改通知");
        announcementNoticeReq.setPublishTime(now);
        announcementNoticeReq.setContent("来自" + review.getCompanyName() + "的高风险识别, 任务编号:" + taskErrorBase.getTaskCode()
                + ", 异常编号:" + taskErrorBase.getExceptionCode()
                + ", 异常信息:" + taskErrorBase.getTaskErrorText()
                + ", 整改措施:" + review.getCorrectiveMeasure());
        return announcementNoticeReq;
    }

    @Override
    public List<TaskErrorReviewVo> queryList(TaskErrorReviewReq reviewReq) {
        return taskErrorReviewMapper.queryList(reviewReq);
    }

    @Override
    public void submitImprovementPlanWithFlow(TaskErrorReview taskErrorReview, LoginUser loginUser) {
        // 提交整措施
        TaskErrorReview result = submitImprovementPlan(taskErrorReview);

        // 如果不是最高优先级，直接返回成功
        if (!Objects.equals(result.getPriorityLevel(), 1)) {
            return;
        }

        // 最高优先级需要推送到政府端
        if (taskErrorReview.getId() == null) {
            return;
        }

        submitFlow(0, taskErrorReview.getId(), loginUser);
    }

    @Override
    public void approvalPlan(Integer id, Integer agree, String reason, LoginUser loginUser) {
        TaskErrorReview review = this.getById(id);
        if (Objects.isNull(review)) {
            return;
        }
        TaskErrorBase taskErrorBase = iTaskErrorBaseService.getById(review.getTaskErrorId());
        CompanyInfo companyInfo = iCompanyInfoService.getCompanyInfo();
        if (Objects.equals(agree, 1)) {
            LocalDateTime now = LocalDateTime.now();
            if (!Objects.equals(review.getPriorityLevel(), 1)) {
                review.setReviewStatus(ReviewStatusEnum.SUPPORT_END.getCode());
                review.setProcessStatus(ErrorHandleStatus.YCL.getCode());
                review.setCurrentHandler(companyInfo.getCompanyName());
                review.setReviewTime(now);
                taskErrorBase.setProcessStatus(ErrorHandleStatus.YCL.getDictCode());
                taskErrorBase.setApprovalTime(now);
                taskErrorBase.setStatus(EventStatus.NORMAL_NEW.getCode());
                iTaskErrorBaseService.update(taskErrorBase);
                TaskErrorBaseAppealBody body = new TaskErrorBaseAppealBody();
                body.setDataId(String.valueOf(taskErrorBase.getId()));
                body.setProcessStatus(ErrorHandleStatus.YCL.getDictCode());
                body.setStatus(EventStatus.NORMAL_NEW.getDictCode());
                taskErrorBaseClient.syncUpdate(body);
            } else {
                review.setReviewStatus(ReviewStatusEnum.COMPANY_AGREE_SUPPORT.getCode());
                review.setCurrentHandler("政府");
                AnnouncementNoticeReq announcementNoticeReq = this.getAnnouncementNoticeReq(now, review, taskErrorBase);
                noticeGovClient.noticeGovernment(announcementNoticeReq);
            }
        } else {
            review.setCurrentHandler(review.getServiceCompanyName());
            review.setReviewStatus(ReviewStatusEnum.COMPANY_BACK_SUPPORT.getCode());
            review.setRejectReason(reason);
        }

        review.setUpdateTime(LocalDateTime.now());
        // 添加日志
        review.setReviewResult(reason);
        this.update(review);
        taskErrorReviewLogService.addReviewLog(review, Objects.equals(agree, 1) ? TaskErrorReviewLogTypeEnum.COMPANY_AGREE_SUPPORT.getCode() : TaskErrorReviewLogTypeEnum.COMPANY_RETURN_SUPPORT.getCode(), Objects.equals(agree, 1) ? "企业端同意" : "企业端驳回", companyInfo.getCompanyName());
        if (!Objects.equals(review.getPriorityLevel(), 1)) {
            return;
        }
        //发起流程结果
        if (null != review.getId() && Objects.equals(agree, 1)) {
            this.submitFlow(1, review.getId(), loginUser);
        }
    }

    @Override
    public void approvalReview(Integer id, Integer agree, String reason) {
        TaskErrorReview review = this.getById(id);
        if (Objects.isNull(review)) {
            return;
        }
        review.setRejectReason(reason);
        review.setReviewStatus(ReviewStatusEnum.COMPANY_TO_SUPPORT.getCode());
        CompanyInfo companyInfo = iCompanyInfoService.getCompanyInfo();
        review.setCurrentHandler(review.getServiceCompanyName());
        review.setErrorSource(companyInfo.getCompanyName());
        review.setUpdateTime(LocalDateTime.now());
        this.update(review);
        taskErrorReviewLogService.addReviewLog(review, TaskErrorReviewLogTypeEnum.RETURN_COMPANY.getCode(), "企业端退回", companyInfo.getCompanyName());

    }

    // copy 审查日志类 到 TaskErrorReviewLogRes
    private TaskErrorReviewLogRes convertToReviewLogRes(TaskErrorReviewLog log) {
        TaskErrorReviewLogRes logRes = new TaskErrorReviewLogRes();
        BeanUtils.copyProperties(log, logRes);
        return logRes;
    }

    // 提取转换方法，提高代码可读性和可维护性
    private TaskErrReviewRes convertToRes(TaskErrorReview errorReview) {
        TaskErrReviewRes res = new TaskErrReviewRes();
        BeanUtils.copyProperties(errorReview, res);
        return res;
    }


    /**
     * 构建查询参数
     *
     * @param taskErrorReview
     * @return
     */
    private LambdaQueryWrapper<TaskErrorReview> getQW(TaskErrorReview taskErrorReview) {
        if (taskErrorReview == null) {
            taskErrorReview = new TaskErrorReview();
        }
        return Wrappers.lambdaQuery(TaskErrorReview.class)
                .eq(taskErrorReview.getId() != null, TaskErrorReview::getId, taskErrorReview.getId())
                .eq(TaskErrorReview::getIsDel, DeleteStatus.ACTIVE.getCode())
                .eq(taskErrorReview.getCompanyId() != null, TaskErrorReview::getCompanyId, taskErrorReview.getCompanyId())
                .eq(taskErrorReview.getReviewResult() != null, TaskErrorReview::getReviewResult, taskErrorReview.getReviewResult())
                .eq(taskErrorReview.getReviewType() != null, TaskErrorReview::getReviewType, taskErrorReview.getReviewType())
                .eq(taskErrorReview.getRiskLevel() != null, TaskErrorReview::getRiskLevel, taskErrorReview.getRiskLevel())
                .orderByDesc(TaskErrorReview::getId);
    }
}