package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.government.model.CompanyRegisterResult;
import io.boot.fast.api.government.model.req.CompanyInfoReq;
import io.boot.fast.api.government.model.res.CompanyListRes;
import io.boot.fast.api.government.model.res.TaskErrorReviewRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.dao.domain.dto.CompanyListDto;
import io.boot.fast.dao.domain.dto.QueryCompanyInfoDto;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.vo.CompanyListVo;
import io.boot.fast.dao.domain.vo.CompanyStatisticsVo;
import io.boot.fast.services.domain.vo.company.CompanyOverviewVo;

import java.util.List;
import java.util.Map;

/**
 * @author qq
 */
public interface ICompanyInfoService extends IService<CompanyInfo> {

    /**
     * 查询企业列表
     *
     * @param queryCompanyInfoDto
     * @return
     */
    List<CompanyInfo> queryCompanyList(QueryCompanyInfoDto queryCompanyInfoDto);


    /**
     * 根据企业code 查询企业信息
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

    CompanyInfo selectByAccessKey(String accessKey);

    Map<Long,CompanyInfo> getCompanyMap();

    Map<String,CompanyInfo> getCompanyCodeMap();

    CompanyOverviewVo overview();

    List<CompanyListVo> selectPageList(CompanyListDto param);

    R<PageResult<CompanyListRes>> selectPageCompanyList(CompanyInfoReq req);

    boolean switchCompany(Long companyId, Boolean switchStatus);

    boolean switchCompanyAll(Boolean switchStatus);

    Boolean updateCompanyInfoApi(CompanyInfoReq companyInfo);

    /**
     * 删除接口
     *
     * @param ids 主键
     * @return
     */
    R<Void> deleteByIds(Long[] ids);

    /**
     * 更新企业信誉分
     * @return
     */
    void updateCompanyScore();

    /**
     * 根据企业ID更新企业信誉分
     * @return
     */
    void updateCompanyScoreById(Long companyId);

    void calculationCompanyScore();

    /**
     * 根据审查预警计算企业扣分
     * @return
     */
    void calculationErrorScore(TaskErrorReviewRes record, Long companyId);

    /**
     * 企业数量统计
     * @return
     */
    CompanyStatisticsVo companyCountStatistics(Integer year , Integer month);

    /**
     * 企业统计
     * @return
     */
    List<CompanyStatisticsVo> companyStatistics(Integer year);
}
