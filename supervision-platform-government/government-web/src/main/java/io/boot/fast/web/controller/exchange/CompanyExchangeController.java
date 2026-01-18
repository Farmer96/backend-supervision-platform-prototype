package io.boot.fast.web.controller.exchange;

import io.boot.fast.api.government.CompanyAptitudeApi;
import io.boot.fast.api.government.CompanyRegisterApi;
import io.boot.fast.api.government.model.CompanyAptitudeBody;
import io.boot.fast.api.government.model.CompanyRegisterBody;
import io.boot.fast.api.government.model.CompanyRegisterResult;
import io.boot.fast.common.annotation.NoAuthRequited;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.*;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.common.utils.DateUtil;
import io.boot.fast.dao.domain.dto.workflow.NodeApproveDto;
import io.boot.fast.dao.domain.dto.workflow.SubmitFlowDto;
import io.boot.fast.dao.domain.entity.CompanyAptitude;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.helper.ConfigHelper;
import io.boot.fast.services.service.IAnnouncementNoticeService;
import io.boot.fast.services.service.ICompanyAptitudeService;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.IFlowProcessService;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @author qq
 */
@RestController
public class CompanyExchangeController extends BaseController implements CompanyRegisterApi, CompanyAptitudeApi {

    @Resource
    private ICompanyInfoService companyInfoService;

    @Resource
    private ICompanyAptitudeService companyAptitudeService;

    @Resource
    private IFlowProcessService flowProcessService;

    @Resource
    private IAnnouncementNoticeService announcementNoticeService;


    @Override
    @NoAuthRequited
    public R<CompanyRegisterResult> companyRegister(CompanyRegisterBody body) {
        CompanyInfo companyInfo = new CompanyInfo();
        companyInfo.setCompanyName(body.getCompanyName());
        companyInfo.setCompanyType(body.getCompanyType());
        companyInfo.setCompanyUrl(body.getCompanyUrl());
        companyInfo.setCompanySwitch(CompanySwitch.OPEN.getIntCode());
        return R.success(companyInfoService.register(companyInfo));
    }

    @Override
    public R<Boolean> companyAptitude(CompanyAptitudeBody body) {
        Long companyId = getCompanyId();
        String dataId = body.getDataId();
        boolean isNew = true;
        CompanyAptitude companyAptitude = companyAptitudeService.selectByCompanyIdAndDataId(companyId, dataId);
        if (Objects.isNull(companyAptitude)) {
            companyAptitude = new CompanyAptitude();
        } else {
            if (!AptitudeApprovalStatus.FAILED.getCode().equals(companyAptitude.getAptitudeApprovalStatus())) {
                throw new BusinessException("资质待审核，无需重复上报");
            }
            isNew = Objects.isNull(companyAptitude.getFlowProcessId());
        }
        if (isNew) {
            SubmitFlowDto submitFlowDto = new SubmitFlowDto();
            submitFlowDto.setCompanyId(companyId);
            submitFlowDto.setBusinessId(dataId);
            submitFlowDto.setBusinessType(FlowBusinessTypeEnum.COMPANY.getBusinessType());
            submitFlowDto.setSubmitUserId(getUserId());
            String workFlowCode = ConfigHelper.parseConfigCache(FlowBusinessTypeEnum.COMPANY.getBusinessType(), s -> s, SubmitFlowDto.COMMON_WORKFLOW);
            submitFlowDto.setWorkflowCode(workFlowCode);
            R<Long> longR = flowProcessService.submitFlow(submitFlowDto, getLoginUser());
            if (longR.isSuccess()) {
                Long processId = longR.getData();
                companyAptitude.setFlowProcessId(processId);
                companyAptitude.setFlowProcessStatus(FlowProcessStatusEnum.APPROVAL.getStatus());
            }
        } else {
            NodeApproveDto nodeApproveDto = new NodeApproveDto();
            nodeApproveDto.setProcessId(companyAptitude.getFlowProcessId());
            nodeApproveDto.setNodeAction(FlowProcessNodeActionEnum.AGREE.getAction());
            nodeApproveDto.setApprovalOpinion("重新提交");
            nodeApproveDto.setApprovalUserId(getUserId());
            R<Long> longR = flowProcessService.resubmitFlow(nodeApproveDto, getLoginUser());
            if (longR.isSuccess()) {
                companyAptitude.setFlowProcessStatus(FlowProcessStatusEnum.APPROVAL.getStatus());
            }
        }
        companyAptitude.setCompanyId(companyId);
        companyAptitude.setDataId(dataId);
        companyAptitude.setAptitudeType(body.getAptitudeType());
        companyAptitude.setCompanyType(body.getCompanyType());
        companyAptitude.setAptitudeCode(body.getAptitudeCode());
        companyAptitude.setAptitudeFileName(body.getAptitudeFileName());
        companyAptitude.setAptitudeFileType(body.getAptitudeFileType());
        companyAptitude.setAptitudeFileUrl(body.getAptitudeFileUrl());
        companyAptitude.setAptitudeInfo(body.getAptitudeInfo());
        companyAptitude.setAptitudeEndTime(DateUtil.parseDate(body.getAptitudeEndTime()));
        companyAptitude.setAptitudeStartTime(DateUtil.parseDate(body.getAptitudeStartTime()));
        companyAptitude.setAptitudeApprovalStatus(AptitudeApprovalStatus.WAITING.getCode());
        boolean res = companyAptitudeService.addOrUpdate(companyAptitude);
        if (res){
            // 发送通知消息
            String title = "企业资质待审批通知";
            String content = "收到" + body.getCompanyName() + "发起的资质申请待审批，资质编号【" + body.getAptitudeCode() + "】，请及时处理!";
            announcementNoticeService.sendNoticeMessage(title, content, NoticeBusinessTypeEnum.COMPANY_ZZ.getBusinessType());
        }
        return R.success(res);
    }
}
