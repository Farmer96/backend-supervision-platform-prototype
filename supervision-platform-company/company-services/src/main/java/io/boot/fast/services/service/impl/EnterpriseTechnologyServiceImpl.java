package io.boot.fast.services.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.api.company.model.req.EnterpriseTechnologyReq;
import io.boot.fast.api.government.model.req.SubmitFlowReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.*;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.dao.domain.entity.EnterpriseTechnology;
import io.boot.fast.dao.mapper.EnterpriseTechnologyMapper;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.feign.client.EnterpriseTechnologyGovClient;
import io.boot.fast.services.feign.client.FlowProcessClient;
import io.boot.fast.services.service.IAnnouncementNoticeService;
import io.boot.fast.services.service.IEnterpriseTechnologyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;

@Slf4j
@Service
public class EnterpriseTechnologyServiceImpl extends ServiceImpl<EnterpriseTechnologyMapper, EnterpriseTechnology> implements IEnterpriseTechnologyService {
    @Autowired
    private EnterpriseTechnologyMapper enterpriseTechnologyMapper;
    @Autowired
    private FlowProcessClient flowProcessClient;
    @Autowired
    private TransactionTemplate transactionTemplate;
    @Autowired
    private EnterpriseTechnologyGovClient enterpriseTechnologyGovClient;
    @Autowired
    private IAnnouncementNoticeService noticeService;

    @Override
    public R<Void> submitFlow(Long id, LoginUser loginUser) {
        log.debug("数据提交政府端审批:{}", id);
        EnterpriseTechnology enterpriseTechnology = enterpriseTechnologyMapper.selectById(id);
        if (enterpriseTechnology == null) {
            return R.error("没有查询到数据");
        }
        SubmitFlowReq submitFlowReq = new SubmitFlowReq();
        submitFlowReq.setBusinessType(FlowBusinessTypeEnum.QYJS.getBusinessType());
        submitFlowReq.setBusinessId(enterpriseTechnology.getTechnologyCode());
        submitFlowReq.setSubmitUserId(loginUser.getUserId());
        submitFlowReq.setProcessId(enterpriseTechnology.getProcessId());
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
        EnterpriseTechnology enterpriseTechnology = enterpriseTechnologyMapper.selectOne(Wrappers.lambdaQuery(EnterpriseTechnology.class)
                .eq(EnterpriseTechnology::getTechnologyCode, approveNotifyReq.getBusinessId())
                .last("limit 1"));
        if (enterpriseTechnology == null) {
            throw new BusinessException("没有查询到业务id[" + approveNotifyReq.getBusinessId() + "]的数据");
        }

        enterpriseTechnology.setUpdateTime(LocalDateTime.now());
        enterpriseTechnology.setAuditStatus(approveNotifyReq.getFenceProcessStatus());
        FlowProcessStatusEnum flowProcessStatusEnum = FlowProcessStatusEnum.getByStatus(approveNotifyReq.getFenceProcessStatus());
        boolean needSendNotice = false; // 标记是否需要发送通知
        boolean isApproved = false;     // 标记是否为通过状态（用于区分驳回）
        if (flowProcessStatusEnum == null) {
            throw new BusinessException("无法识别流程状态[" + approveNotifyReq.getFenceProcessStatus() + "]");
        }
        switch (flowProcessStatusEnum) {
            case APPROVAL: {//申请已提交
                enterpriseTechnology.setAuditStatus(ProcessStatus.SQZ.getCode());
                enterpriseTechnology.setProcessId(approveNotifyReq.getProcessId());
                break;
            }
            case RETURN: {//申请驳回
                enterpriseTechnology.setAuditStatus(ProcessStatus.SQBH.getCode());
                enterpriseTechnology.setReturnTime(LocalDateTime.now());
                enterpriseTechnology.setAuditTime(LocalDateTime.now());
                enterpriseTechnology.setReturnReason(approveNotifyReq.getApprovalOpinion());
                needSendNotice = true;
                break;
            }
            case COMPLETE: {//申请通过
                enterpriseTechnology.setAuditStatus(ProcessStatus.SQTG.getCode());
                enterpriseTechnology.setAuditTime(LocalDateTime.now());
                needSendNotice = true;
                isApproved = true;
                break;
            }
            default: {
                throw new BusinessException("无法处理该流程状态");
            }
        }
        transactionTemplate.executeWithoutResult(status -> {
            enterpriseTechnologyMapper.updateById(enterpriseTechnology);
        });
        try {
            EnterpriseTechnologyReq enterpriseTechnologyReq = new EnterpriseTechnologyReq();
            BeanUtils.copyProperties(enterpriseTechnology, enterpriseTechnologyReq);
            enterpriseTechnologyGovClient.pushData(enterpriseTechnologyReq);
            if (needSendNotice) {
                // 发送通知消息
                String title;
                String content;
                if (isApproved) {
                    title= "企业技术申请通过通知";
                    content = "您申请的"+enterpriseTechnology.getTechName()+"【"+enterpriseTechnology.getTechnologyCode()+"】已审批通过";
                } else {
                    title= "企业技术申请驳回通知";
                    content = "您申请的"+enterpriseTechnology.getTechName()+"【"+enterpriseTechnology.getTechnologyCode()+"】已审批驳回，驳回原因：" + approveNotifyReq.getApprovalOpinion();
                }
                noticeService.sendNoticeMessage(title, content, NoticeBusinessTypeEnum.SUBJECT.getBusinessType());
            }
        } catch (RuntimeException e) {
            log.error("将数据发送到政府端报错:", e);
        }
        return R.success();
    }
}