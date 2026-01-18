package io.boot.fast.services.handler;


import io.boot.fast.api.government.model.CompanyAptitudeBody;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.*;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.common.utils.DateUtil;
import io.boot.fast.dao.domain.dto.workflow.NodeApproveDto;
import io.boot.fast.dao.domain.dto.workflow.SubmitFlowDto;
import io.boot.fast.dao.domain.entity.CompanyAptitude;
import io.boot.fast.services.helper.ConfigHelper;
import io.boot.fast.services.service.ICompanyAptitudeService;
import io.boot.fast.services.service.IFlowProcessService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import static io.boot.fast.services.helper.SecurityUtils.getLoginUser;
import static io.boot.fast.services.helper.SecurityUtils.getUserId;

@Component
@RequiredArgsConstructor
public class CompanyAptitudeGovHandler {

    private final ICompanyAptitudeService companyAptitudeService;
    private final IFlowProcessService flowProcessService;

    public Boolean companyAptitudezz(CompanyAptitudeBody body, Long companyId) {

        String dataId = body.getDataId();

        CompanyAptitude companyAptitude = companyAptitudeService.selectByCompanyIdAndDataId(companyId, dataId);

        // 校验资质是否允许重新提交
        if (companyAptitude != null && !AptitudeApprovalStatus.FAILED.getCode()
                .equals(companyAptitude.getAptitudeApprovalStatus())) {
            throw new BusinessException("资质待审核，无需重复上报");
        }

        // 新建或重新提交流程
        if (companyAptitude == null || companyAptitude.getFlowProcessId() == null) {
            companyAptitude = initCompanyAptitudeIfNull(companyAptitude);
            // 更新业务字段
            fillCompanyAptitude(companyAptitude, body, companyId, dataId);
            startNewFlow(companyAptitude, companyId, dataId);
        } else {
            fillCompanyAptitude(companyAptitude, body, companyId, dataId);
            resubmitFlow(companyAptitude);
        }

        return companyAptitudeService.addOrUpdate(companyAptitude);
    }



    private CompanyAptitude initCompanyAptitudeIfNull(CompanyAptitude aptitude) {
        return aptitude == null ? new CompanyAptitude() : aptitude;
    }

    private void startNewFlow(CompanyAptitude aptitude, Long companyId, String dataId) {
        SubmitFlowDto submitFlowDto = new SubmitFlowDto();
        submitFlowDto.setCompanyId(companyId);
        submitFlowDto.setBusinessId(dataId);
        String businessType = FlowBusinessTypeEnum.COMPANY.getBusinessType();
        if (aptitude.getCompanyType().equals(CompanyType.SERVICE.getDictCode())) {
            businessType = FlowBusinessTypeEnum.COMPANYZZ.getBusinessType();
        }
        submitFlowDto.setSubmitUserId(getUserId());

        String workFlowCode = ConfigHelper.parseConfigCache(
                businessType,
                s -> s,
                SubmitFlowDto.COMMON_WORKFLOW
        );
        submitFlowDto.setWorkflowCode(workFlowCode);
        submitFlowDto.setBusinessType(businessType);

        R<Long> result = flowProcessService.submitFlow(submitFlowDto, getLoginUser());
        if (result.isSuccess()) {
            aptitude.setFlowProcessId(result.getData());
            aptitude.setFlowProcessStatus(FlowProcessStatusEnum.APPROVAL.getStatus());
        }
    }

    private void resubmitFlow(CompanyAptitude aptitude) {
        NodeApproveDto nodeApproveDto = new NodeApproveDto();
        nodeApproveDto.setProcessId(aptitude.getFlowProcessId());
        nodeApproveDto.setNodeAction(FlowProcessNodeActionEnum.AGREE.getAction());
        nodeApproveDto.setApprovalOpinion("重新提交");
        nodeApproveDto.setApprovalUserId(getUserId());

        R<Long> result = flowProcessService.resubmitFlow(nodeApproveDto, getLoginUser());
        if (result.isSuccess()) {
            aptitude.setFlowProcessStatus(FlowProcessStatusEnum.APPROVAL.getStatus());
        }
    }

    private void fillCompanyAptitude(CompanyAptitude aptitude, CompanyAptitudeBody body,
                                     Long companyId, String dataId) {
        aptitude.setCompanyId(companyId);
        aptitude.setDataId(dataId);
        aptitude.setAptitudeType(body.getAptitudeType());
        aptitude.setCompanyCode(body.getCompanyCode());
        aptitude.setCompanyName(body.getCompanyName());
        aptitude.setAptitudeFileName(body.getAptitudeFileName());
        aptitude.setAptitudeFileType(body.getAptitudeFileType());
        aptitude.setAptitudeCode(body.getAptitudeCode());
        aptitude.setAptitudeFileUrl(body.getAptitudeFileUrl());
        aptitude.setAptitudeInfo(body.getAptitudeInfo());
        aptitude.setCompanyType(body.getCompanyType());
        aptitude.setAptitudeEndTime(DateUtil.parseDate(body.getAptitudeEndTime()));
        aptitude.setAptitudeStartTime(DateUtil.parseDate(body.getAptitudeStartTime()));
        aptitude.setAptitudeApprovalStatus(AptitudeApprovalStatus.WAITING.getCode());
    }


}
