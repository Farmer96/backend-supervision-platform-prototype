package io.boot.fast.web.controller.business;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.boot.fast.api.company.model.EventTaskErrorBody;
import io.boot.fast.api.government.TaskErrorBaseApi;
import io.boot.fast.api.government.model.TaskErrorBaseAppealBody;
import io.boot.fast.api.government.model.req.FeedbackReq;
import io.boot.fast.api.government.model.res.CompanyListRes;
import io.boot.fast.api.government.model.res.TaskErrorBaseRes;
import io.boot.fast.api.government.model.res.TaskErrorReviewLogRes;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageRequest;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.*;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.dto.SupervisionListParam;
import io.boot.fast.dao.domain.entity.*;
import io.boot.fast.dao.domain.vo.EventTaskErrorVo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.domain.vo.event.EvenDetailVo;
import io.boot.fast.services.domain.vo.supervision.ListSupervisionVo;
import io.boot.fast.services.facade.EventFacade;
import io.boot.fast.services.feign.client.CompanyInfoClient;
import io.boot.fast.services.feign.client.TaskErrorBaseClient;
import io.boot.fast.services.handler.TaskErrBaseSupHandler;
import io.boot.fast.services.service.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@Api(tags = "异常数据表")
@RequestMapping("/business/taskErrorBase")
@RequiredArgsConstructor
public class TaskErrorBaseController extends BaseController implements TaskErrorBaseApi {
    @Resource
    private ITaskErrorBaseService iTaskErrorBaseService;
    @Resource
    private TaskErrorBaseClient taskErrorBaseClient;
    @Resource
    private ITaskErrorReviewService taskErrorReviewService;
    @Resource
    private ITaskErrorReviewLogService taskErrorReviewLogService;
    @Resource
    private TaskErrBaseSupHandler taskErrBaseSupHandler;
    @Resource
    private CompanyInfoClient companyInfoClient;
    @Resource
    private ICompanyInfoService companyInfoService;

    @Resource
    private ITaskInfoService iTaskInfoService;

    @Resource
    private EventFacade eventFacade;
    @Resource
    private ITaskErrorInfoService iTaskErrorInfoService;

    /**
     * 异常数据表列表
     *
     * @return
     */
    @GetMapping("/selectList")
    @ApiOperation("异常数据表列表接口")
    public R<PageResult<TaskErrorBaseRes>> selectList(TaskErrorBaseRes taskErrorBase) {
        PageRequest pageRequest = new PageRequest();
        pageRequest.setPageSize(taskErrorBase.getPageSize());
        pageRequest.setPageNum(taskErrorBase.getPageNum());
        startPage(pageRequest);
        return iTaskErrorBaseService.selectList(taskErrorBase);
    }


    /**
     * 异常数据表列表查询无任务的数据
     *
     * @return
     */
    @GetMapping("/listWithoutTaskCode")
    @ApiOperation("异常数据表列表查询无任务的数据")
    public R<PageResult<ListSupervisionVo>> listWithoutTaskCode(SupervisionListParam param) {
        PageRequest pageRequest = new PageRequest();
        pageRequest.setPageSize(param.getPageSize());
        pageRequest.setPageNum(param.getPageNum());
        startPage(pageRequest);
        return R.success(iTaskErrorBaseService.listWithoutTaskCode(param));
    }

    /**
     * 异常数据表列表
     *
     * @return
     */
    @PostMapping("/selectListRes")
    @ApiOperation("异常数据表列表接口 内部使用")
    public R<PageResult<TaskErrorBaseRes>> selectListRes(@RequestBody TaskErrorBaseRes taskErrorBase) {
        PageRequest pageRequest = new PageRequest();
        pageRequest.setPageSize(taskErrorBase.getPageSize());
        pageRequest.setPageNum(taskErrorBase.getPageNum());
        startPage(pageRequest);
        return iTaskErrorBaseService.selectList(taskErrorBase);
    }

    @Override
    @PostMapping("/getUserProblems")
    public R<Object> getUserProblems(TaskErrorBaseRes taskErrorBaseRes) {
        return R.success(taskErrBaseSupHandler.buildTaskErrorEventResList(taskErrorBaseRes));
    }

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    @Override
    @GetMapping("/detailsById")
    @ApiOperation("通过id查询详细信息")
    public R<TaskErrorBaseRes> detailsById(@RequestParam("id") Long id) {
        TaskErrorBase base = iTaskErrorBaseService.detailsById(id);
        TaskErrorBaseRes res = new TaskErrorBaseRes();
        BeanUtils.copyProperties(base, res);
        TaskInfo taskInfo = iTaskInfoService.getOne(Wrappers.lambdaQuery(TaskInfo.class).eq(TaskInfo::getTaskCode, res.getTaskCode()));
        if (Objects.nonNull(taskInfo)) {
            res.setTaskType(taskInfo.getTaskType().toString());
        }
        //查询异常详情
        EvenDetailVo detailVo = eventFacade.detailEvent(id);
        BeanUtils.copyProperties(detailVo, res);
        // 查询审批日志
        List<TaskErrorReviewLogRes> logResList = taskErrorReviewLogService.selectListRes(id);
        res.setAppealLogResList(logResList);
        return R.success(res);
    }

    /**
     * 通过id查询审批日志列表
     *
     * @param id 主键ID
     * @return
     */
    @Override
    @GetMapping("/getLogListById")
    @ApiOperation("通过id查询审批日志列表")
    public R<List<TaskErrorReviewLogRes>> getLogListById(@RequestParam("id") Long id) {
        return R.success(taskErrorReviewLogService.selectListRes(id));
    }

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    @Log(title = "异常数据表", businessType = OperateType.DELETE)
    @ApiOperation("批量删除数据")
    @DeleteMapping("/{ids}")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        return iTaskErrorBaseService.deleteByIds(ids);
    }

    /**
     * 新增接口
     *
     * @param taskErrorBase 新增数据
     * @return 结果
     */
    @Log(title = "异常数据表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口")
    @PostMapping("/insert")
    public R<TaskErrorBase> insert(@RequestBody @Validated({InsertGroup.class}) TaskErrorBase taskErrorBase) {
        LoginUser loginUser = getLoginUser();
        return iTaskErrorBaseService.insert(taskErrorBase, loginUser);
    }

    /**
     * 修改接口
     *
     * @param taskErrorBase 修改数据
     * @return 结果
     */
    @Log(title = "异常数据表", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/update")
    public R<TaskErrorBase> update(@RequestBody @Validated({UpdateGroup.class}) TaskErrorBase taskErrorBase) {
        taskErrorBase.setUpdateTime(LocalDateTime.now());
        taskErrorBase.setUpdaterId(getUserId());
        taskErrorBase.setUpdater(getUsername());
        return iTaskErrorBaseService.update(taskErrorBase);
    }

    @Override
    @PostMapping("/appeal")
    @ApiOperation("异常申诉")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "日志id", dataTypeClass = Long.class, paramType = "query"),
            @ApiImplicitParam(name = "appealDesc", value = "申诉描述", dataTypeClass = String.class, paramType = "query"),
    })
    public R<Boolean> appealEvent(@RequestParam("id") Long id, @RequestParam("appealDesc") String appealDesc, @RequestParam(value = "attach", required = false) String attach, @RequestParam("source") String source) {
        TaskErrorBase taskErrorBase = iTaskErrorBaseService.getById(id);
        if (Objects.isNull(taskErrorBase)) {
            throw new BusinessException("日志不存在");
        }
        if (EventAppealStatus.SUBMIT.getCode().equals(taskErrorBase.getAppealStatus())) {
            throw new BusinessException("日志已提交申诉");
        }
        if (EventAppealStatus.SUCCEED.getCode().equals(taskErrorBase.getAppealStatus())) {
            throw new BusinessException("日志已申诉");
        }
        R<Boolean> appeal = taskErrorBaseClient.appeal(
                new TaskErrorBaseAppealBody(id.toString(), appealDesc, attach, taskErrorBase.getTaskSonCode()));
        if (appeal.isSuccess()) {
            taskErrorBase.setAppealDesc(appealDesc);
            taskErrorBase.setAttach(attach);
            taskErrorBase.setAppealTime(LocalDateTime.now());
            taskErrorBase.setProcessStatus(ErrorHandleStatus.CLZ.getDictCode());
            taskErrorBase.setAppealStatus(EventAppealStatus.SUBMIT.getCode());
            iTaskErrorBaseService.updateById(taskErrorBase);

            // 查询预警审查数据是否存在
            TaskErrorReview taskErrorReview = taskErrorReviewService.detailsByTaskErrorId(id);
            if (taskErrorReview != null) {
                // 修改预警审查为已申诉
                taskErrorReview.setProcessStatus(ErrorHandleStatus.YSS.getCode());
                taskErrorReviewService.updateById(taskErrorReview);
            }

            //记录日志
            TaskErrorReviewLog log = new TaskErrorReviewLog();
            log.setTaskErrorId(taskErrorBase.getId());
            log.setCompanyId(taskErrorBase.getCompanyId());
            log.setCompanyName(taskErrorBase.getCompanyName());
            log.setFileUrl(attach);
            log.setLogType(TaskErrorReviewLogTypeEnum.APPEAL_SUPPORT_UNIT.getCode());
            log.setCorrectiveMeasure(appealDesc);
            log.setRouteNode(source);
            log.setRemarks("合规发起申诉");
            log.setCreateTime(LocalDateTime.now());
            taskErrorReviewLogService.save(log);

            return R.success();
        }
        return R.error("申诉失败");
    }

    @PostMapping("/problemFeedback")
    @ApiOperation("问题反馈")
    public R<?> problemFeedback(@RequestBody FeedbackReq feedbackReq) {
        TaskErrorBase taskErrorBase = iTaskErrorBaseService.getById(feedbackReq.getTaskErrorId());
        if (Objects.isNull(taskErrorBase)) {
            return R.error("反馈失败");
        }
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
        try {
            feedbackReq.setServiceCompanyName(companyListRes.getCompanyName());
            taskErrorBase.setAppealStatus(EventAppealStatus.WAITING.getDictCode());
            taskErrorBase.setFeedbackTime(LocalDateTime.now());
            iTaskErrorBaseService.updateByFeedback(taskErrorBase, feedbackReq);
            logType = TaskErrorReviewLogTypeEnum.CLAIM_COMPANY.getCode();
            remarks = "企业反馈合规问题";
            log.setReviewType(2);
            if (Objects.equals(feedbackReq.getExceptionType(), 1)) {
                feedbackReq.setTaskSonCode(taskErrorBase.getTaskSonCode());
                feedbackReq.setProblemDesc(taskErrorBase.getTaskErrorText());
                TaskErrorReview taskErrorReview = taskErrorReviewService.saveRecord(feedbackReq);
                return R.success(taskErrorReview.getId());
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
                taskErrorReviewLogService.save(log);
            }
        } catch (Exception e) {
            return R.error("反馈失败");
        }
        return R.success("已推送到合规端");
    }

    @PostMapping("/problemFeedbackIds")
    @ApiOperation("批量问题反馈")
    public R<?> problemFeedbackIds(@RequestBody FeedbackReq feedbackReq) {
        LoginUser loginUser = getLoginUser();
        List<Integer> taskErrorIds = feedbackReq.getTaskErrorIds();
        if (CollectionUtils.isEmpty(taskErrorIds)) {
            return R.error("请选择数据");
        }

        // 1. 获取所有选中任务的详情
        List<Long> ids = taskErrorIds.stream().map(Integer::longValue).collect(Collectors.toList());
        List<TaskErrorBase> taskList = iTaskErrorBaseService.list(Wrappers.lambdaQuery(TaskErrorBase.class)
                .in(TaskErrorBase::getId, ids));

        if (CollectionUtils.isEmpty(taskList)) {
            return R.error("未找到有效的任务数据");
        }

        // 2. 根据 exceptionType 确定校验源和文案
        Integer type = feedbackReq.getExceptionType();
        Set<String> validErrorSet;
        String exceptionSource; // 异常来源：服务商/企业
        String actionType;      // 操作类型：整改/反馈

        if (Objects.equals(type, 1)) {
            // exceptionType = 1 -> 问题整改 -> 校验 Car 库
            exceptionSource = "服务商";
            actionType = "整改";
            validErrorSet = iTaskErrorInfoService.list(Wrappers.lambdaQuery(TaskErrorInfo.class)
                            .eq(TaskErrorInfo::getCompanyType, "car")
                            .select(TaskErrorInfo::getTaskErrorCode))
                    .stream().map(TaskErrorInfo::getTaskErrorCode).collect(Collectors.toSet());
        } else {
            // exceptionType = 2 (或其他) -> 问题反馈 -> 校验 Compliance 库
            exceptionSource = "企业";
            actionType = "反馈";
            validErrorSet = iTaskErrorInfoService.list(Wrappers.lambdaQuery(TaskErrorInfo.class)
                            .eq(TaskErrorInfo::getCompanyType, "compliance")
                            .select(TaskErrorInfo::getTaskErrorCode))
                    .stream().map(TaskErrorInfo::getTaskErrorCode).collect(Collectors.toSet());
        }

        // 3. 遍历处理
        List<String> failedTaskCodes = new ArrayList<>(); // 存储校验失败的任务编号
        int successCount = 0;

        for (TaskErrorBase task : taskList) {
            boolean isValid = false;
            String codeStr = task.getTaskErrorCode();

            // 校验逻辑：判断异常代码是否存在于对应库中
            if (StringUtils.isNotBlank(codeStr)) {
                String[] codes = codeStr.split(",");
                for (String code : codes) {
                    if (validErrorSet.contains(code.trim())) {
                        isValid = true;
                        break;
                    }
                }
            }

            if (isValid) {
                // --- 校验通过 ---
                try {
                    feedbackReq.setTaskErrorId(task.getId().intValue());
                    iTaskErrorBaseService.problemFeedback(feedbackReq, loginUser);
                    successCount++;
                } catch (Exception e) {
                    // 业务层报错也算失败
                    failedTaskCodes.add(StringUtils.isNotBlank(task.getExceptionCode()) ? task.getExceptionCode() : String.valueOf(task.getId()));
                }
            } else {
                // --- 校验失败 ---
                // 优先展示 TaskCode ，如果为空则展示 ID
                failedTaskCodes.add(StringUtils.isNotBlank(task.getExceptionCode()) ? task.getExceptionCode() : String.valueOf(task.getId()));
            }
        }

        // 4. 构造返回结果
        // 如果存在任意一条失败，返回错误提示
        if (CollectionUtils.isNotEmpty(failedTaskCodes)) {
            if (failedTaskCodes.size() == 1 && successCount == 0) {
                // 单条失败，且没有成功记录：当前异常为{服务商/企业}问题，无法{整改/反馈}
                String msg = String.format("当前异常为%s问题，无法%s", exceptionSource, actionType);
                return R.error(msg);
            } else {
                // 多条失败或部分成功：{问题反馈/整改提交}成功XX条，失败xx条，失败原因：{异常编号1、异常编号2、、、}异常无法{整改/反馈}，请重新处理
                String actionTitle = type.equals(1) ? "整改提交" : "问题反馈";
                String msg = String.format("%s成功%d条，失败%d条，失败原因：%s异常无法%s，请重新处理",
                        actionTitle,
                        successCount,
                        failedTaskCodes.size(),
                        String.join("、", failedTaskCodes),
                        actionType);
                return R.error(msg);
            }
        }

        // 全部成功，保持原有返回
        return R.success();
    }

    @PostMapping("/problemFeedbackHg")
    @ApiOperation("合规问题反馈")
    public R<?> problemFeedbackHg(@RequestBody FeedbackReq feedbackReq) {
        return taskErrorReviewService.problemFeedbackHg(feedbackReq, getLoginUser());
    }

    @Log(title = "异常数据表", businessType = OperateType.INSERT)
    @ApiOperation("手动新增异常")
    @PostMapping("/manualAdd")
    public R<TaskErrorBase> manualAdd(@RequestBody @Validated({InsertGroup.class}) TaskErrorBase taskErrorBase) {
        CompanyInfo companyInfo = companyInfoService.getCompanyInfo();
        taskErrorBase.setCreateTime(LocalDateTime.now());
        taskErrorBase.setCompanyName(companyInfo.getCompanyName());
        taskErrorBase.setCompanyId(companyInfo.getId());
        taskErrorBase.setProcessStatus(ErrorHandleStatus.CLZ.getDictCode());
        taskErrorBase.setAppealStatus(EventAppealStatus.WAITING.getDictCode());
        taskErrorBase.setIsFeedBack(2);
        taskErrorBase.setExceptionCategory(ExceptionCategory.WTFK.getDictCode());
        //setErrorSource 1:手动添加
        taskErrorBase.setErrorSourceType(1);
        taskErrorBase.setTaskRunCarInfoId(Long.valueOf("0"));
        iTaskErrorBaseService.save(taskErrorBase);
        return R.success();
    }

    @Override
    @GetMapping("/getTaskErrorTextList")
    @ApiOperation("查询分组异常错误码分组列表")
    public R<List<EventTaskErrorBody>> getTaskErrorTextList() {
        List<EventTaskErrorBody> taskErrorBodyList = new ArrayList<>();
        List<EventTaskErrorVo> errorVoList = iTaskErrorBaseService.getTaskErrorTextList();
        if (CollectionUtils.isNotEmpty(errorVoList)) {
            for (EventTaskErrorVo errorVo : errorVoList) {
                EventTaskErrorBody body = new EventTaskErrorBody();
                BeanUtils.copyProperties(errorVo, body);
            }
        }
        return R.success(taskErrorBodyList);
    }

    @GetMapping("/errorCountStatistics")
    @ApiOperation("异常数量统计")
    public R<Map<String, Integer>> errorCountStatistics() {
        Map<String, Integer> res = new HashMap<>();
        List<TaskErrorBase> list = iTaskErrorBaseService.list();
        if (CollectionUtils.isEmpty(list)) {
            res.put("process", 0);
            res.put("waitProcess", 0);
            res.put("completed", 0);
            return R.success(res);
        }
        res.put("process", list.stream()
                .filter(taskErrorBase -> Objects.nonNull(taskErrorBase.getProcessStatus())
                        && !taskErrorBase.getProcessStatus().equals(ErrorHandleStatus.YCL.getDictCode())).toArray().length);
        res.put("waitProcess", list.stream()
                .filter(taskErrorBase -> Objects.isNull(taskErrorBase.getProcessStatus())
                        || taskErrorBase.getProcessStatus().equals(ErrorHandleStatus.WCL.getDictCode())).toArray().length);
        res.put("completed", list.stream()
                .filter(taskErrorBase -> Objects.nonNull(taskErrorBase.getProcessStatus())
                        && taskErrorBase.getProcessStatus().equals(ErrorHandleStatus.YCL.getDictCode())).toArray().length);
        return R.success(res);
    }
}
