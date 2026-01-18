package io.boot.fast.services.service;

import io.boot.fast.common.enums.dict.EnumDictInitType;
import io.boot.fast.dao.domain.dto.SysDictDataDto;
import io.boot.fast.dao.domain.dto.SysDictTypeDto;
import io.boot.fast.dao.domain.entity.SysDictData;

import java.util.List;
import java.util.Map;

/**
 * 字典 业务层
 *
 * @author admin
 */
public interface ISysDictDataService {
    /**
     * 根据条件分页查询字典数据
     *
     * @param dictData 字典数据信息
     * @return 字典数据集合信息
     */
    public List<SysDictData> selectDictDataList(SysDictDataDto dictData);

    /**
     * 根据字典类型和字典键值查询字典数据信息
     *
     * @param dictType  字典类型
     * @param dictValue 字典键值
     * @return 字典标签
     */
    public String selectDictLabel(String dictType, String dictValue);

    /**
     * 根据字典数据ID查询信息
     *
     * @param dictCode 字典数据ID
     * @return 字典数据
     */
    public SysDictData selectDictDataById(Long dictCode);

    /**
     * 批量删除字典数据信息
     *
     * @param dictCodes 需要删除的字典数据ID
     * @return 结果
     */
    public void deleteDictDataByIds(Long[] dictCodes);

    /**
     * 新增保存字典数据信息
     *
     * @param dictData 字典数据信息
     * @return 结果
     */
    public int insertDictData(SysDictDataDto dictData);

    /**
     * 修改保存字典数据信息
     *
     * @param dictData 字典数据信息
     * @return 结果
     */
    public int updateDictData(SysDictTypeDto dictData);

    /**
     * 根据字典类型查询字典数据
     *
     * @param dictType 字典类型
     * @return
     */
    public Map<Integer, SysDictData> getDictLabelMap(String dictType);

    /**
     * 不存在才新增
     *
     * @param dataList
     */
    void addIfNotExist(EnumDictInitType initType, List<SysDictDataDto> dataList);

    int updateDictDataOne(SysDictDataDto dict);

    List<SysDictData> selectDictDataByType(String dictType);
}
