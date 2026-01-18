package io.boot.fast.services.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.government.model.req.SubmitFlowReq;
import io.boot.fast.api.government.model.req.TaskErrReviewReq;
import io.boot.fast.api.government.model.res.TaskErrReviewRes;
import io.boot.fast.api.government.model.res.TaskErrorReviewLogRes;
import io.boot.fast.api.government.model.res.TaskErrorReviewRes;
import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.ErrorHandleStatus;
import io.boot.fast.common.enums.FlowBusinessTypeEnum;
import io.boot.fast.common.enums.FlowProcessStatusEnum;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.dao.domain.dto.EventListParam;
import io.boot.fast.dao.domain.dto.FeedbackReq;
import io.boot.fast.dao.domain.dto.TaskErrorReviewReq;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.entity.TaskErrorReview;
import io.boot.fast.dao.domain.entity.TaskErrorReviewLog;
import io.boot.fast.dao.domain.vo.TaskErrorReviewVo;
import io.boot.fast.dao.domain.vo.event.EventListVo;
import io.boot.fast.dao.mapper.TaskErrorReviewLogMapper;
import io.boot.fast.dao.mapper.TaskErrorReviewMapper;
import io.boot.fast.services.facade.UnitEventFacade;
import io.boot.fast.services.domain.converter.TaskErrReviewConverter;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.feign.client.FlowProcessClient;
import io.boot.fast.services.helper.DictHelper;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.ITaskErrorReviewLogService;
import io.boot.fast.services.service.ITaskErrorReviewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

    private final UnitEventFacade eventFacade;
    private final FlowProcessClient flowProcessClient;
    private final TaskErrorReviewMapper taskErrorReviewMapper;
    private final ITaskErrorReviewLogService taskErrorReviewLogService;
    private final TaskErrorReviewLogMapper taskErrorReviewLogMapper;

    @Autowired
    private ICompanyInfoService iCompanyInfoService;

    @Override
    public List<TaskErrorReviewRes> selectList(TaskErrorReviewRes taskErrorReview) {
        TaskErrorReviewReq reviewReq = new TaskErrorReviewReq();
        BeanUtils.copyProperties(taskErrorReview, reviewReq);
        List<TaskErrorReviewVo> taskErrorReviewVos = taskErrorReviewMapper.queryList(reviewReq);
        Map<String, String> taskTypeMap = DictHelper.getDictMap(DictTypeConstants.TASK_TYPE);
        Map<String, String> businessTypeMap = DictHelper.getDictMap(DictTypeConstants.BUSINESS_TYPE);
        Map<String, String> dataTypeMap = DictHelper.getDictMap(DictTypeConstants.TASK_FILE_TYPE);
        List<TaskErrorReviewRes> resList = new ArrayList<>();
        taskErrorReviewVos.forEach(obj -> {
            TaskErrorReviewRes res = new TaskErrorReviewRes();
            BeanUtils.copyProperties(obj, res);
            res.setDataTypeText(taskTypeMap.get(obj.getTaskType()));
            res.setBusinessTypeText(businessTypeMap.get(obj.getBusinessType()));
            res.setDataTypeText(dataTypeMap.get(obj.getDataType()));
            if(Objects.nonNull(obj.getErrorCode())){
                String errorTypeCode = Arrays.stream(obj.getErrorCode().split(",")).map(x -> x.substring(0, 2)).collect(Collectors.joining(","));
                res.setErrorTypeCodeText(DictHelper.getDictLabel(DictTypeConstants.TASK_LOG_ERROR_TYPE, errorTypeCode));
            }
            resList.add(res);
        });
        return resList;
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
            TaskErrorReview errorReview = taskErrorReviewMapper.selectById(id);
            if (errorReview == null) {
                return reviewRes; // 或者根据业务需求返回其他值
            }
            BeanUtils.copyProperties(errorReview, reviewRes);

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
    public R<TaskErrorReviewRes> insert(TaskErrorReview review) {
        review.setCreateTime(LocalDateTime.now());
        review.setCreatorId(getUserId());
        review.setCreator(getUsername());
        review.setProcessStatus(ErrorHandleStatus.CLZ.getCode());
        review.setReportStatus(0);
        CompanyInfo companyInfo = iCompanyInfoService.getCompanyInfo();
        review.setCompanyId(companyInfo.getId());
        review.setCompanyName(companyInfo.getCompanyName());
        int i = taskErrorReviewMapper.insert(review);
        if (i > 0) {
            return R.success();
        } else {
            return R.error("插入失败");
        }
    }

    @Override
    public R<TaskErrorReview> update(TaskErrorReview taskErrorReview) {
        int i = taskErrorReviewMapper.updateById(taskErrorReview);
        if (i > 0) {
            return R.success();
        } else {
            return R.error("更新失败");
        }
    }

    @Override
    public R<Void> deleteByIds(Long[] ids) {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id不能为空");
        }
        int i = taskErrorReviewMapper.deleteBatchIds(Arrays.asList(ids));
        if (i > 0) {
            return R.success();
        } else {
            return R.error("删除失败");
        }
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
        switch (flowProcessStatusEnum) {
            case APPROVAL: {//申请已提交
                taskErrorReview.setTaskProcessId(processid);
                taskErrorReview.setProcessStatus(ErrorHandleStatus.CLZ.getCode());
                taskErrorReview.setTaskProcessStatus(reviewStatus);
                break;
            }
            case RETURN: {//申请驳回
                taskErrorReview.setTaskProcessStatus(reviewStatus);
                taskErrorReview.setReturnTime(LocalDateTime.now());
                taskErrorReview.setReviewTime(LocalDateTime.now());
                taskErrorReview.setReturnReason(reviewResult);
                taskErrorReview.setReviewResult(reviewResult);
                break;
            }
            case COMPLETE: {//申请通过
                taskErrorReview.setTaskProcessStatus(reviewStatus);
                taskErrorReview.setProcessStatus(ErrorHandleStatus.YCL.getCode());
                taskErrorReview.setReviewTime(LocalDateTime.now());
                taskErrorReview.setReviewResult(reviewResult);
                break;
            }
            default: {
                throw new BusinessException("无法处理该流程状态");
            }
        }
        // 修改审查表数据
        taskErrorReviewMapper.updateById(taskErrorReview);
        return R.success();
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
            else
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
    public void saveRecord(FeedbackReq feedbackReq) {
        TaskErrorReview review = new TaskErrorReview();
        review.setCreateTime(LocalDateTime.now());
        review.setCreatorId(getUserId());
        review.setCreator(getUsername());
        review.setProcessStatus(ErrorHandleStatus.WCL.getCode());
        review.setReportStatus(0);
        //企业类型
        review.setReviewType(1);
        review.setErrorSource(review.getCompanyName());
        CompanyInfo companyInfo = iCompanyInfoService.getCompanyInfo();
        review.setCompanyId(companyInfo.getId());
        review.setCompanyName(companyInfo.getCompanyName());
        taskErrorReviewMapper.insert(review);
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
    public R<Boolean> eventAnalysis(Long id, String problemReason, LoginUser localuser){
        if (id == null) {
            return R.error("ID不能为空");
        }
        TaskErrorReview review = taskErrorReviewMapper.selectById(id);
        if (review == null) {
            return R.error("数据不存在");
        }
        // 更新 信息
        review.setProblemReason(problemReason);
        review.setReviewType(2);
        review.setReviewStatus(1);
        review.setProcessStatus(ErrorHandleStatus.CLZ.getCode());
        int i = taskErrorReviewMapper.updateById(review);
        if (i >0) {
            // 插入日志
            taskErrorReviewLogService.addReviewLog(review, 3, "企业不同意认领日志");
            return R.success();
        } else {
            return R.error("更新失败");
        }

    }

    @Override
    public void submitImprovementPlan(TaskErrorReview taskErrorReview) {
        TaskErrorReview review = taskErrorReviewMapper.selectById(taskErrorReview.getId());
        review.setProcessStatus(ErrorHandleStatus.ZGZ.getCode());
        taskErrorReview.setUpdateTime(LocalDateTime.now());
        taskErrorReview.setErrorSource(taskErrorReview.getCompanyName());
        taskErrorReviewMapper.updateById(review);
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

    @Override
    public void addReviewLog(TaskErrorReview taskErrorReview, int LogType, String remarks) {
        TaskErrorReviewLog reviewLog = new TaskErrorReviewLog();
        reviewLog.setTaskErrorReviewId(taskErrorReview.getId());
        reviewLog.setReviewResult(taskErrorReview.getReviewResult());
        reviewLog.setCorrectiveMeasure(taskErrorReview.getCorrectiveMeasure());
        reviewLog.setReviewStatus(taskErrorReview.getReviewStatus());
        reviewLog.setCompanyId(taskErrorReview.getCompanyId());
        reviewLog.setReviewType(taskErrorReview.getReviewType());
        reviewLog.setFileUrl(taskErrorReview.getFileUrl());
        reviewLog.setFileName(taskErrorReview.getFileName());
        reviewLog.setLogType(LogType);
        reviewLog.setRemarks(remarks);
        reviewLog.setCreateTime(LocalDateTime.now());
        reviewLog.setUpdateTime(LocalDateTime.now());
        taskErrorReviewLogMapper.insert(reviewLog);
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
                .eq(taskErrorReview.getCompanyId() != null, TaskErrorReview::getCompanyId, taskErrorReview.getCompanyId())
                .eq(taskErrorReview.getReviewResult() != null, TaskErrorReview::getReviewResult, taskErrorReview.getReviewResult())
                .eq(taskErrorReview.getReviewType() != null, TaskErrorReview::getReviewType, taskErrorReview.getReviewType())
                .eq(taskErrorReview.getRiskLevel() != null, TaskErrorReview::getRiskLevel, taskErrorReview.getRiskLevel())
                .orderByDesc(TaskErrorReview::getId);
    }
}