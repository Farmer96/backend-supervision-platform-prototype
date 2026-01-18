package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.government.model.CompanyRegisterResult;
import io.boot.fast.dao.domain.dto.CompanyListDto;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.vo.CompanyListVo;

import java.util.List;

/**
 * @author qq
 */
public interface ICompanyInfoService extends IService<CompanyInfo> {

    CompanyInfo getCompanyInfo();

    CompanyInfo detailsById(Long companyId);

    /**
     * 根据企业companyCode查询企业
     *
     * @param companyCode
     * @return
     */
    CompanyInfo selectByCode(String companyCode);

    /**
     * 根据名称查询企业
     *
     * @param companyName
     * @return
     */
    CompanyInfo selectByName(String companyName);

    void initCompanyInfo(CompanyInfo companyInfo);

    boolean switchCompany(boolean switchStatus);

    List<CompanyListVo> selectPageList(CompanyListDto param);

    /**
     * 企业注册
     * @param companyInfo
     * @return
     */
    CompanyRegisterResult register(CompanyInfo companyInfo);

    boolean updateCompanyScore(Long companyId, Double score);

    /**
     * 企业修改
     * @param companyInfo
     * @return
     */
    boolean update(CompanyInfo companyInfo);
}
