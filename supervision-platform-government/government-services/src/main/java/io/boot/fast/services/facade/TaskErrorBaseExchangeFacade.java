package io.boot.fast.services.facade;

import io.boot.fast.api.government.model.TaskErrorBaseAppealBody;
import io.boot.fast.api.government.model.TaskErrorBaseReportBody;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.*;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.dao.domain.dto.workflow.NodeApproveDto;
import io.boot.fast.dao.domain.dto.workflow.SubmitFlowDto;
import io.boot.fast.dao.domain.entity.TaskErrorBase;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.helper.ConfigHelper;
import io.boot.fast.services.helper.SecurityUtils;
import io.boot.fast.services.service.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * @author qq
 */
@Component
public class TaskErrorBaseExchangeFacade {

    @Resource
    private ITaskSonService taskSonService;

    @Resource
    private ITaskRunCarInfoService taskRunCarInfoService;

    @Resource
    private ITaskErrorBaseService taskErrorBaseService;

    @Resource
    private IFlowProcessService flowProcessService;

    @Autowired
    private ICompanyInfoService icompanyInfoService;

    @Resource
    private IAnnouncementNoticeService announcementNoticeService;

    public Boolean report(Long companyId, TaskErrorBaseReportBody body) {

        TaskErrorBase taskErrorBase = new TaskErrorBase();
        BeanUtils.copyProperties(body, taskErrorBase);

        taskErrorBase.setCompanyId(companyId);
        taskErrorBase.setDataId(body.getDataId());
        taskErrorBase.setTaskRunCarInfoId(Long.valueOf(body.getTaskRunCarInfoId()));
        taskErrorBase.setTaskCode(body.getTaskCode());
        taskErrorBase.setTaskSonCode(body.getTaskSonCode());
        taskErrorBase.setAppealStatus(EventAppealStatus.WAITING.getCode());
        taskErrorBase.setProcessStatus(EventProcessStatus.INITIAL.getCode());
        taskErrorBase.setCreateTime(LocalDateTime.now());
        return taskErrorBaseService.save(taskErrorBase);
    }

    public Boolean appeal(Long companyId, TaskErrorBaseAppealBody body) {
        TaskErrorBase taskErrorBase = taskErrorBaseService.selectByCompanyIdAndDataId(companyId, body.getDataId());
        if (Objects.isNull(taskErrorBase)) {
            throw new BusinessException("异常日志未报备");
        }

        if (EventAppealStatus.SUBMIT.getCode().equals(taskErrorBase.getAppealStatus()) || EventAppealStatus.SUCCEED.getCode().equals(taskErrorBase.getAppealStatus())) {
            throw new BusinessException("异常日志已申述");
        }
        taskErrorBase.setAppealStatus(EventAppealStatus.SUBMIT.getCode());
        taskErrorBase.setAppealDesc(body.getAppealDesc());
        taskErrorBase.setAttach(body.getAttach());
        LocalDateTime now = LocalDateTime.now();
        taskErrorBase.setAppealTime(now);
        taskErrorBase.setUpdateTime(now);

        Long flowProcessId = taskErrorBase.getFlowProcessId();
        if (Objects.isNull(flowProcessId)) {
            SubmitFlowDto submitFlowDto = new SubmitFlowDto();
            submitFlowDto.setCompanyId(companyId);
            submitFlowDto.setBusinessId(body.getDataId());
            submitFlowDto.setBusinessType(FlowBusinessTypeEnum.EVENT_APPEAL.getBusinessType());
            LoginUser loginUser = SecurityUtils.getLoginUser();
            submitFlowDto.setSubmitUserId(loginUser.getUserId());
            String workFlowCode = ConfigHelper.parseConfigCache(FlowBusinessTypeEnum.EVENT_APPEAL.getBusinessType(), s -> s, SubmitFlowDto.COMMON_WORKFLOW);
            submitFlowDto.setWorkflowCode(workFlowCode);
            R<Long> longR = flowProcessService.submitFlow(submitFlowDto, loginUser);
            if (longR.isSuccess()) {
                Long processId = longR.getData();
                taskErrorBase.setFlowProcessId(processId);
                taskErrorBase.setFlowProcessStatus(FlowProcessStatusEnum.APPROVAL.getStatus());
            }
        } else {
            NodeApproveDto nodeApproveDto = new NodeApproveDto();
            nodeApproveDto.setProcessId(flowProcessId);
            nodeApproveDto.setNodeAction(FlowProcessNodeActionEnum.AGREE.getAction());
            nodeApproveDto.setApprovalOpinion("重新提交");
            LoginUser loginUser = SecurityUtils.getLoginUser();
            nodeApproveDto.setApprovalUserId(loginUser.getUserId());
            R<Long> longR = flowProcessService.resubmitFlow(nodeApproveDto, loginUser);
            if (longR.isSuccess()) {
                taskErrorBase.setFlowProcessStatus(FlowProcessStatusEnum.APPROVAL.getStatus());
            }
        }

        return taskErrorBaseService.updateById(taskErrorBase);
    }

    public Boolean syncUpdate(Long companyId, TaskErrorBaseAppealBody body) {
        TaskErrorBase taskErrorBase = taskErrorBaseService.selectByCompanyIdAndDataId(companyId, body.getDataId());
        if (Objects.isNull(taskErrorBase)) {
            throw new BusinessException("异常日志未报备");
        }
        taskErrorBase.setStatus(body.getStatus());
        taskErrorBase.setUpdateTime(LocalDateTime.now());
        taskErrorBase.setProcessStatus(body.getProcessStatus());
        if (body.getProcessStatus() != null && body.getProcessStatus().equals("100")) {
            taskErrorBase.setAppealTime(LocalDateTime.now());
        }
        return taskErrorBaseService.updateById(taskErrorBase);
    }
}
