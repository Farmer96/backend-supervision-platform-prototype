package io.boot.fast.web.controller.business;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.boot.fast.api.government.CompanyTrainingApi;
import io.boot.fast.api.government.model.res.CompanyTrainingRes;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.AptitudeApprovalStatus;
import io.boot.fast.common.enums.NoticeBusinessTypeEnum;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.dao.domain.dto.CompanyTrainingDto;
import io.boot.fast.dao.domain.entity.CompanyTraining;
import io.boot.fast.dao.domain.vo.CompanyTrainingFlowListVo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.IAnnouncementNoticeService;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.ICompanyTrainingService;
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
@Api(tags = "企业培训")
@RequestMapping("/business/companyTraining")
public class CompanyTrainingController extends BaseController implements CompanyTrainingApi {

    @Resource
    private ICompanyInfoService companyInfoService;

    @Resource
    private ICompanyTrainingService companyTrainingService;

    @Resource
    private IAnnouncementNoticeService announcementNoticeService;

    /**
     * 获取企业培训列表
     */
    @GetMapping("/list")
    @ApiOperation("获取企业培训列表")
    //@PreAuthorize("@ss.hasPermi('business:companyTraining')")
    @ApiImplicitParam(name = "companyId", value = "企业id", dataTypeClass = Long.class, paramType = "query", required = true)
    public R<List<CompanyTraining>> list(Long companyId) {
        LambdaQueryWrapper<CompanyTraining> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CompanyTraining::getCompanyId, companyId);
        wrapper.eq(CompanyTraining::getApprovalStatus, AptitudeApprovalStatus.SUCCEED.getIntCode());
        List<CompanyTraining> list = companyTrainingService.list(wrapper);
        return R.success(list);
    }

    /**
     * 获取企业培训列表
     */
    @GetMapping("/flow-list")
    @ApiOperation("获取企业培训审批列表")
   // @PreAuthorize("@ss.hasPermi('business:companyTraining')")
    public R<PageResult<CompanyTrainingFlowListVo>> flowList(CompanyTrainingDto param) {
        startPage();
        PageResult<CompanyTrainingFlowListVo> resList = companyTrainingService.flowList(param);
        return R.success(resList);
    }

    /**
     * 通过id查询企业培训详细信息
     *
     * @param id 主键ID
     * @return
     */
    @GetMapping("/detailsById")
    @ApiOperation("通过id查询企业培训详细信息")
    //@PreAuthorize("@ss.hasPermi('business:companyTraining')")
    public R<CompanyTraining> detailsById(@RequestParam("id") Long id) {
        return R.success(companyTrainingService.detailsById(id));
    }

    @Override
    @Log(title = "企业培训上传更新", businessType = OperateType.UPDATE)
    @PostMapping("/trainingPush")
    @ApiOperation("企业培训上传更新")
    public R<Boolean> trainingPush(@Validated @RequestBody CompanyTrainingRes body)
    {
        boolean res = companyTrainingService.trainingPush(body, getCompanyId());
        if (res){
            // 发送通知消息
            String title = "企业培训待审批通知";
            String content = "收到" + body.getServiceCompanyName() + "发起的【" + body.getTrainingTitle() + "】待审批，请及时处理!";
            announcementNoticeService.sendNoticeMessage(title, content, NoticeBusinessTypeEnum.TRAINING.getBusinessType());
        }
        return R.success(res);
    }

}
