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
import io.boot.fast.common.enums.ApplyStatus;
import io.boot.fast.common.enums.DeleteStatus;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.dao.domain.entity.CooperativeEnterpriseApply;
import io.boot.fast.dao.mapper.CooperativeEnterpriseApplyMapper;
import io.boot.fast.dao.repository.CompanyInfoRepository;
import io.boot.fast.services.feign.client.CompanyInfoClient;
import io.boot.fast.services.feign.client.CooperativeEnterpriseClient;
import io.boot.fast.services.service.ICooperativeEnterpriseApplyService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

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
    private CooperativeEnterpriseClient enterpriseClient;

    @Resource
    private CompanyInfoClient companyInfoClient;

    /**
     * 插入企业合作申请
     */
    @Override
    public R<Boolean> insert(CooperativeEnterpriseApply enterpriseApply) {
        // 1. 参数校验
        if (enterpriseApply == null) {
            return R.error("申请信息不能为空");
        }

        // 2. 查询是否已存在相关申请
        CooperativeEnterpriseApply existingApply = detailsByCompanyCodeAndCompanyId(
                enterpriseApply.getServiceCompanyId(),
                enterpriseApply.getCooperativeCompanyCode()
        );

        // 3. 如果存在旧记录，进行冲突检查
        if (existingApply != null) {
            // 状态检查：待审批
            if (ApplyStatus.PENDING_APPROVAL.getValue().equals(existingApply.getApplyStatus())) {
                return R.error("该企业合作申请已存在，新增失败");
            }
            // 状态检查：未通过
            if (ApplyStatus.REJECTED.getValue().equals(existingApply.getApplyStatus())) {
                return R.error("与该企业合作存在未通过的申请，新增失败");
            }

            // 时间检查：判断时间区间是否重叠
            // 重叠条件：新开始 < 旧结束 且 旧开始 < 新结束
            if (isTimeOverlap(enterpriseApply, existingApply)) {
                return R.error("当前周期内与该企业存在合作，新增失败");
            }
        }

        // 4. 执行插入
        try {
            int result = enterpriseApplyMapper.insert(enterpriseApply);
            return result > 0 ? R.success(true) : R.error("添加失败");
        } catch (Exception e) {
            return R.error("系统繁忙，添加失败");
        }
    }

    /**
     * 判断两个时间段是否存在重叠
     * 假设实体类中时间字段为 LocalDateTime 类型
     */
    private boolean isTimeOverlap(CooperativeEnterpriseApply newApply, CooperativeEnterpriseApply existingApply) {
        return newApply.getStarttime().isBefore(existingApply.getEndtime()) &&
                existingApply.getStarttime().isBefore(newApply.getEndtime());
    }

    @Override
    @Transactional
    public Boolean approval(CooperativeEnterpriseApply enterpriseApply) {
        int res = enterpriseApplyMapper.updateById(enterpriseApply);
        if (enterpriseApply.getApplyStatus() == 1) {
            // 回调合规端添加合作企业关联信息
            CooperativeEnterpriseApplyBody enterpriseApplyBody = new CooperativeEnterpriseApplyBody();
            BeanUtils.copyProperties(enterpriseApply, enterpriseApplyBody);
            enterpriseClient.approveNotify(enterpriseApplyBody);
        }
        return res > 0;
    }

    @Override
    public CooperativeEnterpriseApply detailsByCompanyCodeAndCompanyId(Long serviceCompanyId, String cooperativeCompanyCode) {
        LambdaQueryWrapper<CooperativeEnterpriseApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CooperativeEnterpriseApply::getServiceCompanyId, serviceCompanyId);
        wrapper.eq(CooperativeEnterpriseApply::getCooperativeCompanyCode, cooperativeCompanyCode);
        wrapper.eq(CooperativeEnterpriseApply::getIsDel, DeleteStatus.ACTIVE.getCode());
        wrapper.orderByDesc(CooperativeEnterpriseApply::getCreateTime);
        wrapper.last(" limit 1 ");
        return enterpriseApplyMapper.selectOne(wrapper);
    }

    @Override
    public List<CooperativeEnterpriseApply> selectList(CooperativeEnterpriseApplyReq enterpriseApply) {
        List<CooperativeEnterpriseApply> enterpriseApplyList = enterpriseApplyMapper.selectList(getQW(enterpriseApply));
        if (enterpriseApplyList.isEmpty()){
            return Collections.emptyList();
        }
        return enterpriseApplyList;
    }

    @Override
    public R<PageResult<CompanyListRes>> selectCompanyList(CompanyInfoReq req) {

        return companyInfoClient.pageCompanyList(req);
    }

    @Override
    public R<CompanyListRes> detailsCompanyById(Long companyId) {

        return companyInfoClient.detailsCompanyById(companyId);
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
    public R<PageResult<CooperativeEnterpriseApplyBody>> selectListRes(CooperativeEnterpriseApplyReq enterpriseApplyReq) {
        List<CooperativeEnterpriseApplyBody> enterpriseApplyReqList = new ArrayList<>();
        List<CooperativeEnterpriseApply> enterpriseApplyList = this.selectList(enterpriseApplyReq);
        if (!enterpriseApplyList.isEmpty()) {
            for (CooperativeEnterpriseApply enterpriseApply : enterpriseApplyList) {
                CooperativeEnterpriseApplyBody res = new CooperativeEnterpriseApplyBody();
                BeanUtils.copyProperties(enterpriseApply, res);
                enterpriseApplyReqList.add(res);
            }
        }
        PageResult<CooperativeEnterpriseApplyBody> bodyPageResult = PageResult.of(enterpriseApplyList, x -> {
            CooperativeEnterpriseApplyBody applyBody = new CooperativeEnterpriseApplyBody();
            BeanUtils.copyProperties(x, applyBody);
            return applyBody;
        });
        return R.success(bodyPageResult);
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
                .eq(enterpriseApply.getApplyStatus() != null, CooperativeEnterpriseApply::getApplyStatus, enterpriseApply.getApplyStatus())
                .eq(enterpriseApply.getCompanyId() != null, CooperativeEnterpriseApply::getCompanyId, enterpriseApply.getCompanyId())
                .like(StringUtils.isNotBlank(enterpriseApply.getServiceCompanyName()), CooperativeEnterpriseApply::getServiceCompanyName, enterpriseApply.getServiceCompanyName())
                .eq(CooperativeEnterpriseApply::getIsDel, DeleteStatus.ACTIVE.getCode())
                .eq(enterpriseApply.getCooperativeCompanyCode() != null, CooperativeEnterpriseApply::getCooperativeCompanyCode, enterpriseApply.getCooperativeCompanyCode())
                .eq(enterpriseApply.getServiceCompanyId() != null, CooperativeEnterpriseApply::getServiceCompanyId, enterpriseApply.getServiceCompanyId())
                .in(enterpriseApply.getServiceCompanyIds() != null, CooperativeEnterpriseApply::getServiceCompanyId, enterpriseApply.getServiceCompanyIds())
                .le(enterpriseApply.getApplyEndTime() != null, CooperativeEnterpriseApply::getApplyTime, enterpriseApply.getApplyEndTime())
                .ge(enterpriseApply.getApplyStartTime() != null, CooperativeEnterpriseApply::getApplyTime, enterpriseApply.getApplyStartTime())
                .orderByDesc(CooperativeEnterpriseApply::getCreateTime).orderByAsc(CooperativeEnterpriseApply::getApplyStatus);
    }
}
