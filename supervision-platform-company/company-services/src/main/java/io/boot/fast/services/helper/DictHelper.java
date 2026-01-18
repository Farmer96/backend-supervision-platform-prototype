package io.boot.fast.services.helper;

import com.google.common.collect.Maps;
import io.boot.fast.cache.redis.RedisService;
import io.boot.fast.common.constant.Constants;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.common.utils.spring.SpringUtils;
import io.boot.fast.dao.domain.entity.SysDictData;
import io.boot.fast.services.service.ISysDictDataService;
import io.boot.fast.services.service.impl.SysDictDataServiceImpl;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 字典工具类
 *
 * @author admin
 */
public class DictHelper {


    /**
     * 分隔符
     */
    public static final String SEPARATOR = ",";

    private static RedisService getRedisService() {
        return SpringUtils.getBean(RedisService.class);
    }

    /**
     * 获取字典数据服务
     */
    private static ISysDictDataService getDictDataService() {
        return SpringUtils.getBean(SysDictDataServiceImpl.class);
    }

    /**
     * 设置字典缓存
     *
     * @param key       参数键
     * @param dictDatas 字典数据列表
     */
    public static void setDictCache(String key, List<SysDictData> dictDatas) {
        getRedisService().setCacheObject(getCacheKey(key), dictDatas);
    }

    /**
     * 获取字典缓存
     *
     * @param key 参数键
     * @return dictDatas 字典数据列表
     */
    public static List<SysDictData> getDictCache(String key) {
        return getRedisService().getCacheListObject(getCacheKey(key), SysDictData.class);
    }

    /**
     * 获取字典缓存
     *
     * @param key 参数键
     * @return 字典数据map, key 为编码，value为描述
     */
    public static Map<String, String> getDictMap(String key) {
        List<SysDictData> dictCache = getDictCache(key);
        if (Objects.isNull(dictCache) || dictCache.isEmpty()) {
            return getDictMapFromDatabase(key);
        }
        return dictCache.stream().collect(Collectors.toMap(SysDictData::getDictValue, SysDictData::getDictLabel));
    }

    /**
     * 从数据库查询字典数据并转换为Map
     *
     * @param dictType 字典类型
     * @return 字典数据Map
     */
    private static Map<String, String> getDictMapFromDatabase(String dictType) {
        List<SysDictData> dictDataList = getDictDataFromDatabase(dictType);

        if (dictDataList == null || dictDataList.isEmpty()) {
            return Maps.newHashMap();
        }

        // 将查询到的数据放入Redis缓存，下次可以直接使用
        setDictCache(dictType, dictDataList);

        return dictDataList.stream()
                .collect(Collectors.toMap(SysDictData::getDictValue, SysDictData::getDictLabel));
    }


    /**
     * 从数据库查询字典数据
     *
     * @param dictType 字典类型
     * @return 字典数据列表
     */
    private static List<SysDictData> getDictDataFromDatabase(String dictType) {
        try {
            return getDictDataService().selectDictDataByType(dictType);
        } catch (Exception e) {
            // log.error("从数据库查询字典数据失败，字典类型：{}", dictType, e);
            return new ArrayList<>();
        }
    }

    /**
     * 根据字典类型和字典值获取字典标签
     *
     * @param dictType  字典类型
     * @param dictValue 字典值
     * @return 字典标签
     */
    public static String getDictLabel(String dictType, String dictValue) {
        return getDictLabel(dictType, dictValue, SEPARATOR);
    }

    /**
     * 根据字典类型和字典标签获取字典值
     *
     * @param dictType  字典类型
     * @param dictLabel 字典标签
     * @return 字典值
     */
    public static String getDictValue(String dictType, String dictLabel) {
        return getDictValue(dictType, dictLabel, SEPARATOR);
    }

    /**
     * 根据字典类型和字典值获取字典标签
     *
     * @param dictType  字典类型
     * @param dictValue 字典值
     * @param separator 分隔符
     * @return 字典标签
     */
    public static String getDictLabel(String dictType, String dictValue, String separator) {
        StringBuilder propertyString = new StringBuilder();
        if (Objects.isNull(dictValue)) {
            return propertyString.toString();
        }
        List<SysDictData> datas = getDictCache(dictType);

        if (StringUtils.containsAny(separator, dictValue) && StringUtils.isNotEmpty(datas)) {
            for (SysDictData dict : datas) {
                for (String value : dictValue.split(separator)) {
                    if (value.equals(dict.getDictValue())) {
                        propertyString.append(dict.getDictLabel() + separator);
                        break;
                    }
                }
            }
        } else if (StringUtils.isNotEmpty(datas)) {
            for (SysDictData dict : datas) {
                if (dictValue.equals(dict.getDictValue())) {
                    return dict.getDictLabel();
                }
            }
        }
        return StringUtils.stripEnd(propertyString.toString(), separator);
    }

    /**
     * 根据字典类型和字典标签获取字典值
     *
     * @param dictType  字典类型
     * @param dictLabel 字典标签
     * @param separator 分隔符
     * @return 字典值
     */
    public static String getDictValue(String dictType, String dictLabel, String separator) {
        StringBuilder propertyString = new StringBuilder();
        if (Objects.isNull(dictLabel)) {
            return propertyString.toString();
        }
        List<SysDictData> datas = getDictCache(dictType);

        if (StringUtils.containsAny(separator, dictLabel) && StringUtils.isNotEmpty(datas)) {
            for (SysDictData dict : datas) {
                for (String label : dictLabel.split(separator)) {
                    if (label.equals(dict.getDictLabel())) {
                        propertyString.append(dict.getDictValue() + separator);
                        break;
                    }
                }
            }
        } else if (StringUtils.isNotEmpty(datas)) {
            for (SysDictData dict : datas) {
                if (dictLabel.equals(dict.getDictLabel())) {
                    return dict.getDictValue();
                }
            }
        }
        return StringUtils.stripEnd(propertyString.toString(), separator);
    }

    /**
     * 删除指定字典缓存
     *
     * @param key 字典键
     */
    public static void removeDictCache(String key) {
        getRedisService().deleteObject(getCacheKey(key));
    }

    /**
     * 清空字典缓存
     */
    public static void clearDictCache() {
        Collection<String> keys = getRedisService().keys(Constants.SYS_DICT_KEY + "*");
        getRedisService().deleteObject(keys);
    }

    /**
     * 设置cache key
     *
     * @param configKey 参数键
     * @return 缓存键key
     */
    public static String getCacheKey(String configKey) {
        return Constants.SYS_DICT_KEY + configKey;
    }
}
