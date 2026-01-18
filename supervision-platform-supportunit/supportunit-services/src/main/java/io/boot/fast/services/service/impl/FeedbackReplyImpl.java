package io.boot.fast.services.service.impl;
import java.util.List;
import java.util.Arrays;
import java.util.stream.Collectors;
import javax.annotation.Resource;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.DeleteStatus;
import io.boot.fast.dao.domain.entity.FeedbackInfo;
import lombok.RequiredArgsConstructor;
import io.boot.fast.common.enums.TaskStatusEnum;
import io.boot.fast.common.enums.YesOrNoStatus;
import io.boot.fast.common.enums.dict.EnumDictInitType;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import io.boot.fast.dao.domain.dto.FeedbackReplyDto;
import io.boot.fast.dao.domain.entity.FeedbackReply;
import io.boot.fast.dao.mapper.FeedbackReplyMapper;
import io.boot.fast.services.service.IFeedbackReplyService;


@Service
@RequiredArgsConstructor
public class FeedbackReplyImpl extends ServiceImpl<FeedbackReplyMapper, FeedbackReply> implements IFeedbackReplyService{
    @Resource
    FeedbackReplyMapper feedbackReplyMapper;

    @Override
    public List<FeedbackReply> selectList(FeedbackReplyDto portinfo)
    {
        return feedbackReplyMapper.selectList(getQW(portinfo));
    }

    @Override
    public FeedbackReply detailsById(Long id)
    {
        return feedbackReplyMapper.selectById(id);
    }

    @Override
    public R<Void> deleteByIds(Long[] ids)
    {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id不能为空");
        }
        // 2. 批量更新主表状态
        List<FeedbackReply> feedbackReplies = Arrays.stream(ids)
                .map(id -> {
                    FeedbackReply feedbackReply = new FeedbackReply();
                    feedbackReply.setId(id);
                    feedbackReply.setIsDel(DeleteStatus.DELETED.getCode());
                    return feedbackReply;
                })
                .collect(Collectors.toList());

        if (!this.updateBatchById(feedbackReplies)) {
            return R.error("删除失败");
        }
        return R.success();
    }

    @Override
    public R<FeedbackReply> insert(FeedbackReply portinfo)
    {
        int insert = feedbackReplyMapper.insert(portinfo);
        if (insert > 0) {
            FeedbackReply additem = feedbackReplyMapper.selectById(portinfo.getId());
            return R.success(additem);
        } else {
            return R.error("新增失败");
        }
    }

    @Override
    public R<FeedbackReply> update(FeedbackReply portinfo) {
        int i = feedbackReplyMapper.updateById(portinfo);
        if (i > 0) {
            FeedbackReply updateitem = feedbackReplyMapper.selectById(portinfo.getId());
            return R.success(updateitem);
        } else {
            return R.error("更新失败");
        }
    }

    private LambdaQueryWrapper<FeedbackReply> getQW(FeedbackReplyDto queryPortinfo) {
        if (queryPortinfo == null) {
            queryPortinfo = new FeedbackReplyDto();
        }
        LambdaQueryWrapper<FeedbackReply> lambdaQueryWrapper = Wrappers.lambdaQuery(FeedbackReply.class)
                .eq(queryPortinfo.getId() != null, FeedbackReply::getId, queryPortinfo.getId())
                .eq(FeedbackReply::getIsDel, DeleteStatus.ACTIVE.getCode())
                .eq(queryPortinfo.getProblemCode() != null, FeedbackReply::getProblemCode, queryPortinfo.getProblemCode())
                .orderByDesc(FeedbackReply::getId);
        return lambdaQueryWrapper;
    }
}
