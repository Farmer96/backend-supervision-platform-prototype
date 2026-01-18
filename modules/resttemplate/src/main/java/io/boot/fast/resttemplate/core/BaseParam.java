package io.boot.fast.resttemplate.core;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;

import java.util.Map;

/**
 * @author qq on 2021/12/20
 */
public interface BaseParam {
    /**
     * 转换为map,忽略空key
     *
     * @return map
     */
    default Map<String, Object> toMap() {
        return toMap(true);
    }

    /**
     * 转换为map
     *
     * @param ignoreNull 是否忽略空key
     * @return map
     */
    default Map<String, Object> toMap(boolean ignoreNull) {
        return JSON.parseObject(toJsonString(ignoreNull));
    }

    /**
     * 转换为json字符串,忽略空key
     *
     * @return map
     */
    default String toJsonString() {
        return toJsonString(true);
    }

    /**
     * 转换为json字符串
     *
     * @param ignoreNull 是否忽略空key
     * @return map
     */
    default String toJsonString(boolean ignoreNull) {
        if (ignoreNull) {
            return JSON.toJSONString(this);
        } else {
            return JSON.toJSONString(this, SerializerFeature.WRITE_MAP_NULL_FEATURES);
        }
    }
}
