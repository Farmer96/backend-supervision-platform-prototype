package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.government.model.res.CompanySubjectRes;
import io.boot.fast.api.government.model.res.CompanyTrainingRes;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.dao.domain.dto.CompanySubjectAuditDto;
import io.boot.fast.dao.domain.dto.CompanySubjectDto;
import io.boot.fast.dao.domain.entity.CompanySubject;
import io.boot.fast.dao.domain.vo.AptitudeCountVo;
import io.boot.fast.dao.domain.vo.CompanySubjectFlowListVo;

/**
 * @author wzg
 */
public interface ICompanySubjectService extends IService<CompanySubject> {

    CompanySubject selectByCompanyCodeAndDataID(String companyCode,String dataId);

    CompanySubject selectByCompanyIdAndDataId(Long companyId,String dataId);

    CompanySubject detailsById(Long Id);

    Boolean addOrUpdate(CompanySubject companySubject);

    void audit(CompanySubjectAuditDto dto);

    PageResult<CompanySubjectFlowListVo> flowList(CompanySubjectDto param);

    /**
     * 企业培训状态统计
     *
     * @param companyId 删除数据
     * @return 结果
     */
    AptitudeCountVo SubjectCountByCompanyId(Long companyId);

    Boolean subjectPush(CompanySubjectRes res, Long companyId);
}
