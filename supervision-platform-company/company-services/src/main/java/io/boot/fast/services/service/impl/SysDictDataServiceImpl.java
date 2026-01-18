package io.boot.fast.services.service.impl;

import io.boot.fast.common.enums.dict.EnumDictInitType;
import io.boot.fast.common.extension.JList;
import io.boot.fast.dao.domain.dto.SysDictDataDto;
import io.boot.fast.dao.domain.dto.SysDictTypeDto;
import io.boot.fast.dao.domain.entity.SysDictData;
import io.boot.fast.dao.mapper.SysDictDataMapper;
import io.boot.fast.dao.mapper.SysDictTypeMapper;
import io.boot.fast.services.helper.DictHelper;
import io.boot.fast.services.service.ISysDictDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 字典 业务层处理
 *
 * @author admin
 */
@Service
public class SysDictDataServiceImpl implements ISysDictDataService {
    @Autowired
    private SysDictDataMapper dictDataMapper;

    @Autowired
    private SysDictTypeMapper dictTypeMapper;

    /**
     * 根据条件分页查询字典数据
     *
     * @param dictData 字典数据信息
     * @return 字典数据集合信息
     */
    @Override
    public List<SysDictData> selectDictDataList(SysDictDataDto dictData) {
        return dictDataMapper.selectDictDataList(dictData);
    }

    /**
     * 根据字典类型和字典键值查询字典数据信息
     *
     * @param dictType  字典类型
     * @param dictValue 字典键值
     * @return 字典标签
     */
    @Override
    public String selectDictLabel(String dictType, String dictValue) {
        return dictDataMapper.selectDictLabel(dictType, dictValue);
    }

    /**
     * 根据字典数据ID查询信息
     *
     * @param dictCode 字典数据ID
     * @return 字典数据
     */
    @Override
    public SysDictData selectDictDataById(Long dictCode) {
        return dictDataMapper.selectDictDataById(dictCode);
    }

    /**
     * 批量删除字典数据信息
     *
     * @param dictCodes 需要删除的字典数据ID
     * @return 结果
     */
    @Override
    public void deleteDictDataByIds(Long[] dictCodes) {
        for (Long dictCode : dictCodes) {
            SysDictData data = selectDictDataById(dictCode);
            dictDataMapper.deleteDictDataById(dictCode);
            List<SysDictData> dictDatas = dictDataMapper.selectDictDataByType(data.getDictType());
            DictHelper.setDictCache(data.getDictType(), dictDatas);
        }
    }

    /**
     * 新增保存字典数据信息
     *
     * @param data 字典数据信息
     * @return 结果
     */
    @Override
    public int insertDictData(SysDictDataDto data) {
        int row = dictDataMapper.insertDictData(data);
        if (row > 0) {
            List<SysDictData> dictDatas = dictDataMapper.selectDictDataByType(data.getDictType());
            DictHelper.setDictCache(data.getDictType(), dictDatas);
        }
        return row;
    }

    /**
     * 修改保存字典数据信息
     *
     * @param data 字典数据信息
     * @return 结果
     */
    @Override
    public int updateDictData(SysDictTypeDto data) {
        int dictTypeRow = dictTypeMapper.updateDictType(data);
        if (dictTypeRow > 0) {
            SysDictDataDto sysDictDataDto = new SysDictDataDto();
            sysDictDataDto.setDictType(data.getDictType());
            sysDictDataDto.setUpdaterId(data.getUpdaterId());
            sysDictDataDto.setUpdater(data.getUpdater());
            int row = dictDataMapper.updateDictDataByDictType(sysDictDataDto);
            if (row > 0) {
                List<SysDictData> dictDataList = dictDataMapper.selectDictDataByType(data.getDictType());
                DictHelper.setDictCache(data.getDictType(), dictDataList);
            }
        }
        return dictTypeRow;
    }

    @Override
    public Map<Integer, SysDictData> getDictLabelMap(String dictType) {
        List<SysDictData> sysDictData = dictDataMapper.selectDictDataByType(dictType);
        Map<Integer, SysDictData> collect = sysDictData.stream().collect(Collectors.toMap(sysDictData1 -> Integer.valueOf(sysDictData1.getDictValue()), t -> t));
        return collect;
    }

    @Override
    public void addIfNotExist(EnumDictInitType initType, List<SysDictDataDto> dataList) {
        if (dataList.isEmpty()) {
            return;
        }
        SysDictDataDto query = new SysDictDataDto();
        String dictType = dataList.get(0).getDictType();
        query.setDictType(dictType);
        List<SysDictData> sysDictData = dictDataMapper.selectDictDataList(query);
        Map<String, SysDictData> existsMap = JList.from(sysDictData).toMap(SysDictData::getDictValue, x -> x);
        if (initType == EnumDictInitType.OVERRIDE) {
            dictDataMapper.deleteDictDataByType(dictType);
        }
        for (SysDictDataDto sysDictDataDto : dataList) {
            SysDictData dbDictData = existsMap.remove(sysDictDataDto.getDictValue());
            if (Objects.nonNull(dbDictData)) {
                if (initType == EnumDictInitType.UPDATE) {
                    sysDictDataDto.setId(dbDictData.getId());
                    dictDataMapper.updateDictData(sysDictDataDto);
                } else if (initType == EnumDictInitType.OVERRIDE) {
                    dictDataMapper.insertDictData(sysDictDataDto);
                }
            } else {
                dictDataMapper.insertDictData(sysDictDataDto);
            }
        }
    }

    @Override
    public int updateDictDataOne(SysDictDataDto dict) {
        int row = dictDataMapper.updateDictData(dict);
        if (row > 0) {
            List<SysDictData> dictDataList = dictDataMapper.selectDictDataByType(dict.getDictType());
            DictHelper.setDictCache(dict.getDictType(), dictDataList);
        }
        return row;
    }

    @Override
    public List<SysDictData> selectDictDataByType(String dictType) {
        return dictDataMapper.selectDictDataByType(dictType);
    }
}
