package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.CompanyScaleCoefficientDto;
import io.boot.fast.dao.domain.entity.CompanyScaleCoefficient;

import java.util.List;

/**
 * @author wzg
 * @description 企业规模系数关联类
 * @createDate 2025-12-21 17:53:45
 */
public interface ICompanyScaleCoefficientService extends IService<CompanyScaleCoefficient> {

    /**
     * 查询配置列表
     *
     * @param scaleCoefficient
     * @return
     */
    List<CompanyScaleCoefficient> selectList(CompanyScaleCoefficientDto scaleCoefficient);

    /**
     * 新增配置
     *
     * @param scaleCoefficient
     */
    R<Void> insert(CompanyScaleCoefficient scaleCoefficient);

    /**
     * 修改配置
     *
     * @param scaleCoefficient
     */
    R<Void> update(CompanyScaleCoefficient scaleCoefficient);

}
