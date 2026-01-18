package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.DeleteStatus;
import io.boot.fast.dao.domain.dto.BusinessTechnologyDto;
import io.boot.fast.dao.domain.entity.BusinessTechnology;
import io.boot.fast.dao.mapper.BusinessTechnologyMapper;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.service.IBusinessTechnologyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BusinessTechnologyImpl extends ServiceImpl<BusinessTechnologyMapper, BusinessTechnology> implements IBusinessTechnologyService {

    @Resource
    BusinessTechnologyMapper businessTechnologyMapper;

    @Override
    public List<BusinessTechnology> selectList(BusinessTechnologyDto portinfo)
    {
        return businessTechnologyMapper.selectList(getQW(portinfo));
    }

    @Override
    public BusinessTechnology detailsById(Long id)
    {
        return businessTechnologyMapper.selectById(id);
    }

    @Override
    public List<BusinessTechnology> detailsByTechnologyCode(String businessCode)
    {
        BusinessTechnologyDto portinfo = new BusinessTechnologyDto();
        portinfo.setBusinessCode(businessCode);
        return businessTechnologyMapper.selectList(getQW(portinfo));
    }

    @Override
    public List<BusinessTechnology> detailsByTechCode(String techCode)
    {
        BusinessTechnologyDto portinfo = new BusinessTechnologyDto();
        portinfo.setTechCode(techCode);
        return businessTechnologyMapper.selectList(getQW(portinfo));
    }

    @Override
    public R<Void> deleteByIds(Long[] ids)
    {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id不能为空");
        }
        // 2. 批量更新主表状态
        List<BusinessTechnology> technologyList = Arrays.stream(ids)
                .map(id -> {
                    BusinessTechnology technology = new BusinessTechnology();
                    technology.setId(id);
                    technology.setIsDel(DeleteStatus.DELETED.getCode());
                    return technology;
                })
                .collect(Collectors.toList());

        if (!this.updateBatchById(technologyList)) {
            return R.error("删除失败");
        }
        return R.success();
    }

    @Override
    public R<BusinessTechnology> insert(BusinessTechnology portinfo)
    {
        int insert = businessTechnologyMapper.insert(portinfo);
        if (insert > 0) {
            BusinessTechnology additem = businessTechnologyMapper.selectById(portinfo.getId());
            return R.success(additem);
        } else {
            return R.error("新增失败");
        }
    }

    @Override
    public boolean deleteByBusinessCode(String business)
    {
        if(null == business) return false;
        List<BusinessTechnology> tmplist = businessTechnologyMapper.selectList(Wrappers.lambdaQuery(BusinessTechnology.class)
                .eq(business != null, BusinessTechnology::getBusinessCode, business));
        if(null == tmplist) return false;
        for(BusinessTechnology item : tmplist)
        {
            businessTechnologyMapper.deleteById(item.getId());
        }
        return true;
    }

    @Override
    public R<BusinessTechnology> update(BusinessTechnology portinfo) {
        int i = businessTechnologyMapper.updateById(portinfo);
        if (i > 0) {
            BusinessTechnology updateitem = businessTechnologyMapper.selectById(portinfo.getId());
            return R.success(updateitem);
        } else {
            return R.error("更新失败");
        }
    }

    @Override
    public List<BusinessTechnology> detailsByBusinCode(String businessCode)
    {
        List<BusinessTechnology> reslist = businessTechnologyMapper.selectList(Wrappers.lambdaQuery(BusinessTechnology.class)
                .eq(BusinessTechnology::getBusinessCode, businessCode));
        return reslist;
    }


    @Override
    public R<BusinessTechnologyDto> insertAndUpdate(List<BusinessTechnologyDto> addBusinessDto,LoginUser loginUser)
    {
        // BusinessTechnology newitem = new BusinessTechnology();
        // BeanUtils.copyProperties(portinfo, newitem);

        return R.error();
    }

    @Override
    public R<Void> submitFlowTechnologyCode(String business, LoginUser loginUser)
    {
        return R.success();
    }


    @Override
    public R<Void> approveNotify(ApproveNotifyReq approveNotifyReq)
    {
        return R.success();
    }

    private LambdaQueryWrapper<BusinessTechnology> getQW(BusinessTechnologyDto queryPortinfo) {
        if (queryPortinfo == null) {
            queryPortinfo = new BusinessTechnologyDto();
        }
        LambdaQueryWrapper<BusinessTechnology> lambdaQueryWrapper = Wrappers.lambdaQuery(BusinessTechnology.class)
                .eq(queryPortinfo.getId() != null, BusinessTechnology::getId, queryPortinfo.getId())
                .eq(BusinessTechnology::getIsDel, DeleteStatus.ACTIVE.getCode())
                .eq(queryPortinfo.getTechCode() != null, BusinessTechnology::getTechCode, queryPortinfo.getTechCode())
                .eq(queryPortinfo.getBusinessCode() != null, BusinessTechnology::getBusinessCode, queryPortinfo.getBusinessCode())
                .orderByDesc(BusinessTechnology::getId);
        return lambdaQueryWrapper;
    }

}
