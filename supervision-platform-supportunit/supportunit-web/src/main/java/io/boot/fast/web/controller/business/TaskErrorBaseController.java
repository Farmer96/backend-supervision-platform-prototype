package io.boot.fast.web.controller.business;

import cn.hutool.core.bean.BeanUtil;
import io.boot.fast.api.company.model.EventTaskErrorBody;
import io.boot.fast.api.government.model.req.AppealEventParam;
import io.boot.fast.api.government.model.req.FeedbackReq;
import io.boot.fast.api.government.model.res.TaskErrorBaseRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.FeedBackType;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.domain.res.TaskErrorEventRes;
import io.boot.fast.services.feign.CompanyInfoContext;
import io.boot.fast.services.feign.client.TaskErrorBaseClientSup;
import io.boot.fast.services.handler.TaskErrBaseCompHandler;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.ITaskErrorBaseService;
import io.boot.fast.services.service.ITaskErrorReviewService;
import io.boot.fast.web.controller.business.req.TaskErrBaseUnitReq;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@Api(tags = "异常数据表列表")
@RequestMapping("/business/errorBase")
@RequiredArgsConstructor
@PreAuthorize("@ss.hasPermi('business:errorBase')")
public class TaskErrorBaseController extends BaseController {


    private final ITaskErrorBaseService iTaskErrorBaseService;

    private final TaskErrorBaseClientSup taskErrorBaseClientSup;

    private final ICompanyInfoService companyInfoService;

    private final ITaskErrorReviewService taskErrorReviewService;

    private final TaskErrBaseCompHandler taskErrBaseCompHandler;


    /**
     * 异常数据表列表接口查询
     *
     * @return
     * @ArchiverePortinfoDto
     */
    @PostMapping("/selectList")
    @ApiOperation("异常数据表列表接口查询")
    public R<PageResult<TaskErrorBaseRes>> selectList(@RequestBody TaskErrBaseUnitReq portinfo) {

        try {
            if (StringUtils.isBlank(getCooperativeCompanyCode())) {
                return R.success(PageResult.of(new ArrayList<>()));
            }
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            TaskErrorBaseRes taskErrorBaseRes = BeanUtil.copyProperties(portinfo, TaskErrorBaseRes.class);
            taskErrorBaseRes.setIsFeedBack(FeedBackType.SUPPORT_UNIT.getCode());
            taskErrorBaseRes.setServiceCompanyId(getCompanyId());
            R<PageResult<TaskErrorBaseRes>> list = taskErrorBaseClientSup.selectListRes(taskErrorBaseRes);
            return list;
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    /**
     * 异常数据表列表接口查询
     *
     * @return
     * @ArchiverePortinfoDto
     */
    @PostMapping("/v1/getUserProblems")
    @ApiOperation("获取企业端反馈的合规端异常问题列表")
    public R<PageResult<TaskErrorEventRes>> getUserProblems(@RequestBody TaskErrBaseUnitReq portinfo) {

        try {
            if (StringUtils.isBlank(getCooperativeCompanyCode())) {
                return R.success(PageResult.of(new ArrayList<>()));
            }
            startPage();
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            TaskErrorBaseRes taskErrorBaseRes = BeanUtil.copyProperties(portinfo, TaskErrorBaseRes.class);
            List<TaskErrorEventRes> list = taskErrBaseCompHandler.buildTaskErrorEventResList(taskErrorBaseRes);
            return toPage(list);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    @GetMapping("/detailsById")
    @ApiOperation("通过id查询详细信息")
    public R<TaskErrorBaseRes> detailsById(@RequestParam("id") Long id) {
        try {
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            return taskErrorBaseClientSup.detailsById(id);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    @PostMapping("/appeal")
    @ApiOperation("异常申诉")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "日志id", dataTypeClass = Long.class, paramType = "query"),
            @ApiImplicitParam(name = "appealDesc", value = "申诉描述", dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "attach", value = "申诉文件", dataTypeClass = String.class, paramType = "query"),
    })
    public R<Boolean> appealEvent(@RequestParam("id") Long id, @RequestParam("appealDesc") String appealDesc, @RequestParam(value = "attach", required = false) String attach) {
        try {
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            return taskErrorBaseClientSup.appealEvent(id, appealDesc, attach, getCompanyName());
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }


    @PostMapping("/appealIds")
    @ApiOperation("批量异常申诉")
    public R<Boolean> appealEventIds(@RequestBody AppealEventParam param) {
        try {
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            List<Long> ids = param.getIds();
            if (com.baomidou.mybatisplus.core.toolkit.CollectionUtils.isNotEmpty(ids)) {
                ids.forEach(id -> {
                    taskErrorBaseClientSup.appealEvent(id, param.getAppealDesc(), param.getAttach(), getCompanyName());
                });
            }
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
        return R.success();
    }


    @PostMapping("/v1/problemFeedback")
    @ApiOperation("合规问题反馈")
    public R<?> problemFeedback(@RequestBody FeedbackReq feedbackReq) {
        try {
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            feedbackReq.setErrorSource(getCompanyName());
            feedbackReq.setCompanyId(getCompanyId());
            feedbackReq.setServiceCompanyName(getCompanyName());
            return taskErrorBaseClientSup.problemFeedbackHg(feedbackReq);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    @PostMapping("/v1/problemFeedbackIds")
    @ApiOperation("批量合规问题反馈")
    public R<?> problemFeedbackIds(@RequestBody FeedbackReq feedbackReq) {
        try {
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            List<Integer> taskErrorIds = feedbackReq.getTaskErrorIds();
            if (CollectionUtils.isNotEmpty(taskErrorIds)) {
                taskErrorIds.forEach(taskErrorId -> {
                    feedbackReq.setTaskErrorId(taskErrorId);
                    feedbackReq.setErrorSource(getCompanyName());
                    feedbackReq.setCompanyId(getCompanyId());
                    feedbackReq.setServiceCompanyName(getCompanyName());
                    taskErrorBaseClientSup.problemFeedbackHg(feedbackReq);
                });
            }
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
        return R.success();
    }

    @GetMapping("/getTaskErrorTextList")
    @ApiOperation("查询分组异常错误码分组列表")
    public R<List<EventTaskErrorBody>> getTaskErrorTextList() {
        try {
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            return taskErrorBaseClientSup.getTaskErrorTextList();
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

}
