package io.boot.fast.services.service.impl;

import java.util.Arrays;
import java.util.List;
import javax.annotation.Resource;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.DeleteStatus;
import io.boot.fast.dao.domain.entity.ComplanyFractionBase;
import io.boot.fast.dao.mapper.ComplanyFractionBaseMapper;
import io.boot.fast.services.service.IComplanyFractionBaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ComplanyFractionBaseServiceImpl extends ServiceImpl<ComplanyFractionBaseMapper, ComplanyFractionBase> implements IComplanyFractionBaseService{

    @Autowired
    private ComplanyFractionBaseMapper complanyfractionBaseMapper;

    @Override
    public List<ComplanyFractionBase> selectList(ComplanyFractionBase fractionBase)
    {
        return complanyfractionBaseMapper.selectList(getQW(fractionBase));
    }

    @Override
    public ComplanyFractionBase detailsById(Long id)
    {
        return complanyfractionBaseMapper.selectById(id);
    }

    @Override
    public R<Void> deleteByIds(Long[] ids)
    {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id列表不能为空");
        }
        int i = complanyfractionBaseMapper.deleteBatchIds(Arrays.asList(ids));
        if (i > 0) {
            return R.success();
        } else {
            return R.error("删除失败");
        }
    }

    @Override
    public R<Void> deleteById(Long id)
    {
        int i = complanyfractionBaseMapper.deleteById(id);
        if (i > 0) {
            return R.success();
        } else {
            return R.error("删除失败");
        }
    }

    @Override
    public R<ComplanyFractionBase> insert(ComplanyFractionBase fractionBase)
    {
        int insert = complanyfractionBaseMapper.insert(fractionBase);
        if(insert > 0)
        {
            return R.success(fractionBase);
        }
        else
        {
            return R.error("插入数据失败");
        }
    }

    @Override
    public R<ComplanyFractionBase> update(ComplanyFractionBase fractionBase)
    {
        int update = complanyfractionBaseMapper.updateById(fractionBase);
        if(update > 0)
        {
            return R.success(fractionBase);
        }
        else
        {
            return R.error("修改数据失败");
        }
    }

    /**
     * 构建查询参数
     *
     * @param trainingDto
     * @return
     */
    private LambdaQueryWrapper<ComplanyFractionBase> getQW(ComplanyFractionBase trainingDto) {
        if (trainingDto == null) {
            trainingDto = new ComplanyFractionBase();
        }
        LambdaQueryWrapper<ComplanyFractionBase> lambdaQueryWrapper = Wrappers.lambdaQuery(ComplanyFractionBase.class)
                .eq(ComplanyFractionBase::getIsDel, DeleteStatus.ACTIVE.getCode())
                .eq(null != trainingDto.getId(), ComplanyFractionBase::getId,trainingDto.getId())
                .eq(null != trainingDto.getType(),ComplanyFractionBase::getType,trainingDto.getType())
                .like(null != trainingDto.getTypeName(),ComplanyFractionBase::getTypeName,trainingDto.getTypeName())
                .eq(null != trainingDto.getCycleYears(),ComplanyFractionBase::getCycleYears,trainingDto.getCycleYears())
                .orderByDesc(ComplanyFractionBase::getOrderId);
        return lambdaQueryWrapper;
    }
}
