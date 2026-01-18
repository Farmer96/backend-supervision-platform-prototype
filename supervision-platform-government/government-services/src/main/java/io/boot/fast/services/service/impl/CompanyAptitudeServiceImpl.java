package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.company.model.CompanyAptitudeApprovalNotifyBody;
import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.AptitudeApprovalStatus;
import io.boot.fast.common.enums.FlowProcessStatusEnum;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.dao.domain.dto.AptitudeFlowListParam;
import io.boot.fast.dao.domain.dto.CompanyAptitudeAuditDto;
import io.boot.fast.dao.domain.entity.CompanyAptitude;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.vo.AptitudeCountVo;
import io.boot.fast.dao.domain.vo.AptitudeFlowListVo;
import io.boot.fast.dao.domain.vo.workflow.CurrentNodeVo;
import io.boot.fast.dao.mapper.CompanyAptitudeMapper;
import io.boot.fast.dao.repository.CompanyAptitudeRepository;
import io.boot.fast.services.feign.CompanyInfoContext;
import io.boot.fast.services.feign.client.CompanyAptitudeApprovalNotifyClient;
import io.boot.fast.services.feign.client.CompanyAptitudeApprovalZZNotifyClient;
import io.boot.fast.services.helper.DictHelper;
import io.boot.fast.services.helper.SecurityUtils;
import io.boot.fast.services.service.ICompanyAptitudeService;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.IFlowProcessService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * @author qq
 */
@Service
public class CompanyAptitudeServiceImpl extends ServiceImpl<CompanyAptitudeMapper, CompanyAptitude> implements ICompanyAptitudeService {

    @Resource
    private ICompanyInfoService companyInfoService;

    @Resource
    private CompanyAptitudeMapper companyAptitudeMapper;

    @Resource
    private CompanyAptitudeRepository companyAptitudeRepository;

    @Resource
    private CompanyAptitudeApprovalNotifyClient companyAptitudeApprovalNotifyClient;

    @Resource
    private CompanyAptitudeApprovalZZNotifyClient companyAptitudeApprovalNotifyZzClient;

    @Resource
    private IFlowProcessService flowProcessService;


    @Override
    public CompanyAptitude selectByCompanyIdAndDataId(Long companyId, String dataId) {
        return companyAptitudeMapper.selectOne(Wrappers.<CompanyAptitude>lambdaQuery().eq(CompanyAptitude::getCompanyId, companyId).eq(CompanyAptitude::getDataId, dataId));
    }

    @Override
    public CompanyAptitude detailsById(Long Id) {
        CompanyAptitude companyAptitude = companyAptitudeMapper.selectById(Id);
        // 查询流程信息
        if (companyAptitude.getFlowProcessId() != null) {
            companyAptitude.setFlowProcessVo(flowProcessService.queryProcess(companyAptitude.getFlowProcessId()));
        }
        return companyAptitude;
    }

    @Override
    public Boolean addOrUpdate(CompanyAptitude companyAptitude) {
        companyAptitudeRepository.save(companyAptitude);
        return true;
    }

    @Override
    public CompanyAptitude selectByCompanyCodeAndDataID(String companyCode,String dataId)
    {
        return companyAptitudeMapper.selectOne(Wrappers.<CompanyAptitude>lambdaQuery()
        .eq(CompanyAptitude::getCompanyCode, companyCode)
        .eq(CompanyAptitude::getDataId, dataId));
    }

    @Override
    public AptitudeCountVo aptitudeCountByCompanyId(Long companyId){
        return companyAptitudeMapper.aptitudeCountByCompanyId(companyId);
    }

    /**
     * 资质审核
     *
     * @param dto
     */
    @Override
    public void audit(CompanyAptitudeAuditDto dto) {
        CompanyAptitude companyAptitude = companyAptitudeMapper.selectById(dto.getId());
        if (Objects.isNull(companyAptitude)) {
            throw new BusinessException("资质不存在");
        }
//        if (!AptitudeApprovalStatus.WAITING.getCode().equals(companyAptitude.getAptitudeApprovalStatus())) {
//            throw new BusinessException("资质无需审核");
//        }
        companyAptitude.setAptitudeApprovalTime(LocalDateTime.now());
        companyAptitude.setAptitudeApprovalStatus(dto.getResult() ? AptitudeApprovalStatus.SUCCEED.getCode() : AptitudeApprovalStatus.FAILED.getCode());
        companyAptitude.setAptitudeApprovalRemark(dto.getRemark());
        companyAptitude.setFlowProcessStatus(dto.getResult() ? FlowProcessStatusEnum.COMPLETE.getStatus() : FlowProcessStatusEnum.RETURN.getStatus());
        companyAptitudeMapper.updateById(companyAptitude);

        CompletableFuture.runAsync(() -> {
            CompanyInfo companyInfo = companyInfoService.getById(companyAptitude.getCompanyId());
            try {
                CompanyInfoContext.setCompanyInfo(companyInfo);
                companyAptitudeApprovalNotifyClient.companyAptitudeNotify(new CompanyAptitudeApprovalNotifyBody(companyAptitude.getDataId(), companyAptitude.getAptitudeApprovalStatus(), dto.getRemark(), dto.getProcessId(), dto.getProcessStatus()));
            } finally {
                CompanyInfoContext.removeCompanyInfo();
            }
        });
    }

    @Override
    public void auditZz(CompanyAptitudeAuditDto dto)
    {
        CompanyAptitude companyAptitude = companyAptitudeMapper.selectById(dto.getId());
        if (Objects.isNull(companyAptitude)) {
            throw new BusinessException("资质不存在");
        }
//        if (!AptitudeApprovalStatus.WAITING.getCode().equals(companyAptitude.getAptitudeApprovalStatus())) {
//            throw new BusinessException("资质无需审核");
//        }
        companyAptitude.setAptitudeApprovalTime(LocalDateTime.now());
        companyAptitude.setAptitudeApprovalStatus(dto.getResult() ? AptitudeApprovalStatus.SUCCEED.getCode() : AptitudeApprovalStatus.FAILED.getCode());
        companyAptitude.setAptitudeApprovalRemark(dto.getRemark());
        companyAptitude.setFlowProcessStatus(dto.getResult() ? FlowProcessStatusEnum.COMPLETE.getStatus() : FlowProcessStatusEnum.RETURN.getStatus());
        companyAptitudeMapper.updateById(companyAptitude);

        CompletableFuture.runAsync(() -> {
            CompanyInfo companyInfo = companyInfoService.getById(companyAptitude.getCompanyId());
            try {
                CompanyInfoContext.setCompanyInfo(companyInfo);
                companyAptitudeApprovalNotifyZzClient.companyAptitudeNotify(new ApproveNotifyReq(companyAptitude.getDataId(), companyAptitude.getFlowProcessStatus(),companyAptitude.getFlowProcessId(), dto.getRemark()));
            } finally {
                CompanyInfoContext.removeCompanyInfo();
            }
        });
    }

    @Override
    public PageResult<AptitudeFlowListVo> flowList(AptitudeFlowListParam param) {
        List<AptitudeFlowListVo> list = companyAptitudeMapper.flowList(param);
        if (CollectionUtils.isEmpty(list)) {
            return PageResult.empty(list);
        }
        Map<String, String> companyTypeMap = DictHelper.getDictMap(DictTypeConstants.COMPANY_TYPE);
        Map<String, String> aptitudeTypeMap = DictHelper.getDictMap(DictTypeConstants.APTITUDE_TYPE);
        Map<String, String> processStatusMap = DictHelper.getDictMap(DictTypeConstants.PROCESS_STATUS);
        Set<Long> processIdSet = list.stream().map(AptitudeFlowListVo::getFlowProcessId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, CurrentNodeVo> actionButtonMap = flowProcessService.queryActionButtonMap(processIdSet, SecurityUtils.getLoginUser());
        for (AptitudeFlowListVo vo : list) {
            Long flowProcessId = vo.getFlowProcessId();
            vo.setCompanyTypeText(companyTypeMap.get(vo.getCompanyType()));
            vo.setAptitudeTypeText(aptitudeTypeMap.get(vo.getAptitudeType()));
            if (Objects.nonNull(vo.getFlowProcessStatus())) {
                vo.setFlowProcessStatusText(processStatusMap.get(vo.getFlowProcessStatus().toString()));
            }
            if (Objects.nonNull(flowProcessId) && actionButtonMap.containsKey(flowProcessId)) {
                vo.setCurrentNode(actionButtonMap.get(flowProcessId));
            }
        }
        return PageResult.of(list);
    }
}
