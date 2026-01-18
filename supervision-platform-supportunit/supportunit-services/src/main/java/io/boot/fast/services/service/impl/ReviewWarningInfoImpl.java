package io.boot.fast.services.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;
import javax.annotation.Resource;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.DeleteStatus;
import lombok.RequiredArgsConstructor;
import io.boot.fast.common.enums.TaskStatusEnum;
import io.boot.fast.common.enums.YesOrNoStatus;
import io.boot.fast.common.enums.dict.EnumDictInitType;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import io.boot.fast.dao.domain.dto.ReviewWarningInfoDto;
import io.boot.fast.dao.domain.entity.ArchiverePortinfo;
import io.boot.fast.dao.domain.entity.ReviewWarningInfo;
import io.boot.fast.dao.mapper.ReviewWarningInfoMapper;
import io.boot.fast.services.service.IReviewWarningInfoService;

@Service
@RequiredArgsConstructor
public class ReviewWarningInfoImpl extends ServiceImpl<ReviewWarningInfoMapper, ReviewWarningInfo> implements IReviewWarningInfoService {

    @Resource
    ReviewWarningInfoMapper reviewWarningInfoMapper;

    @Override
    public List<ReviewWarningInfo> selectList(ReviewWarningInfoDto reviewWarning)
    {
        return reviewWarningInfoMapper.selectList(getQW(reviewWarning));
    }


    @Override
    public ReviewWarningInfo detailsById(Long id)
    {
        return reviewWarningInfoMapper.selectById(id);
    }

    @Override
    public R<Void> deleteByIds(Long[] ids)
    {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id不能为空");
        }
        List<ReviewWarningInfo> warningInfoList = new ArrayList<>();
        for(Long id : ids)
        {
            ReviewWarningInfo warningInfo = new ReviewWarningInfo();
            warningInfo.setId(id);
            warningInfo.setIsDel(DeleteStatus.DELETED.getCode());
            warningInfoList.add(warningInfo);
        }
        boolean i = this.updateBatchById(warningInfoList);
        if (i) {
            return R.success();
        } else {
            return R.error("删除失败");
        }
    }

    @Override
    public R<ReviewWarningInfo> insert(ReviewWarningInfo portinfo)
    {
        int insert = reviewWarningInfoMapper.insert(portinfo);
        if (insert > 0) {
            ReviewWarningInfo additem = reviewWarningInfoMapper.selectById(portinfo.getId());
            return R.success(additem);
        } else {
            return R.error("新增失败");
        }
    }

    @Override
    public R<ReviewWarningInfo> update(ReviewWarningInfo portinfo) {
        int i = reviewWarningInfoMapper.updateById(portinfo);
        if (i > 0) {
            ReviewWarningInfo updateitem = reviewWarningInfoMapper.selectById(portinfo.getId());
            return R.success(updateitem);
        } else {
            return R.error("更新失败");
        }
    }

    private LambdaQueryWrapper<ReviewWarningInfo> getQW(ReviewWarningInfoDto queryPortinfo) {
        if (queryPortinfo == null) {
            queryPortinfo = new ReviewWarningInfoDto();
        }
        LambdaQueryWrapper<ReviewWarningInfo> lambdaQueryWrapper = Wrappers.lambdaQuery(ReviewWarningInfo.class)
                .eq(queryPortinfo.getId() != null, ReviewWarningInfo::getId, queryPortinfo.getId())
                .eq(ReviewWarningInfo::getIsDel, DeleteStatus.ACTIVE.getCode())
                .eq(queryPortinfo.getReviewType() != null, ReviewWarningInfo::getReviewType, queryPortinfo.getReviewType())
                .eq(queryPortinfo.getComplanyCode() != null, ReviewWarningInfo::getComplanyCode, queryPortinfo.getComplanyCode())
                .orderByDesc(ReviewWarningInfo::getId);
        return lambdaQueryWrapper;
    }


}
