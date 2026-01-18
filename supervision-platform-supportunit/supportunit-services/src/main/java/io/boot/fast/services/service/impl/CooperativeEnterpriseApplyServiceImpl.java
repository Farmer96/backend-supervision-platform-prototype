package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.company.model.CooperativeEnterpriseApplyBody;
import io.boot.fast.api.company.model.req.CooperativeEnterpriseApplyReq;
import io.boot.fast.api.government.model.req.CompanyInfoReq;
import io.boot.fast.api.government.model.res.CompanyListRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.DeleteStatus;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.entity.CooperativeEnterpriseApply;
import io.boot.fast.dao.mapper.CooperativeEnterpriseApplyMapper;
import io.boot.fast.dao.repository.CompanyInfoRepository;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.ICooperativeEnterpriseApplyService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;

/**
 * @author qq
 */
@Service
public class CooperativeEnterpriseApplyServiceImpl extends ServiceImpl<CooperativeEnterpriseApplyMapper, CooperativeEnterpriseApply> implements ICooperativeEnterpriseApplyService {

    @Resource
    private CooperativeEnterpriseApplyMapper enterpriseApplyMapper;

    @Resource
    private CompanyInfoRepository companyInfoRepository;

    @Resource
    private ICompanyInfoService companyInfoService;


    @Override
    public Boolean insert(CooperativeEnterpriseApply enterpriseApply) {
        enterpriseApplyMapper.insert(enterpriseApply);
        return true;
    }

    @Override
    @Transactional
    public Boolean approval(CooperativeEnterpriseApply enterpriseApply) {
        enterpriseApplyMapper.updateById(enterpriseApply);
        if (enterpriseApply.getApplyStatus() == 1) {
            // 回调合规端添加合作企业关联信息
            //查询企业信息
            CompanyInfo companyInfo = companyInfoService.getById(enterpriseApply.getServiceCompanyId());
            if (companyInfo == null) {
              return false;
            }
            // 添加合作企业关联合作商关系
            companyInfo.setCooperativeCompanyCode(enterpriseApply.getCooperativeCompanyCode());
            companyInfoService.update(companyInfo);
        }
        return true;
    }

    @Override
    @Transactional
    public CooperativeEnterpriseApply detailsByCompanyCodeAndCompanyId(Long serviceCompanyId, String cooperativeCompanyCode) {
        LambdaQueryWrapper<CooperativeEnterpriseApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CooperativeEnterpriseApply::getServiceCompanyId, serviceCompanyId);
        wrapper.eq(CooperativeEnterpriseApply::getCooperativeCompanyCode, cooperativeCompanyCode);
        wrapper.eq(CooperativeEnterpriseApply::getIsDel, DeleteStatus.ACTIVE.getCode());
        wrapper.last(" limit 1 ");
        return enterpriseApplyMapper.selectOne(wrapper);
    }

    @Override
    public List<CooperativeEnterpriseApply> selectList(CooperativeEnterpriseApplyReq enterpriseApply) {
        if (Objects.isNull(enterpriseApply)) {
            return Collections.emptyList();
        }
        List<CooperativeEnterpriseApply> enterpriseApplyList = enterpriseApplyMapper.selectList(getQW(enterpriseApply));
        if (enterpriseApplyList.isEmpty()){
            return Collections.emptyList();
        }
        return enterpriseApplyList;
    }

    @Override
    public R<PageResult<CompanyListRes>> selectCompanyList(CompanyInfoReq req) {
        return null;
    }

    @Override
    public R<CompanyListRes> detailsCompanyById(Long companyId) {
        return null;
    }

    @Override
    public R<Boolean> deleteByServiceCompanyId(Long[] serviceCompanyIds) {
        // 1. 安全校验：防止 null 或空数组导致 SQL 异常
        if (serviceCompanyIds == null || serviceCompanyIds.length == 0) {
            return R.success(true); // 或者根据业务需求返回 false，通常认为“没有数据可删”也是成功的
        }

        // 2. 使用 LambdaUpdateWrapper - 更加简洁，无需创建实体对象
        LambdaUpdateWrapper<CooperativeEnterpriseApply> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(CooperativeEnterpriseApply::getIsDel, DeleteStatus.DELETED.getIntCode())
                .in(CooperativeEnterpriseApply::getServiceCompanyId, Arrays.asList(serviceCompanyIds));

        // 3. 执行更新并返回
        boolean result = this.update(updateWrapper);
        return R.success(result);
    }

    @Override
    public List<CooperativeEnterpriseApplyBody> selectListRes(CooperativeEnterpriseApplyReq enterpriseApplyReq) {
        List<CooperativeEnterpriseApplyBody> enterpriseApplyReqList = new ArrayList<>();
        List<CooperativeEnterpriseApply> enterpriseApplyList = this.selectList(enterpriseApplyReq);
        if (!enterpriseApplyList.isEmpty()) {
            for (CooperativeEnterpriseApply enterpriseApply : enterpriseApplyList) {
                CooperativeEnterpriseApplyBody res = new CooperativeEnterpriseApplyBody();
                BeanUtils.copyProperties(enterpriseApply, res);
                enterpriseApplyReqList.add(res);
            }
        }
        return enterpriseApplyReqList;
    }

    /**
     * 构建查询参数
     *
     * @param enterpriseApply
     * @return
     */
    private LambdaQueryWrapper<CooperativeEnterpriseApply> getQW(CooperativeEnterpriseApplyReq enterpriseApply) {
        if (enterpriseApply == null) {
            enterpriseApply = new CooperativeEnterpriseApplyReq();
        }
        return Wrappers.lambdaQuery(CooperativeEnterpriseApply.class)
                .eq(enterpriseApply.getApplyStatus() != null, CooperativeEnterpriseApply::getApplyStatus, enterpriseApply.getApplyReason())
                .eq(enterpriseApply.getCompanyId() != null, CooperativeEnterpriseApply::getCompanyId, enterpriseApply.getCompanyId())
                .eq(CooperativeEnterpriseApply::getIsDel, DeleteStatus.ACTIVE.getCode())
                .eq(enterpriseApply.getCooperativeCompanyCode() != null, CooperativeEnterpriseApply::getCooperativeCompanyCode, enterpriseApply.getCooperativeCompanyCode())
                .eq(enterpriseApply.getServiceCompanyId() != null, CooperativeEnterpriseApply::getServiceCompanyId, enterpriseApply.getServiceCompanyId())
                .orderByDesc(CooperativeEnterpriseApply::getCreateTime).orderByAsc(CooperativeEnterpriseApply::getApplyStatus);
    }
}
