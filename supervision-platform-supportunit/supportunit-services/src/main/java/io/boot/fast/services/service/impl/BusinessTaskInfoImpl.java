package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.DeleteStatus;
import io.boot.fast.dao.domain.dto.BusinessTaskInfoDto;
import io.boot.fast.dao.domain.entity.BusinessTaskInfo;
import io.boot.fast.dao.mapper.BusinessTaskInfoMapper;
import io.boot.fast.services.service.IBusinessTaskInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BusinessTaskInfoImpl extends ServiceImpl<BusinessTaskInfoMapper, BusinessTaskInfo> implements IBusinessTaskInfoService{
    @Resource
    BusinessTaskInfoMapper businessTaskInfoMapper;

    @Override
    public List<BusinessTaskInfo> selectList(BusinessTaskInfoDto portinfo)
    {
        return businessTaskInfoMapper.selectList(getQW(portinfo));
    }

    @Override
    public BusinessTaskInfo detailsById(Long id)
    {
        return businessTaskInfoMapper.selectById(id);
    }

    @Override
    public R<Void> deleteByIds(Long[] ids)
    {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id不能为空");
        }
        // 2. 批量更新主表状态
        List<BusinessTaskInfo> taskInfoList = Arrays.stream(ids)
                .map(id -> {
                    BusinessTaskInfo taskInfo = new BusinessTaskInfo();
                    taskInfo.setId(id);
                    taskInfo.setIsDel(DeleteStatus.DELETED.getCode());
                    return taskInfo;
                })
                .collect(Collectors.toList());

        if (!this.updateBatchById(taskInfoList)) {
            return R.error("删除失败");
        }
        return R.success();
    }

    @Override
    public R<BusinessTaskInfo> insert(BusinessTaskInfo portinfo)
    {
        int insert = businessTaskInfoMapper.insert(portinfo);
        if (insert > 0) {
            BusinessTaskInfo additem = businessTaskInfoMapper.selectById(portinfo.getId());
            return R.success(additem);
        } else {
            return R.error("新增失败");
        }
    }

    @Override
    public R<BusinessTaskInfo> update(BusinessTaskInfo portinfo) {
        int i = businessTaskInfoMapper.updateById(portinfo);
        if (i > 0) {
            BusinessTaskInfo updateitem = businessTaskInfoMapper.selectById(portinfo.getId());
            return R.success(updateitem);
        } else {
            return R.error("更新失败");
        }
    }

    private LambdaQueryWrapper<BusinessTaskInfo> getQW(BusinessTaskInfoDto queryPortinfo) {
        if (queryPortinfo == null) {
            queryPortinfo = new BusinessTaskInfoDto();
        }
        LambdaQueryWrapper<BusinessTaskInfo> lambdaQueryWrapper = Wrappers.lambdaQuery(BusinessTaskInfo.class)
                .eq(queryPortinfo.getId() != null, BusinessTaskInfo::getId, queryPortinfo.getId())
                .eq(BusinessTaskInfo::getIsDel, DeleteStatus.ACTIVE.getCode())
                .eq(queryPortinfo.getBusinessCode() != null, BusinessTaskInfo::getBusinessCode, queryPortinfo.getBusinessCode())
                .eq(queryPortinfo.getTaskCode() != null, BusinessTaskInfo::getTaskCode, queryPortinfo.getTaskCode())
                .orderByDesc(BusinessTaskInfo::getId);
        return lambdaQueryWrapper;
    }
}
