package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.government.model.req.BusinessTechnologyReq;
import io.boot.fast.api.government.model.req.ComplianceBusinessReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.DeleteStatus;
import io.boot.fast.common.enums.TaskStatusEnum;
import io.boot.fast.dao.domain.dto.ComplianceBusinessDto;
import io.boot.fast.dao.domain.entity.BusinessTechnology;
import io.boot.fast.dao.domain.entity.ComplianceBusiness;
import io.boot.fast.dao.domain.entity.TaskInfo;
import io.boot.fast.dao.domain.vo.workflow.CurrentNodeVo;
import io.boot.fast.dao.mapper.BusinessTechnologyMapper;
import io.boot.fast.dao.mapper.ComplianceBusinessMapper;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
public class ComplianceBusinessServiceImpl extends ServiceImpl<ComplianceBusinessMapper, ComplianceBusiness> implements IComplianceBusinessService {
    @Autowired
    private ComplianceBusinessMapper businessMapper;
    @Autowired
    private IBusinessTechnologyServer iBusinessTechnologyServer;
    @Autowired
    private IFlowProcessService iFlowProcessService;
    @Autowired
    private IFlowCustomProcessService flowCustomProcessService;
    @Autowired
    private ICompanyInfoService icompanyInfoService;
    @Autowired
    private BusinessTechnologyMapper businessTechnologyMapper;
    @Autowired
    private IComplianceTechnologyService iComplianceTechnologyService;

    @Autowired
    private ITaskHgComplanyService taskHgComplanyService;

    @Override
    public List<ComplianceBusiness> selectList(ComplianceBusinessDto businessDto, LoginUser currentUser) {
        List<ComplianceBusiness> reslist = businessMapper.selectList(getQW(businessDto));
        for (ComplianceBusiness item : reslist) {
            Set<Long> processIdSet = new HashSet<>(Collections.singletonList(item.getProcessId()));
            Map<Long, CurrentNodeVo> actionButtonMap = iFlowProcessService.queryActionButtonMap(processIdSet, currentUser);
            if (actionButtonMap.containsKey(item.getProcessId())) {
                item.setCurrentNode(actionButtonMap.get(item.getProcessId()));
            }
            // 查询合规技术关联列表
            item.setBusinessTechList(iComplianceTechnologyService.selectListBusinessCode(item.getBusinessCode()));
        }
        return reslist;
    }

    @Override
    public ComplianceBusiness detailsById(Long id, LoginUser currentUser) {
        ComplianceBusiness curitem = businessMapper.selectById(id);
        if (null != curitem) {
            Set<Long> processIdSet = new HashSet<>(Arrays.asList(curitem.getProcessId()));
            Map<Long, CurrentNodeVo> actionButtonMap = iFlowProcessService.queryActionButtonMap(processIdSet, currentUser);
            if (actionButtonMap.containsKey(curitem.getProcessId())) {
                curitem.setCurrentNode(actionButtonMap.get(curitem.getProcessId()));
            }
            // 查询流程信息
            if (curitem.getProcessId() != null) {
                curitem.setFlowProcessVo(iFlowProcessService.queryProcess(curitem.getProcessId()));
            }

            // 查询合规技术关联列表
            curitem.setBusinessTechList(iComplianceTechnologyService.selectListBusinessCode(curitem.getBusinessCode()));

        }
        return curitem;
    }

    @Override
    public Boolean isUsedTaskStatus(String businessCode, Long companyId) {
        // 合规业务关联任务数据
        Integer count = taskHgComplanyService.getTaskInfoCount(businessCode, null, companyId, null);
        return count > 0;
    }

    @Override
    public String getTaskInfoByBusinessCodeAndCompanyId(String businessCode, Long companyId) {
        List<TaskInfo> taskInfoList = taskHgComplanyService.getTaskInfoBybusineCodeqAndTechCode(
                businessCode, null, companyId, TaskStatusEnum.PERFORMED.getStatus()
        );

        if (taskInfoList == null || taskInfoList.isEmpty()) {
            return "";
        }

        StringBuilder taskNameBuilder = new StringBuilder();
        for (TaskInfo taskInfo : taskInfoList) {
            taskNameBuilder.append(taskInfo.getTaskName()).append("任务在进行中,");
        }

        // 删除最后一个多余的逗号
        taskNameBuilder.deleteCharAt(taskNameBuilder.length() - 1);
        return taskNameBuilder.toString();
    }

    @Override
    public ComplianceBusiness detailsByBusinessCode(String businessCode, LoginUser currentUser) {
        if (null == businessCode) return null;
        ComplianceBusiness resitem = businessMapper.selectOne(Wrappers.lambdaQuery(ComplianceBusiness.class)
                .eq(businessCode != null, ComplianceBusiness::getBusinessCode, businessCode));
        if (null != resitem) {
            Set<Long> processIdSet = new HashSet<>(Arrays.asList(resitem.getProcessId()));
            Map<Long, CurrentNodeVo> actionButtonMap = iFlowProcessService.queryActionButtonMap(processIdSet, currentUser);
            if (actionButtonMap.containsKey(resitem.getProcessId())) {
                resitem.setCurrentNode(actionButtonMap.get(resitem.getProcessId()));
            }
        }
        return resitem;
    }

    @Override
    public Boolean updateBusinessyStatus(String businessCode, Integer complianceStatus, Long companyId) {
        if (null == businessCode) return null;
        ComplianceBusiness resitem = businessMapper.selectOne(Wrappers.lambdaQuery(ComplianceBusiness.class)
                .eq(businessCode != null, ComplianceBusiness::getBusinessCode, businessCode)
                .eq(companyId != null, ComplianceBusiness::getCompanyId, companyId));
        if (null != resitem) {
            // 更新 合规业务状态
            resitem.setComplianceStatus(complianceStatus);
            businessMapper.updateById(resitem);
        }
        return true;
    }


    @Override
    public R<Void> deleteByIds(Long[] ids) {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id列表不能为空");
        }
        int i = businessMapper.deleteBatchIds(Arrays.asList(ids));
        if (i > 0) {
            return R.success();
        } else {
            return R.error("删除失败");
        }
    }

    @Override
    public Boolean deleteByBussinesCode(String bussiness, Long complayid) {
        if (null == bussiness) return false;
        List<BusinessTechnology> tmplist = businessTechnologyMapper.selectList(Wrappers.lambdaQuery(BusinessTechnology.class)
                .eq(complayid != null, BusinessTechnology::getServiceCompanyId, complayid)
                .eq(bussiness != null, BusinessTechnology::getBusinessCode, bussiness)
        );
        if (tmplist != null) {
            for (BusinessTechnology item : tmplist) {
                item.setIsDel(DeleteStatus.DELETED.getCode());
                businessTechnologyMapper.updateById(item);
            }
        }
        ComplianceBusiness item = businessMapper.selectOne(Wrappers.lambdaQuery(ComplianceBusiness.class)
                .eq(complayid != null, ComplianceBusiness::getServiceCompanyId, complayid)
                .eq(bussiness != null, ComplianceBusiness::getBusinessCode, bussiness)
        );
        if (null == item) return false;
        item.setIsDel(DeleteStatus.DELETED.getCode());
        businessMapper.updateById(item);
        return true;
    }

    @Override
    public R<ComplianceBusiness> insert(ComplianceBusiness business) {
        int insert = businessMapper.insert(business);
        if (insert > 0) {
            return R.success();
        } else {
            return R.error("新增失败");
        }
    }

    @Override
    public R<ComplianceBusiness> update(ComplianceBusiness business) {
        int update = businessMapper.updateById(business);
        if (update > 0) {
            return R.success();
        } else {
            return R.error("新增失败");
        }
    }

    @Override
    public R<Boolean> businessPush(ComplianceBusinessReq business) {
        int i = 0;
        log.debug("businessPush init --->>>>>> ");
        ComplianceBusiness finditem = businessMapper.selectOne(Wrappers.lambdaQuery(ComplianceBusiness.class)
                .eq(ComplianceBusiness::getBusinessCode, business.getBusinessCode())
                .last("limit 1"));
        String basinessCode = business.getBusinessCode();
//        CompanyInfo companyInfo = icompanyInfoService.getById(business.getCompanyId());
//        if(null != companyInfo) business.setComplanyName(companyInfo.getCompanyName());
        if (null == finditem) {
            //创建
            ComplianceBusiness newitem = new ComplianceBusiness();
            BeanUtils.copyProperties(business, newitem);
            newitem.setCompanyId(business.getCompanyId());
            newitem.setServiceCompanyId(business.getServiceCompanyId());
            newitem.setServiceCompanyName(business.getServiceCompanyName());
            newitem.setCreateTime(LocalDateTime.now());
            newitem.setComplanyCode(business.getComplanyCode());
            newitem.setComplanyName(business.getComplanyName());
            newitem.setComplianceStatus(business.getComplianceStatus());
            i = businessMapper.insert(newitem);
            log.debug("businessPush insert --->>>>>> ");
        } else {
            //更新
            ComplianceBusiness newitem = new ComplianceBusiness();
            BeanUtils.copyProperties(business, newitem);
            newitem.setCompanyId(business.getCompanyId());
            newitem.setServiceCompanyId(business.getServiceCompanyId());
            newitem.setServiceCompanyName(business.getServiceCompanyName());
            newitem.setComplianceStatus(business.getComplianceStatus());
            newitem.setComplanyCode(business.getComplanyCode());
            newitem.setComplanyName(business.getComplanyName());
            newitem.setId(finditem.getId());
            newitem.setUpdateTime(LocalDateTime.now());
            i = businessMapper.updateById(newitem);
            log.debug("businessPush update --->>>>>> ");
        }
        List<BusinessTechnologyReq> sonList = business.getBusinessTechList();
        log.debug("businessPush sonList {} --->>>>>> ", sonList == null ? 0 : sonList.size());
        if (null != sonList && sonList.size() > 0) {
            for (BusinessTechnologyReq item : sonList) {
                item.setCompanyId(business.getCompanyId());
                item.setServiceCompanyId(business.getServiceCompanyId());
            }
            iBusinessTechnologyServer.InsertUpdate(basinessCode, sonList);
        }
        if (i > 0) {
            return R.success(true);
        } else {
            return R.error("失败");
        }
    }

    /**
     * 构建查询参数
     *
     * @param technologDto
     * @return
     */
    private LambdaQueryWrapper<ComplianceBusiness> getQW(ComplianceBusinessDto technologDto) {
        if (technologDto == null) {
            technologDto = new ComplianceBusinessDto();
        }
        LambdaQueryWrapper<ComplianceBusiness> lambdaQueryWrapper = Wrappers.lambdaQuery(ComplianceBusiness.class)
                .eq(ComplianceBusiness::getIsDel, DeleteStatus.ACTIVE.getCode())
                .isNotNull(ComplianceBusiness::getProcessStatus)
                .eq(technologDto.getId() != null, ComplianceBusiness::getId, technologDto.getId())
                .eq(technologDto.getCompanyId() != null, ComplianceBusiness::getCompanyId, technologDto.getCompanyId())
                .eq(technologDto.getProcessStatus() != null, ComplianceBusiness::getProcessStatus, technologDto.getProcessStatus())
                .like(technologDto.getBusinessCode() != null, ComplianceBusiness::getBusinessCode, technologDto.getBusinessCode())
                .like(technologDto.getBusinessName() != null, ComplianceBusiness::getBusinessName, technologDto.getBusinessName())
                .eq(technologDto.getStatus() != null, ComplianceBusiness::getProcessStatus, technologDto.getStatus())
                .gt(technologDto.getQueryStartTime() != null, ComplianceBusiness::getCreateTime, technologDto.getQueryStartTime())
                .lt(technologDto.getQueryEndTime() != null, ComplianceBusiness::getCreateTime, technologDto.getQueryEndTime())
                .gt(technologDto.getPerformanceStart() != null, ComplianceBusiness::getPerformanceStart, technologDto.getPerformanceStart())
                .lt(technologDto.getPerformanceEnd() != null, ComplianceBusiness::getPerformanceEnd, technologDto.getPerformanceEnd())
                .gt(technologDto.getApprovalTimeStart() != null, ComplianceBusiness::getProstartTime, technologDto.getApprovalTimeStart())
                .lt(technologDto.getApprovalTimeEnd() != null, ComplianceBusiness::getProstartTime, technologDto.getApprovalTimeEnd())
                .orderByAsc(ComplianceBusiness::getProcessStatus)
                .orderByDesc(ComplianceBusiness::getId);
        return lambdaQueryWrapper;
    }
}
