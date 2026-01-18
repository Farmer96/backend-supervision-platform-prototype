package io.boot.fast.services.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.government.model.req.CompanySubjectReq;
import io.boot.fast.api.government.model.res.CompanySubjectRes;
import io.boot.fast.api.government.model.res.FlowProcessVoRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.*;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.common.utils.bean.BeanUtils;
import io.boot.fast.dao.domain.dto.CompanySubjectDto;
import io.boot.fast.dao.domain.dto.ProblemsSolutionsDto;
import io.boot.fast.dao.domain.entity.CompanySubject;
import io.boot.fast.dao.mapper.CompanySubjectMapper;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.feign.client.CompanySubjectClient;
import io.boot.fast.services.feign.client.FlowProcessClient;
import io.boot.fast.services.service.IAnnouncementNoticeService;
import io.boot.fast.services.service.ICompanySubjectService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CompanySubjectServiceImpl extends ServiceImpl<CompanySubjectMapper, CompanySubject> implements ICompanySubjectService {
    @Autowired
    private CompanySubjectMapper companySubjectMapper;
    @Autowired
    private CompanySubjectClient companySubjectClient;

    @Autowired
    private FlowProcessClient flowProcessClient;
    @Autowired
    private IAnnouncementNoticeService noticeService;

    @Override
    public List<CompanySubject> selectList(CompanySubjectDto query)
    {
        return companySubjectMapper.selectList(getQW(query));
    }

    @Override
    public R<PageResult<CompanySubjectRes>> selectListRes(CompanySubjectReq req)
    {
        CompanySubjectDto dto = new CompanySubjectDto();
        BeanUtils.copyProperties(req,dto);
        List<CompanySubject> reslist = companySubjectMapper.selectList(getQW(dto));
        PageResult<CompanySubjectRes> result = PageResult.of(reslist, obj -> {
            CompanySubjectRes res = new CompanySubjectRes();
            BeanUtil.copyProperties(obj, res);
            return res;
        });
        return R.success(result);
    }

    @Override
    public CompanySubject detailsById(Long id, LoginUser currentUser) {
        CompanySubject item = companySubjectMapper.selectById(id);
        if (item == null) {
            return null;
        }

        // 使用局部变量提高可读性和避免重复调用
        String solutions = item.getProblemsSolutions();
        if (StringUtils.isBlank(solutions)) {
            // 为空时初始化为空集合避免NPE
            item.setProblemsSolutionsDtoList(Collections.emptyList());
        } else {
            // 处理JSON解析的逻辑解耦
            parseInnovations(item, solutions);
        }
        if (item.getProcessId() != null) {
            // 查询流程信息
            R<FlowProcessVoRes> resR =  flowProcessClient.queryProcessRes(item.getProcessId());
            if (resR.isSuccess()){
                item.setFlowProcessVo(resR.getData());
            }
        }
        return item;
    }

    private void parseInnovations(CompanySubject item, String solutionsJson) {
        try {
            List<ProblemsSolutionsDto> solutionsList =
                    JSON.parseObject(solutionsJson, new TypeReference<List<ProblemsSolutionsDto>>() {});
            item.setProblemsSolutionsDtoList(solutionsList);
        } catch (Exception e) {
            log.error("解析achievementsInnovations JSON失败 | ID: {} | JSON: {} | 错误: {}",
                    item.getId(), solutionsJson, e.getMessage());
            // 失败时设置空集合保证后续操作不报错
            item.setProblemsSolutionsDtoList(Collections.emptyList());
        }
    }

    @Override
    public  R<Boolean> report(Long id)
    {
        if(null == id) return null;
        CompanySubject resitem = companySubjectMapper.selectById(id);
        if(null == resitem)
        {
            return R.error("数据不存在");
        }
        if (resitem.getApprovalStatus() == AptitudeApprovalStatus.SUCCEED.getIntCode()){
            return R.error("已上报通过，请勿重复上报");
        }
        // 更新 上报状态
        resitem.setReportStatus(AptitudeReportStatus.REPORTED.getIntCode());
        resitem.setReportTime(LocalDateTime.now());
        // 更新 上报状态
        resitem.setApprovalStatus(AptitudeApprovalStatus.WAITING.getIntCode());
        companySubjectMapper.updateById(resitem);

        // 发起上报流程 todo
        CompanySubjectRes res = new CompanySubjectRes();
        BeanUtils.copyProperties(resitem ,res);
        companySubjectClient.subjectPush(res);
        return R.success(true);
    }

    @Override
    public R<Void> deleteByIds(Long[] ids)
    {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id列表不能为空");
        }
        // 2. 批量更新主表状态
        List<CompanySubject> SubjectList = Arrays.stream(ids)
                .map(id -> {
                    CompanySubject subject = new CompanySubject();
                    subject.setId(id);
                    subject.setIsDel(DeleteStatus.DELETED.getCode());
                    return subject;
                })
                .collect(Collectors.toList());

        if (!this.updateBatchById(SubjectList)) {
            return R.error("删除失败");
        }
        return R.success();
    }

    @Override
    public CompanySubject selectByCode(String subjectCode) {
        LambdaQueryWrapper<CompanySubject> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.isNotNull(subjectCode), CompanySubject::getSubjectCode, subjectCode);
        List<CompanySubject> companyInfoList = companySubjectMapper.selectList(wrapper);
        if (CollectionUtils.isEmpty(companyInfoList)) {
            return null;
        }
        return companyInfoList.get(0);
    }

    @Override
    public R<CompanySubject> insert(CompanySubject Subject)
    {
        // 生成培训code
        String SubjectCode = companySubjectMapper.generateTaskCode("QYKT");
        Subject.setReportStatus(AptitudeReportStatus.UNREPORTED.getIntCode());
        Subject.setSubjectCode(SubjectCode);
        Subject.setApprovalStatus(-1);
        if (!CollectionUtils.isEmpty(Subject.getProblemsSolutionsDtoList())){
            // 把问题与解决方案数据转为 JSON字符串
            Subject.setProblemsSolutions(JSON.toJSONString(Subject.getProblemsSolutionsDtoList()));
        }
        int insert = companySubjectMapper.insert(Subject);
        if (insert > 0) {
            return R.success(Subject);
        } else {
            return R.error("新增失败");
        }
    }

    @Override
    public R<CompanySubject> update(CompanySubject Subject) {
        if (Subject == null || Subject.getId() == null) {
            return R.error("参数不能为空");
        }
        CompanySubject current = companySubjectMapper.selectById(Subject.getId());
        if (current == null) {
            return R.error("数据不存在");
        } else if (current.getApprovalStatus() == AptitudeApprovalStatus.SUCCEED.getIntCode()){
            return R.error("已上报通过，请勿修改");
        }
        if (!CollectionUtils.isEmpty(Subject.getProblemsSolutionsDtoList())){
            // 把问题与解决方案数据转为 JSON字符串
            Subject.setProblemsSolutions(JSON.toJSONString(Subject.getProblemsSolutionsDtoList()));
        }
        int update = companySubjectMapper.updateById(Subject);
        if (update > 0) {
            return R.success();
        }
        return R.error("修改失败");
    }

    @Override
    public R<Void> approveNotify(CompanySubjectRes subjectRes)
    {
        log.debug("流程审批回调,Subject:{}", JSON.toJSONString(subjectRes));
        CompanySubject subject = companySubjectMapper.selectById(subjectRes.getId());
        if(null == subject) return R.error();
        FlowProcessStatusEnum flowProcessStatusEnum = FlowProcessStatusEnum.getByStatus(subjectRes.getProcessStatus());
        if (flowProcessStatusEnum == null) {
            throw new BusinessException("无法识别流程状态[" + subjectRes.getProcessStatus() + "]");
        }
        subject.setProcessId(subjectRes.getProcessId());
        boolean needSendNotice = false; // 标记是否需要发送通知
        boolean isApproved = false;     // 标记是否为通过状态（用于区分驳回）
        switch (flowProcessStatusEnum) {
            case APPROVAL: {//申请已提交
                subject.setProcessStatus(FlowProcessStatusEnum.APPROVAL.getStatus());
                break;
            }
            case RETURN: {//申请驳回
                subject.setProcessStatus(FlowProcessStatusEnum.RETURN.getStatus());
                subject.setApprovalTime(LocalDateTime.now());
                subject.setApprovalRemark(subjectRes.getApprovalRemark());
                subject.setApprovalStatus(AptitudeApprovalStatus.FAILED.getIntCode());

                needSendNotice = true;
                break;
            }
            case COMPLETE: {//申请通过
                subject.setProcessStatus(FlowProcessStatusEnum.COMPLETE.getStatus());
                subject.setApprovalTime(LocalDateTime.now());
                subject.setApprovalStatus(AptitudeApprovalStatus.SUCCEED.getIntCode());

                needSendNotice = true;
                isApproved = true;
                break;
            }
            default: {
                throw new BusinessException("无法处理该流程状态");
            }
        }
        int update = companySubjectMapper.updateById(subject);
        if (update > 0) {
            if (needSendNotice) {
                // 发送通知消息
                String title= "企业课题申请审批";
                String content;
                if (isApproved) {
                    content = "您申请的【"+subject.getSubjectTitle()+"】已审批通过";
                } else {
                    content= "您申请的【" + subject.getSubjectTitle()+"】已审批驳回，驳回原因：" + subjectRes.getApprovalRemark();
                }
                noticeService.sendNoticeMessage(title, content, NoticeBusinessTypeEnum.SUBJECT.getBusinessType(), subject.getServiceCompanyId());
            }
            return R.success();
        }
        return R.error("修改失败");
    }

    /**
     * 构建查询参数
     *
     * @param subjectDto
     * @return
     */
    private LambdaQueryWrapper<CompanySubject> getQW(CompanySubjectDto subjectDto) {
        if (subjectDto == null) {
            subjectDto = new CompanySubjectDto();
        }
        LambdaQueryWrapper<CompanySubject> lambdaQueryWrapper = Wrappers.lambdaQuery(CompanySubject.class)
                .eq(CompanySubject::getIsDel, DeleteStatus.ACTIVE.getCode())
                .like(StringUtils.isNotBlank(subjectDto.getSubjectTitle()), CompanySubject::getSubjectTitle, subjectDto.getSubjectTitle())
                .eq(StringUtils.isNotBlank(subjectDto.getSubjectCode()), CompanySubject::getSubjectCode, subjectDto.getSubjectCode())
                .eq(subjectDto.getReportStatus() != null, CompanySubject::getReportStatus, subjectDto.getReportStatus())
                .eq(subjectDto.getApprovalStatus() != null, CompanySubject::getApprovalStatus, subjectDto.getApprovalStatus())
                .eq(subjectDto.getServiceCompanyId() != null, CompanySubject::getServiceCompanyId, subjectDto.getServiceCompanyId())
                .gt(subjectDto.getCreateStartTime() != null, CompanySubject::getCreateTime,subjectDto.getCreateStartTime())
                .lt(subjectDto.getCreateEndTime() != null, CompanySubject::getCreateTime,subjectDto.getCreateEndTime())
                .gt(subjectDto.getApprovalStartTime() != null, CompanySubject::getApprovalTime,subjectDto.getApprovalStartTime())
                .lt(subjectDto.getApprovalEndTime() != null, CompanySubject::getApprovalTime,subjectDto.getApprovalEndTime()
                ).orderByDesc(CompanySubject::getCreateTime)
                .orderByAsc(CompanySubject::getReportStatus);
        return lambdaQueryWrapper;
    }
}
