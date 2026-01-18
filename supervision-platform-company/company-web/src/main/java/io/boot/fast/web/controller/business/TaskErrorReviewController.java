package io.boot.fast.web.controller.business;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.api.government.TaskErrorReviewApi;
import io.boot.fast.api.government.model.req.TaskErrReviewReq;
import io.boot.fast.api.government.model.res.TaskErrReviewRes;
import io.boot.fast.api.government.model.res.TaskErrorReviewRes;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageRequest;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.*;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.dto.ApprovalPlanReq;
import io.boot.fast.dao.domain.dto.TaskErrorReviewReq;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.entity.CooperativeEnterpriseApply;
import io.boot.fast.dao.domain.entity.TaskErrorBase;
import io.boot.fast.dao.domain.entity.TaskErrorReview;
import io.boot.fast.dao.domain.vo.TaskErrorReviewVo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.facade.EventFacade;
import io.boot.fast.services.feign.client.GovAnnouncementClient;
import io.boot.fast.services.feign.client.NoticeGovClient;
import io.boot.fast.services.service.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@RestController
@Api(tags = "异常数据审查表")
@RequestMapping("/business/taskErrorReview")
public class TaskErrorReviewController extends BaseController implements TaskErrorReviewApi {


    @Resource
    private EventFacade eventFacade;

    @Resource
    private ITaskErrorBaseService iTaskErrorBaseService;

    @Resource
    private ICompanyInfoService iCompanyInfoService;

    @Resource
    private ITaskErrorReviewService iTaskErrorReviewService;

    @Resource
    private ITaskErrorReviewLogService iTaskErrorReviewLogService;

    @Resource
    private NoticeGovClient noticeGovClient;

    @Resource
    private ITaskErrorInfoService iTaskErrorInfoService;

    @Resource
    private ICooperativeEnterpriseApplyService iCooperativeEnterpriseApplyService;

    @Resource
    private GovAnnouncementClient govAnnouncementClient;

    @PostMapping("/submitImprovementPlan")
    @ApiOperation("提交整改措施")
    @PreAuthorize("@ss.hasPermi('business:taskErrorReview')")
    public R<?> submitImprovementPlan(@RequestBody TaskErrorReview taskErrorReview) {
        try {
            TaskErrorReview result = iTaskErrorReviewService.submitImprovementPlan(taskErrorReview);
            if (!Objects.equals(result.getPriorityLevel(), 1)) {
                return R.success();
            }
        } catch (Exception e) {
            return R.error("更新预警审查数据失败");
        }

        //推送到政府端，提交一条审批记录
        boolean bres = false;
        if (null != taskErrorReview.getId()) {
            bres = iTaskErrorReviewService.submitFlow(0, taskErrorReview.getId(), getLoginUser());
        }
        if (bres){
            // 发送消息通知
            String title = "预警审查待审批通知";
            // 查询异常编号
            TaskErrorBase taskErrorBase = iTaskErrorBaseService.getById(taskErrorReview.getTaskErrorId());
            String content = "收到" + taskErrorReview.getCompanyName() + "发起的预警审查待审批，异常编号【" + taskErrorBase.getExceptionCode()+"】，请及时处理";
            govAnnouncementClient.sendNoticeMessage(title, content, NoticeBusinessTypeEnum.REVIEW.getBusinessType());
            return R.success(true);
        }
        else{
            return R.error("推送到政府端失败");
        }
    }


    @PostMapping("/submitImprovementPlanIds")
    @ApiOperation("批量提交整改措施")
    @PreAuthorize("@ss.hasPermi('business:taskErrorReview')")
    public R<?> submitImprovementPlanIds(@RequestBody TaskErrorReview taskErrorReview) {
        List<Long> ids = taskErrorReview.getIds();
        if (CollectionUtils.isNotEmpty(ids)) {
            ids.forEach(id -> {
                taskErrorReview.setId(id);
                iTaskErrorReviewService.submitImprovementPlanWithFlow(taskErrorReview, getLoginUser());
            });
        }
        // 发送消息通知
        String title = "预警审查待审批通知";
        // 查询异常编号
        List<TaskErrorBase> taskErrorBaseList = iTaskErrorBaseService.taskErrorBaseListByIds(ids);
        String codes = taskErrorBaseList.stream()
                .map(TaskErrorBase::getExceptionCode)
                .collect(Collectors.joining(", "));
        String content = "收到" + taskErrorReview.getCompanyName() + "发起的预警审查待审批，异常编号【" + codes +"】，请及时处理";
        govAnnouncementClient.sendNoticeMessage(title, content, NoticeBusinessTypeEnum.REVIEW.getBusinessType());
        return R.success();
    }

    /**
     * 异常数据审查表列表
     *
     * @return
     */
    @Override
    @PostMapping("/selectListPlus")
    @ApiOperation("异常数据审查表列表接口")
    public R<PageResult<TaskErrorReviewRes>> selectListPlus(@RequestBody TaskErrorReviewRes taskErrorReview) {
        PageRequest pageRequest = new PageRequest();
        pageRequest.setPageSize(taskErrorReview.getPageSize());
        pageRequest.setPageNum(taskErrorReview.getPageNum());
        startPage(pageRequest);
        return R.success(iTaskErrorReviewService.selectList(taskErrorReview));
    }


    /**
     * 异常数据审查表列表
     *
     * @return
     */
    @PostMapping("/v1/selectTaskErrList")
    @ApiOperation("异常数据审查表列表接口-返回任务id")
    public R<PageResult<TaskErrReviewRes>> selectTaskErrList(@RequestBody TaskErrReviewReq taskErrorReviewReq) {
        startPage();
        List<TaskErrReviewRes> list = iTaskErrorReviewService.selectTaskErrList(taskErrorReviewReq);
        return toPage(list);
    }


    @GetMapping("/selectList")
    @ApiOperation("异常数据审查表列表接口")
    @PreAuthorize("@ss.hasPermi('business:taskErrorReview')")
    public R<PageResult<TaskErrorReviewRes>> selectList(TaskErrorReviewRes taskErrorReview) {
        startPage();
        return R.success(iTaskErrorReviewService.selectList(taskErrorReview));
    }

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    @GetMapping("/detailsById")
    @ApiOperation("通过id查询详细信息")
    public R<TaskErrorReviewRes> detailsById(@RequestParam("id") Long id) {
        TaskErrorReviewRes errorReview = iTaskErrorReviewService.detailsById(id);
        return R.success(errorReview);
    }

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    @Log(title = "异常数据审查表", businessType = OperateType.DELETE)
    @ApiOperation("批量删除数据")
    @PreAuthorize("@ss.hasPermi('business:taskErrorReview')")
    @DeleteMapping("/{ids}")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        return iTaskErrorReviewService.deleteByIds(ids);
    }

    /**
     * 新增接口
     *
     * @param reviewRes 新增数据
     * @return 结果
     */
    @Override
    @Log(title = "异常数据审查表", businessType = OperateType.INSERT)
    @ApiOperation("企业端新增并提交接口")
    @PostMapping("/insert")
    public R<TaskErrorReviewRes> insert(@RequestBody @Validated({InsertGroup.class}) TaskErrorReviewRes reviewRes) {
        TaskErrorReview review = new TaskErrorReview();
        BeanUtils.copyProperties(reviewRes, review);
        review.setCreateTime(LocalDateTime.now());
        review.setCreatorId(getUserId());
        review.setCreator(getUsername());
        review.setProcessStatus(ErrorHandleStatus.CLZ.getCode());
        review.setReportStatus(0);
        //企业类型
        review.setReviewType(1);
        CompanyInfo companyInfo = iCompanyInfoService.getCompanyInfo();
        review.setCompanyId(companyInfo.getId());
        if (reviewRes.getTaskErrorId() != null) {
            // 查询异常表数据
            TaskErrorBase taskErrorBase = iTaskErrorBaseService.detailsById(reviewRes.getTaskErrorId());
            review.setTaskSonCode(taskErrorBase.getTaskSonCode());
        }
        review.setCompanyName(companyInfo.getCompanyName());
        TaskErrorBase taskErrorBase = iTaskErrorBaseService.getById(reviewRes.getTaskErrorId());
        taskErrorBase.setIsFeedBack(reviewRes.getExceptionType());
        iTaskErrorBaseService.update(taskErrorBase);
        R<TaskErrorReviewRes> taskErrorReview = iTaskErrorReviewService.insert(review);
        if (null == taskErrorReview)
            return R.error("");
        else
            return taskErrorReview;
    }

    @Override
    @Log(title = "合规端异常数据审查表", businessType = OperateType.INSERT)
    @ApiOperation("合规端新增并提交接口")
    @PostMapping("/hginsert")
    public R<TaskErrorReviewRes> hginsert(@RequestBody @Validated({InsertGroup.class}) TaskErrorReviewRes reviewRes) {
        TaskErrorReview review = new TaskErrorReview();
        BeanUtils.copyProperties(reviewRes, review);
        review.setCreateTime(LocalDateTime.now());
        review.setCreatorId(getUserId());
        review.setCreator(getUsername());
        review.setCompanyId(reviewRes.getId());
        review.setProcessStatus(ErrorHandleStatus.WCL.getCode());
        review.setReportStatus(0);
        if (reviewRes.getTaskErrorId() != null) {
            // 查询异常表数据
            TaskErrorBase taskErrorBase = iTaskErrorBaseService.detailsById(reviewRes.getTaskErrorId());
            review.setTaskSonCode(taskErrorBase.getTaskSonCode());
        }
        R<TaskErrorReviewRes> taskErrorReview = iTaskErrorReviewService.insert(review);
        //添加日志
        iTaskErrorReviewLogService.addReviewLog(review, TaskErrorReviewLogTypeEnum.CLAIM_SUPPORT_UNIT.getCode(), "合规端认领", "腾讯地图");
        //推送到政府端，提交一条审批记录
        boolean bres = false;
        if (null != taskErrorReview.getData() && null != taskErrorReview.getData().getId()) {
            bres = iTaskErrorReviewService.submitFlow(1, taskErrorReview.getData().getId(), getLoginUser());
        }
        if (bres)
            return taskErrorReview;
        else
            return R.error("推送到政府端失败2");
    }


    @ApiOperation("合规端整改审批")
    @GetMapping("/submitFlowHg")
    public R<Boolean> submitFlowHg(@RequestParam("tableid") Long tableid) {
        boolean bres = iTaskErrorReviewService.submitFlow(1, tableid, getLoginUser());
        if (bres) return R.success(bres);
        else return R.error("合规端整改审批失败");
    }


    @ApiOperation("合规端异常申诉")
    @GetMapping("/submitFlowHgAppeal")
    public R<Boolean> submitFlowHgAppeal(@RequestParam("tableid") Long tableid) {
        try {
            return R.success(iTaskErrorReviewService.submitFlow(2, tableid, getLoginUser()));
        } catch (Exception e) {
            return R.error("合规端异常申诉失败");
        }
    }

    /**
     * 修改接口
     *
     * @param taskErrorReview 删除数据
     * @return 结果
     */
    @Log(title = "企业异常数据审查表", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/update")
    public R<TaskErrorReview> update(@RequestBody @Validated({UpdateGroup.class}) TaskErrorReview taskErrorReview) {
        taskErrorReview.setUpdateTime(LocalDateTime.now());
        taskErrorReview.setUpdaterId(getUserId());
        taskErrorReview.setUpdater(getUsername());
        return iTaskErrorReviewService.update(taskErrorReview);
    }

    /**
     * 修改接口
     *
     * @param taskErrorReview 合规异常数据提交整改
     * @return 结果
     */
    @Log(title = "合规异常数据提交整改", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/updateHG")
    public R<TaskErrorReviewRes> updateHG(@RequestBody @Validated({UpdateGroup.class}) TaskErrorReviewRes taskErrorReview) {
        TaskErrorReview newitem = new TaskErrorReview();
        newitem.setUpdateTime(LocalDateTime.now());
        newitem.setUpdaterId(getUserId());
        newitem.setUpdater(getUsername());
        BeanUtils.copyProperties(taskErrorReview, newitem);
        CompanyInfo companyInfo = iCompanyInfoService.getCompanyInfo();
        newitem.setCurrentHandler(companyInfo.getCompanyName());
        newitem.setProcessStatus(ErrorHandleStatus.ZGZ.getCode());
        newitem.setReviewStatus(ReviewStatusEnum.SUPPORT_ERROR.getCode());
        R<TaskErrorReview> resltr = iTaskErrorReviewService.update(newitem);
        if (null == resltr) return R.error("合规异常数据审查表修改失败");
        if (null == resltr.getData()) return R.error("合规异常数据审查表修改失败");
        TaskErrorReview tmpst = resltr.getData();
        TaskErrorReviewRes restem1 = new TaskErrorReviewRes();
        BeanUtils.copyProperties(tmpst, restem1);
        //添加日志
        iTaskErrorReviewLogService.addReviewLog(newitem, TaskErrorReviewLogTypeEnum.CORRECTIVE_SUPPORT_UNIT.getCode(), "合规端提交整改", "腾讯地图");
        //发起审批
//        iTaskErrorReviewService.submitFlow(1, taskErrorReview.getId(), getLoginUser());
        return R.success(restem1);
    }

    /**
     * 审批
     *
     * @return
     */
    @ApiOperation("企业端审查预警审批回调")
    @Log(title = "合规业务流程审批回调", businessType = OperateType.OTHER)
    @PostMapping("/approval")
    public R<Boolean> approval(@RequestBody @Valid ApproveNotifyReq approveNotifyReq) {
        //添加流程ID
        log.debug("企业端审查预警审批回调:{}", JSON.toJSONString(approveNotifyReq));
        return iTaskErrorReviewService.approval(0, Long.valueOf(approveNotifyReq.getBusinessId()), approveNotifyReq.getProcessId(),
                approveNotifyReq.getFenceProcessStatus(), approveNotifyReq.getApprovalOpinion());
    }

    @ApiOperation("合规端审查预警审批回调")
    @Log(title = "合规业务流程审批回调", businessType = OperateType.OTHER)
    @PostMapping("/approvalsubport")
    public R<Boolean> approvalsubport(@RequestBody @Valid ApproveNotifyReq approveNotifyReq) {
        //添加流程ID
        log.debug("合规端审查预警审批回调:{}", JSON.toJSONString(approveNotifyReq));
        return iTaskErrorReviewService.approval(1, Long.valueOf(approveNotifyReq.getBusinessId()), approveNotifyReq.getProcessId(),
                approveNotifyReq.getFenceProcessStatus(), approveNotifyReq.getApprovalOpinion());
    }


    @ApiOperation("企业端退回问题到合规端")
    @GetMapping("/approvalReview")
    public R<Boolean> approvalReview(@RequestParam Integer id, @RequestParam Integer agree, @RequestParam(required = false) String reason) {
        iTaskErrorReviewService.approvalReview(id, agree, reason);
        return R.success();
    }

    @ApiOperation("企业端批量退回问题到合规端")
    @PostMapping("/batchApprovalReview")
    public R<Boolean> batchApprovalReview(@RequestBody ApprovalPlanReq req) {
        if (CollectionUtils.isEmpty(req.getIds())) {
            return R.error("操作失败");
        }
        req.getIds().forEach(id -> {
            iTaskErrorReviewService.approvalReview(id, req.getAgree(), req.getReason());
        });
        return R.success();
    }

    @ApiOperation("企业端退回合规整改")
    @GetMapping("/approvalHgPlan")
    public R<Boolean> approvalHgPlan(@RequestParam Integer id, @RequestParam Integer agree, @RequestParam(required = false) String reason) {
        LoginUser loginUser = getLoginUser();
        iTaskErrorReviewService.approvalPlan(id, agree, reason, loginUser);
        return R.success();
    }


    @ApiOperation("企业端批量同意或退回合规整改")
    @PostMapping("/batchApprovalHgPlan")
    public R<Boolean> batchApprovalHgPlan(@RequestBody ApprovalPlanReq req) {
        LoginUser loginUser = getLoginUser();
        if (CollectionUtils.isEmpty(req.getIds())) {
            return R.error("操作失败");
        }
        req.getIds().forEach(id -> {

            iTaskErrorReviewService.approvalPlan(id, req.getAgree(), req.getReason(), loginUser);
        });
        return R.success();
    }


    @ApiOperation("合规同意或退回 企业端问题移交到企业端")
    @GetMapping("/approvalReviewHg")
    public R<Boolean> approvalReviewHg(@RequestParam Integer id, @RequestParam(required = false) String reason) {
        TaskErrorReview review = iTaskErrorReviewService.getById(id);
        if (Objects.isNull(review)) {
            return R.error("操作失败");
        }
        review.setRejectReason(reason);
        review.setReviewStatus(ReviewStatusEnum.SUPPORT_TO_COMPANY.getCode());
        review.setUpdateTime(LocalDateTime.now());
        CompanyInfo companyInfo = iCompanyInfoService.getCompanyInfo();
        review.setCurrentHandler(companyInfo.getCompanyName());
        try {
            iTaskErrorReviewService.update(review);
            // 添加日志退回原因
            review.setReviewResult(reason);
            iTaskErrorReviewLogService.addReviewLog(review, TaskErrorReviewLogTypeEnum.RETURN_SUPPORT_UNIT.getCode(), "合规端退回", "腾讯地图");
            return R.success();
        } catch (Exception e) {
            return R.error("操作失败");
        }
    }

    @Override
    @GetMapping("/hgAppeal")
    public R<Boolean> hgAppeal(@RequestParam Integer id, @RequestParam String appealDesc, @RequestParam(required = false) String attach, @RequestParam String source) {
        return R.success(eventFacade.appealEvent(id.longValue(), appealDesc, attach, source));
    }

    @Override
    @ApiOperation("从预警审查走异常申诉")
    @GetMapping("/reviewToAppeal")
    public R<Boolean> reviewToAppeal(@RequestParam Integer id, @RequestParam String appealDesc, @RequestParam(required = false) String attach, @RequestParam(required = false) String source) {
        Long taskErrorId = iTaskErrorReviewService.updateByTaskErrorId(id, source);
        if (Objects.isNull(taskErrorId)) {
            return R.error("申诉失败");
        }
        if (Objects.isNull(source)) {
            source = getLoginUser().getCompanyName();
        }
        return R.success(eventFacade.appealEvent(taskErrorId, appealDesc, attach, source));
    }

    @ApiOperation("各个环节分类统计数量")
    @GetMapping("/getCountByBusinessType")
    public R<Map<String, Integer>> getCountByBusinessType(@RequestParam(value = "exceptionType", required = false) Integer exceptionType,
                                                          @RequestParam(value = "serviceCompanyId", required = false) Long serviceCompanyId) {
        TaskErrorReviewReq reviewReq = new TaskErrorReviewReq();
        reviewReq.setExceptionType(exceptionType);
        reviewReq.setServiceCompanyId(serviceCompanyId);
        List<TaskErrorReviewVo> list = iTaskErrorReviewService.queryList(reviewReq);

        Map<String, Integer> result = Arrays.stream(BusinessType.values()).collect(Collectors.toMap(
                BusinessType::getText, type -> 0));

        if (CollectionUtils.isEmpty(list)) {
            return R.success(result);
        }

        Map<String, Long> countMap = list.stream().collect(Collectors.groupingBy(
                TaskErrorReviewVo::getTaskSonCode,
                Collectors.counting()));

        for (BusinessType businessType : BusinessType.values()) {
            Long count = countMap.get(businessType.getDictCode());
            if (count != null) {
                result.put(businessType.getText(), count.intValue());
            }
        }

        return R.success(result);
    }


    @ApiOperation("统计异常发起方")
    @GetMapping("/getCountByErrorSource")
    public R<Map<String, Integer>> getCountByErrorSource(@RequestParam(value = "exceptionType", required = false) Integer exceptionType,
                                                         @RequestParam(value = "serviceCompanyId", required = false) Long serviceCompanyId) {
        TaskErrorReviewReq reviewReq = new TaskErrorReviewReq();
        reviewReq.setExceptionType(exceptionType);
        reviewReq.setServiceCompanyId(serviceCompanyId);
        List<TaskErrorReviewVo> list = iTaskErrorReviewService.queryList(reviewReq);

        if (CollectionUtils.isEmpty(list)) {
            return R.success(new HashMap<>());
        }

        Map<String, Integer> result = list.stream().collect(Collectors.groupingBy(
                TaskErrorReviewVo::getErrorSource,
                Collectors.collectingAndThen(Collectors.counting(), Long::intValue)));

        return R.success(result);
    }

    @ApiOperation("统计风险等级")
    @GetMapping("/getCountByRiskLevel")
    public R<Map<String, Integer>> getCountByRiskLevel(@RequestParam(value = "exceptionType", required = false) Integer exceptionType,
                                                       @RequestParam(value = "serviceCompanyId", required = false) Long serviceCompanyId) {
        TaskErrorReviewReq reviewReq = new TaskErrorReviewReq();
        reviewReq.setExceptionType(exceptionType);
        reviewReq.setServiceCompanyId(serviceCompanyId);
        List<TaskErrorReviewVo> list = iTaskErrorReviewService.queryList(reviewReq);
        Map<String, Integer> result = Arrays.stream(PriorityLevel.values()).collect(Collectors.toMap(
                PriorityLevel::getText, type -> 0));

        if (CollectionUtils.isEmpty(list)) {
            return R.success(result);
        }

        Map<Integer, Long> countMap = list.stream().collect(Collectors.groupingBy(
                TaskErrorReviewVo::getPriorityLevel,
                Collectors.counting()));

        for (PriorityLevel priorityLevel : PriorityLevel.values()) {
            Long count = countMap.get(priorityLevel.getCode());
            if (count != null) {
                result.put(priorityLevel.getText(), count.intValue());
            }
        }

        return R.success(result);
    }

    @ApiOperation("统计操作状态")
    @GetMapping("/getCountByStatus")
    public R<Map<String, List<Map<String, Integer>>>> getCountByStatus(@RequestParam(value = "days", required = false) Integer days,
                                                                       @RequestParam(value = "exceptionType", required = false) Integer exceptionType,
                                                                       @RequestParam(value = "serviceCompanyId", required = false) Long serviceCompanyId,
                                                                       @RequestParam(value = "type") Integer type) {
        // 初始化状态列表
        List<Integer> waitProcess = new ArrayList<>();
        List<Integer> process = new ArrayList<>();
        List<Integer> endStatus = new ArrayList<>();
        // 企业端1 合规端2  政府端3
        if (type == 1) {
            waitProcess.addAll(Arrays.asList(1, 3, 6));
            process.addAll(Arrays.asList(0, 4, 7, 8, 9));
            endStatus.addAll(Arrays.asList(2, 10, 12, 13));
        } else if (type == 2) {
            waitProcess.addAll(Arrays.asList(4, 7, 9));
            process.addAll(Arrays.asList(0, 1, 3, 6, 8));
            endStatus.addAll(Arrays.asList(2, 10, 13));
        } else {
            waitProcess.addAll(Arrays.asList(0, 8));
            process.addAll(Arrays.asList(1, 3, 4, 6, 7, 9));
            endStatus.addAll(Arrays.asList(2, 10, 12, 13));
        }

        // 计算日期范围
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = days != null ? endDate.minusDays(days - 1) : endDate.minusDays(6); // 默认最近7天

        // 生成日期列表
        List<LocalDate> dateRange = new ArrayList<>();
        LocalDate currentDate = startDate;
        while (!currentDate.isAfter(endDate)) {
            dateRange.add(currentDate);
            currentDate = currentDate.plusDays(1);
        }

        // 查询所有数据（避免多次查询数据库）
        TaskErrorReviewReq reviewReq = new TaskErrorReviewReq();
        reviewReq.setExceptionType(exceptionType);
        reviewReq.setServiceCompanyId(serviceCompanyId);
        List<TaskErrorReviewVo> allList = iTaskErrorReviewService.queryList(reviewReq);

        if (CollectionUtils.isEmpty(allList)) {
            return R.success(createEmptyResult(dateRange));
        }

        // 按状态分类数据
        List<TaskErrorReviewVo> waitProcessList = allList.stream()
                .filter(vo -> waitProcess.contains(vo.getReviewStatus()))
                .collect(Collectors.toList());

        List<TaskErrorReviewVo> processList = allList.stream()
                .filter(vo -> process.contains(vo.getReviewStatus()))
                .collect(Collectors.toList());

        List<TaskErrorReviewVo> endStatusList = allList.stream()
                .filter(vo -> endStatus.contains(vo.getReviewStatus()))
                .collect(Collectors.toList());

        // 按日期统计数量
        List<Map<String, Integer>> waitProcessStats = countByDateAccumulative(waitProcessList, dateRange);
        List<Map<String, Integer>> processStats = countByDateAccumulative(processList, dateRange);
        List<Map<String, Integer>> endStatusStats = countByDate(endStatusList, dateRange);

        // 构建结果
        Map<String, List<Map<String, Integer>>> result = new HashMap<>();
        result.put("waitProcess", waitProcessStats);
        result.put("process", processStats);
        result.put("endStatus", endStatusStats);

        return R.success(result);
    }

    /**
     * 按日期统计数量（每日独立统计）
     */
    private List<Map<String, Integer>> countByDate(List<TaskErrorReviewVo> dataList, List<LocalDate> dateRange) {
        // 按日期分组统计
        Map<LocalDate, Long> dateCountMap = dataList.stream()
                .filter(vo -> vo.getUpdateTime() != null)
                .collect(Collectors.groupingBy(
                        vo -> vo.getUpdateTime().toLocalDate(),
                        Collectors.counting()
                ));

        // 构建结果列表，确保包含所有日期
        return dateRange.stream()
                .map(date -> {
                    Map<String, Integer> dateMap = new HashMap<>();
                    String dateStr = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                    Long count = dateCountMap.get(date);
                    dateMap.put(dateStr, count != null ? count.intValue() : 0);
                    return dateMap;
                })
                .collect(Collectors.toList());
    }

    /**
     * 按日期统计累加数量（累计到当前日期）
     */
    private List<Map<String, Integer>> countByDateAccumulative(List<TaskErrorReviewVo> dataList, List<LocalDate> dateRange) {
        // 按日期分组统计每日数量
        Map<LocalDate, Long> dailyCountMap = dataList.stream()
                .filter(vo -> vo.getUpdateTime() != null)
                .collect(Collectors.groupingBy(
                        vo -> vo.getUpdateTime().toLocalDate(),
                        Collectors.counting()
                ));

        // 对日期范围排序确保顺序
        List<LocalDate> sortedDateRange = dateRange.stream()
                .sorted()
                .collect(Collectors.toList());

        // 计算累加值
        int accumulativeCount = 0;
        Map<LocalDate, Integer> accumulativeMap = new HashMap<>();

        for (LocalDate date : sortedDateRange) {
            Long dailyCount = dailyCountMap.get(date);
            if (dailyCount != null) {
                accumulativeCount += dailyCount.intValue();
            }
            accumulativeMap.put(date, accumulativeCount);
        }

        // 构建结果列表
        return dateRange.stream()
                .map(date -> {
                    Map<String, Integer> dateMap = new HashMap<>();
                    String dateStr = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                    dateMap.put(dateStr, accumulativeMap.get(date));
                    return dateMap;
                })
                .collect(Collectors.toList());
    }

    /**
     * 创建空结果
     */
    private Map<String, List<Map<String, Integer>>> createEmptyResult(List<LocalDate> dateRange) {
        List<Map<String, Integer>> emptyList = dateRange.stream()
                .map(date -> {
                    Map<String, Integer> dateMap = new HashMap<>();
                    String dateStr = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                    dateMap.put(dateStr, 0);
                    return dateMap;
                })
                .collect(Collectors.toList());

        Map<String, List<Map<String, Integer>>> result = new HashMap<>();
        result.put("waitProcess", emptyList);
        result.put("waitApproval", emptyList);
        result.put("endStatus", emptyList);
        return result;
    }

    @ApiOperation("获取合作企业及自身列表")
    @GetMapping("/errorSourceList")
    public R<List<String>> errorSourceList() {
        List<String> list = new ArrayList<>();
        String companyName = getLoginUser().getCompanyName();
        //添加自己的公司
        list.add(companyName);
        //添加合作企业
        List<CooperativeEnterpriseApply> enterpriseApplies = iCooperativeEnterpriseApplyService.list(Wrappers.lambdaQuery(CooperativeEnterpriseApply.class)
                .eq(CooperativeEnterpriseApply::getIsDel, DeleteStatus.ACTIVE.getCode())
                .eq(CooperativeEnterpriseApply::getApplyStatus, ApplyStatus.APPROVED.getValue()));
        List<String> applyNames = enterpriseApplies.stream().map(CooperativeEnterpriseApply::getServiceCompanyName).distinct().collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(applyNames)) {
            list.addAll(applyNames);
        }
        return R.success(list);
    }
}