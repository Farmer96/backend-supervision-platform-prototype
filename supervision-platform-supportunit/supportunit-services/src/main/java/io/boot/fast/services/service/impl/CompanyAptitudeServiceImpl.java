package io.boot.fast.services.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.api.government.model.CompanyAptitudeBody;
import io.boot.fast.api.government.model.res.FlowProcessVoRes;
import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.*;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.dao.domain.entity.CompanyAptitude;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.vo.AptitudeCountVo;
import io.boot.fast.dao.domain.vo.CompanyAptitudeVo;
import io.boot.fast.dao.mapper.CompanyAptitudeMapper;
import io.boot.fast.dao.mapper.CompanyInfoMapper;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.domain.vo.CompanyAptitudeListVo;
import io.boot.fast.services.feign.client.CompanyAptiudeClientZZ;
import io.boot.fast.services.feign.client.FlowProcessClient;
import io.boot.fast.services.helper.DictHelper;
import io.boot.fast.services.service.IAnnouncementNoticeService;
import io.boot.fast.services.service.ICompanyAptitudeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CompanyAptitudeServiceImpl extends ServiceImpl<CompanyAptitudeMapper,CompanyAptitude> implements ICompanyAptitudeService {

    @Resource
    private CompanyInfoMapper companyInfoMapper;

    @Resource
    private CompanyAptitudeMapper companyAptitudeMapper;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @Autowired
    private CompanyAptiudeClientZZ companyAptiudeClientZZ;

    @Autowired
    private FlowProcessClient flowProcessClient;

    @Autowired
    private IAnnouncementNoticeService noticeService;


    @Override
    public PageResult<CompanyAptitudeListVo> selectList(CompanyAptitude portinfo)
    {
        List<CompanyAptitude> list = companyAptitudeMapper.selectList(getQW(portinfo));
        // 预加载字典数据
        Map<String, String> typeMap = DictHelper.getDictMap(DictTypeConstants.APTITUDE_TYPE);
        Map<String, String> reportMap = DictHelper.getDictMap(DictTypeConstants.APTITUDE_REPORT_STATUS);
        Map<String, String> approvalMap = DictHelper.getDictMap(DictTypeConstants.APTITUDE_APPROVAL_STATUS);

        return PageResult.of(list, obj -> {
            CompanyAptitudeListVo vo = new CompanyAptitudeListVo();
            BeanUtils.copyProperties(obj, vo);
            vo.setAptitudeTypeText(typeMap.get(obj.getAptitudeType()));
            vo.setAptitudeReportStatusText(reportMap.get(obj.getAptitudeReportStatus()));
            vo.setAptitudeApprovalStatusText(approvalMap.get(obj.getAptitudeApprovalStatus()));
            return vo;
        });
    }

    @Override
    public List<CompanyAptitudeListVo> complianceList(Long companyId){
        // 1. 使用LambdaQueryWrapper替代实体构建，避免创建多余对象
        LambdaQueryWrapper<CompanyAptitude> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CompanyAptitude::getCompanyId, companyId)
                .eq(CompanyAptitude::getProcessStatus, ProcessStatus.SQTG.getCode())
                .eq(CompanyAptitude::getIsDel, DeleteStatus.ACTIVE.getIntCode())
                .eq(CompanyAptitude::getAptitudeApprovalStatus, AptitudeApprovalStatus.SUCCEED.getCode());

        // 2. 直接映射VO避免中间遍历
        return companyAptitudeMapper.selectList(wrapper)
                .stream()
                .map(entity -> {
                    CompanyAptitudeListVo vo = new CompanyAptitudeListVo();
                    BeanUtils.copyProperties(entity, vo);
                    return vo;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<CompanyAptitude> GetAptitudeForCode(String companyCode)
    {
        CompanyAptitude query = new CompanyAptitude();
        query.setCompanyCode(companyCode);
        return companyAptitudeMapper.selectList(getQW(query));
    }

    @Override
    public CompanyAptitude detailsById(Long id)
    {
        CompanyAptitude companyAptitude = companyAptitudeMapper.selectById(id);
        if (companyAptitude.getProcessId() != null) {
            // 查询流程信息
            R<FlowProcessVoRes> resR =  flowProcessClient.queryProcessRes(companyAptitude.getProcessId());
            if (resR.isSuccess()){
                companyAptitude.setFlowProcessVo(resR.getData());
            }
        }

        return companyAptitudeMapper.selectById(id);
    }

    @Override
    public CompanyAptitude detailsByCode(String aptitudeCode)
    {
        LambdaQueryWrapper<CompanyAptitude> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.isNotNull(aptitudeCode), CompanyAptitude::getAptitudeCode, aptitudeCode);
        wrapper.eq(CompanyAptitude::getIsDel,DeleteStatus.ACTIVE.getIntCode());
        wrapper.last(" limit 1");
        return companyAptitudeMapper.selectOne(wrapper);
    }

    @Override
    public R<Void> deleteByIds(Long[] ids)
    {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id不能为空");
        }

        // 2. 批量更新主表状态
        List<CompanyAptitude> aptitudeList = Arrays.stream(ids)
                .map(id -> {
                    CompanyAptitude aptitude = new CompanyAptitude();
                    aptitude.setId(id);
                    aptitude.setIsDel(DeleteStatus.DELETED.getCode());
                    return aptitude;
                })
                .collect(Collectors.toList());

        if (!this.updateBatchById(aptitudeList)) {
            return R.error("删除失败");
        }
        return R.success();
    }

    @Override
    public R<CompanyAptitude> insert(CompanyAptitude portinfo)
    {

        // 查询企业信息
        CompanyInfo companyInfo = companyInfoMapper.selectById(portinfo.getCompanyId());
        if (companyInfo != null) {
            portinfo.setCompanyCode(companyInfo.getCompanyCode());
            portinfo.setCompanyName(companyInfo.getCompanyName());
        }
        portinfo.setAptitudeReportStatus("0");
        portinfo.setAptitudeApprovalStatus("-1");
        portinfo.setAptitudeCode(GetAptitudeCode());
        boolean inserts = this.save(portinfo);
        if(inserts)
        {
            return R.success( detailsById(portinfo.getId()));
        }
        else
        {
            return R.error("插入数据失败");
        }
    }


    private String GetAptitudeCode() {
        return companyAptitudeMapper.generateTaskCode("HGQYZZ");
    }

    @Override
    public  AptitudeCountVo aptitudeCountByCompanyId(Long companyId) {
        return companyAptitudeMapper.aptitudeCountByCompanyId(companyId);
    }


    @Override
    public R<CompanyAptitude> update(CompanyAptitude portinfo)
    {
        boolean updates = this.updateById(portinfo);
        if(updates)
        {
            return R.success( detailsById(portinfo.getId()));
        }
        else
        {
            return R.error("修改数据失败");
        }
    }

    @Override
    public R<CompanyAptitude> insertAndUpdate(CompanyAptitude addBusinessDto,LoginUser loginUser)
    {
        addBusinessDto.setAptitudeReportStatus(AptitudeReportStatus.UNREPORTED.getCode());
        addBusinessDto.setAptitudeApprovalStatus("-1");
        CompanyAptitudeBody newitem = new CompanyAptitudeBody();
        BeanUtils.copyProperties(addBusinessDto, newitem);

        // companyAptiudeClientZZ.companyAptitudezz(newitem);
        if(null == addBusinessDto.getId())
            return insert(addBusinessDto);
        else
            newitem.setDataId(addBusinessDto.getId().toString());
            return update(addBusinessDto);
    }

    @Override
    public R<Void> submitFlowCompanyAptitude(Long tableid, LoginUser loginUser)
    {
        CompanyAptitude companyAptitude = companyAptitudeMapper.selectById(tableid);
        if (Objects.isNull(companyAptitude)) {
            throw new BusinessException("资质不存在");
        }
        if (AptitudeApprovalStatus.WAITING.getCode().equals(companyAptitude.getAptitudeApprovalStatus()) || AptitudeApprovalStatus.SUCCEED.getCode().equals(companyAptitude.getAptitudeApprovalStatus())) {
            throw new BusinessException("资质已报备");
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        CompanyAptitudeBody body = new CompanyAptitudeBody();
        body.setDataId(companyAptitude.getId().toString());
        body.setAptitudeType(companyAptitude.getAptitudeType());
        body.setAptitudeFileName(companyAptitude.getAptitudeFileName());
        body.setAptitudeType(companyAptitude.getAptitudeType());
        body.setAptitudeFileUrl(companyAptitude.getAptitudeFileUrl());
        body.setAptitudeInfo(companyAptitude.getAptitudeInfo());
        body.setAptitudeCode(companyAptitude.getAptitudeCode());
        body.setCompanyType(CompanyType.SERVICE.getCode());
        body.setCompanyName(companyAptitude.getCompanyName());
        body.setCompanyCode(companyAptitude.getCompanyCode());
        if (Objects.nonNull(companyAptitude.getAptitudeStartTime())) {
            body.setAptitudeStartTime(companyAptitude.getAptitudeStartTime().format(formatter));
        }
        if (Objects.nonNull(companyAptitude.getAptitudeEndTime())) {
            body.setAptitudeEndTime(companyAptitude.getAptitudeEndTime().format(formatter));
        }
        R<Boolean> result = companyAptiudeClientZZ.companyAptitudezz(body);
        companyAptitude.setAptitudeReportTime(LocalDateTime.now());
        if (result.isSuccess()) {
            companyAptitude.setAptitudeReportStatus(AptitudeReportStatus.REPORTED.getCode());
            companyAptitude.setAptitudeApprovalStatus(AptitudeApprovalStatus.WAITING.getCode());
            update(companyAptitude);
        }
        return R.success();
    }

    @Override
    public R<Void> approveNotify(ApproveNotifyReq approveNotifyReq)
    {
        log.debug("流程审批回调,approveNotifyReq:{}", JSON.toJSONString(approveNotifyReq));
        CompanyAptitude techitem = detailsById(Long.valueOf(approveNotifyReq.getBusinessId()));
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
                techitem.setAptitudeApprovalStatus(AptitudeApprovalStatus.WAITING.getCode());
                break;
            }
            case RETURN: {//申请驳回
                techitem.setProcessStatus(FlowProcessStatusEnum.RETURN.getStatus());
                techitem.setProstartTime(LocalDateTime.now());
                techitem.setApprovalTime(LocalDateTime.now());
                techitem.setAptitudeApprovalStatus(AptitudeApprovalStatus.FAILED.getCode());
                techitem.setReturnReason(approveNotifyReq.getApprovalOpinion());
                techitem.setAptitudeApprovalRemark(approveNotifyReq.getApprovalOpinion());
                needSendNotice = true;
                break;
            }
            case COMPLETE: {//申请通过
                techitem.setProcessStatus(FlowProcessStatusEnum.COMPLETE.getStatus());
                techitem.setAptitudeApprovalStatus(AptitudeApprovalStatus.SUCCEED.getCode());
                techitem.setProstartTime(LocalDateTime.now());
                techitem.setApprovalTime(LocalDateTime.now());
                needSendNotice = true;
                isApproved = true;
                break;
            }
            default: {
                throw new BusinessException("无法处理该流程状态");
            }
        }
        transactionTemplate.executeWithoutResult(status -> {
            update(techitem);
        });
        if (needSendNotice) {
            // 发送通知消息
            String title= "企业资质申请审批";
            String content;
            if (isApproved) {
                content = "您申请的"+techitem.getAptitudeFileName()+"【"+techitem.getAptitudeCode()+"】已审批通过";
            } else {
                content = "您申请的"+techitem.getAptitudeFileName()+"【"+techitem.getAptitudeCode()+"】已审批驳回，驳回原因：" + approveNotifyReq.getApprovalOpinion();
            }
            noticeService.sendNoticeMessage(title, content, NoticeBusinessTypeEnum.COMPANY_ZZ.getBusinessType(), techitem.getCompanyId());
        }
        return R.success();
    }

    //获取资质统计
    @Override
    public List<CompanyAptitudeVo> getCompanyPending(Long companyId) {
        // 1. 直接查询数据，避免创建临时对象
        LambdaQueryWrapper<CompanyAptitude> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CompanyAptitude::getCompanyId, companyId);
        wrapper.eq(CompanyAptitude::getIsDel, DeleteStatus.ACTIVE.getIntCode());
        List<CompanyAptitude> list = companyAptitudeMapper.selectList(wrapper);

        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }

        // 2. 获取字典数据，提前返回避免不必要处理
        Map<String, String> aptTypeMap = DictHelper.getDictMap(DictTypeConstants.COMPANY_ZZ_TYPE);
        if (aptTypeMap.isEmpty()) {
            return Collections.emptyList();
        }

        // 3. 使用流式API初始化结果映射
        Map<String, CompanyAptitudeVo> resultMap = aptTypeMap.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> createInitialVo(entry.getValue())
                ));

        // 4. 处理每个资质项
        for (CompanyAptitude item : list) {
            String aptType = item.getAptitudeType();
            if (StringUtils.isEmpty(aptType) || !aptTypeMap.containsKey(aptType)) {
                continue;
            }

            CompanyAptitudeVo vo = resultMap.get(aptType);
            vo.setCount(vo.getCount() + 1); // 增加总计数

            // 5. 简化状态判断逻辑
            if (item.getProcessStatus() == null && item.getAptitudeApprovalStatus().equals("0")) {
                vo.setPending(vo.getPending() + 1);
            } else if (item.getProcessStatus() == null && item.getAptitudeApprovalStatus().equals("-1")) {
                vo.setDraftCount(vo.getDraftCount() + 1);
            }else if (item.getProcessStatus() != null && ApprovalStatus.VEHICLE_CLOUD.getCode() == (item.getProcessStatus())) {
                vo.setCompliant(vo.getCompliant() + 1);
            } else {
                vo.setNonCompliant(vo.getNonCompliant() + 1);
            }
        }

        // 6. 直接返回映射的值集合
        return new ArrayList<>(resultMap.values());
    }

    // 辅助方法：创建初始VO对象
    private CompanyAptitudeVo createInitialVo(String title) {
        CompanyAptitudeVo vo = new CompanyAptitudeVo();
        vo.setTitle(title);
        vo.setCompliant(0);
        vo.setCount(0);
        vo.setDraftCount(0);
        vo.setNonCompliant(0);
        vo.setPending(0);
        return vo;
    }

    private LambdaQueryWrapper<CompanyAptitude> getQW(CompanyAptitude queryPortinfo) {
        if (queryPortinfo == null) {
            queryPortinfo = new CompanyAptitude();
        }
        LambdaQueryWrapper<CompanyAptitude> lambdaQueryWrapper = Wrappers.lambdaQuery(CompanyAptitude.class)
                .eq(queryPortinfo.getId() != null, CompanyAptitude::getId, queryPortinfo.getId())
                .eq(CompanyAptitude::getIsDel, DeleteStatus.ACTIVE.getCode())
                .eq(queryPortinfo.getAptitudeApprovalStatus() != null, CompanyAptitude::getAptitudeApprovalStatus, queryPortinfo.getAptitudeApprovalStatus())
                .eq(queryPortinfo.getAptitudeFileType() != null, CompanyAptitude::getAptitudeFileType, queryPortinfo.getAptitudeFileType())
                .like(queryPortinfo.getAptitudeFileName() != null, CompanyAptitude::getAptitudeFileName, queryPortinfo.getAptitudeFileName())
                .eq(queryPortinfo.getAptitudeReportStatus() != null, CompanyAptitude::getAptitudeReportStatus, queryPortinfo.getAptitudeReportStatus())
                .eq(queryPortinfo.getCompanyCode() != null, CompanyAptitude::getCompanyCode, queryPortinfo.getCompanyCode())
                .eq(queryPortinfo.getCompanyId() != null, CompanyAptitude::getCompanyId, queryPortinfo.getCompanyId())
                .eq(queryPortinfo.getAptitudeCode() != null, CompanyAptitude::getAptitudeCode, queryPortinfo.getAptitudeCode())
                .eq(queryPortinfo.getProcessStatus() != null, CompanyAptitude::getProcessStatus, queryPortinfo.getProcessStatus())
                .eq(queryPortinfo.getAptitudeType() != null, CompanyAptitude::getAptitudeType, queryPortinfo.getAptitudeType())
                .ge(queryPortinfo.getStartAptitudeReportTime() != null, CompanyAptitude::getAptitudeReportTime, queryPortinfo.getStartAptitudeReportTime())
                .le(queryPortinfo.getEndAptitudeReportTime() != null, CompanyAptitude::getAptitudeReportTime, queryPortinfo.getEndAptitudeReportTime())
                .orderByAsc(CompanyAptitude::getAptitudeReportStatus)
                .orderByAsc(CompanyAptitude::getAptitudeApprovalStatus)
                .orderByDesc(CompanyAptitude::getAptitudeReportTime)
                .orderByDesc(CompanyAptitude::getId);
        return lambdaQueryWrapper;
    }

}
