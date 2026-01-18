package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.government.model.res.TaskErrorReviewRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.entity.CompanyCoefficientConfig;
import io.boot.fast.dao.domain.entity.CompanyInfo;

import java.util.List;

/**
 * @author wzg
 * @description 企业规模系数配置类
 * @createDate 2025-12-21 17:53:45
 */
public interface ICompanyCoefficientConfigService extends IService<CompanyCoefficientConfig> {

    /**
     * 查询配置列表
     *
     * @param coefficientConfig
     * @return
     */
    List<CompanyCoefficientConfig> selectList(CompanyCoefficientConfig coefficientConfig);

    /**
     * 查询配置
     *
     * @return
     */
    CompanyCoefficientConfig details();

    /**
     * 新增配置
     *
     * @param coefficientConfig
     */
    R<Boolean> insert(CompanyCoefficientConfig coefficientConfig);

    /**
     * 修改配置
     *
     * @param coefficientConfig
     */
    R<Boolean> update(CompanyCoefficientConfig coefficientConfig);

    /**
     * 计算企业规模系数
     *
     * @return
     */
    void calculateCoefficient();

    /**
     * 计算企业异常扣分
     *
     * @return
     */
    void addErrorScoreLog(TaskErrorReviewRes reviewRes, Integer penalty, CompanyInfo companyInfo, String errorCode);

    /**
     * 计算企业加分
     *
     * @return
     */
    void calculateAddScore(Long companyId, String businessType, String businessCode);
}
