package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.government.model.req.BusinessTechnologyReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.BusinessTechnologyDto;
import io.boot.fast.dao.domain.entity.BusinessTechnology;
import io.boot.fast.dao.mapper.BusinessTechnologyMapper;
import io.boot.fast.services.service.IBusinessTechnologyServer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
public class BusinessTechnologyServerImpl extends ServiceImpl<BusinessTechnologyMapper, BusinessTechnology> implements IBusinessTechnologyServer{


    @Autowired
    private BusinessTechnologyMapper businessTechMapper;


    @Override
    public List<BusinessTechnology> selectList(BusinessTechnologyDto businessDto)
    {
        return businessTechMapper.selectList(getQW(businessDto));
    }

    @Override
    public BusinessTechnology detailsById(Long id)
    {
        return businessTechMapper.selectById(id);
    }

    @Override
    public List<BusinessTechnology> detailsByBusinessCode(String busiCode)
    {
        return businessTechMapper.selectList(Wrappers.lambdaQuery(BusinessTechnology.class)
        .eq(busiCode != null, BusinessTechnology::getBusinessCode, busiCode));
    }

    @Override
    public List<BusinessTechnology> detailsByTechCode(String techCode)
    {
        return businessTechMapper.selectList(Wrappers.lambdaQuery(BusinessTechnology.class)
                .eq(techCode != null, BusinessTechnology::getTechCode, techCode));
    }


    @Override
    public R<Void> deleteByIds(Long[] ids)
    {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id列表不能为空");
        }
        int i = businessTechMapper.deleteBatchIds(Arrays.asList(ids));
        if (i > 0) {
            return R.success();
        } else {
            return R.error("删除失败");
        }
    }

    @Override
    public R<BusinessTechnology> insert(BusinessTechnology business)
    {
        int insert = businessTechMapper.insert(business);
        if (insert > 0) {
            return R.success();
        } else {
            return R.error("新增失败");
        }
    }

    @Override
    public R<BusinessTechnology> update(BusinessTechnology business)
    {
        int update = businessTechMapper.updateById(business);
        if (update > 0) {
            return R.success();
        } else {
            return R.error("新增失败");
        }
    }

    @Override
    public R<Boolean> InsertUpdate(String businCode,List<BusinessTechnologyReq> inList)
    {
        if(inList.size() < 1 || businCode.isEmpty()) return R.error();
        List<BusinessTechnology> oldlist = detailsByBusinessCode(businCode);
        for(BusinessTechnology item : oldlist)
        {
            //删除原来的
            businessTechMapper.deleteById(item.getId());
        }
        for(BusinessTechnologyReq item : inList)
        {
            BusinessTechnology newitem = new BusinessTechnology();
            BeanUtils.copyProperties(item, newitem);
            newitem.setCreateTime(LocalDateTime.now());
            insert(newitem);
        }
        return R.success();
    }

    /**
     * 构建查询参数
     *
     * @param technologDto
     * @return
     */
    private LambdaQueryWrapper<BusinessTechnology> getQW(BusinessTechnologyDto technologDto) {
        if (technologDto == null) {
            technologDto = new BusinessTechnologyDto();
        }
        LambdaQueryWrapper<BusinessTechnology> lambdaQueryWrapper = Wrappers.lambdaQuery(BusinessTechnology.class)
                .eq(technologDto.getId() != null, BusinessTechnology::getId, technologDto.getId())
                .eq(technologDto.getBusinessCode() != null, BusinessTechnology::getBusinessCode, technologDto.getBusinessCode())
                .eq(technologDto.getCompanyId() != null, BusinessTechnology::getCompanyId, technologDto.getCompanyId())
                .orderByDesc(BusinessTechnology::getId);
        return lambdaQueryWrapper;
    }
}
