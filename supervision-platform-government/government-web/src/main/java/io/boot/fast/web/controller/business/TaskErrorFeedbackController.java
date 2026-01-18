package io.boot.fast.web.controller.business;

import io.boot.fast.api.government.model.res.TaskErrorFeedbackRes;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.feign.CompanyInfoContext;
import io.boot.fast.services.feign.client.TaskErrorFeedbackClientGovern;
import io.boot.fast.services.service.ICompanyInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Api(tags = "问题反馈表")
@RequestMapping("/business/feedback")
public class TaskErrorFeedbackController extends BaseController {

    @Autowired
    private TaskErrorFeedbackClientGovern feedbackClientGovern;

    @Autowired
    private ICompanyInfoService icompanyInfoService;

    /**
     * 问题反馈查询列表接口
     *
     * @return
     */
    @GetMapping("/selectList")
    @ApiOperation("问题反馈查询列表接口")
    @PreAuthorize("@ss.hasPermi('business:feedback')")
    public R<PageResult<TaskErrorFeedbackRes>> selectList(TaskErrorFeedbackRes feedbackRes) {
        try {
            CompanyInfo companyInfo = icompanyInfoService.getById(1);
            CompanyInfoContext.setCompanyInfo(companyInfo);
            R<PageResult<TaskErrorFeedbackRes>> list = feedbackClientGovern.list(feedbackRes);
            return list;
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
    @PreAuthorize("@ss.hasPermi('business:feedback')")
    public R<TaskErrorFeedbackRes> detailsById(@RequestParam("id") Long id) {

        try {
            CompanyInfo companyInfo = icompanyInfoService.getById(1);;
            CompanyInfoContext.setCompanyInfo(companyInfo);
            return feedbackClientGovern.detailsById(id);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    /**
     * 修改问题反馈
     */
    @Log(title = "修改问题反馈", businessType = OperateType.UPDATE)
    @ApiOperation("修改问题反馈")
    @PostMapping("/update")
    @PreAuthorize("@ss.hasPermi('business:feedback')")
    public R<TaskErrorFeedbackRes> update(@RequestBody @Validated({UpdateGroup.class}) TaskErrorFeedbackRes taskErrorFeedbackRes) {
        return feedbackClientGovern.update(taskErrorFeedbackRes);
    }

    
}
