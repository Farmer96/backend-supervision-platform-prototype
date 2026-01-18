package io.boot.fast.services.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.api.government.model.ComplianceTechnologyBody;
import io.boot.fast.api.government.model.req.SubmitFlowReq;
import io.boot.fast.api.government.model.res.FlowProcessVoRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.*;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.dao.domain.dto.ComplianceTechnologyDto;
import io.boot.fast.dao.domain.entity.*;
import io.boot.fast.dao.domain.vo.ComplianceTechnologyVo;
import io.boot.fast.dao.domain.vo.CurrentNodeVo;
import io.boot.fast.dao.mapper.ComplianceTechnologyMapper;
import io.boot.fast.services.domain.converter.ComplianceTechnologyConverter;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.domain.res.ComplianceTechnologyRes;
import io.boot.fast.services.feign.CompanyInfoContext;
import io.boot.fast.services.feign.client.ComplianceTechnologyClient;
import io.boot.fast.services.feign.client.FlowProcessClient;
import io.boot.fast.services.feign.client.GovAnnouncementClient;
import io.boot.fast.services.feign.client.TaskHgComplanyComClient;
import io.boot.fast.services.helper.SecurityUtils;
import io.boot.fast.services.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ComplianceTechnologyImpl extends ServiceImpl<ComplianceTechnologyMapper, ComplianceTechnology> implements IComplianceTechnologyService {

    @Resource
    ComplianceTechnologyMapper complianceTechnologyMapper;
    @Autowired
    private FlowProcessClient flowProcessClient;
    @Autowired
    private ComplianceTechnologyClient techlogyClient;
    @Autowired
    private TransactionTemplate transactionTemplate;

    @Autowired
    private IComplianceBusinessService iComplianceBusinessService;

    @Autowired
    private IBusinessTechnologyService iBusinessTechnologyService;

    @Autowired
    private TaskHgComplanyComClient hgComplanyComClient;

    @Autowired
    private ICompanyInfoService companyInfoService;

    @Autowired
    private ICompanyAptitudeService aptitudeService;
    @Autowired
    private IAnnouncementNoticeService noticeService;

    @Autowired
    private GovAnnouncementClient govAnnouncementClient;

    @Override
    public List<ComplianceTechnology> selectList(ComplianceTechnologyDto portinfo, String companyCode) {
        List<ComplianceTechnology> technologyList = complianceTechnologyMapper.selectList(getQW(portinfo));

        // 批量获取所有技术代码
        List<String> techCodes = technologyList.stream()
                .map(ComplianceTechnology::getTechCode)
                .collect(Collectors.toList());

        // 批量查询任务运行状态
        Map<String, Boolean> taskStatusMap = batchCheckTaskStatus(techCodes, companyCode);

        // 更新使用状态
        for (ComplianceTechnology technology : technologyList) {
            Boolean isRunning = taskStatusMap.get(technology.getTechCode());
            technology.setUseStatus(Boolean.TRUE.equals(isRunning) ? 1 : 0);
            // 5. 处理资质列表 (核心优化点：防御性编程)
            List<CompanyAptitude> aptitudeList = new ArrayList<>();
            String aptitudeCode = technology.getAptitudeCode();

            // 只有当 code 不为空时才进行处理
            if (StringUtils.isNotBlank(aptitudeCode)) {
                List<String> codes = Arrays.stream(aptitudeCode.split(","))
                        .filter(StringUtils::isNotBlank)
                        .distinct()
                        .collect(Collectors.toList());

                // 使用普通流，避免并行流的线程安全和性能开销风险
                aptitudeList = codes.stream()
                        .map(aptitudeService::detailsByCode)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList());
            }
            // 如果 code 为空，aptitudeList 保持为 new ArrayList<>() 即空列表
            technology.setCompanyAptitudeList(aptitudeList);
        }

        return technologyList;
    }

    @Override
    public List<ComplianceTechnology> normalTechList(ComplianceTechnologyDto technologyDto) {
        technologyDto.setProcessStatus(ProcessStatus.SQTG.getCode());
        technologyDto.setIsDel(DeleteStatus.ACTIVE.getIntCode());
        technologyDto.setComplianceStatus(ComplianceStatus.ZC.getIntCode());
        technologyDto.setHistoryStatus(0);
        return complianceTechnologyMapper.selectList(getQW(technologyDto));
    }

    // 批量验证任务状态
    private Map<String, Boolean> batchCheckTaskStatus(List<String> techCodes, String companyCode) {
        Map<String, Boolean> resultMap = new HashMap<>();
        try {
            // 调用批量接口，假设返回格式 Map<techCode, 是否运行>
            R<Map<String, Boolean>> batchResult = isUsedTaskStatusBatch(techCodes, companyCode);
            if (batchResult.isSuccess() && batchResult.getData() != null) {
                resultMap = batchResult.getData();
            }
        } catch (Exception e) {
            log.error("批量查询任务状态失败", e);
        }
        return resultMap;
    }

    // 伪代码：批量接口实现示例
    public R<Map<String, Boolean>> isUsedTaskStatusBatch(List<String> techCodes, String companyCode) {
        Map<String, Boolean> result = new HashMap<>();
        for (String code : techCodes) {
            R<Boolean> singleResult = isUsedTaskStatus(code, companyCode);
            result.put(code, singleResult.isSuccess()
                    && singleResult.getData());
        }
        return R.success(result);
    }

    @Override
    public List<ComplianceTechnology> selectHistoryListById(Long id) {
        ComplianceTechnology technology = complianceTechnologyMapper.selectById(id);
        ComplianceTechnologyDto portinfo = new ComplianceTechnologyDto();
        portinfo.setHistoryTechCode(technology.getHistoryTechCode());
        portinfo.setProcessStatus(ProcessStatus.SQTG.getCode());
        portinfo.setId(id);
        return this.selectList(portinfo, SecurityUtils.getLoginUser().getCooperativeCompanyCode());
    }

    @Override
    public ComplianceTechnology historyBYTechCodeAndStatus(String techCode, Integer processStatus){
        return complianceTechnologyMapper.selectOne(Wrappers.lambdaQuery(ComplianceTechnology.class)
                .eq(StringUtils.isNotBlank(techCode), ComplianceTechnology::getHistoryTechCode, techCode)
                .notIn(processStatus != null, ComplianceTechnology::getProcessStatus, processStatus)
                .eq(ComplianceTechnology::getIsDel, DeleteStatus.ACTIVE.getIntCode())
                .last("limit 1"));
    }

    @Override
    public ComplianceTechnologyVo detailsById(Long id) {
        // 1. 基础校验与数据获取
        ComplianceTechnology technology = complianceTechnologyMapper.selectById(id);
        if (technology == null) {
            // 根据业务需求决定是返回 null 还是抛出异常
            return new ComplianceTechnologyVo();
        }

        // 2. 初始化 VO 并拷贝基础属性
        ComplianceTechnologyVo technologyVo = new ComplianceTechnologyVo();
        BeanUtils.copyProperties(technology, technologyVo);

        // 3. 处理流程信息 (独立逻辑，尽早处理)
        if (technology.getProcessId() != null) {
            R<FlowProcessVoRes> resR = flowProcessClient.queryProcessRes(technology.getProcessId());
            if (resR.isSuccess()) {
                technologyVo.setFlowProcessVo(resR.getData());
            }
        }

        // 4. 处理历史版本
        if (technology.getTechnologyId() != null) {
            List<ComplianceTechnology> historyList = selectHistoryListById(id);
            if (CollectionUtils.isNotEmpty(historyList)) {
                technologyVo.setTechnologyhistoryList(historyList);
            }
        }

        // 5. 处理资质列表 (核心优化点：防御性编程)
        List<CompanyAptitude> aptitudeList = new ArrayList<>();
        String aptitudeCode = technology.getAptitudeCode();

        // 只有当 code 不为空时才进行处理
        if (StringUtils.isNotBlank(aptitudeCode)) {
            List<String> codes = Arrays.stream(aptitudeCode.split(","))
                    .filter(StringUtils::isNotBlank)
                    .distinct()
                    .collect(Collectors.toList());

            // 使用普通流，避免并行流的线程安全和性能开销风险
            aptitudeList = codes.stream()
                    .map(aptitudeService::detailsByCode)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }
        // 如果 code 为空，aptitudeList 保持为 new ArrayList<>() 即空列表
        technologyVo.setCompanyAptitudeList(aptitudeList);

        return technologyVo;
    }

    @Override
    public ComplianceTechnology detailsByTechCode(String techCode) {
        return complianceTechnologyMapper.selectOne(Wrappers.lambdaQuery(ComplianceTechnology.class)
                .eq(ComplianceTechnology::getTechCode, techCode)
                .eq(ComplianceTechnology::getIsDel, DeleteStatus.ACTIVE.getIntCode())
                .last("limit 1"));
    }

    @Override
    public ComplianceTechnology detailsByTechName(String techName) {
        return complianceTechnologyMapper.selectOne(Wrappers.lambdaQuery(ComplianceTechnology.class)
                .eq(ComplianceTechnology::getTechName, techName)
                .eq(ComplianceTechnology::getIsDel, DeleteStatus.ACTIVE.getIntCode())
                .last("limit 1"));
    }

    @Override
    public List<ComplianceTechnology> complianceTechnologyListByBusinessCode(String businessCode) {
        return complianceTechnologyMapper.complianceTechnologyListByBusinessCode(businessCode);
    }

    @Override
    public R<Void> deleteByIds(Long[] ids,String companyCode) {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id不能为空");
        }
        // 修改状态为删除
        List<ComplianceTechnology> technologyList = new ArrayList<>();
        for (Long id : ids) {
            ComplianceTechnology item = complianceTechnologyMapper.selectById(id);
            if (null != item) {
                ComplianceTechnology history = this.historyBYTechCodeAndStatus(item.getTechCode(), ProcessStatus.SQTG.getCode());
                if (history != null) {
                    return R.error("存在新版本技术未通过审批，删除失败");
                }
                List<ComplianceBusiness> businessList = complianceTechnologyMapper.complianceBusinessListByTechCode(item.getTechCode());
                //  查询履约状态未失效数据
                if (!businessList.isEmpty()) {
                    // 查询是否有正在运行中的任务
                    R<Boolean> res = isUsedTaskStatus(item.getTechCode(), companyCode);
                    if (res.isSuccess() && res.getData()) {
                        throw new BusinessException("已在任务中使用,暂时无法删除");
                    }
                }
                // 回退合规业务状态
                List<BusinessTechnology> businessTechnologylist = iBusinessTechnologyService.detailsByTechCode(item.getTechCode());
                if (businessTechnologylist != null && businessTechnologylist.size() > 0) {
                    for (BusinessTechnology technology : businessTechnologylist) {
                        ComplianceBusiness complianceBusiness = new ComplianceBusiness();
                        complianceBusiness.setProcessStatus(ProcessStatus.SQBH.getCode());
                        iComplianceBusinessService.update(complianceBusiness, Wrappers.lambdaQuery(ComplianceBusiness.class)
                                .eq(ComplianceBusiness::getBusinessCode, technology.getBusinessCode()));
                    }
                }
                techlogyClient.deleteTechnology(item.getTechCode());
                ComplianceTechnology technology = new ComplianceTechnology();
                technology.setId(id);
                technology.setIsDel(DeleteStatus.DELETED.getCode());
                technologyList.add(technology);
            }
        }
        boolean res = this.updateBatchById(technologyList);
        if (res) {
            return R.success();
        } else {
            return R.error("删除失败");
        }
    }

    @Override
    public R<ComplianceTechnology> addVersion(ComplianceTechnology portinfo) {
        //查询历史版本信息
        ComplianceTechnology technologyInfo = complianceTechnologyMapper.selectById(portinfo.getTechnologyId());
        if (technologyInfo == null) {
            return R.error("历史版本数据不存在");
        }
        ComplianceTechnology technology = this.historyBYTechCodeAndStatus(technologyInfo.getTechCode(), ProcessStatus.SQTG.getCode());
        if (technology != null) {
            return R.error("存在新版本未审批完成，不能新增新的版本");
        }
        int comparisonResult = compareVersions(portinfo.getTechVersion(), technologyInfo.getTechVersion());
        // 判断历史版本是否大于当前版本
        if (comparisonResult < 0) {
            return R.error("新增版本号必须大于之前版本号");
        }
        portinfo.setHistoryStatus(0);
        portinfo.setHistoryTechCode(technologyInfo.getHistoryTechCode());
        return insert(portinfo);
    }

    @Override
    public R<ComplianceTechnology> insert(ComplianceTechnology portinfo) {

        if (Objects.isNull(portinfo.getProcessStatus())) {
            portinfo.setProcessStatus(ProcessStatus.DRAFT.getCode());
        }
        if (Objects.isNull(portinfo.getCompliance())) {
            portinfo.setCompliance(ComplianceStatus.DRAFT.getText());
            portinfo.setComplianceStatus(ComplianceStatus.DRAFT.getCode());
        }
        portinfo.setHistoryStatus(0); //add hb 20250930 插入一条记录默认为0
        int insert = complianceTechnologyMapper.insert(portinfo);
        if (insert > 0) {
            ComplianceTechnology additem = complianceTechnologyMapper.selectById(portinfo.getId());
            return R.success(additem);
        } else {
            return R.error("新增失败");
        }
    }

    @Override
    public R<ComplianceTechnology> update(ComplianceTechnology portinfo) {
        // 判断是否已审批通过
        ComplianceTechnology technology = complianceTechnologyMapper.selectById(portinfo.getId());
        if (technology.getProcessStatus() == ProcessStatus.SQTG.getCode()){
            return R.error("已审批通过不可编辑");
        }
        // 新增数据才需要判断标题是否重复 ，新增版本类型不需要
        if (technology.getTechnologyId() == null) {
            ComplianceTechnology technologyInfo = complianceTechnologyMapper.selectOne(Wrappers.lambdaQuery(ComplianceTechnology.class)
                    .eq(ComplianceTechnology::getTechName, portinfo.getTechName())
                    .notIn(ComplianceTechnology::getId, portinfo.getId())
                    .eq(ComplianceTechnology::getIsDel, DeleteStatus.ACTIVE.getIntCode())
                    .last("limit 1"));
            if (technologyInfo != null) {
                return R.error("合规技术名称已存在");
            }
        }
        int i = complianceTechnologyMapper.updateById(portinfo);
        if (i > 0) {
            ComplianceTechnology updateitem = complianceTechnologyMapper.selectById(portinfo.getId());
            return R.success(updateitem);
        } else {
            return R.error("更新失败");
        }
    }

    @Override
    public R<String> submitFlowTechCode(String techCode, LoginUser loginUser) {
        log.debug("将{}提交到审批工作流", techCode);
        ComplianceTechnology techitem = detailsByTechCode(techCode);
        if (null == techitem) {
            return R.error("没有找合规技术");
        }
        SubmitFlowReq submitFlowReq = new SubmitFlowReq();
        submitFlowReq.setBusinessType(FlowBusinessTypeEnum.HGTECH.getBusinessType());
        submitFlowReq.setBusinessId(techCode);
        submitFlowReq.setSubmitUserId(loginUser.getUserId());
        if (Objects.nonNull(techitem.getProcessId())) {
            submitFlowReq.setProcessId(techitem.getProcessId());
        }

        techitem.setProcessStatus(ProcessStatus.SQZ.getCode());
        techitem.setProstartTime(LocalDateTime.now());
        R<Long> longR = flowProcessClient.submitFlow(submitFlowReq);
        if (!longR.isSuccess() || Objects.isNull(longR.getData())) {
            return R.error(techCode + ": 审核流程发起失败!请重试");
        } else {
            techitem.setProcessId(longR.getData());
        }
        //同步到政府端
        if (technologyPush(techitem)) {
            complianceTechnologyMapper.updateById(techitem);
            if (techitem.getProcessStatus() == ProcessStatus.SQZ.getCode()){
                // 发送通知消息
                String title = "合规技术待审批通知";
                String content = "收到" + techitem.getServiceCompanyName() + "发起的合规技术待审批，技术编号【" + techitem.getTechCode() + "】，请及时处理!";
                govAnnouncementClient.sendNoticeMessage(title, content, NoticeBusinessTypeEnum.HG_TECH.getBusinessType());
            }
            return R.success(techCode + ": 审核流程发起成功");
        }
        return R.error(techCode + ": 审核流程发起失败");
    }

    private Boolean technologyPush(ComplianceTechnology techinfo) {
        ComplianceTechnologyBody bodyitem = new ComplianceTechnologyBody();
        BeanUtils.copyProperties(techinfo, bodyitem);
        log.debug("technologyPush,processId:{}", bodyitem.getTechCode());
        return techlogyClient.technologyPush(bodyitem).getData();
    }

    @Override
    public R<ComplianceTechnology> insertAndUpdate(ComplianceTechnologyDto addTechInfoDto, LoginUser loginUser) {
        Boolean bSuccess = false;
        ComplianceTechnology finditem = detailsByTechCode(addTechInfoDto.getTechCode());
        ComplianceTechnology addTeshInfo = new ComplianceTechnology();
        log.debug("合规技术添加修改接口,addTaskInfoDto:{},loginUser:{}", JSON.toJSONString(addTechInfoDto), JSON.toJSONString(loginUser));
        if (null != finditem) {
            //更新
            ComplianceTechnology updateitem = detailsByTechCode(addTechInfoDto.getTechCode());
            if (null == updateitem) return R.error("合规技术编码没有找到");
            ComplianceTechnology updateTeshInfo = new ComplianceTechnology();
            BeanUtils.copyProperties(addTechInfoDto, updateTeshInfo);
            updateTeshInfo.setId(finditem.getId());
            updateTeshInfo.setUpdater(loginUser.getUsername());
            updateTeshInfo.setUpdaterId(loginUser.getUserId());
            updateTeshInfo.setUpdateTime(LocalDateTime.now());
            int update1 = complianceTechnologyMapper.updateById(updateTeshInfo);
            if (update1 > 0) {
                bSuccess = true;
                //technologyPush(updateitem);
                addTeshInfo = updateitem;
            }
        } else {
            //新增
            Long techId = complianceTechnologyMapper.getNewId();
            addTeshInfo = new ComplianceTechnology();
            BeanUtils.copyProperties(addTechInfoDto, addTeshInfo);
            addTeshInfo.setCreateTime(LocalDateTime.now());
            addTeshInfo.setCreatorId(loginUser.getUserId());
            addTeshInfo.setCreator(loginUser.getUsername());
            addTeshInfo.setHistoryStatus(0);
            addTeshInfo.setId(techId);
            int insert = complianceTechnologyMapper.insert(addTeshInfo);
            if (insert > 0) {
                bSuccess = true;
                //technologyPush(addTeshInfo);
            }
        }
        if (bSuccess) {
            return R.success(addTeshInfo);
        } else {
            return R.error("数据保存失败");
        }
    }

    @Override
    public boolean deleteByTechCode(String techCode, String companyCode) {
        if (null == techCode) return false;
        ComplianceTechnology techitem = detailsByTechCode(techCode);
        if (techitem == null) return false;
        List<ComplianceBusiness> businessList = complianceTechnologyMapper.complianceBusinessListByTechCode(techCode);
        //  查询履约状态未失效数据
        if (!businessList.isEmpty()) {
            // 查询是否有正在运行中的任务
            R<Boolean> res = isUsedTaskStatus(techCode, companyCode);
            if (res.isSuccess() && res.getData()) {
                throw new BusinessException("已在任务中使用,暂时无法删除");
            }
        }
        ComplianceTechnology technologyNew = new ComplianceTechnology();
        technologyNew.setId(techitem.getId());
        technologyNew.setIsDel(DeleteStatus.DELETED.getCode());
        complianceTechnologyMapper.updateById(technologyNew);
        // 回退合规业务状态
        List<BusinessTechnology> businessTechnologylist = iBusinessTechnologyService.detailsByTechCode(techCode);
        if (businessTechnologylist != null && businessTechnologylist.size() > 0) {
            for (BusinessTechnology technology : businessTechnologylist) {
                ComplianceBusiness complianceBusiness = new ComplianceBusiness();
                complianceBusiness.setProcessStatus(ProcessStatus.SQBH.getCode());
                iComplianceBusinessService.update(complianceBusiness, Wrappers.lambdaQuery(ComplianceBusiness.class)
                        .eq(ComplianceBusiness::getBusinessCode, technology.getBusinessCode()));
            }
        }
        techlogyClient.deleteTechnology(techCode);
        return true;
    }

    @Override
    public R<String> isVerificationTaskRun(String techCode, String companyCode) {
        try {
            CompanyInfo companyInfo = companyInfoService.selectByCode(companyCode);
            CompanyInfoContext.setCompanyInfo(companyInfo);
            return hgComplanyComClient.isVerificationTaskRunBytechCode(techCode);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    private R<Boolean> isUsedTaskStatus(String techCode, String companyCode) {
        try {
            //查询技术在业务中是否已使用
            List<BusinessTechnology> businessTechnologylist = iBusinessTechnologyService.detailsByTechCode(techCode);
            if (!businessTechnologylist.isEmpty()) {
                return R.success(true);
            }
            CompanyInfo companyInfo = companyInfoService.selectByCode(companyCode);
            CompanyInfoContext.setCompanyInfo(companyInfo);
            return hgComplanyComClient.isUsedTaskStatusBytechCode(techCode);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    //审批回调
    @Override
    public R<Void> approveNotify(ApproveNotifyReq approveNotifyReq) {
        log.debug("流程审批回调,approveNotifyReq:{}", JSON.toJSONString(approveNotifyReq));
        ComplianceTechnology techitem = detailsByTechCode(approveNotifyReq.getBusinessId());
        if (null == techitem) return R.error();
        FlowProcessStatusEnum flowProcessStatusEnum = FlowProcessStatusEnum.getByStatus(approveNotifyReq.getFenceProcessStatus());
        if (flowProcessStatusEnum == null) {
            throw new BusinessException("无法识别流程状态[" + approveNotifyReq.getFenceProcessStatus() + "]");
        }
        techitem.setProcessId(approveNotifyReq.getProcessId());
        boolean needSendNotice = false; // 标记是否需要发送通知
        boolean isApproved = false;     // 标记是否为通过状态（用于区分驳回）
        switch (flowProcessStatusEnum) {
            case APPROVAL: {//申请已提交
                techitem.setProcessStatus(FlowProcessStatusEnum.APPROVAL.getStatus());

                techitem.setCompliance(ComplianceStatus.APPROVAL.getText());
                techitem.setComplianceStatus(ComplianceStatus.APPROVAL.getCode());
                break;
            }
            case RETURN: {//申请驳回
                techitem.setProcessStatus(FlowProcessStatusEnum.RETURN.getStatus());
                techitem.setProstartTime(LocalDateTime.now());
                techitem.setReturnReason(approveNotifyReq.getApprovalOpinion());
                techitem.setCompliance(ComplianceStatus.RETURN.getText());
                techitem.setComplianceStatus(ComplianceStatus.RETURN.getCode());
                needSendNotice = true;
                break;
            }
            case COMPLETE: {//申请通过
                techitem.setProcessStatus(FlowProcessStatusEnum.COMPLETE.getStatus());
                techitem.setProstartTime(LocalDateTime.now());
                techitem.setCompliance(ComplianceStatus.ZC.getText());
                techitem.setComplianceStatus(ComplianceStatus.ZC.getCode());
                needSendNotice = true;
                isApproved = true;
                break;
            }
            default: {
                throw new BusinessException("无法处理该流程状态");
            }
        }

        try {
            transactionTemplate.executeWithoutResult(status -> {
                complianceTechnologyMapper.updateById(techitem);
                technologyPush(techitem);
            });
        } catch (Exception e) {
            // TODO: handle exception
        }
        // 审核通过修改老版本显示状态
        if (approveNotifyReq.getFenceProcessStatus() == ProcessStatus.SQTG.getIntCode() && techitem.getTechnologyId() != null) {
            //修改老版本记录
            ComplianceTechnology technology = complianceTechnologyMapper.selectById(techitem.getTechnologyId());
            technology.setHistoryStatus(1);
            complianceTechnologyMapper.updateById(technology);
            // 更新政府端合规技术表
            technologyPush(technology);
        }
        if (needSendNotice) {
            // 发送通知消息
            String title= "合规技术申请审批";
            String content;
            if (isApproved) {
                content = "您申请的合规技术"+techitem.getTechName()+"【"+techitem.getTechCode()+"】已审批通过";
            } else {
                content = "您申请的合规技术"+techitem.getTechName()+"【"+techitem.getTechCode()+"】已审批驳回，驳回原因：" + approveNotifyReq.getApprovalOpinion();
            }
            noticeService.sendNoticeMessage(title, content, NoticeBusinessTypeEnum.HG_TECH.getBusinessType(), techitem.getServiceCompanyId());
        }
        return R.success();
    }

    /**
     * 根据异常任务中的taskprocessid列表查询任务当前流程详情
     *
     * @return List<ComplianceTechnologyRes>
     */
    @Override
    public List<ComplianceTechnologyRes> selectProcessByIds(List<Long> processIds, LoginUser currentUser) {
        if (CollectionUtils.isEmpty(processIds)) {
            return Collections.emptyList();
        }

        Set<Long> distinctProcessIds = processIds.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // 1. 查询合规技术数据
        List<ComplianceTechnology> technologyList = complianceTechnologyMapper.selectList(
                Wrappers.lambdaQuery(ComplianceTechnology.class)
                        .in(ComplianceTechnology::getProcessId, distinctProcessIds)
        );

        if (CollectionUtils.isEmpty(technologyList)) {
            return Collections.emptyList();
        }

        List<ComplianceTechnologyRes> technologyResList = ComplianceTechnologyConverter.INSTANCE.entitiesToResList(technologyList);

        // 3. 异步获取流程节点信息
        Set<Long> existingProcessIds = technologyResList.stream()
                .map(ComplianceTechnologyRes::getProcessId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        if (!existingProcessIds.isEmpty()) {
            try {
                // 1. 调用 Feign 获取原始数据（Object）
                R<Object> result = flowProcessClient.getProcessDetail(existingProcessIds);
                Object data = result.getData();

                // 2. 使用 Jackson ObjectMapper 转换为 Map<Long, CurrentNodeVo>
                ObjectMapper objectMapper = new ObjectMapper();
                Map<Long, CurrentNodeVo> actionButtonMap = objectMapper.convertValue(
                        data,
                        new TypeReference<Map<Long, CurrentNodeVo>>() {
                        }
                );

                // 3. 设置当前节点信息
                technologyResList.forEach(item -> {
                    Long processId = item.getProcessId();
                    if (processId != null) {
                        CurrentNodeVo currentNode = actionButtonMap.get(processId);
                        if (currentNode != null) {
                            item.setCurrentNode(currentNode);
                        }
                    }
                });

            } catch (Exception e) {
                log.warn("获取流程节点信息失败，继续返回基础数据", e);
            }
        }


        return technologyResList;
    }

    @Override
    public Map<String, Object> selectListWithChart(ComplianceTechnologyDto portinfo) {
        Map<String, Object> result = new HashMap<>();
        List<ComplianceTechnology> list = complianceTechnologyMapper.selectList(getQW(portinfo));
        Map<String, List<ComplianceTechnology>> listGroupByTechType = list.stream().collect(Collectors.groupingBy(ComplianceTechnology::getTechType));
        List<Map<String, Object>> techTypeMap = new ArrayList<>();
        for (int i = 0; i < TechType.values().length; i++) {
            Map<String, Object> map = new HashMap<>();
            TechType value = TechType.values()[i];
            map.put("code", value.getCode());
            map.put("label", value.getLabel());
            map.put("value", listGroupByTechType.getOrDefault(value.getDictCode(), Collections.emptyList()).size());
            techTypeMap.add(map);
        }
        result.put("techType", techTypeMap);
        Map<String, List<ComplianceTechnology>> listGroupByRange = new HashMap<>();

        List<Map<String, Object>> rangeMap = new ArrayList<>();
        for (int i = 0; i < ApplicationScope.values().length; i++) {
            final Map<String, Object> map = getStringObjectMap(list, i);
            rangeMap.add(map);
        }
        result.put("range", rangeMap);
        Map<Integer, List<ComplianceTechnology>> listGroupByProcessStatus = list.stream().collect(Collectors.groupingBy(ComplianceTechnology::getProcessStatus));
        List<Map<String, Object>> processStatusMap = new ArrayList<>();
        for (int i = 0; i < ApprovalStatus.values().length; i++) {
            Map<String, Object> map = new HashMap<>();
            ApprovalStatus value = ApprovalStatus.values()[i];
            map.put("code", value.getCode());
            map.put("label", value.getLabel());
            map.put("value", listGroupByProcessStatus.getOrDefault(value.getCode(), Collections.emptyList()).size());
            processStatusMap.add(map);
        }
        result.put("processStatus", processStatusMap);
        List<Map<String, Object>> complianceMap = new ArrayList<>();
        Map<String, Object> map1 = new HashMap<>();
        map1.put("code", "待定");
        map1.put("label", "待定");
        List<ComplianceTechnology> pending = list.stream()
                .filter(obj -> Objects.equals(obj.getComplianceStatus(), 99) || Objects.equals(obj.getComplianceStatus(), 102))
                .collect(Collectors.toList());
        map1.put("value", pending.size());
        complianceMap.add(map1);
        Map<String, Object> map2 = new HashMap<>();
        map2.put("code", "合规");
        map2.put("label", "合规");
        List<ComplianceTechnology> compliant = list.stream()
                .filter(obj -> Objects.equals(obj.getComplianceStatus(), 100))
                .collect(Collectors.toList());
        map2.put("value", compliant.size());
        complianceMap.add(map2);
        Map<String, Object> map3 = new HashMap<>();
        map3.put("code", "异常");
        map3.put("label", "异常");
        List<ComplianceTechnology> abnormal = list.stream()
                .filter(obj -> Objects.equals(obj.getComplianceStatus(), 103) || Objects.equals(obj.getComplianceStatus(), 101))
                .collect(Collectors.toList());
        map3.put("value", abnormal.size());
        complianceMap.add(map3);

        result.put("compliance", complianceMap);
        return result;
    }

    private static Map<String, Object> getStringObjectMap(List<ComplianceTechnology> list, int i) {
        Integer count = 0;
        ApplicationScope value = ApplicationScope.values()[i];
        for (ComplianceTechnology technology : list) {
            if (technology.getRange() !=null && technology.getRange().contains(value.getDictCode())){
                count++;
            }
        }
        Map<String, Object> map = new HashMap<>();

        map.put("code", value.getCode());
        map.put("label", value.getLabel());
        map.put("value", count);
        return map;
    }

    /**
     * 比较版本号大小
     *
     * @param v1
     * @param v2
     * @return
     */
    private int compareVersions(String v1, String v2) {
        String[] parts1 = v1.split("\\.");
        String[] parts2 = v2.split("\\.");

        int length = Math.max(parts1.length, parts2.length);

        for (int i = 0; i < length; i++) {
            int num1 = i < parts1.length ? Integer.parseInt(parts1[i]) : 0;
            int num2 = i < parts2.length ? Integer.parseInt(parts2[i]) : 0;

            if (num1 != num2) {
                return num1 - num2;
            }
        }
        return 0;
    }

    private LambdaQueryWrapper<ComplianceTechnology> getQW(ComplianceTechnologyDto queryPortinfo) {
        if (queryPortinfo == null) {
            queryPortinfo = new ComplianceTechnologyDto();
        }
        LambdaQueryWrapper<ComplianceTechnology> lambdaQueryWrapper = Wrappers.lambdaQuery(ComplianceTechnology.class)
                .notIn(queryPortinfo.getId() != null, ComplianceTechnology::getId, queryPortinfo.getId())
                .in(queryPortinfo.getAptitudeCode() != null, ComplianceTechnology::getAptitudeCode, queryPortinfo.getAptitudeCode())
                .eq(queryPortinfo.getTechCode() != null, ComplianceTechnology::getTechCode, queryPortinfo.getTechCode())
                .eq(queryPortinfo.getTechType() != null, ComplianceTechnology::getTechType, queryPortinfo.getTechType())
                .eq(queryPortinfo.getStatus() != null, ComplianceTechnology::getStatus, queryPortinfo.getStatus())
                .eq(queryPortinfo.getComplianceStatus() != null, ComplianceTechnology::getComplianceStatus, queryPortinfo.getComplianceStatus())
                .eq(queryPortinfo.getIsDel() != null, ComplianceTechnology::getIsDel, queryPortinfo.getIsDel())
                .like(queryPortinfo.getRange() != null, ComplianceTechnology::getRange, queryPortinfo.getRange())
                .ge(queryPortinfo.getStartTime() != null, ComplianceTechnology::getCreateTime, queryPortinfo.getStartTime())
                .lt(queryPortinfo.getEndTime() != null, ComplianceTechnology::getCreateTime, queryPortinfo.getEndTime())
                .eq(queryPortinfo.getTaskSonCode() != null, ComplianceTechnology::getTaskSonCode, queryPortinfo.getTaskSonCode())
                .eq(queryPortinfo.getServiceCompanyId() != null, ComplianceTechnology::getServiceCompanyId, queryPortinfo.getServiceCompanyId())
                .eq(queryPortinfo.getProcessStatus() != null, ComplianceTechnology::getProcessStatus, queryPortinfo.getProcessStatus())
                .eq(queryPortinfo.getHistoryTechCode() != null, ComplianceTechnology::getHistoryTechCode, queryPortinfo.getHistoryTechCode())
                .eq(queryPortinfo.getHistoryStatus() != null, ComplianceTechnology::getHistoryStatus, queryPortinfo.getHistoryStatus())
                .orderByAsc(ComplianceTechnology::getProcessStatus)
                .orderByDesc(ComplianceTechnology::getProstartTime)
                .orderByDesc(ComplianceTechnology::getId)
                .orderByAsc(ComplianceTechnology::getIsDel);
        if (Objects.isNull(queryPortinfo.getCompliance())) {
            return lambdaQueryWrapper;
        }
        if (queryPortinfo.getCompliance().equals("合规")) {
            lambdaQueryWrapper.eq(ComplianceTechnology::getComplianceStatus, ComplianceStatus.ZC.getCode());
        }
        if (queryPortinfo.getCompliance().equals("待定")) {
            lambdaQueryWrapper.in(ComplianceTechnology::getComplianceStatus, ComplianceStatus.DRAFT.getCode(), ComplianceStatus.APPROVAL.getCode());
        }
        if (queryPortinfo.getCompliance().equals("异常")) {
            lambdaQueryWrapper.in(ComplianceTechnology::getComplianceStatus, ComplianceStatus.RETURN.getCode(), ComplianceStatus.YC.getCode());
        }

        return lambdaQueryWrapper;

    }
}
