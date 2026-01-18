package io.boot.fast.services.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.api.government.model.req.BusinessTechnologyReq;
import io.boot.fast.api.government.model.req.ComplianceBusinessReq;
import io.boot.fast.api.government.model.req.SubmitFlowReq;
import io.boot.fast.api.government.model.res.FlowProcessVoRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.*;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.dao.domain.dto.ComplianceBusinessDto;
import io.boot.fast.dao.domain.entity.BusinessTechnology;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.entity.ComplianceBusiness;
import io.boot.fast.dao.domain.entity.ComplianceTechnology;
import io.boot.fast.dao.domain.vo.ComplianceBusinessVo;
import io.boot.fast.dao.mapper.ComplianceBusinessMapper;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.feign.CompanyInfoContext;
import io.boot.fast.services.feign.client.ComplianceBusinessClient;
import io.boot.fast.services.feign.client.FlowProcessClient;
import io.boot.fast.services.feign.client.GovAnnouncementClient;
import io.boot.fast.services.feign.client.TaskHgComplanyComClient;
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
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class ComplianceBusinessServiceImpl extends ServiceImpl<ComplianceBusinessMapper,ComplianceBusiness> implements IComplianceBusinessService  {

    @Resource
    ComplianceBusinessMapper complianceBusinessMapper;
    @Autowired
    private FlowProcessClient flowProcessClient;
    @Autowired
    private ComplianceBusinessClient businessClient;
    @Autowired
    private TaskHgComplanyComClient hgComplanyComClient;
    @Autowired
    private IBusinessTechnologyService iBusinessTechnologyService;
    @Autowired
    private IComplianceTechnologyService iComplianceTechnologyService;
    @Autowired
    private TransactionTemplate transactionTemplate;
    @Autowired
    private IAnnouncementNoticeService noticeService;
    @Autowired
    private GovAnnouncementClient govAnnouncementClient;

    @Autowired
    private ICompanyInfoService companyInfoService;

    @Override
    public List<ComplianceBusiness> selectList(ComplianceBusinessDto portinfo, String companyCode)
    {
        List<ComplianceBusiness> list = complianceBusinessMapper.selectList(getQW(portinfo));
        for(ComplianceBusiness item : list)
        {
            List<ComplianceTechnology> sonlist = iComplianceTechnologyService.complianceTechnologyListByBusinessCode(item.getBusinessCode());
            item.setBusinessTechList(sonlist);
            item.setUseStatus(0);
            if (StringUtils.isNotBlank(companyCode)) {
                // 查询使用状态
                R<Boolean> taskRes =  isUsedTaskStatus(item.getBusinessCode(), companyCode);
                if (taskRes.isSuccess() && taskRes.getData()){
                    item.setUseStatus(1);
                }
            }
        }
        return list;
    }

    @Override
    public ComplianceBusinessVo detailsById(Long id)
    {
        ComplianceBusiness finditem = complianceBusinessMapper.selectById(id);
        if(null == finditem) return null;
        ComplianceBusinessVo newitem = new ComplianceBusinessVo();
        BeanUtils.copyProperties(finditem, newitem);
        List<ComplianceTechnology> newsonList = new ArrayList<>();
        List<BusinessTechnology> sonList = iBusinessTechnologyService.detailsByBusinCode(finditem.getBusinessCode());
        for(BusinessTechnology item : sonList)
        {
            ComplianceTechnology tmpitem = iComplianceTechnologyService.detailsByTechCode(item.getTechCode());
            if(tmpitem != null)
            {
                ComplianceTechnology newitem1 = new ComplianceTechnology();
                BeanUtils.copyProperties(tmpitem, newitem1);
                newsonList.add(newitem1);
            }
        }
        if (finditem.getProcessId() != null) {
            // 查询流程信息
            R<FlowProcessVoRes> resR =  flowProcessClient.queryProcessRes(finditem.getProcessId());
            if (resR.isSuccess()){
                newitem.setFlowProcessVo(resR.getData());
            }
        }
        newitem.setBusinessTechList(newsonList);
        return newitem;
    }

    @Override
    public R<String> isVerificationTaskRun(String businessCode, String companyCode) {
        try {
            CompanyInfo companyInfo = companyInfoService.selectByCode(companyCode);
            CompanyInfoContext.setCompanyInfo(companyInfo);
            return hgComplanyComClient.isVerificationTaskRunBybusinessCode(businessCode);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    private R<Boolean> isUsedTaskStatus(String businessCode, String companyCode) {
        try {
            CompanyInfo companyInfo = companyInfoService.selectByCode(companyCode);
            CompanyInfoContext.setCompanyInfo(companyInfo);
            return hgComplanyComClient.isUsedTaskStatusBybusinessCode(businessCode);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    @Override
    public ComplianceBusinessVo detailsByBusinessCode(String businessCode)
    {
        ComplianceBusiness olditem = complianceBusinessMapper.selectOne(Wrappers.lambdaQuery(ComplianceBusiness.class)
        .eq(ComplianceBusiness::getBusinessCode, businessCode)
        .last("limit 1"));
        if(null == olditem) return null;
        ComplianceBusinessVo newitem = new ComplianceBusinessVo();
        BeanUtils.copyProperties(olditem, newitem);
        List<ComplianceTechnology> newsonList = iComplianceTechnologyService.complianceTechnologyListByBusinessCode(businessCode);
        newitem.setBusinessTechList(newsonList);
        return newitem;
    }

    @Override
    public ComplianceBusiness detailsByBusinessName(String businessName) {
        ComplianceBusiness olditem = complianceBusinessMapper.selectOne(Wrappers.lambdaQuery(ComplianceBusiness.class)
                .eq(ComplianceBusiness::getBusinessName, businessName)
                .eq(ComplianceBusiness::getIsDel, DeleteStatus.ACTIVE.getIntCode())
                .last("limit 1"));
        return olditem;
    }


    @Override
    public R<Void> deleteByIds(Long[] ids, String companyCode)
    {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id不能为空");
        }
        int i = 0;
        for(Long id : ids)
        {
           ComplianceBusinessVo tempitem = detailsById(id);
           if( null != tempitem)
           {
                deleteBusiness(tempitem.getBusinessCode(), companyCode);
                businessClient.deleteBusinessy(tempitem.getBusinessCode());
                i++;
           }
        }
        if (i > 0) {
            return R.success();
        } else {
            return R.error("删除失败");
        }
    }

    @Override
    public R<ComplianceBusinessVo> insert(ComplianceBusinessVo portinfo,LoginUser loginUser)
    {
        // 获取当前日期
        String businessCode = complianceBusinessMapper.generateTaskCode("HGYW");
        List<ComplianceTechnology> techlist = portinfo.getBusinessTechList();
        for(ComplianceTechnology item : techlist)
        {
            BusinessTechnology newitem = new BusinessTechnology();
            BeanUtils.copyProperties(item, newitem);
            newitem.setBusinessCode(businessCode);
            newitem.setBusinessName(portinfo.getBusinessName());
            newitem.setCreator(loginUser.getUsername());
            newitem.setCreatorId(loginUser.getUserId());
            newitem.setCreateTime(LocalDateTime.now());
            iBusinessTechnologyService.insert(newitem);
        }
        ComplianceBusiness newitem = new ComplianceBusiness();
        BeanUtils.copyProperties(portinfo, newitem);
        newitem.setBusinessCode(businessCode);
        newitem.setCompanyId(portinfo.getCompanyId());
        newitem.setCreator(loginUser.getUsername());
        newitem.setCreatorId(loginUser.getUserId());
        newitem.setCreateTime(LocalDateTime.now());
        int res = complianceBusinessMapper.insert(newitem);
        if(res > 0)
        {
            BeanUtils.copyProperties(newitem, portinfo);
            portinfo.setBusinessCode(businessCode);
            return R.success(portinfo);
        }
        else
        {
            return R.error();
        }
    }

    @Override
    public R<ComplianceBusinessVo> insertAndUpdate(ComplianceBusinessVo addBusinessVo,LoginUser loginUser)
    {
        if(null != addBusinessVo.getId())
        {
            //更新
            return update(addBusinessVo,loginUser);
        }
        else
        {
            //新增
            return insert(addBusinessVo,loginUser);
        }
    }

    @Override
    public R<ComplianceBusinessVo> update(ComplianceBusinessVo portinfo,LoginUser loginUser)
    {
        ComplianceBusiness business = complianceBusinessMapper.selectOne(Wrappers.lambdaQuery(ComplianceBusiness.class)
                .eq(ComplianceBusiness::getBusinessName, portinfo.getBusinessName())
                .notIn(ComplianceBusiness::getId, portinfo.getId())
                .eq(ComplianceBusiness::getIsDel, DeleteStatus.ACTIVE.getIntCode())
                .last("limit 1"));
        // 判断合规业务名称是否存在
        if (business != null){
            return R.error("合规业务名称已存在");
        }
        List<ComplianceTechnology> techlist = portinfo.getBusinessTechList();
        for(ComplianceTechnology item : techlist)
        {
            BusinessTechnology newitem = new BusinessTechnology();
            newitem.setBusinessCode(portinfo.getBusinessCode());
            newitem.setBusinessName(portinfo.getBusinessCode());
            newitem.setTechCode(item.getTechCode());
            newitem.setTechName(item.getTechName());
            newitem.setId(item.getId());
            newitem.setUpdater(loginUser.getUsername());
            newitem.setUpdaterId(loginUser.getUserId());
            newitem.setUpdateTime(LocalDateTime.now());
            iBusinessTechnologyService.update(newitem);
        }
        ComplianceBusiness newitem = new ComplianceBusiness();
        BeanUtils.copyProperties(portinfo, newitem);
        newitem.setUpdater(loginUser.getUsername());
        newitem.setUpdaterId(loginUser.getUserId());
        newitem.setUpdateTime(LocalDateTime.now());
        int res = complianceBusinessMapper.updateById(newitem);
        if(res > 0)
        {
            BeanUtils.copyProperties(newitem, portinfo);
            return R.success(portinfo);
        }
        else
        {
            return R.error();
        }
    }

    private R<ComplianceBusinessVo> CurrentUpdate(ComplianceBusinessVo portinfo)
    {
//        List<ComplianceTechnology> techlist = portinfo.getBusinessTechList();
//        for(ComplianceTechnology item : techlist)
//        {
//            BusinessTechnology newitem = new BusinessTechnology();
//            newitem.setBusinessCode(portinfo.getBusinessCode());
//            newitem.setBusinessName(portinfo.getBusinessName());
//            newitem.setTechCode(item.getTechCode());
//            newitem.setTechName(item.getTechName());
//            newitem.setId(item.getId());
//            newitem.setUpdateTime(LocalDateTime.now());
//            iBusinessTechnologyService.update(newitem);
//        }
        ComplianceBusiness newitem = new ComplianceBusiness();
        BeanUtils.copyProperties(portinfo, newitem);
        int res = complianceBusinessMapper.updateById(newitem);
        if(res > 0)
        {
            BeanUtils.copyProperties(newitem, portinfo);
            return R.success();
        }
        else
        {
            return R.error();
        }
    }

    @Override
    public R<Void> submitFlowBusinessCode(String business, LoginUser loginUser)
    {
        log.debug("将{}提交到审批工作流",business);
        ComplianceBusinessVo techitem = detailsByBusinessCode(business);
        if(null == techitem) { return R.error("没有找合规业务"); }
        techitem.getProcessId();
        SubmitFlowReq submitFlowReq = new SubmitFlowReq();
        submitFlowReq.setBusinessType(FlowBusinessTypeEnum.HGBUSINESS.getBusinessType());
        submitFlowReq.setBusinessId(business);
        submitFlowReq.setSubmitUserId(loginUser.getUserId());
        submitFlowReq.setProcessId(techitem.getProcessId());
        R<Long> longR = flowProcessClient.submitFlow(submitFlowReq);
        if (!longR.isSuccess()) {
            return R.error(longR.getMsg());
        }
        businessCodePush(business);
        if (techitem.getProcessStatus() == ProcessStatus.SQZ.getCode()){
            // 发送通知消息
            String title = "合规业务待审批通知";
            String content = "收到" + techitem.getServiceCompanyName() + "发起的合规业务待审批，业务编号【" + techitem.getBusinessCode() + "】，请及时处理!";
            govAnnouncementClient.sendNoticeMessage(title, content, NoticeBusinessTypeEnum.HG_BUSINESS.getBusinessType());
        }
        log.debug("发起流程成功,processId:{}", longR.getData());
        return R.success();
    }

    @Override
    public R<Void> businessPush(ComplianceBusinessVo businessfo)
    {
        if(businessfo == null) return R.error();
        ComplianceBusinessReq bodyitem = new ComplianceBusinessReq();
        BeanUtils.copyProperties(businessfo, bodyitem);
        List<BusinessTechnologyReq> tmplist = new ArrayList<>();
        for(ComplianceTechnology item : businessfo.getBusinessTechList())
        {
            BusinessTechnologyReq newitem = new BusinessTechnologyReq();
            newitem.setBusinessCode(businessfo.getBusinessCode());
            newitem.setBusinessName(businessfo.getBusinessName());
            newitem.setTechCode(item.getTechCode());
            newitem.setTechName(item.getTechName());
            tmplist.add(newitem);
        }
        bodyitem.setBusinessTechList(tmplist);
        businessClient.businessyPush(bodyitem);
        return R.success();
    }

    @Override
    public R<Void> businessCodePush(String businessCode)
    {
        ComplianceBusinessVo item = detailsByBusinessCode(businessCode);
        if(null == item) return R.error();
        businessPush(item);
        return R.success();
    }

    @Override
    public boolean deleteBusiness(String business, String companyCode)
    {
        ComplianceBusinessVo item = detailsByBusinessCode(business);
        if(null == item) return false;
        // 判断履约状态是否失效
        if (item.getPerformanceStatus() == 0) {
            // 查询是否有运行任务
            R<Boolean> res = isUsedTaskStatus(business, companyCode);
            if (res.isSuccess() && res.getData()){
                throw new BusinessException("已在任务中使用,暂时无法删除");
            }
        }
        ComplianceBusiness complianceBusiness = new ComplianceBusiness();
        complianceBusiness.setId(item.getId());
        complianceBusiness.setIsDel(DeleteStatus.DELETED.getCode());
        complianceBusinessMapper.updateById(complianceBusiness);
        iBusinessTechnologyService.deleteByBusinessCode(business);
        businessClient.deleteBusinessy(business);
        return true;
    }

    @Override
    public R<Void> approveNotify(ApproveNotifyReq approveNotifyReq)
    {
        log.debug("流程审批回调,approveNotifyReq:{}", JSON.toJSONString(approveNotifyReq));
        ComplianceBusinessVo techitem = detailsByBusinessCode(approveNotifyReq.getBusinessId());
        if(null == techitem) return R.error();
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
                techitem.setCompliance(ComplianceStatus.DRAFT.getText());
                // 合规状态是通过 定时任务计算来的 审批通过改合规  其他环节都是异常
                //techitem.setComplianceStatus(ComplianceStatus.APPROVAL.getCode());
                break;
            }
            case RETURN: {//申请驳回
                techitem.setProcessStatus(FlowProcessStatusEnum.RETURN.getStatus());
                techitem.setProstartTime(LocalDateTime.now());
                techitem.setReturnReason(approveNotifyReq.getApprovalOpinion());
                techitem.setCompliance(ComplianceStatus.YC.getText());
                // techitem.setComplianceStatus(ComplianceStatus.RETURN.getCode());
                needSendNotice = true;
                break;
            }
            case COMPLETE: {//申请通过
                techitem.setProcessStatus(FlowProcessStatusEnum.COMPLETE.getStatus());
                techitem.setProstartTime(LocalDateTime.now());
                techitem.setPerformanceStatus(0);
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
        try
        {
            transactionTemplate.executeWithoutResult(status -> {
                CurrentUpdate(techitem);
                businessPush(techitem); //跟新状态
            });
        } catch (Exception e) {
            // TODO: handle exception
        }
        if (needSendNotice) {
            // 发送通知消息
            String title= "合规业务申请审批";
            String content;
            if (isApproved) {
                content = "您申请的合规业务"+techitem.getBusinessName()+"【"+techitem.getBusinessCode()+"】已审批通过";
            } else {
                content = "您申请的合规业务"+techitem.getBusinessName()+"【"+techitem.getBusinessCode()+"】已审批驳回，驳回原因：" + approveNotifyReq.getApprovalOpinion();
            }
            noticeService.sendNoticeMessage(title, content, NoticeBusinessTypeEnum.HG_BUSINESS.getBusinessType(), techitem.getServiceCompanyId());
        }
        return R.success();
    }

    @Override
    public void updatePerformanceStatus(){
        LambdaQueryWrapper<ComplianceBusiness> wrapper = Wrappers.lambdaQuery(ComplianceBusiness.class);
        LocalDateTime time = LocalDateTime.now();
       // wrapper.lt(ComplianceBusiness::getPerformanceStart,time);
        wrapper.lt(ComplianceBusiness::getPerformanceEnd, time);
        wrapper.eq(ComplianceBusiness::getIsDel,0);
        wrapper.eq(ComplianceBusiness::getPerformanceStatus,0);
        List<ComplianceBusiness> businessList = complianceBusinessMapper.selectList(wrapper);
        if (businessList != null && businessList.size()>0) {
            List<ComplianceBusiness> complianceBusinesses = new ArrayList<>();
            for (ComplianceBusiness business : businessList){
                business.setPerformanceStatus(1);
                complianceBusinesses.add(business);
            }
            // 批量更新履约状态
            if(complianceBusinesses != null && complianceBusinesses.size() > 0 ){
                this.updateBatchById(complianceBusinesses);
            }
        }
    }

    @Override
    public void updateComplianceStatus(){
        LambdaQueryWrapper<ComplianceBusiness> wrapper = Wrappers.lambdaQuery(ComplianceBusiness.class);
        wrapper.eq(ComplianceBusiness::getProcessStatus, ProcessStatus.SQTG.getCode());
        wrapper.eq(ComplianceBusiness::getIsDel,0);
        List<ComplianceBusiness> businessList = complianceBusinessMapper.selectList(wrapper);
        if (businessList != null && businessList.size()>0) {
            List<ComplianceBusiness> complianceBusinesses = new ArrayList<>();
            for (ComplianceBusiness business : businessList){
                if (business.getPerformanceStatus() == 0 && business.getCompliance().equals("合规")
                    && business.getProcessStatus() == ProcessStatus.SQTG.getCode()) {
                    business.setComplianceStatus(ComplianceStatus.ZC.getCode());
                    businessClient.updateBusinessyStatus(business.getBusinessCode(),ComplianceStatus.ZC.getCode());
                }else {
                    business.setComplianceStatus(ComplianceStatus.YC.getCode());
                    business.setCompliance(ComplianceStatus.YC.getDictCode());
                    businessClient.updateBusinessyStatus(business.getBusinessCode(),ComplianceStatus.YC.getCode());
                }

                complianceBusinesses.add(business);
            }
            // 批量更新合规状态
            if(complianceBusinesses != null && complianceBusinesses.size() > 0 ){
                this.updateBatchById(complianceBusinesses);
            }
        }
    }

    @Override
    public Map<String, Object> selectListWithChart(ComplianceBusinessDto portinfo) {
        Map<String, Object> result = new HashMap<>();
        portinfo.setPerformanceStatus(0);
        List<ComplianceBusiness> list = complianceBusinessMapper.selectList(getQW(portinfo));
        List<Map<String, Object>> companyMap = list.stream()
                .collect(Collectors.groupingBy(
                        ComplianceBusiness::getComplanyName,
                        Collectors.counting()
                ))
                .entrySet().stream()
                .map(entry -> {
                    Map<String, Object> map = new HashMap<>();
                    String companyName = entry.getKey();
                    map.put("code", companyName);
                    map.put("label", companyName);
                    map.put("value", entry.getValue());
                    return map;
                })
                .collect(Collectors.toList());
        result.put("companyName", companyMap);
        List<Map<String, Object>> complianceMap = Stream.of("待定", "合规", "异常")
                .map(status -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("code", status);
                    map.put("label", status);
                    long count = list.stream()
                            .filter(obj -> Objects.equals(obj.getCompliance(), status))
                            .count();
                    map.put("value", count);
                    return map;
                })
                .collect(Collectors.toList());
        result.put("complianceStatus", complianceMap);
        Map<Integer, List<ComplianceBusiness>> listGroupByProcessStatus = list.stream().collect(Collectors.groupingBy(ComplianceBusiness::getProcessStatus));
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
        return result;
    }


    private LambdaQueryWrapper<ComplianceBusiness> getQW(ComplianceBusinessDto queryPortinfo) {
        if (queryPortinfo == null) {
            queryPortinfo = new ComplianceBusinessDto();
        }
        LambdaQueryWrapper<ComplianceBusiness> lambdaQueryWrapper = Wrappers.lambdaQuery(ComplianceBusiness.class)
                .eq(queryPortinfo.getId() != null, ComplianceBusiness::getId, queryPortinfo.getId())
                .eq(queryPortinfo.getComplanyCode() != null, ComplianceBusiness::getComplanyCode, queryPortinfo.getComplanyCode())
                .like(queryPortinfo.getComplanyName() != null, ComplianceBusiness::getComplanyName, queryPortinfo.getComplanyName())
                .like(queryPortinfo.getBusinessName() != null, ComplianceBusiness::getBusinessName, queryPortinfo.getBusinessName())
                .le(queryPortinfo.getPerformanceStart() != null, ComplianceBusiness::getPerformanceStart, queryPortinfo.getPerformanceStart())
                .ge(queryPortinfo.getPerformanceEnd() != null, ComplianceBusiness::getPerformanceEnd, queryPortinfo.getPerformanceEnd())
                .eq(queryPortinfo.getCompliance() != null, ComplianceBusiness::getCompliance, queryPortinfo.getCompliance())
                .eq(queryPortinfo.getServiceCompanyId() != null, ComplianceBusiness::getServiceCompanyId, queryPortinfo.getServiceCompanyId())
                .eq(queryPortinfo.getComplianceStatus() != null, ComplianceBusiness::getComplianceStatus, queryPortinfo.getComplianceStatus())
                .eq(queryPortinfo.getPerformanceStatus() != null, ComplianceBusiness::getPerformanceStatus, queryPortinfo.getPerformanceStatus())
                .eq(queryPortinfo.getBusinessCode() != null, ComplianceBusiness::getBusinessCode, queryPortinfo.getBusinessCode())
                .eq(ComplianceBusiness::getIsDel,0)
                .orderByDesc(ComplianceBusiness::getPerformanceEnd)
                .orderByDesc(ComplianceBusiness::getCompliance)
                .orderByAsc(ComplianceBusiness::getStatus)
                .orderByDesc(ComplianceBusiness::getId);
        return lambdaQueryWrapper;
    }
}
