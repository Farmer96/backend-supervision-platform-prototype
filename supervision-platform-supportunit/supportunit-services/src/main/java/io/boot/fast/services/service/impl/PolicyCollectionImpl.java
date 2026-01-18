package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.government.model.res.CompanyTrainingRes;
import io.boot.fast.api.government.model.res.PolicyCollectionRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.DeleteStatus;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.common.utils.bean.BeanUtils;
import io.boot.fast.dao.domain.dto.PolicyCollectionDto;
import io.boot.fast.dao.domain.entity.PolicyCollection;
import io.boot.fast.dao.mapper.PolicyCollectionMapper;
import io.boot.fast.services.feign.client.PolicyCollectionUnitClient;
import io.boot.fast.services.service.IPolicyCollectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class PolicyCollectionImpl extends ServiceImpl<PolicyCollectionMapper, PolicyCollection> implements IPolicyCollectionService {
    @Resource
    PolicyCollectionMapper policyCollectionMapper;

    @Resource
    PolicyCollectionUnitClient collectionUnitClient;

    @Override
    public List<PolicyCollection> selectList(PolicyCollectionDto portinfo)
    {
        return policyCollectionMapper.selectList(getQW(portinfo));
    }

    @Override
    public PolicyCollection detailsById(Long id)
    {
        return policyCollectionMapper.selectById(id);
    }

    @Override
    public R<Void> deleteByIds(Long[] ids)
    {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id不能为空");
        }
        // 2. 批量更新主表状态
        List<PolicyCollection> feedbackReplies = Arrays.stream(ids)
                .map(id -> {
                    PolicyCollection PolicyCollection = new PolicyCollection();
                    PolicyCollection.setId(id);
                    PolicyCollection.setIsDel(DeleteStatus.DELETED.getCode());
                    return PolicyCollection;
                })
                .collect(Collectors.toList());

        if (!this.updateBatchById(feedbackReplies)) {
            return R.error("删除失败");
        }
        return R.success();
    }

    @Override
    public R<PolicyCollection> insert(PolicyCollection portinfo)
    {
        int insert = policyCollectionMapper.insert(portinfo);
        if (insert > 0) {
            PolicyCollection additem = policyCollectionMapper.selectById(portinfo.getId());
            return R.success(additem);
        } else {
            return R.error("新增失败");
        }
    }

    @Override
    public  R<Boolean> updateStatus(Long id)
    {
        if(null == id) return null;
        PolicyCollection resitem = policyCollectionMapper.selectById(id);
        if(null == resitem)
        {
            return R.error("数据不存在");
        }
        // 更新 发布状态
        resitem.setStatus(1);
        resitem.setPublishTime(new Date());
        policyCollectionMapper.updateById(resitem);
        // 推送到政府端
        PolicyCollectionRes res = new PolicyCollectionRes();
        BeanUtils.copyProperties(resitem, res);
        res.setDataId(id.toString());
        collectionUnitClient.collectionPush(res);
        return R.success(true);
    }

    @Override
    public R<PolicyCollection> update(PolicyCollection portinfo) {
        int i = policyCollectionMapper.updateById(portinfo);
        if (i > 0) {
            PolicyCollection updateitem = policyCollectionMapper.selectById(portinfo.getId());
            return R.success(updateitem);
        } else {
            return R.error("更新失败");
        }
    }

    private LambdaQueryWrapper<PolicyCollection> getQW(PolicyCollectionDto queryPortinfo) {
        if (queryPortinfo == null) {
            queryPortinfo = new PolicyCollectionDto();
        }
        return Wrappers.lambdaQuery(PolicyCollection.class)
                .eq(queryPortinfo.getId() != null, PolicyCollection::getId, queryPortinfo.getId())
                .eq(PolicyCollection::getIsDel, DeleteStatus.ACTIVE.getCode())
                .eq(queryPortinfo.getServiceCompanyId() != null, PolicyCollection::getServiceCompanyId, queryPortinfo.getServiceCompanyId())
                .eq(queryPortinfo.getCompanyCode() != null, PolicyCollection::getCompanyCode, queryPortinfo.getCompanyCode())
                .eq(queryPortinfo.getCompanyId() != null, PolicyCollection::getCompanyId, queryPortinfo.getCompanyId())
                .like(StringUtils.isNotBlank(queryPortinfo.getTitle()), PolicyCollection::getTitle, queryPortinfo.getTitle())
                .eq(queryPortinfo.getStatus() != null, PolicyCollection::getStatus, queryPortinfo.getStatus())
                .gt(queryPortinfo.getCreateStartTime() != null, PolicyCollection::getCreateTime,queryPortinfo.getCreateStartTime())
                .lt(queryPortinfo.getCreateEndTime() != null, PolicyCollection::getCreateTime,queryPortinfo.getCreateEndTime())
                .gt(queryPortinfo.getPublishStartTime() != null, PolicyCollection::getPublishTime,queryPortinfo.getPublishStartTime())
                .lt(queryPortinfo.getPublishEndTime() != null, PolicyCollection::getPublishTime,queryPortinfo.getPublishEndTime()
                ).orderByDesc(PolicyCollection::getCreateTime,PolicyCollection::getPublishTime);
    }
}
