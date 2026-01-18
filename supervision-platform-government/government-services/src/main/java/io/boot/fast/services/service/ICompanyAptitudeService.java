package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.dao.domain.dto.AptitudeFlowListParam;
import io.boot.fast.dao.domain.dto.CompanyAptitudeAuditDto;
import io.boot.fast.dao.domain.entity.CompanyAptitude;
import io.boot.fast.dao.domain.vo.AptitudeCountVo;
import io.boot.fast.dao.domain.vo.AptitudeFlowListVo;

/**
 * @author qq
 */
public interface ICompanyAptitudeService extends IService<CompanyAptitude> {

    CompanyAptitude selectByCompanyCodeAndDataID(String companyCode,String dataId);

    CompanyAptitude selectByCompanyIdAndDataId(Long companyId,String dataId);

    CompanyAptitude detailsById(Long Id);

    Boolean addOrUpdate(CompanyAptitude companyAptitude);

    void audit(CompanyAptitudeAuditDto dto);

    void auditZz(CompanyAptitudeAuditDto dto);

    PageResult<AptitudeFlowListVo> flowList(AptitudeFlowListParam param);

    /**
     * 企业资质状态统计
     *
     * @param companyId 删除数据
     * @return 结果
     */
    AptitudeCountVo aptitudeCountByCompanyId(Long companyId);
}
