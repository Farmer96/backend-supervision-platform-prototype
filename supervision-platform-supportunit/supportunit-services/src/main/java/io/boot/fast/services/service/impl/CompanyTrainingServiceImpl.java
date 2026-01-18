package io.boot.fast.services.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.government.model.req.CompanyTrainingReq;
import io.boot.fast.api.government.model.res.CompanyTrainingRes;
import io.boot.fast.api.government.model.res.FlowProcessVoRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.*;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.common.utils.bean.BeanUtils;
import io.boot.fast.dao.domain.dto.CompanyTrainingDto;
import io.boot.fast.dao.domain.entity.CompanyTraining;
import io.boot.fast.dao.mapper.CompanyTrainingMapper;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.feign.client.CompanyTrainingClient;
import io.boot.fast.services.feign.client.FlowProcessClient;
import io.boot.fast.services.service.IAnnouncementNoticeService;
import io.boot.fast.services.service.ICompanyTrainingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CompanyTrainingServiceImpl extends ServiceImpl<CompanyTrainingMapper, CompanyTraining> implements ICompanyTrainingService {
    @Autowired
    private CompanyTrainingMapper companyTrainingMapper;
    @Autowired
    private CompanyTrainingClient companyTrainingClient;
    @Autowired
    private FlowProcessClient flowProcessClient;

    @Autowired
    private IAnnouncementNoticeService noticeService;

    @Override
    public List<CompanyTraining> selectList(CompanyTrainingDto query)
    {
        return companyTrainingMapper.selectList(getQW(query));
    }

    @Override
    public R<PageResult<CompanyTrainingRes>> selectListRes(CompanyTrainingReq req)
    {
        CompanyTrainingDto dto = new CompanyTrainingDto();
        BeanUtils.copyProperties(req,dto);
        List<CompanyTraining> reslist = companyTrainingMapper.selectList(getQW(dto));
        PageResult<CompanyTrainingRes> result = PageResult.of(reslist, obj -> {
            CompanyTrainingRes res = new CompanyTrainingRes();
            BeanUtil.copyProperties(obj, res);
            return res;
        });
        return R.success(result);
    }

    @Override
    public CompanyTrainingRes detailsById(Long id,LoginUser currentUser)
    {
        CompanyTraining item = companyTrainingMapper.selectById(id);
        CompanyTrainingRes res = new CompanyTrainingRes();
        BeanUtils.copyProperties(item, res);
        if (item.getProcessId() != null) {
            // 查询流程信息
            R<FlowProcessVoRes> resR =  flowProcessClient.queryProcessRes(res.getProcessId());
            if (resR.isSuccess()){
                res.setFlowProcessVo(resR.getData());
            }
        }
        return res;
    }

    @Override
    public  R<Boolean> report(Long id)
    {
        if(null == id) return null;
        CompanyTraining resitem = companyTrainingMapper.selectById(id);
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
        companyTrainingMapper.updateById(resitem);

        // 发起上报流程 todo
        CompanyTrainingRes res = new CompanyTrainingRes();
        BeanUtils.copyProperties(resitem, res);
        companyTrainingClient.trainingPush(res);
        return R.success(true);
    }

    @Override
    public R<Void> deleteByIds(Long[] ids)
    {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id列表不能为空");
        }
        // 2. 批量更新主表状态
        List<CompanyTraining> trainingList = Arrays.stream(ids)
                .map(id -> {
                    CompanyTraining training = new CompanyTraining();
                    training.setId(id);
                    training.setIsDel(DeleteStatus.DELETED.getCode());
                    return training;
                })
                .collect(Collectors.toList());

        if (!this.updateBatchById(trainingList)) {
            return R.error("删除失败");
        }
        return R.success();
    }

    @Override
    public CompanyTraining selectByCode(String trainingCode) {
        LambdaQueryWrapper<CompanyTraining> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.isNotNull(trainingCode), CompanyTraining::getTrainingCode, trainingCode);
        List<CompanyTraining> companyInfoList = companyTrainingMapper.selectList(wrapper);
        if (CollectionUtils.isEmpty(companyInfoList)) {
            return null;
        }
        return companyInfoList.get(0);
    }

    @Override
    public R<CompanyTraining> insert(CompanyTraining training)
    {
        // 生成培训code
        String trainingCode = companyTrainingMapper.generateTaskCode("QYPX");
        training.setReportStatus(AptitudeReportStatus.UNREPORTED.getIntCode());
        training.setTrainingCode(trainingCode);
        training.setApprovalStatus(-1);
        int insert = companyTrainingMapper.insert(training);
        if (insert > 0) {
            return R.success(training);
        } else {
            return R.error("新增失败");
        }
    }

    @Override
    public R<CompanyTraining> update(CompanyTraining training) {
        if (training == null || training.getId() == null) {
            return R.error("参数不能为空");
        }
        CompanyTraining current = companyTrainingMapper.selectById(training.getId());
        if (current == null) {
            return R.error("数据不存在");
        } else if (current.getApprovalStatus() == AptitudeApprovalStatus.SUCCEED.getIntCode()){
            return R.error("已上报通过，请勿修改");
        }
        int update = companyTrainingMapper.updateById(training);
        if (update > 0) {
            return R.success();
        }
        return R.error("修改失败");
    }

    @Override
    public R<Void> approveNotify(CompanyTrainingRes trainingRes)
    {
        log.debug("流程审批回调,training:{}", JSON.toJSONString(trainingRes));
        CompanyTraining training = companyTrainingMapper.selectById(trainingRes.getId());
        if(null == training) return R.error();
        FlowProcessStatusEnum flowProcessStatusEnum = FlowProcessStatusEnum.getByStatus(trainingRes.getProcessStatus());
        if (flowProcessStatusEnum == null) {
            throw new BusinessException("无法识别流程状态[" + trainingRes.getProcessStatus() + "]");
        }
        training.setProcessId(trainingRes.getProcessId());
        boolean needSendNotice = false; // 标记是否需要发送通知
        boolean isApproved = false;     // 标记是否为通过状态（用于区分驳回）
        switch (flowProcessStatusEnum) {
            case APPROVAL: {//申请已提交
                training.setProcessStatus(FlowProcessStatusEnum.APPROVAL.getStatus());
                break;
            }
            case RETURN: {//申请驳回
                training.setProcessStatus(FlowProcessStatusEnum.RETURN.getStatus());
                training.setApprovalTime(LocalDateTime.now());
                training.setApprovalRemark(trainingRes.getApprovalRemark());
                training.setApprovalStatus(AptitudeApprovalStatus.FAILED.getIntCode());
                needSendNotice = true;
                break;
            }
            case COMPLETE: {//申请通过
                training.setProcessStatus(FlowProcessStatusEnum.COMPLETE.getStatus());
                training.setApprovalTime(LocalDateTime.now());
                training.setApprovalStatus(AptitudeApprovalStatus.SUCCEED.getIntCode());
                needSendNotice = true;
                isApproved = true;
                break;
            }
            default: {
                throw new BusinessException("无法处理该流程状态");
            }
        }
        int update = companyTrainingMapper.updateById(training);
        if (update > 0) {
            if (needSendNotice) {
                // 发送通知消息
                String title= "企业培训申请审批";
                String content;
                if (isApproved) {
                    content = "您申请的【"+ training.getTrainingTitle()+"】已审批通过";
                } else {
                    content= "您申请的【" + training.getTrainingTitle()+"】已审批驳回，驳回原因：" + trainingRes.getApprovalRemark();
                }
                noticeService.sendNoticeMessage(title, content, NoticeBusinessTypeEnum.TRAINING.getBusinessType(), training.getServiceCompanyId());
            }
            return R.success();
        }
        return R.error("修改失败");
    }

    /**
     * 构建查询参数
     *
     * @param trainingDto
     * @return
     */
    private LambdaQueryWrapper<CompanyTraining> getQW(CompanyTrainingDto trainingDto) {
        if (trainingDto == null) {
            trainingDto = new CompanyTrainingDto();
        }
        LambdaQueryWrapper<CompanyTraining> lambdaQueryWrapper = Wrappers.lambdaQuery(CompanyTraining.class)
                .eq(CompanyTraining::getIsDel, DeleteStatus.ACTIVE.getCode())
                .like(StringUtils.isNotBlank(trainingDto.getTrainingTitle()), CompanyTraining::getTrainingTitle, trainingDto.getTrainingTitle())
                .eq(StringUtils.isNotBlank(trainingDto.getTrainingCode()), CompanyTraining::getTrainingCode, trainingDto.getTrainingCode())
                .eq(trainingDto.getReportStatus() != null, CompanyTraining::getReportStatus, trainingDto.getReportStatus())
                .eq(trainingDto.getApprovalStatus() != null, CompanyTraining::getApprovalStatus, trainingDto.getApprovalStatus())
                .eq(trainingDto.getServiceCompanyId() != null, CompanyTraining::getServiceCompanyId, trainingDto.getServiceCompanyId())
                .gt(trainingDto.getCreateStartTime() != null, CompanyTraining::getCreateTime,trainingDto.getCreateStartTime())
                .lt(trainingDto.getCreateEndTime() != null, CompanyTraining::getCreateTime,trainingDto.getCreateEndTime())
                .gt(trainingDto.getApprovalStartTime() != null, CompanyTraining::getApprovalTime,trainingDto.getApprovalStartTime())
                .lt(trainingDto.getApprovalEndTime() != null, CompanyTraining::getApprovalTime,trainingDto.getApprovalEndTime()
                ).orderByDesc(CompanyTraining::getCreateTime)
                .orderByAsc(CompanyTraining::getReportStatus);
        return lambdaQueryWrapper;
    }
}
