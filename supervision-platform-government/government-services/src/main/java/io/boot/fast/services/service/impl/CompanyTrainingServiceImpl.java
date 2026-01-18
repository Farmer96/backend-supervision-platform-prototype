package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.government.model.res.CompanyTrainingRes;
import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.*;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.common.utils.bean.BeanUtils;
import io.boot.fast.dao.domain.dto.CompanyTrainingAuditDto;
import io.boot.fast.dao.domain.dto.CompanyTrainingDto;
import io.boot.fast.dao.domain.dto.workflow.NodeApproveDto;
import io.boot.fast.dao.domain.dto.workflow.SubmitFlowDto;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.entity.CompanyTraining;
import io.boot.fast.dao.domain.entity.ComplianceTechnology;
import io.boot.fast.dao.domain.vo.AptitudeCountVo;
import io.boot.fast.dao.domain.vo.CompanyTrainingFlowListVo;
import io.boot.fast.dao.domain.vo.workflow.CurrentNodeVo;
import io.boot.fast.dao.mapper.CompanyTrainingMapper;
import io.boot.fast.services.feign.CompanyInfoContext;
import io.boot.fast.services.feign.client.CompanyTrainingApprovalNotifyClient;
import io.boot.fast.services.helper.ConfigHelper;
import io.boot.fast.services.helper.DictHelper;
import io.boot.fast.services.helper.SecurityUtils;
import io.boot.fast.services.service.ICompanyCoefficientConfigService;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.ICompanyTrainingService;
import io.boot.fast.services.service.IFlowProcessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import static io.boot.fast.services.helper.SecurityUtils.getLoginUser;
import static io.boot.fast.services.helper.SecurityUtils.getUserId;

/**
 * @author qq
 */
@Service
public class CompanyTrainingServiceImpl extends ServiceImpl<CompanyTrainingMapper, CompanyTraining> implements ICompanyTrainingService {

    @Resource
    private ICompanyInfoService companyInfoService;

    @Resource
    private CompanyTrainingMapper companyTrainingMapper;

    @Resource
    private CompanyTrainingApprovalNotifyClient companyTrainingApprovalNotifyClient;

    @Resource
    private IFlowProcessService flowProcessService;

    @Autowired
    private ICompanyCoefficientConfigService coefficientConfigService;

    @Override
    public CompanyTraining selectByCompanyIdAndDataId(Long companyId, String dataId) {
        return companyTrainingMapper.selectOne(Wrappers.<CompanyTraining>lambdaQuery()
                .eq(CompanyTraining::getServiceCompanyId, companyId)
                .eq(CompanyTraining::getDataId, dataId)
                .last(" limit 1"));
    }

    @Override
    public CompanyTraining detailsById(Long Id) {
        CompanyTraining companyTraining = companyTrainingMapper.selectById(Id);
        // 查询流程信息
        if (companyTraining.getFlowProcessId() != null) {
            companyTraining.setFlowProcessVo(flowProcessService.queryProcess(companyTraining.getFlowProcessId()));
        }
        return companyTraining;
    }

    @Override
    public Boolean addOrUpdate(CompanyTraining companyTraining) {
        return this.saveOrUpdate(companyTraining);
    }

    @Override
    public CompanyTraining selectByCompanyCodeAndDataID(String companyCode,String dataId)
    {
        return companyTrainingMapper.selectOne(Wrappers.<CompanyTraining>lambdaQuery()
        .eq(CompanyTraining::getCompanyCode, companyCode)
        .eq(CompanyTraining::getDataId, dataId));
    }
    
    /**
     * 培训审核
     *
     * @param dto
     */
    @Override
    public void audit(CompanyTrainingAuditDto dto) {
        CompanyTraining companyTraining = companyTrainingMapper.selectById(dto.getId());
        if (Objects.isNull(companyTraining)) {
            throw new BusinessException("培训不存在");
        }
//        if (!TrainingApprovalStatus.WAITING.getCode().equals(companyTraining.getTrainingApprovalStatus())) {
//            throw new BusinessException("培训无需审核");
//        }
        companyTraining.setApprovalTime(LocalDateTime.now());
        companyTraining.setApprovalStatus(dto.getResult() ? Integer.valueOf(AptitudeApprovalStatus.SUCCEED.getCode()) : Integer.valueOf(AptitudeApprovalStatus.FAILED.getCode()));
        companyTraining.setApprovalRemark(dto.getRemark());
        companyTraining.setFlowProcessStatus(dto.getResult() ? FlowProcessStatusEnum.COMPLETE.getStatus() : FlowProcessStatusEnum.RETURN.getStatus());
        companyTrainingMapper.updateById(companyTraining);

        CompletableFuture.runAsync(() -> {
            CompanyInfo companyInfo = companyInfoService.getById(companyTraining.getServiceCompanyId());
            try {
                CompanyInfoContext.setCompanyInfo(companyInfo);
                CompanyTrainingRes trainingRes = new CompanyTrainingRes();
                trainingRes.setId(Long.valueOf(companyTraining.getDataId()));
                trainingRes.setApprovalStatus(companyTraining.getApprovalStatus());
                trainingRes.setProcessId(dto.getProcessId());
                trainingRes.setApprovalRemark(companyTraining.getApprovalRemark());
                trainingRes.setProcessStatus(dto.getProcessStatus());
                companyTrainingApprovalNotifyClient.companyAptitudeNotify(trainingRes);
                // 添加加分记录
                if (dto.getProcessStatus() == ProcessStatus.SQTG.getCode()) {
                    coefficientConfigService.calculateAddScore(companyTraining.getServiceCompanyId(),
                            FlowBusinessTypeEnum.TRAINING.getBusinessType(), companyTraining.getTrainingCode());
                }
            } finally {
                CompanyInfoContext.removeCompanyInfo();
            }
        });
    }

    @Override
    public PageResult<CompanyTrainingFlowListVo> flowList(CompanyTrainingDto param) {
        List<CompanyTraining> list = companyTrainingMapper.selectList(getQW(param));
        if (CollectionUtils.isEmpty(list)) {
            return PageResult.empty(list);
        }
        Map<String, String> processStatusMap = DictHelper.getDictMap(DictTypeConstants.PROCESS_STATUS);
        Set<Long> processIdSet = list.stream().map(CompanyTraining::getFlowProcessId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, CurrentNodeVo> actionButtonMap = flowProcessService.queryActionButtonMap(processIdSet, SecurityUtils.getLoginUser());
        return PageResult.of(list, training -> {
            CompanyTrainingFlowListVo vo = new CompanyTrainingFlowListVo();
            BeanUtils.copyProperties(training, vo);
            Long flowProcessId = training.getFlowProcessId();
            if (Objects.nonNull(vo.getFlowProcessStatus())) {
                vo.setFlowProcessStatusText(processStatusMap.get(training.getFlowProcessStatus().toString()));
            }
            if (Objects.nonNull(flowProcessId) && actionButtonMap.containsKey(flowProcessId)) {
                vo.setCurrentNode(actionButtonMap.get(flowProcessId));
            }
            return vo;
        });
    }

    @Override
    public AptitudeCountVo trainingCountByCompanyId(Long companyId) {
        return companyTrainingMapper.trainingCountByCompanyId(companyId);
    }

   public Boolean trainingPush(CompanyTrainingRes res, Long companyId) {

       String dataId = res.getId().toString();

       CompanyTraining training = this.selectByCompanyIdAndDataId(companyId, dataId);

       // 校验企业培训是否允许重新提交
       if (training != null && AptitudeApprovalStatus.FAILED.getIntCode() != training.getApprovalStatus()) {
           throw new BusinessException("企业培训待审核，无需重复上报");
       }

       // 新建或重新提交流程
       if (training == null || training.getFlowProcessId() == null) {
           training = initCompanyTrainingIfNull(training);
           startNewFlow(training, companyId, dataId);
       } else {
           resubmitFlow(training);
       }

       // 更新业务字段
       fillCompanyTraining(training, res, companyId, dataId);

       return this.addOrUpdate(training);
   }

    private CompanyTraining initCompanyTrainingIfNull(CompanyTraining aptitude) {
        return aptitude == null ? new CompanyTraining() : aptitude;
    }

    private void startNewFlow(CompanyTraining aptitude, Long companyId, String dataId) {
        SubmitFlowDto submitFlowDto = new SubmitFlowDto();
        submitFlowDto.setCompanyId(companyId);
        submitFlowDto.setBusinessId(dataId);
        submitFlowDto.setBusinessType(FlowBusinessTypeEnum.TRAINING.getBusinessType());
        submitFlowDto.setSubmitUserId(getUserId());

        String workFlowCode = ConfigHelper.parseConfigCache(
                FlowBusinessTypeEnum.TRAINING.getBusinessType(),
                s -> s,
                SubmitFlowDto.COMMON_WORKFLOW
        );
        submitFlowDto.setWorkflowCode(workFlowCode);

        R<Long> result = flowProcessService.submitFlow(submitFlowDto, getLoginUser());
        if (result.isSuccess()) {
            aptitude.setFlowProcessId(result.getData());
            aptitude.setFlowProcessStatus(FlowProcessStatusEnum.APPROVAL.getStatus());
        }
    }

    private void resubmitFlow(CompanyTraining aptitude) {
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

    private void fillCompanyTraining(CompanyTraining training, CompanyTrainingRes trainingRes,
                                     Long companyId, String dataId) {
        BeanUtils.copyProperties(trainingRes, training);
        training.setDataId(dataId);
        training.setServiceCompanyId(companyId);
        training.setApprovalStatus(AptitudeApprovalStatus.WAITING.getIntCode());
    }

    /**
     * 构建查询参数
     *
     * @param trainingDto
     * @return
     */
    private LambdaQueryWrapper<CompanyTraining> getQW(CompanyTrainingDto trainingDto) {
        if (trainingDto == null) {
            trainingDto = new CompanyTrainingDto();
        }
        LambdaQueryWrapper<CompanyTraining> lambdaQueryWrapper = Wrappers.lambdaQuery(CompanyTraining.class)
                .eq(CompanyTraining::getIsDel, DeleteStatus.ACTIVE.getCode())
                .like(StringUtils.isNotBlank(trainingDto.getTrainingTitle()), CompanyTraining::getTrainingTitle, trainingDto.getTrainingTitle())
                .eq(StringUtils.isNotBlank(trainingDto.getTrainingCode()), CompanyTraining::getTrainingCode, trainingDto.getTrainingCode())
                .eq(StringUtils.isNotBlank(trainingDto.getCompanyCode()), CompanyTraining::getCompanyCode, trainingDto.getCompanyCode())
                .like(StringUtils.isNotBlank(trainingDto.getCompanyName()), CompanyTraining::getCompanyName, trainingDto.getCompanyName())
                .like(StringUtils.isNotBlank(trainingDto.getServiceCompanyName()), CompanyTraining::getServiceCompanyName, trainingDto.getServiceCompanyName())
                .eq(trainingDto.getReportStatus() != null, CompanyTraining::getReportStatus, trainingDto.getReportStatus())
                .eq(trainingDto.getProcessStatus() != null, CompanyTraining::getFlowProcessStatus, trainingDto.getProcessStatus())
                .gt(trainingDto.getCreateStartTime() != null, CompanyTraining::getCreateTime,trainingDto.getCreateStartTime())
                .lt(trainingDto.getCreateEndTime() != null, CompanyTraining::getCreateTime,trainingDto.getCreateEndTime())
                .gt(trainingDto.getApprovalStartTime() != null, CompanyTraining::getApprovalTime,trainingDto.getApprovalStartTime())
                .lt(trainingDto.getApprovalEndTime() != null, CompanyTraining::getApprovalTime,trainingDto.getApprovalEndTime()
                ).orderByAsc(CompanyTraining::getFlowProcessStatus).orderByDesc(CompanyTraining::getCreateTime)
                .orderByAsc(CompanyTraining::getReportStatus);
        return lambdaQueryWrapper;
    }
}
