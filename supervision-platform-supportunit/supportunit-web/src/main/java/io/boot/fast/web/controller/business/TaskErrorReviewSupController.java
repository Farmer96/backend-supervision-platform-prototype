package io.boot.fast.web.controller.business;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.boot.fast.api.government.model.req.AppealEventParam;
import io.boot.fast.api.government.model.req.TaskErrReviewReq;
import io.boot.fast.api.government.model.res.TaskErrorReviewRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.entity.TaskErrorReview;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.infra.domain.res.TaskErrCompRes;
import io.boot.fast.infra.handler.TaskErrorReviewSupHandler;
import io.boot.fast.services.feign.CompanyInfoContext;
import io.boot.fast.services.feign.client.TaskErrorBaseClientSup;
import io.boot.fast.services.feign.client.TaskErrorReviewClientSup;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.ITaskErrorReviewService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@Api(tags = "审查预警表")
@RequestMapping("/business/taskErrorSupReview")
@PreAuthorize("@ss.hasPermi('business:taskErrorSupReview')")
public class TaskErrorReviewSupController extends BaseController {

    @Autowired
    private TaskErrorReviewClientSup reviewSupClient;

    @Autowired
    private TaskErrorReviewSupHandler taskErrorReviewSupHandler;

    @Resource
    private ICompanyInfoService companyInfoService;

    @Resource
    private ITaskErrorReviewService taskErrorReviewService;

    @Resource
    private TaskErrorBaseClientSup taskErrorBaseClientSup;

    /**
     * 审查预警列表接口
     *
     * @return
     */
    @PostMapping("/selectList")
    @ApiOperation("审查预警列表接口")
    public R<PageResult<TaskErrorReviewRes>> selectList(@RequestBody TaskErrorReviewRes taskErrorBase) {
        try {
            if (StringUtils.isBlank(getCooperativeCompanyCode())) {
                return R.success(PageResult.of(new ArrayList<>()));
            }
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            taskErrorBase.setExceptionType(2);
            taskErrorBase.setServiceCompanyId(getCompanyId());
            R<PageResult<TaskErrorReviewRes>> list = reviewSupClient.selectListPlus(taskErrorBase);
            return list;
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }


    @PostMapping("/v1/getUserProblemList")
    @ApiOperation("获取用户问题反馈表")
    public R<PageResult<TaskErrCompRes>> getUserProblemList(@RequestBody TaskErrReviewReq taskErrorBase) {
        try {
            if (StringUtils.isBlank(getCooperativeCompanyCode())) {
                return R.success(PageResult.of(new ArrayList<>()));
            }
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            return taskErrorReviewSupHandler.selectTaskErrorList(taskErrorBase);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    @PostMapping("/v1/selectList")
    @ApiOperation("审查预警列表接口")
    public R<PageResult<TaskErrCompRes>> selectTaskErrorList(@RequestBody TaskErrReviewReq taskErrorBase) {
        try {
            if (StringUtils.isBlank(getCooperativeCompanyCode())) {
                return R.success(PageResult.of(new ArrayList<>()));
            }
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            return taskErrorReviewSupHandler.selectTaskErrorList(taskErrorBase);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    /**
     * 审查预警列表接口
     *
     * @return
     */
    @PostMapping("/insert")
    @ApiOperation("合规端提交审查数据")
    public R<TaskErrorReviewRes> insert(@RequestBody TaskErrorReviewRes taskErrorBase) {
        try {
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            taskErrorBase.setCompanyId(Integer.valueOf(getCompanyId().toString()));
            taskErrorBase.setReviewType(2);
            taskErrorBase.setReviewStatus("0");
            R<TaskErrorReviewRes> insertitem = reviewSupClient.hginsert(taskErrorBase);
            if (null == insertitem.getData()) {
                return R.error("合规端提交审查数据失败");
            } else {
                return insertitem;
            }
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    @PostMapping("/updateHG")
    @ApiOperation("合规端修改审查数据")
    public R<TaskErrorReviewRes> updateHG(@RequestBody TaskErrorReviewRes taskErrorBase) {
        try {
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            taskErrorBase.setReviewType(2);
            R<TaskErrorReviewRes> insertitem = reviewSupClient.updateHG(taskErrorBase);
            if (null == insertitem.getData()) {
                return R.error("合规端修改审查数据失败");
            } else {
                return insertitem;
            }
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    @PostMapping("/batchUpdateHG")
    @ApiOperation("合规端修改审查数据")
    public R<TaskErrorReviewRes> batchUpdateHG(@RequestBody TaskErrorReviewRes taskErrorReviewRes) {
        try {
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            if (CollectionUtils.isEmpty(taskErrorReviewRes.getIds())) {
                return R.error("请选择数据");
            }
            taskErrorReviewRes.setReviewType(2);
            taskErrorReviewRes.getIds().forEach(id -> {
                taskErrorReviewRes.setId(id);
                reviewSupClient.updateHG(taskErrorReviewRes);
            });
            return R.success();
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
    public R<TaskErrorReviewRes> detailsById(@RequestParam("id") Long id) {
        try {
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            return reviewSupClient.detailsById(id);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    @ApiOperation("合规端整改审批")
    @GetMapping("/submitFlowHg")
    public R<Boolean> submitFlowHg(@RequestParam("tableid") Long tableid) {
        try {
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            R<Boolean> bres = reviewSupClient.submitFlowHg(tableid);
            if (null != bres) return R.success(true);
            else return R.error("合规端整改审批失败");
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    @ApiOperation("合规同意或退回 企业端问题移交到企业端")
    @GetMapping("/approvalReviewHg")
    public R<Boolean> approvalReviewHg(@RequestParam Integer id, @RequestParam String reason) {
        try {
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            return reviewSupClient.approvalReviewHg(id, reason);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    @ApiOperation("合规同意或退回 企业端问题移交到企业端")
    @PostMapping("/batchApprovalReviewHg")
    public R<Boolean> batchApprovalReviewHg(@RequestBody AppealEventParam param) {
        try {
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            if (CollectionUtils.isEmpty(param.getIds())) {
                return R.error("请选择数据");
            }
            param.getIds().forEach(id -> {
                reviewSupClient.approvalReviewHg(id.intValue(), param.getReason());
            });
            return R.success(true);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }


    @ApiOperation("同意或退回")
    @GetMapping("/approvalReview")
    public R<Boolean> approvalReview(@RequestParam Integer id, @RequestParam Integer agree) {
        TaskErrorReview review = taskErrorReviewService.getById(id);
        review.setReviewStatus(agree);
        review.setReviewType(agree);
        review.setErrorSource(review.getCompanyName());
        try {
            taskErrorReviewService.update(review);
            taskErrorReviewService.addReviewLog(review, 2, Objects.equals(agree, 1) ? "同意" : "退回");
            return R.success();
        } catch (Exception e) {
            return R.error("操作失败");
        }
    }


    @ApiOperation("合规端异常申诉")
    @GetMapping("/submitFlowHgAppeal")
    public R<Boolean> submitFlowHgAppeal(@RequestParam("tableid") Long tableid) {
        try {
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            return reviewSupClient.submitFlowHgAppeal(tableid);
        } catch (Exception e) {
            return R.error("合规端异常申诉失败");

        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }


    @GetMapping("/appeal")
    @ApiOperation("异常申诉")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "审查ID", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "appealDesc", value = "申诉原因", dataTypeClass = String.class)
    })
    public R<Boolean> hgAppeal(@RequestParam("id") Integer id, @RequestParam(value = "appealDesc", required = false) String appealDesc, @RequestParam(value = "attach", required = false) String attach) {
        try {
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            return reviewSupClient.hgAppeal(id, appealDesc, attach, getCompanyName());
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }


    @PostMapping("/appealIds")
    @ApiOperation("批量异常申诉")
    public R<Boolean> hgAppealIds(@RequestBody AppealEventParam param) {
        try {
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            List<Long> ids = param.getIds();
            if (CollectionUtils.isNotEmpty(ids)) {
                ids.forEach(id -> {
                    reviewSupClient.hgAppeal(Integer.valueOf(id.toString()), param.getAppealDesc(), param.getAttach(), getCompanyName());
                });
            }
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
        return R.success();
    }

    @GetMapping("/reviewToAppeal")
    @ApiOperation("合规端从预警审查走异常申诉")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "审查ID", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "appealDesc", value = "申诉原因", dataTypeClass = String.class)
    })
    public R<Boolean> reviewToAppeal(@RequestParam("id") Long id, @RequestParam(value = "appealDesc", required = false) String appealDesc, @RequestParam(value = "attach", required = false) String attach) {
        try {
            if (StringUtils.isBlank(getCooperativeCompanyCode())) {
                return R.success(true);
            }
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            return taskErrorBaseClientSup.appealEvent(id, appealDesc, attach, getCompanyName());
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    @PostMapping("/batchReviewToAppeal")
    @ApiOperation("合规端从预警审查走异常申诉")
    public R<Boolean> batchReviewToAppeal(@RequestBody AppealEventParam param) {
        try {
            if (StringUtils.isBlank(getCooperativeCompanyCode())) {
                return R.success(true);
            }
            if (CollectionUtils.isEmpty(param.getIds())) {
                return R.error("id为空");
            }
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);

            param.getIds().forEach(
                    id -> {
                        taskErrorBaseClientSup.appealEvent(id, param.getAppealDesc(), param.getAttach(), getCompanyName());
                    }
            );
            return R.success(true);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    @ApiOperation("各个环节分类统计数量")
    @GetMapping("/getCountByBusinessType")
    public R<Map<String, Integer>> getCountByBusinessType(@RequestParam(value = "exceptionType", required = false) Integer exceptionType, @RequestParam(value = "serviceCompanyId", required = false) Long serviceCompanyId) {
        try {
            if (StringUtils.isBlank(getCooperativeCompanyCode())) {
                return R.success(new HashMap<>());
            }
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            exceptionType = 2;
            serviceCompanyId = getCompanyId();
            return reviewSupClient.getCountByBusinessType(exceptionType, serviceCompanyId);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    @ApiOperation("统计异常发起方")
    @GetMapping("/getCountByErrorSource")
    public R<Map<String, Integer>> getCountByErrorSource(@RequestParam(value = "exceptionType", required = false) Integer exceptionType, @RequestParam(value = "serviceCompanyId", required = false) Long serviceCompanyId) {
        try {
            if (StringUtils.isBlank(getCooperativeCompanyCode())) {
                return R.success(new HashMap<>());
            }
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            exceptionType = 2;
            serviceCompanyId = getCompanyId();
            return reviewSupClient.getCountByErrorSource(exceptionType, serviceCompanyId);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    @ApiOperation("统计风险等级")
    @GetMapping("/getCountByRiskLevel")
    public R<Map<String, Integer>> getCountByRiskLevel(@RequestParam(value = "exceptionType", required = false) Integer exceptionType, @RequestParam(value = "serviceCompanyId", required = false) Long serviceCompanyId) {
        try {
            if (StringUtils.isBlank(getCooperativeCompanyCode())) {
                return R.success(new HashMap<>());
            }
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            exceptionType = 2;
            serviceCompanyId = getCompanyId();
            return reviewSupClient.getCountByRiskLevel(exceptionType, serviceCompanyId);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    @ApiOperation("统计操作状态")
    @GetMapping("/getCountByStatus")
    public R<Map<String, List<Map<String, Integer>>>> getCountByStatus(@RequestParam(value = "days", required = false) Integer days, @RequestParam(value = "exceptionType", required = false) Integer exceptionType, @RequestParam(value = "serviceCompanyId", required = false) Long serviceCompanyId, @RequestParam(value = "type") Integer type) {
        try {
            if (StringUtils.isBlank(getCooperativeCompanyCode())) {
                return R.success(new HashMap<>());
            }
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            exceptionType = 2;
            serviceCompanyId = getCompanyId();
            return reviewSupClient.getCountByStatus(days, exceptionType, serviceCompanyId, type);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    @ApiOperation("获取合作企业及自身列表")
    @GetMapping("/errorSourceList")
    public R<Set<String>> errorSourceList() {
        Set<String> list = new HashSet<>();
        List<CompanyInfo> companyInfos = companyInfoService.list(Wrappers.lambdaQuery(CompanyInfo.class)
                .eq(CompanyInfo::getIsDel, 0));
        //根据code分类
        Map<String, CompanyInfo> companyCodeMap = companyInfos.stream()
                .collect(Collectors.toMap(
                        CompanyInfo::getCompanyCode,
                        company -> company,
                        (existing, replacement) -> existing
                ));
        //根据id分类
        Map<Long, CompanyInfo> companyIdMap = companyInfos.stream()
                .collect(Collectors.toMap(
                        CompanyInfo::getId,
                        company -> company,
                        (existing, replacement) -> existing
                ));
        Long companyId = getLoginUser().getCompanyId();

        CompanyInfo ownCompanyInfo = companyIdMap.get(companyId);
        list.add(ownCompanyInfo.getCompanyName());
        CompanyInfo hzCompanyInfo = companyCodeMap.get(ownCompanyInfo.getCooperativeCompanyCode());
        list.add(hzCompanyInfo.getCompanyName());
        return R.success(list);
    }
}
