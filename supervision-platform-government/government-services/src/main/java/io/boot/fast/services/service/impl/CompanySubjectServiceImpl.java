package io.boot.fast.services.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.government.model.res.CompanySubjectRes;
import io.boot.fast.api.government.model.res.CompanySubjectRes;
import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.*;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.common.utils.bean.BeanUtils;
import io.boot.fast.dao.domain.dto.CompanySubjectAuditDto;
import io.boot.fast.dao.domain.dto.CompanySubjectDto;
import io.boot.fast.dao.domain.dto.ProblemsSolutionsDto;
import io.boot.fast.dao.domain.dto.workflow.NodeApproveDto;
import io.boot.fast.dao.domain.dto.workflow.SubmitFlowDto;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.entity.CompanySubject;
import io.boot.fast.dao.domain.entity.CompanySubject;
import io.boot.fast.dao.domain.vo.AptitudeCountVo;
import io.boot.fast.dao.domain.vo.CompanySubjectFlowListVo;
import io.boot.fast.dao.domain.vo.workflow.CurrentNodeVo;
import io.boot.fast.dao.mapper.CompanySubjectMapper;
import io.boot.fast.services.feign.CompanyInfoContext;
import io.boot.fast.services.feign.client.CompanySubjectApprovalNotifyClient;
import io.boot.fast.services.helper.ConfigHelper;
import io.boot.fast.services.helper.DictHelper;
import io.boot.fast.services.helper.SecurityUtils;
import io.boot.fast.services.service.ICompanyCoefficientConfigService;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.ICompanySubjectService;
import io.boot.fast.services.service.IFlowProcessService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import static io.boot.fast.services.helper.SecurityUtils.getLoginUser;
import static io.boot.fast.services.helper.SecurityUtils.getUserId;

/**
 * @author qq
 */
@Slf4j
@Service
public class CompanySubjectServiceImpl extends ServiceImpl<CompanySubjectMapper, CompanySubject> implements ICompanySubjectService {

    @Resource
    private ICompanyInfoService companyInfoService;

    @Resource
    private CompanySubjectMapper companySubjectMapper;

    @Resource
    private CompanySubjectApprovalNotifyClient companySubjectApprovalNotifyClient;

    @Resource
    private IFlowProcessService flowProcessService;

    @Autowired
    private ICompanyCoefficientConfigService coefficientConfigService;

    @Override
    public CompanySubject selectByCompanyIdAndDataId(Long companyId, String dataId) {
        return companySubjectMapper.selectOne(Wrappers.<CompanySubject>lambdaQuery()
                .eq(CompanySubject::getServiceCompanyId, companyId)
                .eq(CompanySubject::getDataId, dataId)
                .last(" limit 1"));
    }

    @Override
    public CompanySubject detailsById(Long Id) {
        CompanySubject companySubject = companySubjectMapper.selectById(Id);
        // 查询流程信息
        if (companySubject.getFlowProcessId() != null) {
            companySubject.setFlowProcessVo(flowProcessService.queryProcess(companySubject.getFlowProcessId()));
        }
        // 使用局部变量提高可读性和避免重复调用
        String solutions = companySubject.getProblemsSolutions();
        if (StringUtils.isBlank(solutions)) {
            // 为空时初始化为空集合避免NPE
            companySubject.setProblemsSolutionsDtoList(Collections.emptyList());
        } else {
            // 处理JSON解析的逻辑解耦
            parseInnovations(companySubject, solutions);
        }

        return companySubject;
    }

    private void parseInnovations(CompanySubject item, String solutionsJson) {
        try {
            List<ProblemsSolutionsDto> solutionsList =
                    JSON.parseObject(solutionsJson, new TypeReference<List<ProblemsSolutionsDto>>() {});
            item.setProblemsSolutionsDtoList(solutionsList);
        } catch (Exception e) {
            log.error("解析achievementsInnovations JSON失败 | ID: {} | JSON: {} | 错误: {}",
                    item.getId(), solutionsJson, e.getMessage());
            // 失败时设置空集合保证后续操作不报错
            item.setProblemsSolutionsDtoList(Collections.emptyList());
        }
    }

    @Override
    public Boolean addOrUpdate(CompanySubject companySubject) {
        return this.saveOrUpdate(companySubject);
    }

    @Override
    public CompanySubject selectByCompanyCodeAndDataID(String companyCode,String dataId)
    {
        return companySubjectMapper.selectOne(Wrappers.<CompanySubject>lambdaQuery()
        .eq(CompanySubject::getCompanyCode, companyCode)
        .eq(CompanySubject::getDataId, dataId).last(" limit 1"));
    }
    
    /**
     * 企业课题审核
     *
     * @param dto
     */
    @Override
    public void audit(CompanySubjectAuditDto dto) {
        CompanySubject companySubject = companySubjectMapper.selectById(dto.getId());
        if (Objects.isNull(companySubject)) {
            throw new BusinessException("企业课题不存在");
        }
//        if (!SubjectApprovalStatus.WAITING.getCode().equals(companySubject.getSubjectApprovalStatus())) {
//            throw new BusinessException("企业课题无需审核");
//        }
        companySubject.setApprovalTime(LocalDateTime.now());
        companySubject.setApprovalStatus(dto.getResult() ? Integer.valueOf(AptitudeApprovalStatus.SUCCEED.getCode()) : Integer.valueOf(AptitudeApprovalStatus.FAILED.getCode()));
        companySubject.setApprovalRemark(dto.getRemark());
        companySubject.setFlowProcessStatus(dto.getResult() ? FlowProcessStatusEnum.COMPLETE.getStatus() : FlowProcessStatusEnum.RETURN.getStatus());
        companySubjectMapper.updateById(companySubject);

        CompletableFuture.runAsync(() -> {
            CompanyInfo companyInfo = companyInfoService.getById(companySubject.getServiceCompanyId());
            try {
                CompanyInfoContext.setCompanyInfo(companyInfo);
                CompanySubjectRes subjectRes = new CompanySubjectRes();
                subjectRes.setId(Long.valueOf(companySubject.getDataId()));
                subjectRes.setApprovalStatus(companySubject.getApprovalStatus());
                subjectRes.setApprovalRemark(companySubject.getApprovalRemark());
                subjectRes.setProcessId(dto.getProcessId());
                subjectRes.setProcessStatus(dto.getProcessStatus());
                companySubjectApprovalNotifyClient.companyAptitudeNotify(subjectRes);
                // 添加加分记录
                if (dto.getProcessStatus() == ProcessStatus.SQTG.getCode()) {
                    coefficientConfigService.calculateAddScore(companySubject.getServiceCompanyId(),
                            FlowBusinessTypeEnum.SUBJECT.getBusinessType(), companySubject.getSubjectCode());
                }
            } finally {
                CompanyInfoContext.removeCompanyInfo();
            }
        });
    }

    @Override
    public PageResult<CompanySubjectFlowListVo> flowList(CompanySubjectDto param) {
        List<CompanySubject> list = companySubjectMapper.selectList(getQW(param));
        if (CollectionUtils.isEmpty(list)) {
            return PageResult.empty(list);
        }
        Map<String, String> processStatusMap = DictHelper.getDictMap(DictTypeConstants.PROCESS_STATUS);
        Set<Long> processIdSet = list.stream().map(CompanySubject::getFlowProcessId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, CurrentNodeVo> actionButtonMap = flowProcessService.queryActionButtonMap(processIdSet, SecurityUtils.getLoginUser());
        return PageResult.of(list, Subject -> {
            CompanySubjectFlowListVo vo = new CompanySubjectFlowListVo();
            BeanUtils.copyProperties(Subject, vo);
            Long flowProcessId = Subject.getFlowProcessId();
            if (Objects.nonNull(vo.getFlowProcessStatus())) {
                vo.setFlowProcessStatusText(processStatusMap.get(Subject.getFlowProcessStatus().toString()));
            }
            if (Objects.nonNull(flowProcessId) && actionButtonMap.containsKey(flowProcessId)) {
                vo.setCurrentNode(actionButtonMap.get(flowProcessId));
            }
            return vo;
        });
    }

    @Override
    public AptitudeCountVo SubjectCountByCompanyId(Long companyId) {
        return companySubjectMapper.subjectCountByCompanyId(companyId);
    }

    public Boolean subjectPush(CompanySubjectRes res, Long companyId) {

        String dataId = res.getId().toString();

        CompanySubject subject = this.selectByCompanyIdAndDataId(companyId, dataId);

        // 校验企业课题是否允许重新提交
        if (subject != null && AptitudeApprovalStatus.FAILED.getIntCode() != subject.getApprovalStatus()) {
            throw new BusinessException("企业课题待审核，无需重复上报");
        }

        // 新建或重新提交流程
        if (subject == null || subject.getFlowProcessId() == null) {
            subject = initCompanySubjectIfNull(subject);
            startNewFlow(subject, companyId, dataId);
        } else {
            resubmitFlow(subject);
        }

        // 更新业务字段
        fillCompanySubject(subject, res, companyId, dataId);

        return this.addOrUpdate(subject);
    }

    private CompanySubject initCompanySubjectIfNull(CompanySubject subject) {
        return subject == null ? new CompanySubject() : subject;
    }

    private void startNewFlow(CompanySubject aptitude, Long companyId, String dataId) {
        SubmitFlowDto submitFlowDto = new SubmitFlowDto();
        submitFlowDto.setCompanyId(companyId);
        submitFlowDto.setBusinessId(dataId);
        submitFlowDto.setBusinessType(FlowBusinessTypeEnum.SUBJECT.getBusinessType());
        submitFlowDto.setSubmitUserId(getUserId());

        String workFlowCode = ConfigHelper.parseConfigCache(
                FlowBusinessTypeEnum.SUBJECT.getBusinessType(),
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

    private void resubmitFlow(CompanySubject subject) {
        NodeApproveDto nodeApproveDto = new NodeApproveDto();
        nodeApproveDto.setProcessId(subject.getFlowProcessId());
        nodeApproveDto.setNodeAction(FlowProcessNodeActionEnum.AGREE.getAction());
        nodeApproveDto.setApprovalOpinion("重新提交");
        nodeApproveDto.setApprovalUserId(getUserId());

        R<Long> result = flowProcessService.resubmitFlow(nodeApproveDto, getLoginUser());
        if (result.isSuccess()) {
            subject.setFlowProcessStatus(FlowProcessStatusEnum.APPROVAL.getStatus());
        }
    }

    private void fillCompanySubject(CompanySubject subject, CompanySubjectRes subjectRes,
                                     Long companyId, String dataId) {
        BeanUtils.copyProperties(subjectRes, subject);
        subject.setDataId(dataId);
        subject.setServiceCompanyId(companyId);
        subject.setApprovalStatus(AptitudeApprovalStatus.WAITING.getIntCode());
    }

    /**
     * 构建查询参数
     *
     * @param SubjectDto
     * @return
     */
    private LambdaQueryWrapper<CompanySubject> getQW(CompanySubjectDto SubjectDto) {
        if (SubjectDto == null) {
            SubjectDto = new CompanySubjectDto();
        }
        LambdaQueryWrapper<CompanySubject> lambdaQueryWrapper = Wrappers.lambdaQuery(CompanySubject.class)
                .eq(CompanySubject::getIsDel, DeleteStatus.ACTIVE.getCode())
                .like(StringUtils.isNotBlank(SubjectDto.getSubjectTitle()), CompanySubject::getSubjectTitle, SubjectDto.getSubjectTitle())
                .eq(StringUtils.isNotBlank(SubjectDto.getSubjectCode()), CompanySubject::getSubjectCode, SubjectDto.getSubjectCode())
                .eq(StringUtils.isNotBlank(SubjectDto.getCompanyCode()), CompanySubject::getCompanyCode, SubjectDto.getCompanyCode())
                .like(StringUtils.isNotBlank(SubjectDto.getCompanyName()), CompanySubject::getCompanyName, SubjectDto.getCompanyName())
                .like(StringUtils.isNotBlank(SubjectDto.getServiceCompanyName()), CompanySubject::getServiceCompanyName, SubjectDto.getServiceCompanyName())
                .eq(SubjectDto.getReportStatus() != null, CompanySubject::getReportStatus, SubjectDto.getReportStatus())
                .eq(SubjectDto.getProcessStatus() != null, CompanySubject::getFlowProcessStatus, SubjectDto.getProcessStatus())
                .gt(SubjectDto.getCreateStartTime() != null, CompanySubject::getCreateTime,SubjectDto.getCreateStartTime())
                .lt(SubjectDto.getCreateEndTime() != null, CompanySubject::getCreateTime,SubjectDto.getCreateEndTime())
                .gt(SubjectDto.getApprovalStartTime() != null, CompanySubject::getApprovalTime,SubjectDto.getApprovalStartTime())
                .lt(SubjectDto.getApprovalEndTime() != null, CompanySubject::getApprovalTime,SubjectDto.getApprovalEndTime()
                ).orderByAsc(CompanySubject::getFlowProcessStatus).orderByDesc(CompanySubject::getCreateTime);
        return lambdaQueryWrapper;
    }
}
