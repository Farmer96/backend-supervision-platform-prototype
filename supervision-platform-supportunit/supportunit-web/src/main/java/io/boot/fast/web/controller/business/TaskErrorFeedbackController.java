package io.boot.fast.web.controller.business;

import io.boot.fast.api.government.model.res.TaskErrorFeedbackRes;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.feign.CompanyInfoContext;
import io.boot.fast.services.feign.client.TaskErrorFeedbackClientSup;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.IFeedbackInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;

@RestController
@Api(tags = "问题反馈信息表")
@RequestMapping("/business/feedbackInfo")
@PreAuthorize("@ss.hasPermi('business:feedbackInfo')")
public class TaskErrorFeedbackController extends BaseController{
    @Autowired
    private IFeedbackInfoService iFeedbackInfoService;

    @Autowired
    private TaskErrorFeedbackClientSup feedbackClientSup;

    @Resource
    private ICompanyInfoService companyInfoService;

    /**
     * 反馈信息表
     * @ArchiverePortinfoDto
     * @return
     */
    @PostMapping("/selectList")
    @ApiOperation("反馈信息表接口")
    public R<PageResult<TaskErrorFeedbackRes>> selectList(TaskErrorFeedbackRes portinfo) {
        try {
            if (StringUtils.isBlank(getCooperativeCompanyCode())) {
                return R.success(PageResult.of(new ArrayList<>()));
            }
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            portinfo.setExceptionType(2);
            R<PageResult<TaskErrorFeedbackRes>> list = feedbackClientSup.list(portinfo);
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
    public R<TaskErrorFeedbackRes> detailsById(@RequestParam("id") Long id) {
        try {
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            return feedbackClientSup.detailsById(id);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }

    }

    /**
     * 修改问题反馈
     */
    @Log(title = "问题反馈管理", businessType = OperateType.UPDATE)
    @PostMapping("/update")
    @ApiOperation("修改问题反馈")
    public R<TaskErrorFeedbackRes> update(@RequestBody @Validated({UpdateGroup.class}) TaskErrorFeedbackRes taskErrorFeedbackRes) {
        try {
            CompanyInfo companyInfo = companyInfoService.selectByCode(getCooperativeCompanyCode());
            CompanyInfoContext.setCompanyInfo(companyInfo);
            return feedbackClientSup.update(taskErrorFeedbackRes);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }




}
