package io.boot.fast.web.controller.business;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.boot.fast.api.government.model.req.TaskErrReviewReq;
import io.boot.fast.api.government.model.res.TaskErrorReviewRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.vo.TaskErrorReview;
import io.boot.fast.dao.domain.vo.workflow.CurrentNodeVo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.infra.domain.res.TaskErrCompRes;
import io.boot.fast.infra.handler.TaskErrorReviewGovHandler;
import io.boot.fast.services.feign.CompanyInfoContext;
import io.boot.fast.services.feign.client.TaskErrorReviewClientGovern;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.IFlowProcessService;
import io.boot.fast.services.service.ITaskErrorReviewService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;


//问题反馈接口
@RestController
@Api(tags = "审查预警列表")
@RequestMapping("/business/TaskErrorGovReview")
public class TaskErrorReviewGovController extends BaseController {

    @Autowired
    private ITaskErrorReviewService iTaskErrorReviewService;
    @Autowired
    private TaskErrorReviewClientGovern reviewClientGovern;
    @Autowired
    private IFlowProcessService iFlowProcessService;
    @Autowired
    private ICompanyInfoService icompanyInfoService;

    @Autowired
    private TaskErrorReviewGovHandler taskErrorReviewGovHandler;

    /**
     * 审查预警列表接口
     *
     * @return R<PageResult<TaskErrorReviewRes>>
     */
    @PostMapping("/v1/selectTaskErrorList")
    @ApiOperation("审查预警列表接口-关联任务流程")
    @PreAuthorize("@ss.hasPermi('business:TaskErrorGovReview')")
    public R<PageResult<TaskErrCompRes>> selectTaskErrorList(@RequestBody TaskErrReviewReq taskErrReviewReq) {
        try {
            CompanyInfo companyInfo = icompanyInfoService.getById(taskErrReviewReq.getCompanyId());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            return taskErrorReviewGovHandler.selectTaskErrorList(taskErrReviewReq);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    /**
     * 审查预警列表接口
     *
     * @return
     */
    @PostMapping("/selectList")
    @ApiOperation("审查预警列表接口")
    @PreAuthorize("@ss.hasPermi('business:TaskErrorGovReview')")
    public R<PageResult<TaskErrorReview>> selectList(@RequestBody TaskErrorReviewRes taskErrorBase) {
        try {
            CompanyInfo companyInfo = icompanyInfoService.getById(1);
            CompanyInfoContext.setCompanyInfo(companyInfo);
            R<PageResult<TaskErrorReviewRes>> response = reviewClientGovern.selectListPlus(taskErrorBase);
            PageResult<TaskErrorReview> result = new PageResult<>();
            // 提前检查并处理空数据
            if (!response.isSuccess() || response.getData() == null || CollectionUtils.isEmpty(response.getData().getList())) {
                return R.success(result);
            }

            // 批量收集ID并查询
            List<TaskErrorReviewRes> items = response.getData().getList();
            Set<Long> processIds = items.stream().map(TaskErrorReviewRes::getTaskProcessId).collect(Collectors.toSet());

            Map<Long, CurrentNodeVo> actionButtonMap = iFlowProcessService.queryActionButtonMap(processIds, getLoginUser());

            List<TaskErrorReview> reviews = new ArrayList<>();
            // 流式处理避免中间集合
            items.forEach(item -> {
                TaskErrorReview review = new TaskErrorReview();
                BeanUtils.copyProperties(item, review);
                if (Objects.nonNull(item.getReviewStatus())) {
                    review.setReviewStatus(Integer.valueOf(item.getReviewStatus()));
                }
                CurrentNodeVo currentNode = actionButtonMap.get(item.getTaskProcessId());
                if (currentNode != null) {
                    review.setCurrentNode(currentNode);  // 直接修改原对象
                }
                reviews.add(review);
            });
            BeanUtils.copyProperties(response.getData(), result);
            result.setList(reviews);
            return R.success(result);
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
    @PreAuthorize("@ss.hasPermi('business:TaskErrorGovReview')")
    public R<TaskErrorReviewRes> detailsById(@RequestParam("id") Long id) {
        try {
            CompanyInfo companyInfo = icompanyInfoService.getById(1);
            CompanyInfoContext.setCompanyInfo(companyInfo);
            return reviewClientGovern.detailsById(id);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    @PostMapping("/submitTaskReview")
    @ApiOperation("问题反馈审批接口")
    @PreAuthorize("@ss.hasPermi('business:TaskErrorGovReview')")
    public boolean submitTaskReview(@RequestBody Long tableid) {

        return iTaskErrorReviewService.submitTaskReview(tableid);
    }

    @ApiOperation("各个环节分类统计数量")
    @GetMapping("/getCountByBusinessType")
    public R<Map<String, Integer>> getCountByBusinessType(@RequestParam(value = "exceptionType", required = false) Integer exceptionType, @RequestParam(value = "serviceCompanyId", required = false) Long serviceCompanyId) {
        try {
            CompanyInfo companyInfo = icompanyInfoService.getById(1);
            CompanyInfoContext.setCompanyInfo(companyInfo);
            return reviewClientGovern.getCountByBusinessType(exceptionType, serviceCompanyId);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    @ApiOperation("统计异常发起方")
    @GetMapping("/getCountByErrorSource")
    public R<Map<String, Integer>> getCountByErrorSource(@RequestParam(value = "exceptionType", required = false) Integer exceptionType, @RequestParam(value = "serviceCompanyId", required = false) Long serviceCompanyId) {
        try {
            CompanyInfo companyInfo = icompanyInfoService.getById(1);
            CompanyInfoContext.setCompanyInfo(companyInfo);
            return reviewClientGovern.getCountByErrorSource(exceptionType, serviceCompanyId);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    @ApiOperation("统计风险等级")
    @GetMapping("/getCountByRiskLevel")
    public R<Map<String, Integer>> getCountByRiskLevel(@RequestParam(value = "exceptionType", required = false) Integer exceptionType, @RequestParam(value = "serviceCompanyId", required = false) Long serviceCompanyId) {
        try {
            CompanyInfo companyInfo = icompanyInfoService.getById(1);
            CompanyInfoContext.setCompanyInfo(companyInfo);
            return reviewClientGovern.getCountByRiskLevel(exceptionType, serviceCompanyId);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    @ApiOperation("统计操作状态")
    @GetMapping("/getCountByStatus")
    public R<Map<String, List<Map<String, Integer>>>> getCountByStatus(@RequestParam(value = "days", required = false) Integer days, @RequestParam(value = "exceptionType", required = false) Integer exceptionType, @RequestParam(value = "serviceCompanyId", required = false) Long serviceCompanyId, @RequestParam(value = "type") Integer type) {
        try {
            CompanyInfo companyInfo = icompanyInfoService.getById(1);
            CompanyInfoContext.setCompanyInfo(companyInfo);
            return reviewClientGovern.getCountByStatus(days, exceptionType, serviceCompanyId, type);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    @ApiOperation("获取全部企业列表")
    @GetMapping("/errorSourceList")
    public R<List<String>> errorSourceList() {
        List<CompanyInfo> companyInfos = icompanyInfoService.list(Wrappers.lambdaQuery(CompanyInfo.class)
                .eq(CompanyInfo::getIsDel, 0));
        List<String> list = companyInfos.stream().map(CompanyInfo::getCompanyName).distinct().collect(Collectors.toList());
        return R.success(list);
    }
}
