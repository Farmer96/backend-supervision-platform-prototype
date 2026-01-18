package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.company.model.CooperativeEnterpriseApplyBody;
import io.boot.fast.api.company.model.req.CompanyCountReq;
import io.boot.fast.api.company.model.req.CooperativeEnterpriseApplyReq;
import io.boot.fast.api.government.model.req.CompanyInfoReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.CooperationStatus;
import io.boot.fast.common.enums.DeleteStatus;
import io.boot.fast.dao.domain.dto.CooperativeEnterpriseDto;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.entity.CooperativeEnterprise;
import io.boot.fast.dao.mapper.CooperativeEnterpriseMapper;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.feign.CompanyInfoContext;
import io.boot.fast.services.feign.client.*;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.ICooperativeEnterpriseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@Slf4j
public class CooperativeEnterpriseServiceImpl extends ServiceImpl<CooperativeEnterpriseMapper, CooperativeEnterprise> implements ICooperativeEnterpriseService{
     @Resource
     CooperativeEnterpriseMapper cooperativeEnterpriseMapper;
     @Resource
     ComplianceBusinessServiceImpl complianceBusinessServiceImpl;
     @Resource
     ComplianceTechnologyImpl complianceTechnologyImpl;
     @Resource
     CompanyInfoGovClient  companyInfoGovClient;
     @Resource
     private CooperativeEnterpriseApplyClientSup enterpriseApplyClientSup;

    @Resource
    private ICompanyInfoService companyInfoService;

    @Override
    public R<List<CompanyInfoReq>> selectAllList() {
        return companyInfoGovClient.companyList();
    }

    @Override
    public List<CooperativeEnterprise> selectList(CooperativeEnterpriseDto portinfo, LoginUser user) {
        // 1. 查询基础企业列表
        List<CooperativeEnterprise> resList = cooperativeEnterpriseMapper.selectList(getQW(portinfo));

        // 2. 如果列表为空，直接返回
        if (CollectionUtils.isEmpty(resList)) {
            return resList;
        }

        // 3. 遍历企业列表（最多5条，性能可接受）
        for (CooperativeEnterprise item : resList) {
            // 如果状态已经是 4 (不需要覆盖)，跳过后续逻辑
            if (item.getStatus() == 4) {
                continue;
            }

            // --- 初始化默认值 ---
            item.setStarttime(null);
            item.setEndtime(null);
            item.setBusinessCount(0);
            item.setTechCount(0);
            item.setProblemCount(0);
            item.setViolationCount(0);
            CompanyInfo companyInfo = companyInfoService.selectByCode(item.getComplanyCode());
            // --- 3.1 调用远程服务获取统计数量 ---
            try {
                if (companyInfo != null) {
                    CompanyInfoContext.setCompanyInfo(companyInfo);
                    R<CompanyCountReq> companyCountReqR = enterpriseApplyClientSup.companyCount(user.getCompanyId());

                    if (companyCountReqR.isSuccess() && companyCountReqR.getData() != null) {
                        CompanyCountReq countReq = companyCountReqR.getData();
                        item.setBusinessCount(countReq.getBusinessCount());
                        item.setTechCount(countReq.getTechCount());
                        item.setProblemCount(countReq.getProblemCount());
                        item.setViolationCount(countReq.getViolationCount());
                    }
                }
            } catch (Exception e) {
                log.warn("查询企业统计数据失败, companyId:{}", item.getId(), e);
            } finally {
                CompanyInfoContext.removeCompanyInfo();
            }

            // --- 3.2 查询合作申请记录并计算状态 ---
            CooperativeEnterpriseApplyReq applyReq = new CooperativeEnterpriseApplyReq();
            applyReq.setCooperativeCompanyCode(user.getCooperativeCompanyCode());
            applyReq.setServiceCompanyId(user.getCompanyId());

            try {
                if (companyInfo != null) {
                    CompanyInfoContext.setCompanyInfo(companyInfo);
                    R<PageResult<CooperativeEnterpriseApplyBody>> applyBodyR = enterpriseApplyClientSup.selectListRes(applyReq);

                    if (applyBodyR.isSuccess() && applyBodyR.getData() != null) {
                        List<CooperativeEnterpriseApplyBody> applyBodyList = applyBodyR.getData().getList();

                        // 如果没有申请记录
                        if (CollectionUtils.isEmpty(applyBodyList)) {
                            item.setStatus(CooperationStatus.NOt_APPLY.getIntCode());
                            continue;
                        }

                        // 核心逻辑：遍历所有申请记录，计算最终状态和时间范围
                        LocalDateTime minStart = null;
                        LocalDateTime maxEnd = null;
                        boolean hasEffective = false; // 进行中
                        boolean hasPendingEffect = false; // 待生效
                        boolean hasPendingApproval = false; // 待审批

                        for (CooperativeEnterpriseApplyBody body : applyBodyList) {
                            LocalDateTime start = body.getStarttime();
                            LocalDateTime end = body.getEndtime();

                            // 1. 计算时间范围（最早的开始，最晚的结束）
                            if (minStart == null || start.isBefore(minStart)) minStart = start;
                            if (maxEnd == null || end.isAfter(maxEnd)) maxEnd = end;

                            // 2. 判断状态逻辑
                            if (body.getApplyStatus() == 0) {
                                hasPendingApproval = true; // 只要有待审批记录，就标记
                            }

                            // 时间状态判断
                            if (start != null && end != null) {
                                LocalDateTime now = LocalDateTime.now();
                                if (now.isAfter(start) && now.isBefore(end)) {
                                    hasEffective = true; // 进行中
                                } else if (now.isBefore(start)) {
                                    hasPendingEffect = true; // 待生效
                                }
                            }
                        }

                        // --- 3.3 根据优先级设置最终状态 ---
                        // 优先级：进行中 > 待生效 > 待审批 > 已过期
                        if (hasEffective) {
                            item.setStatus(CooperationStatus.SUCCESS.getIntCode());
                        } else if (hasPendingEffect) {
                            item.setStatus(CooperationStatus.PENDING_EFFECT.getIntCode());
                        } else if (hasPendingApproval) {
                            item.setStatus(CooperationStatus.WAITING.getIntCode());
                        } else {
                            // 默认为已过期 (所有记录都结束了)
                            item.setStatus(CooperationStatus.EXPIRED.getIntCode());
                        }

                        // 设置计算出的时间范围
                        item.setStarttime(minStart);
                        item.setEndtime(maxEnd);

                    } else {
                        // 远程调用失败或无数据，设置为未申请
                        item.setStatus(CooperationStatus.NOt_APPLY.getIntCode());
                    }
                }
            } catch (Exception e) {
                log.warn("查询合作申请记录失败, companyId:{}", item.getId(), e);
                item.setStatus(CooperationStatus.NOt_APPLY.getIntCode());
            } finally {
                CompanyInfoContext.removeCompanyInfo();
            }
        }

        return resList;
    }

    @Override
    public List<CooperativeEnterprise> enterpriseList(CooperativeEnterpriseDto portinfo, LoginUser user) {
        List<CooperativeEnterprise> sourceList = cooperativeEnterpriseMapper.selectList(getQW(portinfo));
        List<CooperativeEnterprise> resultList = new ArrayList<>();

        for (CooperativeEnterprise item : sourceList) {
            // 1. 初始化状态
            Integer finalStatus = CooperationStatus.NOt_APPLY.getIntCode();

            // 2. 用于计算时间范围的临时变量
            LocalDateTime minStartTime = null;
            LocalDateTime maxEndTime = null;

            try {
                CompanyInfo companyInfo = companyInfoService.selectByCode(item.getComplanyCode());
                CompanyInfoContext.setCompanyInfo(companyInfo);
                CooperativeEnterpriseApplyReq applyReq = new CooperativeEnterpriseApplyReq();
                applyReq.setCooperativeCompanyCode(user.getCooperativeCompanyCode());
                applyReq.setServiceCompanyId(user.getCompanyId());
                // 假设 applyReq 已经在方法内构建好，包含 item.getId() 等条件
                R<PageResult<CooperativeEnterpriseApplyBody>> applyBodyR = enterpriseApplyClientSup.selectListRes(applyReq);

                if (applyBodyR.isSuccess() && applyBodyR.getData() != null) {
                    List<CooperativeEnterpriseApplyBody> applyBodyList = applyBodyR.getData().getList();

                    if (CollectionUtils.isEmpty(applyBodyList)) {
                        // 列表为空，保持默认状态 NOt_APPLY
                        continue;
                    }

                    // 3. 遍历所有申请记录，计算时间极值和最终状态
                    for (CooperativeEnterpriseApplyBody body : applyBodyList) {
                        LocalDateTime start = body.getStarttime();
                        LocalDateTime end = body.getEndtime();

                        // --- 计算时间范围：取最小开始，最大结束 ---
                        if (start != null) {
                            if (minStartTime == null || start.isBefore(minStartTime)) {
                                minStartTime = start;
                            }
                        }
                        if (end != null) {
                            if (maxEndTime == null || end.isAfter(maxEndTime)) {
                                maxEndTime = end;
                            }
                        }

                        // --- 状态判断逻辑（推荐使用优先级，避免原逻辑的覆盖问题）---
                        // 原逻辑是 if-else if，最后一条记录会覆盖前面的。
                        // 这里改为优先级判断：进行中 > 待生效 > 待审批 > 失败/过期
                        // 如果你坚持原逻辑，请删除此块，使用下方的“原逻辑块”

                        // 优先级：只要有一条是进行中，最终就是进行中
                        if (body.getApplyStatus() == 1) {
                            finalStatus = CooperationStatus.SUCCESS.getIntCode();
                        }
                        // 如果当前时间在范围内，优先标记为进行中（覆盖审批状态）
                        if (start != null && end != null && LocalDateTime.now().isAfter(start) && LocalDateTime.now().isBefore(end)) {
                            finalStatus = CooperationStatus.SUCCESS.getIntCode();
                        }
                        // 如果还没开始，且目前状态不是“进行中”，则标记为待生效
                        else if (start != null && LocalDateTime.now().isBefore(start)) {
                            if (CooperationStatus.SUCCESS.getIntCode() != (finalStatus)) {
                                finalStatus = CooperationStatus.PENDING_EFFECT.getIntCode();
                            }
                        }
                        // 如果已结束，且目前没有更高优先级状态，则标记为过期
                        else if (end != null && LocalDateTime.now().isAfter(end)) {
                            if (CooperationStatus.SUCCESS.getIntCode() != (finalStatus)
                                    && CooperationStatus.PENDING_EFFECT.getIntCode() != (finalStatus)) {
                                finalStatus = CooperationStatus.EXPIRED.getIntCode();
                            }
                        }
                        // 如果审批中，且目前没有时间相关状态，则标记为待审批
                        else if (body.getApplyStatus() == 0) {
                            if (finalStatus == CooperationStatus.NOt_APPLY.getIntCode()
                                    || finalStatus == CooperationStatus.FAILED.getIntCode()) {
                                finalStatus = CooperationStatus.WAITING.getIntCode();
                            }
                        }
                        // 失败状态优先级最低
                        else if (body.getApplyStatus() == 2) {
                            // 只有当目前没有其他有效状态时，才标记为失败
                            if (finalStatus == CooperationStatus.NOt_APPLY.getIntCode()) {
                                finalStatus = CooperationStatus.FAILED.getIntCode();
                            }
                        }
                    }
                }

            } catch (Exception e) {
                log.warn("处理企业[{}]时发生异常", item.getComplanyCode(), e);
            } finally {
                CompanyInfoContext.removeCompanyInfo();
            }

            // 4. 组装结果：只有状态为 SUCCESS 的才加入
            // 设置计算出的时间和状态
            item.setStarttime(minStartTime);
            item.setEndtime(maxEndTime);
            item.setStatus(finalStatus);

            if (CooperationStatus.SUCCESS.getIntCode() == (finalStatus)) {
                resultList.add(item);
            }
        }

        return resultList;
    }

    @Override
    public CooperativeEnterprise detailsById(Long id)
    {
        return cooperativeEnterpriseMapper.selectById(id);
    }

    @Override
    public R<Void> deleteByIds(Long[] ids)
    {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id不能为空");
        }
        List<CooperativeEnterprise> companyInfoList = new ArrayList<>();
        for(Long id : ids)
        {
            CooperativeEnterprise tempitem = new CooperativeEnterprise();
            tempitem.setId(id);
            tempitem.setIsDel(DeleteStatus.DELETED.getCode());
            companyInfoList.add(tempitem);
        }
        boolean res = this.updateBatchById(companyInfoList);
        if (res) {
            return R.success();
        } else {
            return R.error("删除失败");
        }
    }

    @Override
    public R<CooperativeEnterprise> insert(CooperativeEnterprise portinfo)
    {
        // 查询企业信息是否已存在
        CooperativeEnterprise enterprise = getEnterpriseByCompanyCode(portinfo.getComplanyCode());
        if (enterprise !=null) {
            return R.error("企业信息已存在");
        }
        int insert = cooperativeEnterpriseMapper.insert(portinfo);
        if (insert > 0) {
            CooperativeEnterprise additem = cooperativeEnterpriseMapper.selectById(portinfo.getId());
            return R.success(additem);
        } else {
            return R.error("新增失败");
        }
    }

    @Override
    public CooperativeEnterprise getEnterpriseByCompanyCode(String companyCode){
        return cooperativeEnterpriseMapper.selectOne(Wrappers.lambdaQuery(CooperativeEnterprise.class)
                .eq(CooperativeEnterprise::getComplanyCode, companyCode)
                .eq(CooperativeEnterprise::getIsDel, DeleteStatus.ACTIVE.getCode())
                .last(" limit 1 "));
    }

    @Override
    public R<CooperativeEnterprise> update(CooperativeEnterprise portinfo) {
        int i = cooperativeEnterpriseMapper.updateById(portinfo);
        if (i > 0) {
            CooperativeEnterprise updateitem = cooperativeEnterpriseMapper.selectById(portinfo.getId());
            return R.success(updateitem);
        } else {
            return R.error("更新失败");
        }
    }

    private LambdaQueryWrapper<CooperativeEnterprise> getQW(CooperativeEnterpriseDto queryPortinfo) {
        if (queryPortinfo == null) {
            queryPortinfo = new CooperativeEnterpriseDto();
        }
        LambdaQueryWrapper<CooperativeEnterprise> lambdaQueryWrapper = Wrappers.lambdaQuery(CooperativeEnterprise.class)
                .eq(queryPortinfo.getId() != null, CooperativeEnterprise::getId, queryPortinfo.getId())
                .eq(CooperativeEnterprise::getIsDel, DeleteStatus.ACTIVE.getCode())
                .like(queryPortinfo.getComplanyName() != null, CooperativeEnterprise::getComplanyName,queryPortinfo.getComplanyName())
                .eq(queryPortinfo.getComplanyCode() != null, CooperativeEnterprise::getComplanyCode, queryPortinfo.getComplanyCode())
                .orderByDesc(CooperativeEnterprise::getId);
        return lambdaQueryWrapper;
    }
}
