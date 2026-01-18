package io.boot.fast.services.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.government.model.req.ElectronicFenceFilePushReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.ElectronicFenceFileDto;
import io.boot.fast.dao.domain.entity.ElectronicFenceFile;
import io.boot.fast.dao.mapper.ElectronicFenceFileMapper;
import io.boot.fast.services.service.IElectronicFenceFileService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author PC
 * @description 针对表【electronic_fence_file(电子围栏文件表)】的数据库操作Service实现
 * @createDate 2025-03-21 16:53:45
 */
@Slf4j
@Service
public class ElectronicFenceFileServiceImpl extends ServiceImpl<ElectronicFenceFileMapper, ElectronicFenceFile> implements IElectronicFenceFileService {
    @Autowired
    private ElectronicFenceFileMapper electronicFenceFileMapper;
    @Autowired
    private TransactionTemplate transactionTemplate;

    @Override
    public List<ElectronicFenceFile> selectList(ElectronicFenceFileDto electronicFenceFileDto) {
        List<ElectronicFenceFile> list = electronicFenceFileMapper.selectList(getQW(electronicFenceFileDto));
        return list;
    }

    @Override
    public R<Void> insert(ElectronicFenceFile electronicFenceFile) {
        log.debug("新增文件：{}", JSON.toJSONString(electronicFenceFile));
        electronicFenceFileMapper.insert(electronicFenceFile);
        return R.success();
    }

    @Override
    public R<Void> update(ElectronicFenceFile electronicFenceFile) {
        log.debug("修改文件：{}", JSON.toJSONString(electronicFenceFile));
        electronicFenceFileMapper.updateById(electronicFenceFile);
        return R.success();
    }

    @Override
    public R<Void> deleteById(Long id) {
        log.debug("删除文件：{}", id);
        if (id == null) {
            return R.error("文件ID不能为空");
        }
        electronicFenceFileMapper.deleteById(id);
        return R.success();
    }

    @Override
    public R<Void> deleteByFenceCode(String fenceCode) {
        log.debug("根据围栏编号删除所有文件：{}", fenceCode);
        if (StringUtils.isBlank(fenceCode)) {
            return R.error("围栏编号不能为空");
        }
        electronicFenceFileMapper.delete(Wrappers.lambdaQuery(ElectronicFenceFile.class)
                .eq(ElectronicFenceFile::getFenceCode, fenceCode));
        return R.success();
    }

    @Override
    public void insertAndUpdate(String fenceCode, Long companyId, List<ElectronicFenceFilePushReq> fenceFileList) {
        log.debug("批量保存和更新文件数据,fenceCode:{},companyId:{},fenceFileList:{}", fenceCode, companyId, JSON.toJSONString(fenceFileList));
        List<ElectronicFenceFile> addList = fenceFileList.stream().map(electronicFenceFilePushReq -> {
            ElectronicFenceFile addElectronicFenceFile = new ElectronicFenceFile();
            BeanUtils.copyProperties(electronicFenceFilePushReq, addElectronicFenceFile);
            addElectronicFenceFile.setFenceCode(fenceCode);
            addElectronicFenceFile.setCreateTime(LocalDateTime.now());
            return addElectronicFenceFile;
        }).collect(Collectors.toList());

        //开始将三部分数据入库
        transactionTemplate.executeWithoutResult(status -> {
            electronicFenceFileMapper.delete(Wrappers.lambdaQuery(ElectronicFenceFile.class)
                    .eq(ElectronicFenceFile::getFenceCode, fenceCode));
                    //.eq(ElectronicFenceFile::getCompanyId, companyId));
            if (CollectionUtils.isNotEmpty(addList)) {
                this.saveBatch(addList);
            }
        });
    }

    /**
     * 构建电子围栏文件表查询参数
     *
     * @param electronicFenceFileDto
     * @return
     */
    private LambdaQueryWrapper<ElectronicFenceFile> getQW(ElectronicFenceFileDto electronicFenceFileDto) {
        if (electronicFenceFileDto == null) {
            electronicFenceFileDto = new ElectronicFenceFileDto();
        }
        LambdaQueryWrapper<ElectronicFenceFile> lambdaQueryWrapper = Wrappers.lambdaQuery(ElectronicFenceFile.class)
                .eq(electronicFenceFileDto.getId() != null, ElectronicFenceFile::getId, electronicFenceFileDto.getId())
                .eq(StringUtils.isNotBlank(electronicFenceFileDto.getFenceCode()), ElectronicFenceFile::getFenceCode, electronicFenceFileDto.getFenceCode())
                .orderByDesc(ElectronicFenceFile::getId);
        return lambdaQueryWrapper;
    }
}




