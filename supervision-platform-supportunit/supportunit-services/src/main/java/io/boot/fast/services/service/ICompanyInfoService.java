package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.government.model.CompanyRegisterResult;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.CompanyListDto;
import io.boot.fast.dao.domain.dto.QueryCompanyInfoDto;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.entity.SysUserCompany;
import io.boot.fast.dao.domain.vo.CompanyListVo;
import io.boot.fast.dao.domain.vo.CompanyOverviewVo;

import java.util.List;
import java.util.Map;

/**
 * @author qq
 */
public interface ICompanyInfoService extends IService<CompanyInfo> {

    CompanyInfo getCompanyInfo();

    CompanyInfo getCompanyInfoDefault();

    SysUserCompany getUserCompany(SysUserCompany userCompany);

    CompanyInfo getCompanyInfoByUserId(Long userId);

    /**
     * 查询企业列表
     *
     * @param queryCompanyInfoDto
     * @return
     */
    List<CompanyInfo> queryCompanyList(QueryCompanyInfoDto queryCompanyInfoDto);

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

    /**
     * 企业注册
     * @param companyInfo
     * @return
     */
    CompanyRegisterResult register(CompanyInfo companyInfo);

    CompanyInfo selectByAccessKey(String accessKey, String accessSecret);

    Map<Long,CompanyInfo> getCompanyMap();

    CompanyOverviewVo overview();

    List<CompanyListVo> selectPageList(CompanyListDto param);

    void initCompanyInfo(CompanyInfo companyInfo);

    boolean switchCompany(boolean switchStatus);

    boolean updateCompanyScore(Long companyId, Double score);
    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    R<Void> deleteByIds(Long[] ids);

    boolean update(CompanyInfo companyInfo);

    CompanyInfo getCompanyDetailInfo(Long companyId);
}
