package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.company.model.CooperativeEnterpriseApplyBody;
import io.boot.fast.api.company.model.req.CooperativeEnterpriseApplyReq;
import io.boot.fast.api.government.model.req.CompanyInfoReq;
import io.boot.fast.api.government.model.res.CompanyListRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.dao.domain.entity.CooperativeEnterpriseApply;

import java.util.List;

/**
 * @author wzg
 */
public interface ICooperativeEnterpriseApplyService extends IService<CooperativeEnterpriseApply> {

    R<Boolean> insert(CooperativeEnterpriseApply enterpriseApply);

    CooperativeEnterpriseApply detailsByCompanyCodeAndCompanyId(Long serviceCompanyId, String cooperativeCompanyCode);

    Boolean approval(CooperativeEnterpriseApply enterpriseApply);

    List<CooperativeEnterpriseApply> selectList(CooperativeEnterpriseApplyReq enterpriseApply);

    R<PageResult<CompanyListRes>> selectCompanyList(CompanyInfoReq req);

    R<CompanyListRes> detailsCompanyById(Long companyId);

    R<Boolean> deleteByServiceCompanyId(Long[] serviceCompanyId);

    R<PageResult<CooperativeEnterpriseApplyBody>> selectListRes(CooperativeEnterpriseApplyReq enterpriseApplyReq);
}
