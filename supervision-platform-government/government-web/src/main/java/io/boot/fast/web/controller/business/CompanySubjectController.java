package io.boot.fast.web.controller.business;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.boot.fast.api.government.CompanySubjectApi;
import io.boot.fast.api.government.model.res.CompanySubjectRes;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.AptitudeApprovalStatus;
import io.boot.fast.common.enums.NoticeBusinessTypeEnum;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.dao.domain.dto.CompanySubjectDto;
import io.boot.fast.dao.domain.entity.CompanySubject;
import io.boot.fast.dao.domain.vo.CompanySubjectFlowListVo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.IAnnouncementNoticeService;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.ICompanySubjectService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wzg
 */
@RestController
@Api(tags = "企业课题")
@RequestMapping("/business/companySubject")
public class CompanySubjectController extends BaseController implements CompanySubjectApi {

    @Resource
    private ICompanyInfoService companyInfoService;

    @Resource
    private ICompanySubjectService companySubjectService;

    @Resource
    private IAnnouncementNoticeService announcementNoticeService;

    /**
     * 获取企业课题列表
     */
    @GetMapping("/list")
    @ApiOperation("获取企业课题列表")
    //@PreAuthorize("@ss.hasPermi('business:companySubject')")
    @ApiImplicitParam(name = "companyId", value = "企业id", dataTypeClass = Long.class, paramType = "query", required = true)
    public R<List<CompanySubject>> list(Long companyId) {
        LambdaQueryWrapper<CompanySubject> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CompanySubject::getCompanyId, companyId);
        wrapper.eq(CompanySubject::getApprovalStatus, AptitudeApprovalStatus.SUCCEED.getIntCode());
        List<CompanySubject> list = companySubjectService.list(wrapper);
        return R.success(list);
    }

    /**
     * 获取企业课题列表
     */
    @GetMapping("/flow-list")
    @ApiOperation("获取企业课题审批列表")
    //@PreAuthorize("@ss.hasPermi('business:companySubject')")
    public R<PageResult<CompanySubjectFlowListVo>> flowList(CompanySubjectDto param) {
        startPage();
        PageResult<CompanySubjectFlowListVo> resList = companySubjectService.flowList(param);
        return R.success(resList);
    }

    /**
     * 通过id查询企业课题详细信息
     *
     * @param id 主键ID
     * @return
     */
    @GetMapping("/detailsById")
    @ApiOperation("通过id查询企业课题详细信息")
    //@PreAuthorize("@ss.hasPermi('business:companySubject')")
    public R<CompanySubject> detailsById(@RequestParam("id") Long id) {
        return R.success(companySubjectService.detailsById(id));
    }

    @Override
    @Log(title = "企业课题上传更新", businessType = OperateType.UPDATE)
    @PostMapping("/subjectPush")
    @ApiOperation("企业课题上传更新")
    public R<Boolean> subjectPush(@Validated @RequestBody CompanySubjectRes body)
    {
        boolean res = companySubjectService.subjectPush(body, getCompanyId());
        if (res){
            // 发送通知消息
            String title = "企业课题待审批通知";
            String content = "收到" + body.getServiceCompanyName() + "发起的【" + body.getSubjectTitle() + "】待审批，请及时处理!";
            announcementNoticeService.sendNoticeMessage(title, content, NoticeBusinessTypeEnum.SUBJECT.getBusinessType());
        }
        return R.success(res);
    }

}
