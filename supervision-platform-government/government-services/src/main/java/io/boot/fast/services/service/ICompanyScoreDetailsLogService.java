package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.CompanyScaleCoefficientDto;
import io.boot.fast.dao.domain.entity.CompanyScaleCoefficient;
import io.boot.fast.dao.domain.entity.CompanyScoreDetailsLog;

import java.util.List;

/**
 * @author wzg
 * @description 企业规模系数关联类
 * @createDate 2025-12-21 17:53:45
 */
public interface ICompanyScoreDetailsLogService extends IService<CompanyScoreDetailsLog> {

    /**
     * 查询配置列表
     *
     * @param scoreDetailsLog
     * @return
     */
    List<CompanyScoreDetailsLog> selectList(CompanyScoreDetailsLog scoreDetailsLog);

    /**
     * 新增配置
     *
     * @param scoreDetailsLog
     */
    R<Void> insert(CompanyScoreDetailsLog scoreDetailsLog);

    /**
     * 修改配置
     *
     * @param scoreDetailsLog
     */
    R<Void> update(CompanyScoreDetailsLog scoreDetailsLog);

}
