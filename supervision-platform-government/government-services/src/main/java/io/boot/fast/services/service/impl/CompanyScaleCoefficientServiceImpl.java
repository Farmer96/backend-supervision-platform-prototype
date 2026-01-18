package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.DeleteStatus;
import io.boot.fast.dao.domain.dto.CompanyScaleCoefficientDto;
import io.boot.fast.dao.domain.entity.CompanyScaleCoefficient;
import io.boot.fast.dao.mapper.CompanyScaleCoefficientMapper;
import io.boot.fast.services.service.ICompanyScaleCoefficientService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class CompanyScaleCoefficientServiceImpl extends ServiceImpl<CompanyScaleCoefficientMapper, CompanyScaleCoefficient> implements ICompanyScaleCoefficientService {
    @Autowired
    private CompanyScaleCoefficientMapper coefficientMapper;

    @Override
    public List<CompanyScaleCoefficient> selectList(CompanyScaleCoefficientDto scaleCoefficient) {
        return coefficientMapper.selectList(getQW(scaleCoefficient));
    }

    @Override
    public R<Void> insert(CompanyScaleCoefficient scaleCoefficient) {
        coefficientMapper.insert(scaleCoefficient);
        return R.success();
    }

    @Override
    public R<Void> update(CompanyScaleCoefficient scaleCoefficient) {
        coefficientMapper.updateById(scaleCoefficient);
        return R.success();
    }

    /**
     * 企业规模系数关联查询
     *
     * @param scaleCoefficient
     * @return
     */
    private LambdaQueryWrapper<CompanyScaleCoefficient> getQW(CompanyScaleCoefficientDto scaleCoefficient) {
        if (scaleCoefficient == null) {
            scaleCoefficient = new CompanyScaleCoefficientDto();
        }
        return Wrappers.lambdaQuery(CompanyScaleCoefficient.class)
                .eq(scaleCoefficient.getCompanyId() != null, CompanyScaleCoefficient::getCompanyId, scaleCoefficient.getCompanyId())
                .eq(scaleCoefficient.getYearMonth() != null, CompanyScaleCoefficient::getYearMonth, scaleCoefficient.getYearMonth())
                .like(scaleCoefficient.getCompanyName() != null, CompanyScaleCoefficient::getCompanyName, scaleCoefficient.getCompanyName())
                .eq(scaleCoefficient.getCompanyCode() != null, CompanyScaleCoefficient::getCompanyCode, scaleCoefficient.getCompanyCode())
                .eq(CompanyScaleCoefficient::getIsDel, DeleteStatus.ACTIVE.getCode())
                .orderByDesc(CompanyScaleCoefficient::getId);
    }
}




