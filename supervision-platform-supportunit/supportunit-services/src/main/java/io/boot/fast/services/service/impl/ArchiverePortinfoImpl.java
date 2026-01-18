package io.boot.fast.services.service.impl;

import java.util.List;
import java.util.Arrays;
import javax.annotation.Resource;
import io.boot.fast.common.domain.R;
import lombok.RequiredArgsConstructor;
import io.boot.fast.common.enums.TaskStatusEnum;
import io.boot.fast.common.enums.YesOrNoStatus;
import io.boot.fast.common.enums.dict.EnumDictInitType;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import org.springframework.stereotype.Service;
import io.boot.fast.dao.domain.dto.ArchiverePortinfoDto;
import io.boot.fast.dao.domain.entity.ArchiverePortinfo;
import io.boot.fast.dao.mapper.ArchiverePortinfoMapper;
import io.boot.fast.services.service.IArchiverePortinfoService;

@Service
@RequiredArgsConstructor
public class ArchiverePortinfoImpl extends ServiceImpl<ArchiverePortinfoMapper, ArchiverePortinfo> implements IArchiverePortinfoService{

    @Resource
    ArchiverePortinfoMapper archiverePortinfoMapper;

    @Override
    public List<ArchiverePortinfo> selectList(ArchiverePortinfoDto portinfo)
    {
        return archiverePortinfoMapper.selectList(getQW(portinfo));
    }

    @Override
    public ArchiverePortinfo detailsById(Long id)
    {
        return archiverePortinfoMapper.selectById(id);
    }

    @Override
    public R<Void> deleteByIds(Long[] ids)
    {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id不能为空");
        }
        int i = archiverePortinfoMapper.deleteBatchIds(Arrays.asList(ids));
        if (i > 0) {
            return R.success();
        } else {
            return R.error("删除失败");
        }
    }

    @Override
    public R<ArchiverePortinfo> insert(ArchiverePortinfo portinfo)
    {
        int insert = archiverePortinfoMapper.insert(portinfo);
        if (insert > 0) {
            ArchiverePortinfo additem = archiverePortinfoMapper.selectById(portinfo.getId());
            return R.success(additem);
        } else {
            return R.error("新增失败");
        }
    }

    @Override
    public R<ArchiverePortinfo> update(ArchiverePortinfo portinfo) {
        int i = archiverePortinfoMapper.updateById(portinfo);
        if (i > 0) {
            ArchiverePortinfo updateitem = archiverePortinfoMapper.selectById(portinfo.getId());
            return R.success(updateitem);
        } else {
            return R.error("更新失败");
        }
    }

    private LambdaQueryWrapper<ArchiverePortinfo> getQW(ArchiverePortinfoDto queryPortinfo) {
        if (queryPortinfo == null) {
            queryPortinfo = new ArchiverePortinfoDto();
        }
        LambdaQueryWrapper<ArchiverePortinfo> lambdaQueryWrapper = Wrappers.lambdaQuery(ArchiverePortinfo.class)
                .eq(queryPortinfo.getId() != null, ArchiverePortinfo::getId, queryPortinfo.getId())
                .eq(queryPortinfo.getReportType() != null, ArchiverePortinfo::getReportType, queryPortinfo.getReportType())
                .eq(queryPortinfo.getComplanyCode() != null, ArchiverePortinfo::getComplanyCode, queryPortinfo.getComplanyCode())
                .orderByDesc(ArchiverePortinfo::getId);
        return lambdaQueryWrapper;
    }
}
