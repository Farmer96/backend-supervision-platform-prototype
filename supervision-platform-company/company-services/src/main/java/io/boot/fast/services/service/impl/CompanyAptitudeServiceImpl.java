package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.company.model.CompanyAptitudeApprovalNotifyBody;
import io.boot.fast.api.government.model.CompanyAptitudeBody;
import io.boot.fast.api.government.model.res.FlowProcessVoRes;
import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.AptitudeApprovalStatus;
import io.boot.fast.common.enums.AptitudeReportStatus;
import io.boot.fast.common.enums.CompanyType;
import io.boot.fast.common.enums.DeleteStatus;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.common.utils.DateUtil;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.dao.domain.dto.CompanyAptitudeDto;
import io.boot.fast.dao.domain.entity.CompanyAptitude;
import io.boot.fast.dao.domain.vo.AptitudeCountVo;
import io.boot.fast.dao.mapper.CompanyAptitudeMapper;
import io.boot.fast.dao.repository.CompanyAptitudeRepository;
import io.boot.fast.services.domain.vo.company.CompanyAptitudeListVo;
import io.boot.fast.services.feign.client.CompanyAptitudeClient;
import io.boot.fast.services.feign.client.FlowProcessClient;
import io.boot.fast.services.helper.DictHelper;
import io.boot.fast.services.helper.SecurityUtils;
import io.boot.fast.services.service.ICompanyAptitudeService;
import io.boot.fast.services.service.ICompanyInfoService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author qq
 */
@Service
public class CompanyAptitudeServiceImpl extends ServiceImpl<CompanyAptitudeMapper, CompanyAptitude> implements ICompanyAptitudeService {

    @Resource
    private CompanyAptitudeMapper companyAptitudeMapper;

    @Resource
    private CompanyAptitudeRepository companyAptitudeRepository;

    @Resource
    private ICompanyInfoService companyInfoService;

    @Resource
    private CompanyAptitudeClient companyAptitudeClient;

    @Resource
    private FlowProcessClient flowProcessClient;

    @Override
    public PageResult<CompanyAptitudeListVo> pageList(CompanyAptitudeDto aptitudeDto) {
        List<CompanyAptitude> list = companyAptitudeMapper.selectList(getQW(aptitudeDto));

        Map<String, String> typeMap = DictHelper.getDictMap(DictTypeConstants.APTITUDE_TYPE);
        Map<String, String> reportMap = DictHelper.getDictMap(DictTypeConstants.APTITUDE_REPORT_STATUS);
        Map<String, String> approvalMap = DictHelper.getDictMap(DictTypeConstants.APTITUDE_APPROVAL_STATUS);
        return PageResult.of(list, obj -> {
            CompanyAptitudeListVo vo = new CompanyAptitudeListVo();
            BeanUtils.copyProperties(obj, vo);
            vo.setAptitudeTypeText(typeMap.get(obj.getAptitudeType()));
            vo.setAptitudeReportStatusText(reportMap.get(obj.getAptitudeReportStatus()));
            vo.setAptitudeApprovalStatusText(approvalMap.get(obj.getAptitudeApprovalStatus()));
            return vo;
        });
    }

    @Override
    public Boolean add(CompanyAptitude companyAptitude) {
        companyAptitude.setAptitudeCode(GetAptitudeCode());
        companyAptitude.setCreateTime(LocalDateTime.now());
        companyAptitudeRepository.save(companyAptitude);
        return true;
    }

    private String GetAptitudeCode() {
        return companyAptitudeMapper.generateTaskCode("QYZZ");
    }

    @Override
    public Boolean update(CompanyAptitude companyAptitude) {
        CompanyAptitude db = companyAptitudeRepository.findById(companyAptitude.getId()).orElseThrow(() -> new BusinessException("资质不存在"));
        if (AptitudeApprovalStatus.WAITING.getCode().equals(db.getAptitudeApprovalStatus()) || AptitudeApprovalStatus.SUCCEED.getCode().equals(db.getAptitudeApprovalStatus())) {
            throw new BusinessException("资质已报备");
        }
        BaseEntity.copyPrototype(companyAptitude, db, "aptitudeReportStatus");
        db.setAptitudeReportStatus(AptitudeReportStatus.UNREPORTED.getCode());
        companyAptitudeRepository.save(db);
        return true;
    }

    @Override
    public Boolean delete(Long aptitudeId) {
        CompanyAptitude db = companyAptitudeRepository.findById(aptitudeId).orElseThrow(() -> new BusinessException("资质不存在"));
        if (AptitudeApprovalStatus.WAITING.getCode().equals(db.getAptitudeApprovalStatus()) || AptitudeApprovalStatus.FAILED.getCode().equals(db.getAptitudeApprovalStatus()) || AptitudeApprovalStatus.SUCCEED.getCode().equals(db.getAptitudeApprovalStatus())) {
            throw new BusinessException("资质已报备");
        }
        db.setIsDel(DeleteStatus.DELETED.getCode());
        companyAptitudeRepository.save(db);
        return true;
    }

    @Override
    public void report(Long aptitudeId) {
        CompanyAptitude companyAptitude = companyAptitudeMapper.selectById(aptitudeId);
        if (Objects.isNull(companyAptitude)) {
            throw new BusinessException("资质不存在");
        }
        if (AptitudeApprovalStatus.WAITING.getCode().equals(companyAptitude.getAptitudeApprovalStatus()) || AptitudeApprovalStatus.SUCCEED.getCode().equals(companyAptitude.getAptitudeApprovalStatus())) {
            throw new BusinessException("资质已报备");
        }
        CompanyAptitudeBody body = new CompanyAptitudeBody();
        body.setDataId(companyAptitude.getId().toString());
        body.setAptitudeType(companyAptitude.getAptitudeType());
        body.setAptitudeFileName(companyAptitude.getAptitudeFileName());
        body.setAptitudeType(companyAptitude.getAptitudeType());
        body.setAptitudeCode(companyAptitude.getAptitudeCode());
        body.setAptitudeFileUrl(companyAptitude.getAptitudeFileUrl());
        body.setAptitudeInfo(companyAptitude.getAptitudeInfo());
        body.setCompanyType(CompanyType.CAR.getCode());
        body.setCompanyName(SecurityUtils.getLoginUser().getCompanyName());
        if (Objects.nonNull(companyAptitude.getAptitudeStartTime())) {
            body.setAptitudeStartTime(DateUtil.parseDateToStr(DateUtil.YYYY_MM_DD_HH_MM_SS, companyAptitude.getAptitudeStartTime()));
        }
        if (Objects.nonNull(companyAptitude.getAptitudeEndTime())) {
            body.setAptitudeEndTime(DateUtil.parseDateToStr(DateUtil.YYYY_MM_DD_HH_MM_SS, companyAptitude.getAptitudeEndTime()));
        }
        R<Boolean> result = companyAptitudeClient.companyAptitude(body);
        companyAptitude.setAptitudeReportTime(new Date());
        if (result.isSuccess()) {
            companyAptitude.setAptitudeReportStatus(AptitudeReportStatus.REPORTED.getCode());
            companyAptitude.setAptitudeApprovalStatus(AptitudeApprovalStatus.WAITING.getCode());
            companyAptitudeRepository.save(companyAptitude);
        }
    }

    @Override
    public void approve(CompanyAptitudeApprovalNotifyBody body) {
        CompanyAptitude companyAptitude = companyAptitudeMapper.selectById(Long.valueOf(body.getDataId()));
        if (Objects.isNull(companyAptitude)) {
            throw new BusinessException("资质不存在");
        }
        if (AptitudeApprovalStatus.FAILED.getCode().equals(companyAptitude.getAptitudeApprovalStatus()) || AptitudeApprovalStatus.SUCCEED.getCode().equals(companyAptitude.getAptitudeApprovalStatus())) {
            throw new BusinessException("资质已审核");
        }
        companyAptitude.setAptitudeApprovalStatus(body.getAptitudeApprovalStatus());
        companyAptitude.setAptitudeApprovalRemark(body.getAptitudeApprovalRemark());
        companyAptitude.setProcessId(body.getProcessId());
        companyAptitude.setProcessStatus(body.getProcessStatus());
        companyAptitude.setApprovalTime(new Date());
        companyAptitudeRepository.save(companyAptitude);
    }

    @Override
    public AptitudeCountVo aptitudeCountByCompanyId(Long companyId){
        return companyAptitudeMapper.aptitudeCountByCompanyId(companyId);
    }

    @Override
    public CompanyAptitude detailsById(Long id)
    {
        CompanyAptitude companyAptitude = companyAptitudeMapper.selectById(id);
        if (companyAptitude.getProcessId() != null) {
            // 查询流程信息
            R<FlowProcessVoRes> resR =  flowProcessClient.queryProcessRes(companyAptitude.getProcessId());
            if (resR.isSuccess()){
                companyAptitude.setFlowProcessVo(resR.getData());
            }
        }

        return companyAptitudeMapper.selectById(id);
    }

    /**
     * 构建查询参数
     *
     * @param aptitudeDto 入参
     * @return
     */
    private LambdaQueryWrapper<CompanyAptitude> getQW(CompanyAptitudeDto aptitudeDto) {
        if (aptitudeDto == null) {
            aptitudeDto = new CompanyAptitudeDto();
        }
        return Wrappers.<CompanyAptitude>lambdaQuery()
                .eq(StringUtils.isNotEmpty(aptitudeDto.getAptitudeType()), CompanyAptitude::getAptitudeType, aptitudeDto.getAptitudeType())
                .eq(StringUtils.isNotEmpty(aptitudeDto.getAptitudeCode()), CompanyAptitude::getAptitudeCode, aptitudeDto.getCompanyCode())
                .eq(StringUtils.isNotEmpty(aptitudeDto.getAptitudeFileType()), CompanyAptitude::getAptitudeFileType, aptitudeDto.getAptitudeFileType())
                .like(StringUtils.isNotEmpty(aptitudeDto.getAptitudeFileName()), CompanyAptitude::getAptitudeFileName, aptitudeDto.getAptitudeFileName())
                .eq(StringUtils.isNotEmpty(aptitudeDto.getAptitudeReportStatus()), CompanyAptitude::getAptitudeReportStatus, aptitudeDto.getAptitudeReportStatus())
                .eq(StringUtils.isNotEmpty(aptitudeDto.getAptitudeApprovalStatus()), CompanyAptitude::getAptitudeApprovalStatus, aptitudeDto.getAptitudeApprovalStatus())
                .eq(StringUtils.isNotEmpty(aptitudeDto.getAptitudeApprovalStatus()), CompanyAptitude::getAptitudeApprovalStatus, aptitudeDto.getAptitudeApprovalStatus())
                .eq(StringUtils.isNotEmpty(aptitudeDto.getAptitudeApprovalStatus()), CompanyAptitude::getAptitudeApprovalStatus, aptitudeDto.getAptitudeApprovalStatus())
                .ge(aptitudeDto.getStartAptitudeReportTime() != null, CompanyAptitude::getAptitudeReportTime, aptitudeDto.getStartAptitudeReportTime())
                .le(aptitudeDto.getEndAptitudeReportTime() != null, CompanyAptitude::getAptitudeReportTime, aptitudeDto.getEndAptitudeReportTime())
                .eq(CompanyAptitude::getIsDel, DeleteStatus.ACTIVE.getCode())
                .orderByAsc(CompanyAptitude::getAptitudeReportStatus)
                .orderByAsc(CompanyAptitude::getAptitudeApprovalStatus)
                .orderByDesc(CompanyAptitude::getAptitudeReportTime)
                .orderByDesc(CompanyAptitude::getId);
    }
}
