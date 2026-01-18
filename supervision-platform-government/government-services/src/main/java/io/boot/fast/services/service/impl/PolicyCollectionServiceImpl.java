package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.government.model.res.PolicyCollectionRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.DeleteStatus;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.common.utils.bean.BeanUtils;
import io.boot.fast.dao.domain.dto.PolicyCollectionDto;
import io.boot.fast.dao.domain.entity.PolicyCollection;
import io.boot.fast.dao.mapper.PolicyCollectionMapper;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.IPolicyCollectionService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author qq
 */
@Service
public class PolicyCollectionServiceImpl extends ServiceImpl<PolicyCollectionMapper, PolicyCollection> implements IPolicyCollectionService {

    @Resource
    private ICompanyInfoService companyInfoService;

    @Resource
    private PolicyCollectionMapper policyCollectionMapper;


    @Override
    public List<PolicyCollection> selectList(PolicyCollectionDto collectionDto)
    {
        return policyCollectionMapper.selectList(getQW(collectionDto));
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
            return R.error("删除的id列表不能为空");
        }
        // 2. 批量更新主表状态
        List<PolicyCollection> collectionList = Arrays.stream(ids)
                .map(id -> {
                    PolicyCollection collection = new PolicyCollection();
                    collection.setId(id);
                    collection.setIsDel(DeleteStatus.DELETED.getCode());
                    return collection;
                })
                .collect(Collectors.toList());

        if (!this.updateBatchById(collectionList)) {
            return R.error("删除失败");
        }
        return R.success();
    }

    @Override
    public R<PolicyCollection> insert(PolicyCollection collection)
    {
        int insert = policyCollectionMapper.insert(collection);
        if (insert > 0) {
            return R.success();
        } else {
            return R.error("新增失败");
        }
    }

    @Override
    public R<PolicyCollection> update(PolicyCollection collection) {
        if (collection == null || collection.getId() == null) {
            return R.error("参数不能为空");
        }
        int update = policyCollectionMapper.updateById(collection);
        if (update > 0) {
            return R.success();
        }
        return R.error("修改失败");
    }

    @Override
    public PolicyCollection selectByCompanyIdAndDataId(Long companyId, String companyType, String dataId) {
        return policyCollectionMapper.selectOne(Wrappers.<PolicyCollection>lambdaQuery()
                .eq(PolicyCollection::getServiceCompanyId, companyId)
                .eq(PolicyCollection::getCompanyType, companyType)
                .eq(PolicyCollection::getDataId, dataId)
                .last(" limit 1"));
    }

    @Override
   public R<PolicyCollection> collectionPush(PolicyCollectionRes res) {

       String dataId = res.getId().toString();

       PolicyCollection collection = this.selectByCompanyIdAndDataId(res.getServiceCompanyId(), res.getCompanyType(), dataId);
       PolicyCollection newItem = new PolicyCollection();
       BeanUtils.copyProperties(res, newItem);
       if (collection != null ) {
           newItem.setId(collection.getId());
           return update(newItem);
       }else {
           return insert(newItem);
       }
   }

    /**
     * 构建查询参数
     *
     * @param collectionDto
     * @return
     */
    private LambdaQueryWrapper<PolicyCollection> getQW(PolicyCollectionDto collectionDto) {
        if (collectionDto == null) {
            collectionDto = new PolicyCollectionDto();
        }
        LambdaQueryWrapper<PolicyCollection> lambdaQueryWrapper = Wrappers.lambdaQuery(PolicyCollection.class)
                .eq(collectionDto.getId() != null, PolicyCollection::getId, collectionDto.getId())
                .eq(PolicyCollection::getIsDel, DeleteStatus.ACTIVE.getCode())
                .like(StringUtils.isNotBlank(collectionDto.getTitle()), PolicyCollection::getTitle, collectionDto.getTitle())
                .eq(collectionDto.getStatus() != null, PolicyCollection::getStatus, collectionDto.getStatus())
                .like(collectionDto.getServiceCompanyName() != null, PolicyCollection::getServiceCompanyName, collectionDto.getServiceCompanyName())
                .like(collectionDto.getCompanyName() != null, PolicyCollection::getCompanyName, collectionDto.getCompanyName())
                .eq(collectionDto.getCompanyId() != null, PolicyCollection::getCompanyId, collectionDto.getCompanyId())
                .eq(collectionDto.getServiceCompanyId() != null, PolicyCollection::getServiceCompanyId, collectionDto.getServiceCompanyId())
                .gt(collectionDto.getCreateStartTime() != null, PolicyCollection::getCreateTime,collectionDto.getCreateStartTime())
                .lt(collectionDto.getCreateEndTime() != null, PolicyCollection::getCreateTime,collectionDto.getCreateEndTime())
                .gt(collectionDto.getPublishStartTime() != null, PolicyCollection::getPublishTime,collectionDto.getPublishStartTime())
                .lt(collectionDto.getPublishEndTime() != null, PolicyCollection::getPublishTime,collectionDto.getPublishEndTime()
                ).orderByDesc(PolicyCollection::getCreateTime,PolicyCollection::getPublishTime);
        return lambdaQueryWrapper;
    }
}
