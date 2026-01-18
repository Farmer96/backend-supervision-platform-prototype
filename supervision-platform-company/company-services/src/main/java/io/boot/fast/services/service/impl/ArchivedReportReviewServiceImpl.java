package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import io.boot.fast.api.government.model.res.ArchivedReportReviewRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.DeleteStatus;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.common.utils.bean.BeanUtils;
import io.boot.fast.dao.domain.entity.ArchivedReportReview;
import io.boot.fast.dao.mapper.ArchivedReportReviewMapper;
import io.boot.fast.services.service.IArchivedReportReviewService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ArchivedReportReviewServiceImpl extends ServiceImpl<ArchivedReportReviewMapper, ArchivedReportReview> implements IArchivedReportReviewService {

    @Autowired
    private ArchivedReportReviewMapper archivedReportReviewMapper;

    @Override
    public List<ArchivedReportReview> selectList(ArchivedReportReview archivedReportReview) {
        return archivedReportReviewMapper.selectList(getQW(archivedReportReview))
                .stream()
                .map(this::convertToRes)
                .collect(Collectors.toList());
    }

    private ArchivedReportReview convertToRes(ArchivedReportReview data) {
        if(Objects.isNull(data)){
            return new ArchivedReportReview();
        }
        ArchivedReportReview res = new ArchivedReportReview();
        BeanUtils.copyProperties(data, res);
        return res;
    }

    @Override
    public ArchivedReportReview detailsById(Long id) {
        return convertToRes(archivedReportReviewMapper.selectById(id));
    }

    @Override
    public R<Void> deleteByIds(Long[] ids) {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id列表不能为空");
        }
        // 2. 批量更新主表状态
        List<ArchivedReportReview> carInfoList = Arrays.stream(ids)
                .map(id -> {
                    ArchivedReportReview carInfo = new ArchivedReportReview();
                    carInfo.setId(id);
                    carInfo.setIsDel(DeleteStatus.DELETED.getCode());
                    return carInfo;
                })
                .collect(Collectors.toList());

        if (!this.updateBatchById(carInfoList)) {
            return R.error("删除失败");
        }
        return R.success();
    }

    @Override
    public void deleteByReportId(Long id) {
        if (id == null) {
            throw new BusinessException("报告ID不能为空");
        }
        archivedReportReviewMapper.delete(Wrappers.lambdaQuery(ArchivedReportReview.class)
                .eq(ArchivedReportReview::getReportId, id));
    }

    @Override
    public R<Void> insert(ArchivedReportReview archivedReport) {
        int count = SqlHelper.retCount(archivedReportReviewMapper.selectCount(Wrappers.lambdaQuery(ArchivedReportReview.class)
                .eq(ArchivedReportReview::getReportId, archivedReport.getReportId())));
        if (count > 0) {
            return R.error("该报告与当前数据表已经绑定过了");
        }
        int insert = archivedReportReviewMapper.insert(archivedReport);
        if (insert > 0) {
            return R.success();
        } else {
            return R.error("新增失败");
        }
    }

    @Override
    public Boolean update(ArchivedReportReview archivedReportReview) {
        ArchivedReportReview archivedReport = new ArchivedReportReview();
        BeanUtils.copyProperties(archivedReportReview,archivedReport);
        int count = SqlHelper.retCount(archivedReportReviewMapper.selectCount(Wrappers.lambdaQuery(ArchivedReportReview.class)
                .eq(ArchivedReportReview::getId, archivedReport.getId())));
        if (count == 0) {
            throw new BusinessException("数据不存在");
        }
        int i = archivedReportReviewMapper.updateById(archivedReport);
        return i > 0;
    }

    @Override
    public List<ArchivedReportReviewRes> selectByReportId(Long reportId) {
        List<ArchivedReportReview> reportReviews = archivedReportReviewMapper.selectList(Wrappers.lambdaQuery(ArchivedReportReview.class)
                .eq(ArchivedReportReview::getReportId, reportId)
                .orderByAsc(ArchivedReportReview::getId));
        List<ArchivedReportReviewRes> reviewResList = new ArrayList<>();
        if (!reportReviews.isEmpty()) {
            for (ArchivedReportReview review : reportReviews) {
                ArchivedReportReviewRes res = new ArchivedReportReviewRes();
                BeanUtils.copyProperties(review, res);
                reviewResList.add(res);
            }
        }
        return reviewResList;
    }

    /**
     * 构建查询参数
     *
     * @param
     * @return
     */
    private LambdaQueryWrapper<ArchivedReportReview> getQW(ArchivedReportReview archivedReportReview) {
        if (archivedReportReview == null) {
            archivedReportReview = new ArchivedReportReview();
        }
        LambdaQueryWrapper<ArchivedReportReview> lambdaQueryWrapper = Wrappers.lambdaQuery(ArchivedReportReview.class)
                .eq(archivedReportReview.getId() != null, ArchivedReportReview::getId, archivedReportReview.getId())
                .eq(ArchivedReportReview::getIsDel, DeleteStatus.ACTIVE.getDictCode())
                .orderByDesc(ArchivedReportReview::getId);
        return lambdaQueryWrapper;
    }
}
