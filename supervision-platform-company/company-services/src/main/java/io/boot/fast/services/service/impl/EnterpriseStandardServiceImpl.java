package io.boot.fast.services.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.api.government.model.req.EnterpriseStandardReq;
import io.boot.fast.api.government.model.req.SubmitFlowReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.*;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.dao.domain.entity.EnterpriseStandard;
import io.boot.fast.dao.domain.entity.EnterpriseStandardRelation;
import io.boot.fast.dao.mapper.EnterpriseStandardMapper;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.feign.client.EnterpriseStandardGovClient;
import io.boot.fast.services.feign.client.FlowProcessClient;
import io.boot.fast.services.service.IAnnouncementNoticeService;
import io.boot.fast.services.service.IEnterpriseStandardService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service
public class EnterpriseStandardServiceImpl extends ServiceImpl<EnterpriseStandardMapper, EnterpriseStandard> implements IEnterpriseStandardService {
    @Resource
    private EnterpriseStandardMapper enterpriseStandardMapper;
    @Resource
    private FlowProcessClient flowProcessClient;
    @Resource
    private TransactionTemplate transactionTemplate;
    @Resource
    private EnterpriseStandardGovClient enterpriseStandardGovClient;
    @Resource
    private IAnnouncementNoticeService noticeService;

    @Resource
    private EnterpriseStandardRelationServiceImpl standardRelationService;

    @Override
    public R<Void> submitFlow(Long id, LoginUser loginUser) {
        log.debug("数据提交政府端审批:{}", id);
        EnterpriseStandard enterpriseStandard = enterpriseStandardMapper.selectById(id);
        if (enterpriseStandard == null) {
            return R.error("没有查询到数据");
        }
        SubmitFlowReq submitFlowReq = new SubmitFlowReq();
        submitFlowReq.setBusinessType(FlowBusinessTypeEnum.QYBZ.getBusinessType());
        submitFlowReq.setBusinessId(enterpriseStandard.getStandardCode());
        submitFlowReq.setSubmitUserId(loginUser.getUserId());
        submitFlowReq.setProcessId(enterpriseStandard.getProcessId());
        log.debug("发起流程入参:{}", JSON.toJSONString(submitFlowReq));
        R<Long> longR = flowProcessClient.submitFlow(submitFlowReq);
        log.debug("发起流程出参:{}", JSON.toJSONString(longR));
        if (!longR.isSuccess()) {
            return R.error(longR.getMsg());
        }
        log.debug("发起流程成功,processId:{}", longR.getData());
        return R.success();
    }


    @Override
    public R<Void> submitFinalReview(Long id, LoginUser loginUser) {
        log.debug("数据提交政府端审批:{}", id);
        EnterpriseStandard enterpriseStandard = enterpriseStandardMapper.selectById(id);
        if (enterpriseStandard == null) {
            return R.error("没有查询到数据");
        }
        SubmitFlowReq submitFlowReq = new SubmitFlowReq();
        submitFlowReq.setBusinessType(FlowBusinessTypeEnum.QYBZ_FINAL.getBusinessType());
        submitFlowReq.setBusinessId(enterpriseStandard.getStandardCode());
        submitFlowReq.setSubmitUserId(loginUser.getUserId());
        submitFlowReq.setProcessId(enterpriseStandard.getFinalProcessId());
        log.debug("发起流程入参:{}", JSON.toJSONString(submitFlowReq));
        R<Long> longR = flowProcessClient.submitFlow(submitFlowReq);
        log.debug("发起流程出参:{}", JSON.toJSONString(longR));
        if (!longR.isSuccess()) {
            return R.error(longR.getMsg());
        }
        log.debug("发起流程成功,processId:{}", longR.getData());
        return R.success();
    }


    @Override
    public R<Void> approveNotify(ApproveNotifyReq approveNotifyReq) {
        log.debug("流程审批回调,approveNotifyReq:{}", JSON.toJSONString(approveNotifyReq));
        EnterpriseStandard enterpriseStandard = enterpriseStandardMapper.selectOne(Wrappers.lambdaQuery(EnterpriseStandard.class)
                .eq(EnterpriseStandard::getStandardCode, approveNotifyReq.getBusinessId())
                .last("limit 1"));
        if (enterpriseStandard == null) {
            throw new BusinessException("没有查询到业务id[" + approveNotifyReq.getBusinessId() + "]的数据");
        }

        enterpriseStandard.setUpdateTime(LocalDateTime.now());
        enterpriseStandard.setAuditStatus(approveNotifyReq.getFenceProcessStatus());
        FlowProcessStatusEnum flowProcessStatusEnum = FlowProcessStatusEnum.getByStatus(approveNotifyReq.getFenceProcessStatus());
        if (flowProcessStatusEnum == null) {
            throw new BusinessException("无法识别流程状态[" + approveNotifyReq.getFenceProcessStatus() + "]");
        }
        boolean needSendNotice = false; // 标记是否需要发送通知
        boolean isApproved = false;     // 标记是否为通过状态（用于区分驳回）
        switch (flowProcessStatusEnum) {
            case APPROVAL: {//申请已提交
                enterpriseStandard.setAuditStatus(FinalProcessStatus.SQZ.getCode());
                enterpriseStandard.setProcessId(approveNotifyReq.getProcessId());
                enterpriseStandard.setAuditStage(0);
                enterpriseStandard.appendHistoryProcessId(approveNotifyReq.getProcessId());
                break;
            }
            case RETURN: {//申请驳回
                enterpriseStandard.setAuditStatus(FinalProcessStatus.SQBH.getCode());
                enterpriseStandard.setReturnTime(LocalDateTime.now());
                enterpriseStandard.setAuditTime(LocalDateTime.now());
                enterpriseStandard.setReturnReason(approveNotifyReq.getApprovalOpinion());
                needSendNotice = true;
                break;
            }
            case COMPLETE: {//申请通过
                enterpriseStandard.setAuditStatus(FinalProcessStatus.SQTG.getCode());
                enterpriseStandard.setAuditStage(1);
                enterpriseStandard.setAuditTime(LocalDateTime.now());
                needSendNotice = true;
                isApproved = true;
                break;
            }
            default: {
                throw new BusinessException("无法处理该流程状态");
            }
        }
        transactionTemplate.executeWithoutResult(status -> {
            enterpriseStandardMapper.updateById(enterpriseStandard);
        });
        try {
            EnterpriseStandardReq enterpriseStandardReq = new EnterpriseStandardReq();
            BeanUtils.copyProperties(enterpriseStandard, enterpriseStandardReq);
            enterpriseStandardGovClient.pushData(enterpriseStandardReq);
            if (needSendNotice) {
                // 发送通知消息
                String title;
                String content;
                String auditStage;
                if (enterpriseStandard.getAuditStage() == 2) {
                    auditStage = "终审";
                } else {
                    auditStage = "初审";
                }
                if (isApproved) {
                    title = "企业标准" + auditStage + "申请通过通知";
                    content = "您申请的" + enterpriseStandard.getStandardName() + "【" + enterpriseStandard.getStandardCode() + "】" + auditStage + "已审批通过";
                } else {
                    title = "企业标准" + auditStage + "申请驳回通知";
                    content = "您申请的" + enterpriseStandard.getStandardName() + "【" + enterpriseStandard.getStandardCode() + "】" + auditStage + "已审批驳回，驳回原因：" + approveNotifyReq.getApprovalOpinion();
                }
                noticeService.sendNoticeMessage(title, content, NoticeBusinessTypeEnum.SUBJECT.getBusinessType());
            }
        } catch (RuntimeException e) {
            log.error("将数据发送到政府端报错:", e);
        }
        return R.success();
    }

    @Override
    public R<Void> approveFinalNotify(ApproveNotifyReq approveNotifyReq) {
        log.debug("流程审批回调,approveNotifyReq:{}", JSON.toJSONString(approveNotifyReq));
        EnterpriseStandard enterpriseStandard = enterpriseStandardMapper.selectOne(Wrappers.lambdaQuery(EnterpriseStandard.class)
                .eq(EnterpriseStandard::getStandardCode, approveNotifyReq.getBusinessId())
                .last("limit 1"));
        if (enterpriseStandard == null) {
            throw new BusinessException("没有查询到业务id[" + approveNotifyReq.getBusinessId() + "]的数据");
        }

        enterpriseStandard.setUpdateTime(LocalDateTime.now());
        enterpriseStandard.setAuditStatus(approveNotifyReq.getFenceProcessStatus());
        FlowProcessStatusEnum flowProcessStatusEnum = FlowProcessStatusEnum.getByStatus(approveNotifyReq.getFenceProcessStatus());
        if (flowProcessStatusEnum == null) {
            throw new BusinessException("无法识别流程状态[" + approveNotifyReq.getFenceProcessStatus() + "]");
        }
        switch (flowProcessStatusEnum) {
            case APPROVAL: {//申请已提交
                enterpriseStandard.setAuditStatus(ProcessStatus.SQZ.getCode());
                enterpriseStandard.setAuditStage(2);
                enterpriseStandard.setFinalProcessId(approveNotifyReq.getProcessId());
                enterpriseStandard.appendHistoryProcessId(approveNotifyReq.getProcessId());
                break;
            }
            case RETURN: {//申请驳回
                enterpriseStandard.setAuditStatus(ProcessStatus.SQBH.getCode());
                enterpriseStandard.setFinalReturnTime(LocalDateTime.now());
                enterpriseStandard.setFinalAuditTime(LocalDateTime.now());
                enterpriseStandard.setFinalReturnReason(approveNotifyReq.getApprovalOpinion());
                enterpriseStandard.setProcessId(null);
                enterpriseStandard.setFinalProcessId(null);
                break;
            }
            case COMPLETE: {//申请通过
                enterpriseStandard.setAuditStatus(ProcessStatus.SQTG.getCode());
                enterpriseStandard.setFinalAuditTime(LocalDateTime.now());
                break;
            }
            default: {
                throw new BusinessException("无法处理该流程状态");
            }
        }
        transactionTemplate.executeWithoutResult(status -> {
            enterpriseStandardMapper.updateById(enterpriseStandard);
        });
        try {
            EnterpriseStandardReq enterpriseStandardReq = new EnterpriseStandardReq();
            BeanUtils.copyProperties(enterpriseStandard, enterpriseStandardReq);
            enterpriseStandardGovClient.pushData(enterpriseStandardReq);
        } catch (RuntimeException e) {
            log.error("将数据发送到政府端报错:", e);
        }
        return R.success();
    }

}