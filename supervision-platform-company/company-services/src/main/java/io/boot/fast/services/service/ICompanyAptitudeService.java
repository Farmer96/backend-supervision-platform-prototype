package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.company.model.CompanyAptitudeApprovalNotifyBody;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.dao.domain.dto.CompanyAptitudeDto;
import io.boot.fast.dao.domain.entity.CompanyAptitude;
import io.boot.fast.dao.domain.vo.AptitudeCountVo;
import io.boot.fast.services.domain.vo.company.CompanyAptitudeListVo;

import java.util.List;

/**
 * @author qq
 */
public interface ICompanyAptitudeService extends IService<CompanyAptitude> {

    PageResult<CompanyAptitudeListVo> pageList(CompanyAptitudeDto aptitudeDto);

    Boolean add(CompanyAptitude companyAptitude);

    Boolean update(CompanyAptitude companyAptitude);

    Boolean delete(Long aptitudeId);

    void report(Long aptitudeId);

    void approve(CompanyAptitudeApprovalNotifyBody body);

    /**
     * 企业资质状态统计
     *
     * @param companyId 删除数据
     * @return 结果
     */
    AptitudeCountVo aptitudeCountByCompanyId(Long companyId);

    CompanyAptitude detailsById(Long id);
}

