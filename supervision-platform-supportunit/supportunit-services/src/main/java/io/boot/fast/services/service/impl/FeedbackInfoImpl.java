package io.boot.fast.services.service.impl;
import java.util.List;
import java.util.Arrays;
import java.util.stream.Collectors;
import javax.annotation.Resource;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.DeleteStatus;
import io.boot.fast.dao.domain.entity.BusinessTechnology;
import lombok.RequiredArgsConstructor;
import io.boot.fast.common.enums.TaskStatusEnum;
import io.boot.fast.common.enums.YesOrNoStatus;
import io.boot.fast.common.enums.dict.EnumDictInitType;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import io.boot.fast.dao.domain.dto.FeedbackInfoDto;
import io.boot.fast.dao.domain.entity.FeedbackInfo;
import io.boot.fast.dao.mapper.FeedbackInfoMapper;
import io.boot.fast.services.service.IFeedbackInfoService;

@Service
@RequiredArgsConstructor
public class FeedbackInfoImpl extends ServiceImpl<FeedbackInfoMapper, FeedbackInfo> implements IFeedbackInfoService{
    @Resource
    FeedbackInfoMapper feedbackInfoMapper;

    @Override
    public List<FeedbackInfo> selectList(FeedbackInfoDto portinfo)
    {
        return feedbackInfoMapper.selectList(getQW(portinfo));
    }

    @Override
    public FeedbackInfo detailsById(Long id)
    {
        return feedbackInfoMapper.selectById(id);
    }

    @Override
    public R<Void> deleteByIds(Long[] ids)
    {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id不能为空");
        }
        // 2. 批量更新主表状态
        List<FeedbackInfo> feedbackInfoList = Arrays.stream(ids)
                .map(id -> {
                    FeedbackInfo feedbackInfo = new FeedbackInfo();
                    feedbackInfo.setId(id);
                    feedbackInfo.setIsDel(DeleteStatus.DELETED.getCode());
                    return feedbackInfo;
                })
                .collect(Collectors.toList());

        if (!this.updateBatchById(feedbackInfoList)) {
            return R.error("删除失败");
        }
        return R.success();
    }

    @Override
    public R<FeedbackInfo> insert(FeedbackInfo portinfo)
    {
        int insert = feedbackInfoMapper.insert(portinfo);
        if (insert > 0) {
            FeedbackInfo additem = feedbackInfoMapper.selectById(portinfo.getId());
            return R.success(additem);
        } else {
            return R.error("新增失败");
        }
    }

    @Override
    public R<FeedbackInfo> update(FeedbackInfo portinfo) {
        int i = feedbackInfoMapper.updateById(portinfo);
        if (i > 0) {
            FeedbackInfo updateitem = feedbackInfoMapper.selectById(portinfo.getId());
            return R.success(updateitem);
        } else {
            return R.error("更新失败");
        }
    }

    private LambdaQueryWrapper<FeedbackInfo> getQW(FeedbackInfoDto queryPortinfo) {
        if (queryPortinfo == null) {
            queryPortinfo = new FeedbackInfoDto();
        }
        LambdaQueryWrapper<FeedbackInfo> lambdaQueryWrapper = Wrappers.lambdaQuery(FeedbackInfo.class)
                .eq(queryPortinfo.getId() != null, FeedbackInfo::getId, queryPortinfo.getId())
                .eq(FeedbackInfo::getIsDel, DeleteStatus.ACTIVE.getCode())
                .eq(queryPortinfo.getProblemCode() != null, FeedbackInfo::getProblemCode, queryPortinfo.getProblemCode())
                .eq(queryPortinfo.getServiceComplay() != null, FeedbackInfo::getServiceComplay, queryPortinfo.getServiceComplay())
                .eq(queryPortinfo.getBusinessCode() != null, FeedbackInfo::getBusinessCode, queryPortinfo.getBusinessCode())
                .eq(queryPortinfo.getTechCode() != null, FeedbackInfo::getTechCode, queryPortinfo.getTechCode())
                .orderByDesc(FeedbackInfo::getCreateTime);
        return lambdaQueryWrapper;
    }
}
